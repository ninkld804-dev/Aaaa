package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppDatabase
import com.example.data.local.entities.PartUpgradeEntity
import com.example.data.local.entities.TankProfileEntity
import com.example.data.repository.TankRepository
import com.example.model.AmmoType
import com.example.model.MountedWeapon3D
import com.example.model.PartCategory
import com.example.model.PartType
import com.example.model.PlateMaterial
import com.example.model.RenderViewMode
import com.example.model.StageLevel
import com.example.model.SteelPlate3D
import com.example.model.TankBlock
import com.example.model.TankBlueprint
import com.example.model.TankPresets
import com.example.model.TankWeightMobilityReport
import com.example.model.TestRangeBenchmarkStats
import com.example.model.WeaponType3D
import com.example.model.calculateTankWeightMobility
import com.example.physics.Math3D
import com.example.physics.PhysicsState
import com.example.physics.TankPhysicsEngine
import com.example.physics.Vec3
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.math.max
import kotlin.random.Random

enum class TankAppTab(val titleTh: String, val icon: String) {
    WORKSHOP("โรงประดิษฐ์", "build"),
    DRIVE("สนามทดสอบ", "sports_motorsports"),
    STAGES("ด่านภารกิจ", "military_tech"),
    UPGRADES("วิจัยชิ้นส่วน", "science")
}

data class TankCraftUiState(
    val currentTab: TankAppTab = TankAppTab.WORKSHOP,
    val renderViewMode: RenderViewMode = RenderViewMode.MODE_3D_MESH,
    val profile: TankProfileEntity = TankProfileEntity(),
    val blueprints: List<TankBlueprint> = emptyList(),
    val upgrades: List<PartUpgradeEntity> = emptyList(),
    val activeBlueprint: TankBlueprint = TankPresets.DEFAULT_SCOUT_ROVER,
    val workshopBlocks: List<TankBlock> = TankPresets.DEFAULT_SCOUT_ROVER.blocks,
    val steelPlates3D: List<SteelPlate3D> = TankPresets.DEFAULT_3D_STEEL_PLATES,
    val selectedPlateId: String? = TankPresets.DEFAULT_3D_STEEL_PLATES.firstOrNull()?.id,
    val selectedCategory: PartCategory = PartCategory.CHASSIS,
    val selectedPartType: PartType = PartType.CHASSIS_STEEL,
    val isEraseMode: Boolean = false,
    val selectedStage: StageLevel = TankPresets.STAGES.first(),
    val physicsState: PhysicsState? = null,
    val throttleInput: Float = 0f,
    val tiltInput: Float = 0f,
    val isNitroPressed: Boolean = false,
    val notificationMessage: String? = null,
    val showBlueprintDialog: Boolean = false,
    val showVictoryDialog: Boolean = false,
    val showDefeatDialog: Boolean = false,
    val isSimulationRunning: Boolean = false,
    val isNerdEngineerMode: Boolean = false
) {
    val totalWeight: Float get() = (workshopBlocks.sumOf { it.partType.weight.toDouble() } + total3DSteelWeight).toFloat().coerceAtLeast(1f)
    val totalHp: Float get() = (workshopBlocks.sumOf { it.partType.baseHp.toDouble() } + steelPlates3D.sumOf { it.maxHp.toDouble() }).toFloat()
    val totalFirepower: Float get() = (workshopBlocks.sumOf {
        when (it.partType) {
            PartType.CANNON_LIGHT -> 95.0
            PartType.CANNON_HEAVY -> 180.0
            PartType.ROCKET_POD -> 220.0
            PartType.LASER_DRILL -> 150.0
            else -> 0.0
        }
    } + steelPlates3D.sumOf { it.mountedWeapon?.type?.baseDamage?.toDouble() ?: 0.0 }).toFloat()
    
    val wheelCount: Int get() = workshopBlocks.count { it.partType.category == PartCategory.WHEEL }
    val hasCore: Boolean get() = workshopBlocks.any { it.partType.category == PartCategory.CORE } || steelPlates3D.isNotEmpty()
    
    val speedRating: Float get() {
        val driveForce = workshopBlocks.sumOf {
            when (it.partType) {
                PartType.TREAD_TRACK -> 950.0
                PartType.WHEEL_HEAVY -> 750.0
                PartType.WHEEL_SMALL -> 550.0
                else -> 0.0
            }
        }.toFloat() + 1200f
        return (driveForce / totalWeight).coerceIn(0f, 100f)
    }

    val total3DSteelCost: Int get() = steelPlates3D.sumOf { it.baseCost }
    val total3DSteelWeight: Float get() = steelPlates3D.sumOf { it.massKg.toDouble() }.toFloat()
    val selectedPlate: SteelPlate3D? get() = steelPlates3D.find { it.id == selectedPlateId }

    val weightReport: TankWeightMobilityReport get() = calculateTankWeightMobility(workshopBlocks, steelPlates3D)

    val centerOfMass3D: Vec3 get() {
        if (steelPlates3D.isEmpty()) return Vec3(0f, 0.6f, 0f)
        var sumX = 0f
        var sumY = 0f
        var sumZ = 0f
        var totalMass = 0f
        for (p in steelPlates3D) {
            sumX += p.posX * p.massKg
            sumY += p.posY * p.massKg
            sumZ += p.posZ * p.massKg
            totalMass += p.massKg
        }
        return if (totalMass > 0.001f) Vec3(sumX / totalMass, sumY / totalMass, sumZ / totalMass) else Vec3(0f, 0.6f, 0f)
    }
}

class TankCraftViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: TankRepository
    private val physicsEngine = TankPhysicsEngine()

    private val _uiState = MutableStateFlow(TankCraftUiState())
    val uiState: StateFlow<TankCraftUiState> = _uiState.asStateFlow()

    private var simulationJob: Job? = null

    init {
        val db = AppDatabase.getDatabase(application)
        repository = TankRepository(db.tankDao())

        viewModelScope.launch {
            repository.initializeIfEmpty()
            observeDatabase()
        }
    }

    private fun observeDatabase() {
        viewModelScope.launch {
            combine(
                repository.profileFlow,
                repository.blueprintsFlow,
                repository.upgradesFlow
            ) { profile, blueprints, upgrades ->
                val activeProf = profile ?: TankProfileEntity()
                val currentBp = blueprints.find { it.id == activeProf.activeBlueprintId }
                    ?: blueprints.firstOrNull() ?: TankPresets.DEFAULT_SCOUT_ROVER

                _uiState.update { current ->
                    current.copy(
                        profile = activeProf,
                        blueprints = blueprints,
                        upgrades = upgrades,
                        activeBlueprint = currentBp,
                        workshopBlocks = if (current.workshopBlocks.isEmpty()) currentBp.blocks else current.workshopBlocks
                    )
                }
            }.collect {}
        }
    }

    fun setRenderViewMode(mode: RenderViewMode) {
        _uiState.update { it.copy(renderViewMode = mode) }
    }

    fun toggleRenderViewMode() {
        _uiState.update {
            val next = if (it.renderViewMode == RenderViewMode.MODE_2D_BLUEPRINT) RenderViewMode.MODE_3D_MESH else RenderViewMode.MODE_2D_BLUEPRINT
            it.copy(renderViewMode = next)
        }
    }

    // 3D Steel Plates Actions
    fun selectPlate(plateId: String?) {
        _uiState.update { it.copy(selectedPlateId = plateId) }
    }

    fun addCustomPlate() {
        val count = _uiState.value.steelPlates3D.size + 1
        val newPlate = SteelPlate3D(
            id = "plate_${System.currentTimeMillis()}_${Random.nextInt(100, 999)}",
            name = "แผ่นเหล็กเกราะ #$count",
            posX = 0.0f,
            posY = 1.0f,
            posZ = 0.0f,
            width = 1.2f,
            height = 0.6f,
            thickness = 0.05f,
            rotZ = 0f,
            material = PlateMaterial.HARDENED_ARMOR
        )
        val updated = _uiState.value.steelPlates3D.toMutableList().apply { add(newPlate) }
        _uiState.update { it.copy(steelPlates3D = updated, selectedPlateId = newPlate.id) }
        showNotification("เพิ่มแผ่นเหล็กใหม่สำเร็จ! ปรับขนาดและหมุนได้ตามใจ")
    }

    fun updatePlate(plate: SteelPlate3D) {
        val updated = _uiState.value.steelPlates3D.map {
            if (it.id == plate.id) plate else it
        }
        _uiState.update { it.copy(steelPlates3D = updated) }
    }

    fun deletePlate(plateId: String) {
        val current = _uiState.value.steelPlates3D
        if (current.size <= 1) {
            showNotification("⚠️ ต้องมีแผ่นเหล็กอย่างน้อย 1 แผ่น!")
            return
        }
        val updated = current.filter { it.id != plateId }
        _uiState.update {
            it.copy(
                steelPlates3D = updated,
                selectedPlateId = updated.firstOrNull()?.id
            )
        }
        showNotification("ลบแผ่นเหล็กเรียบร้อย")
    }

    fun duplicatePlate(plate: SteelPlate3D) {
        val dup = plate.copy(
            id = "plate_${System.currentTimeMillis()}_${Random.nextInt(100, 999)}",
            name = "${plate.name} (คัดลอก)",
            posX = plate.posX + 0.2f,
            posY = plate.posY + 0.1f
        )
        val updated = _uiState.value.steelPlates3D.toMutableList().apply { add(dup) }
        _uiState.update { it.copy(steelPlates3D = updated, selectedPlateId = dup.id) }
        showNotification("คัดลอกแผ่นเหล็กสำเร็จ!")
    }

    fun attachWeaponToPlate(plateId: String, type: WeaponType3D, ammo: AmmoType) {
        val plate = _uiState.value.steelPlates3D.find { it.id == plateId } ?: return
        val weapon = MountedWeapon3D(
            id = "gun_${System.currentTimeMillis()}",
            type = type,
            ammoType = ammo
        )
        updatePlate(plate.copy(mountedWeapon = weapon))
        showNotification("ติดตั้ง ${type.nameTh} (${ammo.nameTh}) สำเร็จ!")
    }

    fun removeWeaponFromPlate(plateId: String) {
        val plate = _uiState.value.steelPlates3D.find { it.id == plateId } ?: return
        updatePlate(plate.copy(mountedWeapon = null))
        showNotification("ถอดอาวุธเรียบร้อย")
    }

    fun selectTab(tab: TankAppTab) {
        if (tab != TankAppTab.DRIVE) {
            stopSimulation()
        }
        _uiState.update { it.copy(currentTab = tab) }
    }

    // Workshop Grid Actions
    fun setSelectedCategory(cat: PartCategory) {
        val defaultPart = PartType.values().firstOrNull { it.category == cat } ?: PartType.CHASSIS_STEEL
        _uiState.update { it.copy(selectedCategory = cat, selectedPartType = defaultPart, isEraseMode = false) }
    }

    fun setSelectedPartType(type: PartType) {
        _uiState.update { it.copy(selectedPartType = type, isEraseMode = false) }
    }

    fun toggleEraseMode() {
        _uiState.update { it.copy(isEraseMode = !it.isEraseMode) }
    }

    fun toggleNerdEngineerMode() {
        val next = !_uiState.value.isNerdEngineerMode
        _uiState.update { it.copy(isNerdEngineerMode = next) }
        _uiState.value.physicsState?.let { phys ->
            phys.isNerdEngineerMode = next
        }
        if (next) {
            showNotification("🔬 เปิด 'โหมดวิศวะของเนิร์ด' (จำแนกสี 3D: เขียว=เครื่องยนต์, แดง=กระสุน, เทา=โครงสร้างเหล็ก)")
        } else {
            showNotification("🛡️ ปิดโหมดวิศวะ (กลับสู่โหมดสีเกราะพรางทหารปกติ)")
        }
    }

    fun onGridCellClicked(gx: Int, gy: Int) {
        val state = _uiState.value
        val existingIndex = state.workshopBlocks.indexOfFirst { it.gridX == gx && it.gridY == gy }

        if (state.isEraseMode) {
            if (existingIndex >= 0) {
                val block = state.workshopBlocks[existingIndex]
                if (block.partType.category == PartCategory.CORE && state.workshopBlocks.count { it.partType.category == PartCategory.CORE } <= 1) {
                    showNotification("⚠️ ไม่สามารถลบห้องเครื่องยนต์หลักได้ (ต้องมีอย่างน้อย 1 ชิ้น)!")
                    return
                }
                val updated = state.workshopBlocks.toMutableList().apply { removeAt(existingIndex) }
                _uiState.update { it.copy(workshopBlocks = updated) }
            }
        } else {
            val part = state.selectedPartType
            // If placing core, check if core already exists
            if (part.category == PartCategory.CORE) {
                val coreCount = state.workshopBlocks.count { it.partType.category == PartCategory.CORE }
                if (coreCount >= 1 && (existingIndex < 0 || state.workshopBlocks[existingIndex].partType.category != PartCategory.CORE)) {
                    showNotification("⚠️ รถถังสามารถติดตั้งห้องเครื่องยนต์หลักได้เพียง 1 ชิ้นเท่านั้น!")
                    return
                }
            }

            // Max part limit check
            if (existingIndex < 0 && state.workshopBlocks.size >= 24) {
                showNotification("⚠️ ติดตั้งชิ้นส่วนถึงขีดจำกัดสูงสุด (24 ชิ้น) แล้ว!")
                return
            }

            val newBlock = TankBlock(
                id = "block_${System.currentTimeMillis()}_${Random.nextInt(1000)}",
                partType = part,
                gridX = gx,
                gridY = gy
            )

            val updated = state.workshopBlocks.toMutableList()
            if (existingIndex >= 0) {
                updated[existingIndex] = newBlock
            } else {
                updated.add(newBlock)
            }
            _uiState.update { it.copy(workshopBlocks = updated) }
        }
    }

    fun clearWorkshop() {
        val coreOnly = listOf(TankBlock("b_core_${System.currentTimeMillis()}", PartType.CORE_STANDARD, 0, 0))
        _uiState.update { it.copy(workshopBlocks = coreOnly) }
        showNotification("ล้างแบบแปลนเรียบร้อย (คงเหลือเครื่องยนต์หลัก)")
    }

    fun loadBlueprint(blueprint: TankBlueprint) {
        _uiState.update {
            it.copy(
                activeBlueprint = blueprint,
                workshopBlocks = blueprint.blocks.map { b -> b.copy() },
                showBlueprintDialog = false
            )
        }
        viewModelScope.launch {
            repository.updateProfile(_uiState.value.profile.copy(activeBlueprintId = blueprint.id))
        }
        showNotification("โหลดแบบแปลน '${blueprint.name}' เรียบร้อย")
    }

    fun saveCurrentAsNewBlueprint(name: String) {
        val state = _uiState.value
        val bpName = name.ifBlank { "Custom Tank #${Random.nextInt(100, 999)}" }
        val newBp = TankBlueprint(
            id = "custom_${System.currentTimeMillis()}",
            name = bpName,
            blocks = state.workshopBlocks.map { it.copy() },
            isDefault = false
        )
        viewModelScope.launch {
            repository.saveBlueprint(newBp)
            repository.updateProfile(state.profile.copy(activeBlueprintId = newBp.id))
        }
        showNotification("บันทึกแบบแปลน '$bpName' สำเร็จ!")
    }

    fun setBlueprintDialogVisible(visible: Boolean) {
        _uiState.update { it.copy(showBlueprintDialog = visible) }
    }

    // Stage Selection
    fun selectStage(stage: StageLevel) {
        _uiState.update { it.copy(selectedStage = stage) }
    }

    // SIMULATION & DRIVE
    fun startDriveSimulation() {
        val state = _uiState.value
        if (!state.hasCore) {
            showNotification("⚠️ ไม่สามารถเริ่มขับได้! ต้องมีห้องเครื่องยนต์หลัก (Core)")
            return
        }
        if (state.wheelCount == 0) {
            showNotification("⚠️ รถถังไม่มีล้อหรือสายพาน! ควรติดตั้งล้อเพื่อขับเคลื่อน")
        }

        // Initialize simulation physics with 3D plates and custom weapons
        val initialPhys = physicsEngine.initSimulation(
            blueprint = state.workshopBlocks,
            stage = state.selectedStage,
            plates3D = state.steelPlates3D
        ).apply {
            isNerdEngineerMode = state.isNerdEngineerMode
        }
        _uiState.update {
            it.copy(
                currentTab = TankAppTab.DRIVE,
                physicsState = initialPhys,
                isSimulationRunning = true,
                showVictoryDialog = false,
                showDefeatDialog = false,
                throttleInput = 0f,
                tiltInput = 0f,
                isNitroPressed = false
            )
        }

        startPhysicsLoop()
    }

    fun restartCurrentDrive() {
        val state = _uiState.value
        stopSimulation()
        val initialPhys = physicsEngine.initSimulation(
            blueprint = state.workshopBlocks,
            stage = state.selectedStage,
            plates3D = state.steelPlates3D
        )
        _uiState.update {
            it.copy(
                physicsState = initialPhys,
                isSimulationRunning = true,
                showVictoryDialog = false,
                showDefeatDialog = false,
                throttleInput = 0f,
                tiltInput = 0f,
                isNitroPressed = false
            )
        }
        startPhysicsLoop()
        showNotification("🔄 เริ่มต้นการทดสอบใหม่!")
    }

    fun returnToWorkshop() {
        stopSimulation()
        _uiState.update {
            it.copy(
                currentTab = TankAppTab.WORKSHOP,
                showVictoryDialog = false,
                showDefeatDialog = false
            )
        }
    }

    private fun startPhysicsLoop() {
        simulationJob?.cancel()
        simulationJob = viewModelScope.launch {
            val dt = 0.016f // ~60 fps
            while (true) {
                delay(16L)
                val curr = _uiState.value
                val phys = curr.physicsState ?: break

                physicsEngine.stepSimulation(
                    state = phys,
                    stage = curr.selectedStage,
                    dt = dt,
                    throttleInput = curr.throttleInput,
                    tiltInput = curr.tiltInput,
                    nitroTriggered = curr.isNitroPressed,
                    onBlockSnapped = { message ->
                        showNotification(message)
                    }
                )

                // Trigger Victory / Defeat Dialogs
                if (phys.isVictory && !curr.showVictoryDialog) {
                    onVictoryAchieved(curr.selectedStage, phys)
                } else if (phys.isIncapacitated && !curr.showDefeatDialog && !phys.isVictory) {
                    _uiState.update { it.copy(showDefeatDialog = true) }
                }

                _uiState.update { it.copy(physicsState = phys) }
            }
        }
    }

    private fun stopSimulation() {
        simulationJob?.cancel()
        simulationJob = null
        _uiState.update { it.copy(isSimulationRunning = false) }
    }

    private fun onVictoryAchieved(stage: StageLevel, phys: PhysicsState) {
        val state = _uiState.value
        val updatedGold = state.profile.gold + stage.rewardGold + phys.totalGoldLooted
        val updatedScrap = state.profile.scrapMetal + stage.rewardScrap + phys.totalScrapLooted
        val updatedMedals = state.profile.medals + stage.rewardMedals
        val nextSector = if (stage.id == state.profile.currentSector && stage.id < 5) stage.id + 1 else state.profile.currentSector

        val updatedProf = state.profile.copy(
            gold = updatedGold,
            scrapMetal = updatedScrap,
            medals = updatedMedals,
            currentSector = nextSector
        )

        viewModelScope.launch {
            repository.updateProfile(updatedProf)
        }

        _uiState.update {
            it.copy(
                profile = updatedProf,
                showVictoryDialog = true
            )
        }
    }

    // Drive Touch Controls
    fun setThrottle(value: Float) {
        _uiState.update { it.copy(throttleInput = value) }
    }

    fun setTilt(value: Float) {
        _uiState.update { it.copy(tiltInput = value) }
    }

    fun setNitro(pressed: Boolean) {
        _uiState.update { it.copy(isNitroPressed = pressed) }
    }

    fun setGunElevation(deg: Float) {
        _uiState.value.physicsState?.let { phys ->
            phys.aimElevationDeg = deg.coerceIn(-15f, 45f)
        }
    }

    fun adjustGunElevation(deltaDeg: Float) {
        _uiState.value.physicsState?.let { phys ->
            phys.aimElevationDeg = (phys.aimElevationDeg + deltaDeg).coerceIn(-15f, 45f)
        }
    }

    fun respawnTargetDummies() {
        val phys = _uiState.value.physicsState ?: return
        physicsEngine.respawnDummiesAndObstacles(phys, _uiState.value.selectedStage)
        showNotification("🎯 เกิดเป้าหมายจำลองและสิ่งกีดขวางใหม่ทั้งหมด!")
    }

    fun resetBenchmarkStats() {
        val phys = _uiState.value.physicsState ?: return
        phys.testRangeStats = TestRangeBenchmarkStats()
        showNotification("📊 รีเซ็ตสถิติการทดสอบสมรรถนะเรียบร้อย!")
    }

    fun toggleCppPhysicsKernel() {
        val phys = _uiState.value.physicsState ?: return
        phys.useCppPrecisionSolver = !phys.useCppPrecisionSolver
        val status = if (phys.useCppPrecisionSolver) "เปิดใช้งาน (RK4 Integrator 120Hz Sub-Stepping)" else "โหมดมาตรฐาน (Euler)"
        showNotification("⚡ C++ Physics Engine Solver: $status")
    }

    fun fireCannon() {
        val phys = _uiState.value.physicsState ?: return
        physicsEngine.firePlayerCannon(phys)
    }

    fun fireRockets() {
        val phys = _uiState.value.physicsState ?: return
        physicsEngine.firePlayerRockets(phys)
    }

    fun activateShield() {
        val phys = _uiState.value.physicsState ?: return
        physicsEngine.activateShield(phys)
    }

    // Upgrades
    fun upgradePart(partId: String) {
        val state = _uiState.value
        val upgrade = state.upgrades.find { it.partId == partId } ?: return
        val part = PartType.values().find { it.id == partId } ?: return
        val costGold = (part.costGold * 1.5 * upgrade.level).toInt().coerceAtLeast(100)
        val costScrap = (part.costScrap * upgrade.level).coerceAtLeast(2)

        if (state.profile.gold < costGold || state.profile.scrapMetal < costScrap) {
            showNotification("ทรัพยากรทองหรือเศษเหล็กไม่เพียงพอ!")
            return
        }

        val updatedProf = state.profile.copy(
            gold = state.profile.gold - costGold,
            scrapMetal = state.profile.scrapMetal - costScrap
        )
        val updatedUpgrade = upgrade.copy(
            level = upgrade.level + 1,
            bonusStatPercent = (upgrade.level) * 15f
        )

        viewModelScope.launch {
            repository.updateProfile(updatedProf)
            repository.updateUpgrade(updatedUpgrade)
        }
        showNotification("อัปเกรด ${part.nameTh} สู่เลเวล ${updatedUpgrade.level} สำเร็จ!")
    }

    fun showNotification(message: String) {
        _uiState.update { it.copy(notificationMessage = message) }
    }

    fun dismissNotification() {
        _uiState.update { it.copy(notificationMessage = null) }
    }
}
