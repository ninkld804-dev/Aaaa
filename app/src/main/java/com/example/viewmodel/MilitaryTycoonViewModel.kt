package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppDatabase
import com.example.data.local.entities.ArmyUnitEntity
import com.example.data.local.entities.BaseBuildingEntity
import com.example.data.local.entities.GameProfileEntity
import com.example.data.local.entities.QuestEntity
import com.example.data.local.entities.ResearchTechEntity
import com.example.data.repository.MilitaryRepository
import com.example.model.CampaignStage
import com.example.model.GameDefaults
import com.example.model.Officer
import com.example.model.TapFloatingText
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.random.Random

enum class GameTab(val titleTh: String, val titleEn: String) {
    BASE("ฐานทัพ", "Base HQ"),
    ARMY("กองกำลัง", "Army Units"),
    BATTLE("ยุทธการ", "Warfront"),
    TECH("วิจัยอาวุธ", "Tech Lab"),
    OFFICERS("นายพล & เลื่อนยศ", "Commanders")
}

data class BattleState(
    val stage: CampaignStage,
    val playerCurrentHp: Double,
    val playerMaxHp: Double,
    val enemyCurrentHp: Double,
    val enemyMaxHp: Double,
    val isFighting: Boolean = true,
    val isVictory: Boolean = false,
    val isDefeat: Boolean = false,
    val combatLogs: List<String> = emptyList(),
    val airstrikeCooldownSec: Int = 0,
    val artilleryCooldownSec: Int = 0,
    val isAirstrikeAnim: Boolean = false,
    val isArtilleryAnim: Boolean = false
)

data class OfflineEarnings(
    val secondsElapsed: Long,
    val goldEarned: Double,
    val suppliesEarned: Double,
    val oilEarned: Double
)

data class MilitaryUiState(
    val profile: GameProfileEntity = GameProfileEntity(),
    val buildings: List<BaseBuildingEntity> = emptyList(),
    val armyUnits: List<ArmyUnitEntity> = emptyList(),
    val techs: List<ResearchTechEntity> = emptyList(),
    val quests: List<QuestEntity> = emptyList(),
    val selectedTab: GameTab = GameTab.BASE,
    val totalPower: Double = 0.0,
    val goldPerSec: Double = 0.0,
    val suppliesPerSec: Double = 0.0,
    val oilPerSec: Double = 0.0,
    val activeOfficer: Officer = GameDefaults.OFFICERS.first(),
    val boostRemainingSec: Int = 0,
    val floatingTexts: List<TapFloatingText> = emptyList(),
    val battleState: BattleState? = null,
    val offlineEarnings: OfflineEarnings? = null,
    val messageSnackbar: String? = null,
    val showPrestigeDialog: Boolean = false,
    val tapComboCount: Int = 0
)

class MilitaryTycoonViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: MilitaryRepository
    private val _uiState = MutableStateFlow(MilitaryUiState())
    val uiState: StateFlow<MilitaryUiState> = _uiState.asStateFlow()

    private var tickerJob: Job? = null
    private var battleJob: Job? = null
    private var lastSaveTime = System.currentTimeMillis()
    private var tapComboResetJob: Job? = null

    init {
        val db = AppDatabase.getDatabase(application)
        repository = MilitaryRepository(db.militaryDao())

        viewModelScope.launch {
            repository.initializeIfEmpty()
            observeDatabase()
            startProductionTicker()
        }
    }

    private fun observeDatabase() {
        viewModelScope.launch {
            combine(
                repository.profileFlow,
                repository.buildingsFlow,
                repository.armyUnitsFlow,
                repository.techsFlow,
                repository.questsFlow
            ) { profile, buildings, units, techs, quests ->
                val activeProfile = profile ?: GameProfileEntity()
                val activeOfficer = GameDefaults.OFFICERS.find { it.id == activeProfile.selectedCommanderId }
                    ?: GameDefaults.OFFICERS.first()

                // Check offline earnings on first load
                val now = System.currentTimeMillis()
                var offlineData: OfflineEarnings? = null
                if (_uiState.value.offlineEarnings == null && activeProfile.lastUpdatedTimestamp > 0) {
                    val diffSec = ((now - activeProfile.lastUpdatedTimestamp) / 1000).coerceAtLeast(0)
                    if (diffSec > 10) { // If away more than 10 seconds
                        val cappedSec = diffSec.coerceAtMost(86400) // max 24 hours
                        val gRate = calculateProductionRate(buildings, techs, activeOfficer, activeProfile.prestigeMultiplier, "GOLD")
                        val sRate = calculateProductionRate(buildings, techs, activeOfficer, activeProfile.prestigeMultiplier, "SUPPLIES")
                        val oRate = calculateProductionRate(buildings, techs, activeOfficer, activeProfile.prestigeMultiplier, "OIL")

                        val gEarned = gRate * cappedSec * 0.75 // 75% offline efficiency
                        val sEarned = sRate * cappedSec * 0.75
                        val oEarned = oRate * cappedSec * 0.75

                        if (gEarned > 1 || sEarned > 1 || oEarned > 1) {
                            offlineData = OfflineEarnings(
                                secondsElapsed = cappedSec,
                                goldEarned = gEarned,
                                suppliesEarned = sEarned,
                                oilEarned = oEarned
                            )
                        }
                    }
                }

                val totalPower = calculateTotalArmyPower(units, techs, activeOfficer)
                val goldRate = calculateProductionRate(buildings, techs, activeOfficer, activeProfile.prestigeMultiplier, "GOLD")
                val supplyRate = calculateProductionRate(buildings, techs, activeOfficer, activeProfile.prestigeMultiplier, "SUPPLIES")
                val oilRate = calculateProductionRate(buildings, techs, activeOfficer, activeProfile.prestigeMultiplier, "OIL")

                _uiState.update { current ->
                    current.copy(
                        profile = activeProfile,
                        buildings = buildings,
                        armyUnits = units,
                        techs = techs,
                        quests = quests,
                        activeOfficer = activeOfficer,
                        totalPower = totalPower,
                        goldPerSec = goldRate,
                        suppliesPerSec = supplyRate,
                        oilPerSec = oilRate,
                        offlineEarnings = offlineData ?: current.offlineEarnings
                    )
                }
            }.collect {}
        }
    }

    private fun calculateTotalArmyPower(
        units: List<ArmyUnitEntity>,
        techs: List<ResearchTechEntity>,
        officer: Officer
    ): Double {
        val baseUnitsPower = units.sumOf { unit ->
            val unitBase = (unit.attackPower + unit.defensePower * 0.5) * unit.count
            val levelMultiplier = 1.0 + (unit.level - 1) * 0.15
            unitBase * levelMultiplier
        }
        val attackTechLevel = techs.find { it.id == "BALLISTICS" }?.level ?: 0
        val defenseTechLevel = techs.find { it.id == "COMPOSITE_ARMOR" }?.level ?: 0

        val techMultiplier = 1.0 + (attackTechLevel * 0.08) + (defenseTechLevel * 0.10)
        val officerMultiplier = officer.powerBonusMultiplier

        return baseUnitsPower * techMultiplier * officerMultiplier
    }

    private fun calculateProductionRate(
        buildings: List<BaseBuildingEntity>,
        techs: List<ResearchTechEntity>,
        officer: Officer,
        prestigeMultiplier: Double,
        type: String
    ): Double {
        val baseSum = buildings.filter { it.isUnlocked && it.level > 0 && it.productionType == type }
            .sumOf { b -> b.baseOutputPerSec * (1.2.pow(b.level - 1)) }

        val techBonus = when (type) {
            "SUPPLIES" -> 1.0 + ((techs.find { it.id == "LOGISTICS_SUPPLY" }?.level ?: 0) * 0.12)
            "OIL" -> 1.0 + ((techs.find { it.id == "DRILL_TECH" }?.level ?: 0) * 0.15)
            "GOLD" -> 1.0 + (officer.incomeBonusMultiplier - 1.0)
            else -> 1.0
        }

        return baseSum * prestigeMultiplier * techBonus
    }

    private fun startProductionTicker() {
        tickerJob?.cancel()
        tickerJob = viewModelScope.launch {
            while (true) {
                delay(1000L)
                tickProduction()
            }
        }
    }

    private suspend fun tickProduction() {
        val state = _uiState.value
        val now = System.currentTimeMillis()
        val isBoosted = state.profile.boostActiveUntil > now
        val speedMultiplier = if (isBoosted) 2.0 else 1.0
        val remainingBoost = if (isBoosted) ((state.profile.boostActiveUntil - now) / 1000).toInt() else 0

        val addGold = state.goldPerSec * speedMultiplier
        val addSupplies = state.suppliesPerSec * speedMultiplier
        val addOil = state.oilPerSec * speedMultiplier

        val updatedProfile = state.profile.copy(
            gold = state.profile.gold + addGold,
            supplies = state.profile.supplies + addSupplies,
            oil = state.profile.oil + addOil,
            lastUpdatedTimestamp = now
        )

        _uiState.update {
            it.copy(
                profile = updatedProfile,
                boostRemainingSec = remainingBoost
            )
        }

        // Auto save to database every 5 seconds
        if (now - lastSaveTime > 5000L) {
            repository.updateProfile(updatedProfile)
            lastSaveTime = now
            checkQuestProgress()
        }
    }

    fun selectTab(tab: GameTab) {
        _uiState.update { it.copy(selectedTab = tab) }
    }

    fun tapCommandStrike() {
        val state = _uiState.value
        val baseHqLevel = state.buildings.find { it.id == "HQ" }?.level ?: 1
        val combo = state.tapComboCount + 1

        val isCrit = Random.nextFloat() < 0.20f
        val critMultiplier = if (isCrit) 3.0 else 1.0
        val comboBonus = 1.0 + (combo * 0.05).coerceAtMost(2.0)

        val goldYield = (5.0 + (baseHqLevel * 3.5)) * state.profile.prestigeMultiplier * critMultiplier * comboBonus
        val supplyYield = (3.0 + (baseHqLevel * 2.0)) * critMultiplier

        val newFloatingText = TapFloatingText(
            id = System.currentTimeMillis() + Random.nextInt(10000),
            text = if (isCrit) "⚡ CRITICAL! +${goldYield.roundToInt()}🪙" else "+${goldYield.roundToInt()}🪙",
            xOffset = (Random.nextFloat() - 0.5f) * 160f,
            yOffset = (Random.nextFloat() - 0.5f) * 60f,
            isCrit = isCrit
        )

        val updatedProfile = state.profile.copy(
            gold = state.profile.gold + goldYield,
            supplies = state.profile.supplies + supplyYield,
            lastUpdatedTimestamp = System.currentTimeMillis()
        )

        _uiState.update {
            it.copy(
                profile = updatedProfile,
                tapComboCount = combo,
                floatingTexts = (it.floatingTexts + newFloatingText).takeLast(6)
            )
        }

        tapComboResetJob?.cancel()
        tapComboResetJob = viewModelScope.launch {
            delay(1500L)
            _uiState.update { it.copy(tapComboCount = 0) }
        }

        viewModelScope.launch {
            // Remove floating text after 1s
            delay(1000L)
            _uiState.update {
                it.copy(floatingTexts = it.floatingTexts.filter { ft -> ft.id != newFloatingText.id })
            }
        }

        // Quest check
        updateQuestProgressDirect("TAP_COMMAND", 1.0, isIncrement = true)
    }

    fun upgradeBuilding(buildingId: String) {
        val state = _uiState.value
        val building = state.buildings.find { it.id == buildingId } ?: return
        val currentLevel = building.level
        if (currentLevel >= building.maxLevel) return

        // Cost calculation
        val costGold = building.baseCostGold * (1.25.pow(currentLevel))
        val costSupplies = building.baseCostSupplies * (1.20.pow(currentLevel))
        val costOil = building.baseCostOil * (1.20.pow(currentLevel))

        if (state.profile.gold < costGold || state.profile.supplies < costSupplies || state.profile.oil < costOil) {
            showSnackbar("ทรัพยากรไม่เพียงพอในการอัปเกรด!")
            return
        }

        val updatedProfile = state.profile.copy(
            gold = state.profile.gold - costGold,
            supplies = state.profile.supplies - costSupplies,
            oil = state.profile.oil - costOil,
            lastUpdatedTimestamp = System.currentTimeMillis()
        )

        val newLevel = if (building.isUnlocked) currentLevel + 1 else 1
        val updatedBuilding = building.copy(
            level = newLevel,
            isUnlocked = true
        )

        viewModelScope.launch {
            repository.updateProfile(updatedProfile)
            repository.updateBuilding(updatedBuilding)

            // If HQ upgraded, check unlock for buildings and units
            if (buildingId == "HQ") {
                checkBuildingUnlocks(newLevel)
                checkUnitUnlocks(newLevel)
                updateQuestProgressDirect("HQ_LEVEL", newLevel.toDouble(), isIncrement = false)
            }

            showSnackbar("อัปเกรด ${building.nameTh} เป็น Lv.$newLevel สำเร็จ!")
        }
    }

    private suspend fun checkBuildingUnlocks(hqLevel: Int) {
        val buildings = _uiState.value.buildings
        buildings.forEach { b ->
            if (!b.isUnlocked) {
                val shouldUnlock = when (b.id) {
                    "OIL_REFINERY" -> hqLevel >= 2
                    "TANK_FACTORY" -> hqLevel >= 3
                    "RADAR_DISH" -> hqLevel >= 4
                    "AIRFIELD" -> hqLevel >= 5
                    "TECH_LAB" -> hqLevel >= 6
                    else -> false
                }
                if (shouldUnlock) {
                    repository.updateBuilding(b.copy(isUnlocked = true, level = 1))
                }
            }
        }
    }

    private suspend fun checkUnitUnlocks(hqLevel: Int) {
        val units = _uiState.value.armyUnits
        units.forEach { u ->
            if (!u.isUnlocked && hqLevel >= u.requiredHqLevel) {
                repository.updateArmyUnit(u.copy(isUnlocked = true))
            }
        }
    }

    fun recruitUnit(unitId: String, amount: Int = 1) {
        val state = _uiState.value
        val unit = state.armyUnits.find { it.id == unitId } ?: return
        if (!unit.isUnlocked) return

        val costGold = unit.costGold * amount
        val costSupplies = unit.costSupplies * amount
        val costOil = unit.costOil * amount

        if (state.profile.gold < costGold || state.profile.supplies < costSupplies || state.profile.oil < costOil) {
            showSnackbar("ทรัพยากรไม่เพียงพอในการเกณฑ์กำลังพล!")
            return
        }

        val updatedProfile = state.profile.copy(
            gold = state.profile.gold - costGold,
            supplies = state.profile.supplies - costSupplies,
            oil = state.profile.oil - costOil,
            lastUpdatedTimestamp = System.currentTimeMillis()
        )

        val updatedUnit = unit.copy(count = unit.count + amount)

        viewModelScope.launch {
            repository.updateProfile(updatedProfile)
            repository.updateArmyUnit(updatedUnit)
            showSnackbar("เกณฑ์ ${unit.nameTh} +$amount นาย สำเร็จ!")
            updateQuestProgressDirect("TOTAL_UNITS", amount.toDouble(), isIncrement = true)
        }
    }

    fun upgradeUnitLevel(unitId: String) {
        val state = _uiState.value
        val unit = state.armyUnits.find { it.id == unitId } ?: return
        val costGold = unit.costGold * 3.0 * unit.level
        val costGems = (unit.level * 2).toLong()

        if (state.profile.gold < costGold || state.profile.gems < costGems) {
            showSnackbar("ต้องการ $costGold ทอง และ $costGems เพชร เพื่อพัฒนาเลเวลอาวุธ!")
            return
        }

        val updatedProfile = state.profile.copy(
            gold = state.profile.gold - costGold,
            gems = state.profile.gems - costGems,
            lastUpdatedTimestamp = System.currentTimeMillis()
        )

        val updatedUnit = unit.copy(
            level = unit.level + 1,
            attackPower = unit.attackPower * 1.20,
            defensePower = unit.defensePower * 1.20
        )

        viewModelScope.launch {
            repository.updateProfile(updatedProfile)
            repository.updateArmyUnit(updatedUnit)
            showSnackbar("พัฒนา ${unit.nameTh} สู่ระดับ ${updatedUnit.level} เรียบร้อย!")
        }
    }

    fun researchTech(techId: String) {
        val state = _uiState.value
        val tech = state.techs.find { it.id == techId } ?: return
        if (tech.level >= tech.maxLevel) return

        val costGold = tech.costGold * (1.4.pow(tech.level))
        val costGems = tech.costGems + (tech.level * 5L)

        if (state.profile.gold < costGold || state.profile.gems < costGems) {
            showSnackbar("ทองหรือเพชรไม่เพียงพอสำหรับงานวิจัยนี้!")
            return
        }

        val updatedProfile = state.profile.copy(
            gold = state.profile.gold - costGold,
            gems = state.profile.gems - costGems,
            lastUpdatedTimestamp = System.currentTimeMillis()
        )

        val updatedTech = tech.copy(level = tech.level + 1)

        viewModelScope.launch {
            repository.updateProfile(updatedProfile)
            repository.updateTech(updatedTech)
            showSnackbar("วิจัย ${tech.nameTh} ระดับ ${updatedTech.level} สำเร็จ!")
        }
    }

    fun selectOfficer(officerId: String) {
        val state = _uiState.value
        val officer = GameDefaults.OFFICERS.find { it.id == officerId } ?: return
        if (state.profile.medals < officer.unlockMedals) {
            showSnackbar("ต้องการเหรียญเกียรติยศ ${officer.unlockMedals} เหรียญเพื่อแต่งตั้ง!")
            return
        }

        val updatedProfile = state.profile.copy(selectedCommanderId = officerId)
        viewModelScope.launch {
            repository.updateProfile(updatedProfile)
            showSnackbar("แต่งตั้ง ${officer.nameTh} เป็นผู้บัญชาการทัพเรียบร้อย!")
        }
    }

    fun activateBoost() {
        val state = _uiState.value
        val gemCost = 10L
        if (state.profile.gems < gemCost) {
            showSnackbar("ต้องใช้ 10 เพชร ในการเปิดโหมดเร่งผลิต 2X!")
            return
        }

        val boostEnd = System.currentTimeMillis() + 60_000L // 60 seconds of 2x boost
        val updatedProfile = state.profile.copy(
            gems = state.profile.gems - gemCost,
            boostActiveUntil = boostEnd
        )

        viewModelScope.launch {
            repository.updateProfile(updatedProfile)
            showSnackbar("เปิดโหมดเร่งผลิต 2X ความเร็วสูงเป็นเวลา 60 วินาที!")
        }
    }

    fun claimOfflineReward() {
        val state = _uiState.value
        val reward = state.offlineEarnings ?: return

        val updatedProfile = state.profile.copy(
            gold = state.profile.gold + reward.goldEarned,
            supplies = state.profile.supplies + reward.suppliesEarned,
            oil = state.profile.oil + reward.oilEarned,
            lastUpdatedTimestamp = System.currentTimeMillis()
        )

        _uiState.update { it.copy(offlineEarnings = null) }
        viewModelScope.launch {
            repository.updateProfile(updatedProfile)
            showSnackbar("รับเสบียงและเงินทุนจากการพักรบเรียบร้อย!")
        }
    }

    fun claimQuest(questId: String) {
        val state = _uiState.value
        val quest = state.quests.find { it.id == questId } ?: return
        if (!quest.isCompleted || quest.isClaimed) return

        val updatedProfile = state.profile.copy(
            gold = state.profile.gold + quest.rewardGold,
            gems = state.profile.gems + quest.rewardGems,
            medals = state.profile.medals + quest.rewardMedals,
            lastUpdatedTimestamp = System.currentTimeMillis()
        )

        val updatedQuest = quest.copy(isClaimed = true)

        viewModelScope.launch {
            repository.updateProfile(updatedProfile)
            repository.updateQuest(updatedQuest)
            showSnackbar("รับรางวัลภารกิจ: +${quest.rewardGold.roundToInt()}🪙 +${quest.rewardGems}💎 +${quest.rewardMedals}🎖️")
        }
    }

    private fun updateQuestProgressDirect(type: String, amount: Double, isIncrement: Boolean) {
        viewModelScope.launch {
            val quests = _uiState.value.quests
            quests.forEach { q ->
                if (!q.isCompleted && q.targetType == type) {
                    val newProgress = if (isIncrement) q.currentProgress + amount else amount
                    val completed = newProgress >= q.targetCount
                    repository.updateQuest(
                        q.copy(
                            currentProgress = newProgress,
                            isCompleted = completed
                        )
                    )
                }
            }
        }
    }

    private fun checkQuestProgress() {
        val state = _uiState.value
        viewModelScope.launch {
            state.quests.forEach { q ->
                if (!q.isCompleted) {
                    var completed = false
                    var progress = q.currentProgress
                    when (q.targetType) {
                        "HQ_LEVEL" -> {
                            val hqLevel = state.buildings.find { it.id == "HQ" }?.level ?: 1
                            progress = hqLevel.toDouble()
                            completed = progress >= q.targetCount
                        }
                        "TOTAL_POWER" -> {
                            progress = state.totalPower
                            completed = progress >= q.targetCount
                        }
                        "REACH_SECTOR" -> {
                            val stageIdx = (state.profile.currentSector - 1) * 5 + state.profile.currentStage
                            progress = stageIdx.toDouble()
                            completed = progress >= q.targetCount
                        }
                    }
                    if (progress != q.currentProgress || completed != q.isCompleted) {
                        repository.updateQuest(q.copy(currentProgress = progress, isCompleted = completed))
                    }
                }
            }
        }
    }

    // Battle System
    fun startBattle(stage: CampaignStage) {
        val state = _uiState.value
        val playerPower = state.totalPower
        if (playerPower <= 0) {
            showSnackbar("คุณยังไม่มีกองกำลังทหาร! กรุณาเกณฑ์ทหารในแท็บ 'กองกำลัง'")
            return
        }

        val playerMaxHp = playerPower * 2.5
        val enemyMaxHp = stage.enemyPower * 2.5

        val initialLogs = listOf(
            "⚔️ เริ่มต้นยุทธการ: ${stage.titleTh}",
            "🚨 เผชิญหน้า: ${stage.enemyNameTh} (พลังรบ: ${stage.enemyPower.roundToInt()})",
            "🛡️ กองทัพของเราพร้อมรบ! (พลังรบรวม: ${playerPower.roundToInt()})"
        )

        val battleState = BattleState(
            stage = stage,
            playerCurrentHp = playerMaxHp,
            playerMaxHp = playerMaxHp,
            enemyCurrentHp = enemyMaxHp,
            enemyMaxHp = enemyMaxHp,
            combatLogs = initialLogs
        )

        _uiState.update { it.copy(battleState = battleState) }

        battleJob?.cancel()
        battleJob = viewModelScope.launch {
            runBattleLoop()
        }
    }

    private suspend fun runBattleLoop() {
        while (true) {
            delay(1000L)
            val state = _uiState.value
            val battle = state.battleState ?: break
            if (!battle.isFighting) break

            val playerPower = state.totalPower
            val enemyPower = battle.stage.enemyPower

            // Player attacks enemy
            val playerDmg = (playerPower * (0.20 + Random.nextDouble(0.05, 0.15))).coerceAtLeast(10.0)
            val newEnemyHp = (battle.enemyCurrentHp - playerDmg).coerceAtLeast(0.0)

            // Enemy attacks player
            val enemyDmg = (enemyPower * (0.20 + Random.nextDouble(0.05, 0.15))).coerceAtLeast(5.0)
            val newPlayerHp = (battle.playerCurrentHp - enemyDmg).coerceAtLeast(0.0)

            val newLogs = mutableListOf<String>()
            newLogs.add("💥 กองทัพโจมตี สร้างความเสียหาย ${playerDmg.roundToInt()} หน่วย!")
            newLogs.add("🛡️ ข้าศึกตอบโต้ สร้างความเสียหาย ${enemyDmg.roundToInt()} หน่วย!")

            // Reduce cooldowns
            val newAirstrikeCd = (battle.airstrikeCooldownSec - 1).coerceAtLeast(0)
            val newArtilleryCd = (battle.artilleryCooldownSec - 1).coerceAtLeast(0)

            if (newEnemyHp <= 0) {
                // Victory!
                newLogs.add("🏆 ชัยชนะอันยิ่งใหญ่! กองทัพข้าศึกถูกทำลายล้างสิ้นเชิง!")
                onBattleVictory(battle.stage)
                _uiState.update {
                    it.copy(
                        battleState = battle.copy(
                            enemyCurrentHp = 0.0,
                            playerCurrentHp = newPlayerHp,
                            isFighting = false,
                            isVictory = true,
                            combatLogs = (battle.combatLogs + newLogs).takeLast(12),
                            airstrikeCooldownSec = newAirstrikeCd,
                            artilleryCooldownSec = newArtilleryCd
                        )
                    )
                }
                break
            } else if (newPlayerHp <= 0) {
                // Defeat
                newLogs.add("💀 กองทัพต้องถอยร่น! กรุณาพัฒนาอาวุธและเกณฑ์กำลังพลเพิ่ม")
                _uiState.update {
                    it.copy(
                        battleState = battle.copy(
                            playerCurrentHp = 0.0,
                            enemyCurrentHp = newEnemyHp,
                            isFighting = false,
                            isDefeat = true,
                            combatLogs = (battle.combatLogs + newLogs).takeLast(12),
                            airstrikeCooldownSec = newAirstrikeCd,
                            artilleryCooldownSec = newArtilleryCd
                        )
                    )
                }
                break
            } else {
                _uiState.update {
                    it.copy(
                        battleState = battle.copy(
                            playerCurrentHp = newPlayerHp,
                            enemyCurrentHp = newEnemyHp,
                            combatLogs = (battle.combatLogs + newLogs).takeLast(12),
                            airstrikeCooldownSec = newAirstrikeCd,
                            artilleryCooldownSec = newArtilleryCd,
                            isAirstrikeAnim = false,
                            isArtilleryAnim = false
                        )
                    )
                }
            }
        }
    }

    fun callAirstrike() {
        val state = _uiState.value
        val battle = state.battleState ?: return
        if (!battle.isFighting || battle.airstrikeCooldownSec > 0) return

        val airstrikeTech = state.techs.find { it.id == "AIRSTRIKE_AI" }?.level ?: 0
        val officerMultiplier = state.activeOfficer.airstrikeBonusMultiplier
        val baseDamage = state.totalPower * 0.85 * (1.0 + airstrikeTech * 0.20) * officerMultiplier

        val newEnemyHp = (battle.enemyCurrentHp - baseDamage).coerceAtLeast(0.0)
        val logs = listOf("✈️💣 การสนับสนุนทางอากาศ! ฝูงบินทิ้งระเบิดถล่มข้าศึก ${baseDamage.roundToInt()} ความเสียหาย!")

        _uiState.update {
            it.copy(
                battleState = battle.copy(
                    enemyCurrentHp = newEnemyHp,
                    airstrikeCooldownSec = 10,
                    isAirstrikeAnim = true,
                    combatLogs = (battle.combatLogs + logs).takeLast(12)
                )
            )
        }
    }

    fun callArtilleryBarrage() {
        val state = _uiState.value
        val battle = state.battleState ?: return
        if (!battle.isFighting || battle.artilleryCooldownSec > 0) return

        val baseDamage = state.totalPower * 0.50
        val newEnemyHp = (battle.enemyCurrentHp - baseDamage).coerceAtLeast(0.0)
        val logs = listOf("💥🎯 ปืนใหญ่ระดมยิงปูพรม! สร้างความเสียหายแก่แนวรับข้าศึก ${baseDamage.roundToInt()} หน่วย!")

        _uiState.update {
            it.copy(
                battleState = battle.copy(
                    enemyCurrentHp = newEnemyHp,
                    artilleryCooldownSec = 6,
                    isArtilleryAnim = true,
                    combatLogs = (battle.combatLogs + logs).takeLast(12)
                )
            )
        }
    }

    fun exitBattle() {
        battleJob?.cancel()
        _uiState.update { it.copy(battleState = null) }
    }

    private suspend fun onBattleVictory(stage: CampaignStage) {
        val state = _uiState.value
        var nextSector = state.profile.currentSector
        var nextStage = state.profile.currentStage

        if (stage.sector == state.profile.currentSector && stage.stage == state.profile.currentStage) {
            if (stage.stage >= 5) {
                nextSector = (stage.sector + 1).coerceAtMost(3)
                nextStage = 1
            } else {
                nextStage = stage.stage + 1
            }
        }

        val updatedProfile = state.profile.copy(
            gold = state.profile.gold + stage.rewardGold,
            supplies = state.profile.supplies + stage.rewardSupplies,
            oil = state.profile.oil + stage.rewardOil,
            gems = state.profile.gems + stage.rewardGems,
            medals = state.profile.medals + stage.rewardMedals,
            currentSector = nextSector,
            currentStage = nextStage,
            totalEnemiesDefeated = state.profile.totalEnemiesDefeated + 1,
            lastUpdatedTimestamp = System.currentTimeMillis()
        )

        repository.updateProfile(updatedProfile)
        val currentStageIndex = (stage.sector - 1) * 5 + stage.stage
        updateQuestProgressDirect("REACH_SECTOR", currentStageIndex.toDouble(), isIncrement = false)
    }

    fun setPrestigeDialogVisible(visible: Boolean) {
        _uiState.update { it.copy(showPrestigeDialog = visible) }
    }

    fun confirmPrestige() {
        val state = _uiState.value
        val calculatedMedals = calculatePrestigeMedalsGained(state.profile.gold, state.totalPower)
        if (calculatedMedals <= 0) {
            showSnackbar("พลังรบและทรัพยากรยังไม่เพียงพอสำหรับการเลื่อนยศเกียรติยศ!")
            return
        }

        viewModelScope.launch {
            repository.performPrestige(calculatedMedals)
            _uiState.update { it.copy(showPrestigeDialog = false) }
            showSnackbar("เลื่อนยศสำเร็จ! ได้รับเหรียญเกียรติยศ +$calculatedMedals 🎖️ พร้อมโบนัสการผลิตถาวร!")
        }
    }

    fun calculatePrestigeMedalsGained(gold: Double, totalPower: Double): Long {
        val fromPower = (totalPower / 800.0).toLong()
        val fromGold = (gold / 20000.0).toLong()
        return (fromPower + fromGold).coerceAtLeast(0)
    }

    fun showSnackbar(message: String) {
        _uiState.update { it.copy(messageSnackbar = message) }
    }

    fun dismissSnackbar() {
        _uiState.update { it.copy(messageSnackbar = null) }
    }
}
