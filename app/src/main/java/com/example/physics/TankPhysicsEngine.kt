package com.example.physics

import androidx.compose.ui.graphics.Color
import com.example.model.AmmoType
import com.example.model.BallisticHitReport
import com.example.model.BallisticHitType
import com.example.model.FloatingCombatText
import com.example.model.LiveBallisticsTelemetry
import com.example.model.MountSafetyStatus
import com.example.model.MountedWeapon3D
import com.example.model.Obstacle
import com.example.model.PartCategory
import com.example.model.PartType
import com.example.model.Particle
import com.example.model.Projectile
import com.example.model.RealTimeMobilityTelemetry
import com.example.model.StageLevel
import com.example.model.SteelPlate3D
import com.example.model.TankBlock
import com.example.model.TankWeightClass
import com.example.model.TankWeightMobilityReport
import com.example.model.TestRangeBenchmarkStats
import com.example.model.WeaponType3D
import com.example.model.calculateTankWeightMobility
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.acos
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.random.Random

data class DebrisPiece(
    val id: Long,
    val blocks: List<TankBlock>,
    var x: Float,
    var y: Float,
    var vx: Float,
    var vy: Float,
    var angle: Float,
    var vAngle: Float,
    var lifetime: Float = 6.0f,
    val isGunBarrel: Boolean = false,
    val labelText: String = ""
)

data class PhysicsState(
    var posX: Float = 50f,
    var posY: Float = 0f,
    var vx: Float = 0f,
    var vy: Float = 0f,
    var angle: Float = 0f, // in radians
    var angularVelocity: Float = 0f,
    var activeBlocks: List<TankBlock> = emptyList(),
    var plates3D: List<SteelPlate3D> = emptyList(),
    var brokenDebris: List<DebrisPiece> = emptyList(),
    var projectiles: List<Projectile> = emptyList(),
    var particles: List<Particle> = emptyList(),
    var combatTexts: List<FloatingCombatText> = emptyList(),
    var obstacles: List<Obstacle> = emptyList(),
    var isControllable: Boolean = true,
    var isSplitInHalf: Boolean = false,
    var isIncapacitated: Boolean = false,
    var isVictory: Boolean = false,
    var isDefeat: Boolean = false,
    var nitroFuel: Float = 100f,
    var maxNitroFuel: Float = 100f,
    var isNitroActive: Boolean = false,
    var shieldActiveRemaining: Float = 0f,
    var cannonCooldown: Float = 0f,
    var rocketCooldown: Float = 0f,
    var stageProgressPercent: Float = 0f,
    var currentDistanceMeters: Float = 0f,
    var bossHp: Float = 0f,
    var bossMaxHp: Float = 0f,
    var totalDamageDealt: Float = 0f,
    var totalGoldLooted: Int = 0,
    var totalScrapLooted: Int = 0,
    var gunMountStress: Float = 0f, // 0 - 100%
    var isGunSnapped: Boolean = false,
    var gunSnapReason: String = "",
    var isNerdEngineerMode: Boolean = false,
    var aimElevationDeg: Float = 0f, // -15 deg to +45 deg Gun Elevation
    var currentFuelLiters: Float = 120f,
    var maxFuelLiters: Float = 120f,
    var isFuelDepleted: Boolean = false,
    var weightReport: TankWeightMobilityReport = calculateTankWeightMobility(emptyList(), emptyList()),
    var mobilityTelemetry: RealTimeMobilityTelemetry = RealTimeMobilityTelemetry(),
    var telemetry: LiveBallisticsTelemetry = LiveBallisticsTelemetry(),
    var testRangeStats: TestRangeBenchmarkStats = TestRangeBenchmarkStats(),
    var useCppPrecisionSolver: Boolean = true,
    var solverMethodName: String = "C++ Core (RK4 Integrator @ 120Hz)",
    var solverSubSteps: Int = 4
)

class TankPhysicsEngine {

    companion object {
        const val GRAVITY = 750f // px/s^2
        const val BLOCK_SIZE = 40f // px per grid cell
        const val WHEEL_RADIUS = 22f
        const val GROUND_Y_OFFSET = 380f // base canvas ground level
    }

    fun getTerrainHeight(x: Float, stage: StageLevel): Float {
        if (x < 0f) return GROUND_Y_OFFSET
        return when (stage.terrainType) {
            "TESTING_GROUND" -> {
                // Testing Grounds: Flat drag strip runway, speed bumps, test slope hill, and distant target firing platform!
                val obstacleCourse = if (x in 250f..650f) sin((x - 250f) * 0.025f) * 12f else 0f
                val testHill = if (x in 1050f..1750f) sin((x - 1050f) / 700f * PI.toFloat()) * 80f else 0f
                val rangePlatform = if (x > 2000f) sin(x * 0.0018f) * 25f else 0f
                GROUND_Y_OFFSET + obstacleCourse - testHill + rangePlatform
            }
            "HILLS" -> {
                val wave1 = sin(x * 0.003f) * 60f
                val wave2 = sin(x * 0.009f) * 35f
                val wave3 = cos(x * 0.0015f) * 40f
                val steepHill = if (x in 600f..1200f) sin((x - 600f) * 0.005f) * 110f else 0f
                GROUND_Y_OFFSET + wave1 + wave2 + wave3 + steepHill
            }
            "GAP_BRIDGE" -> {
                if (x in 700f..1050f) {
                    val canyon = sin((x - 700f) / 350f * PI.toFloat()) * 180f
                    GROUND_Y_OFFSET + canyon
                } else if (x in 1500f..1900f) {
                    GROUND_Y_OFFSET + sin((x - 1500f) / 400f * PI.toFloat()) * 160f
                } else {
                    val wave = sin(x * 0.004f) * 40f
                    GROUND_Y_OFFSET + wave
                }
            }
            "BARRICADE" -> {
                val wave = sin(x * 0.005f) * 45f + sin(x * 0.012f) * 20f
                val mound = if (x in 800f..1400f) 50f * sin((x - 800f) * 0.005f) else 0f
                GROUND_Y_OFFSET + wave + mound
            }
            "FORTRESS" -> {
                val slope = if (x < 1200f) sin(x * 0.0025f) * 50f else 0f
                GROUND_Y_OFFSET + slope
            }
            else -> {
                val wave1 = sin(x * 0.003f) * 50f
                val wave2 = sin(x * 0.008f) * 30f
                val loop = if ((x.toInt() / 1500) % 2 == 1) sin(x * 0.01f) * 70f else 0f
                GROUND_Y_OFFSET + wave1 + wave2 + loop
            }
        }
    }

    fun getTerrainNormal(x: Float, stage: StageLevel): Pair<Float, Float> {
        val delta = 4f
        val h1 = getTerrainHeight(x - delta, stage)
        val h2 = getTerrainHeight(x + delta, stage)
        val dx = 2 * delta
        val dy = h2 - h1
        val len = sqrt(dx * dx + dy * dy)
        return Pair(-dy / len, dx / len)
    }

    fun initSimulation(
        blueprint: List<TankBlock>,
        stage: StageLevel,
        plates3D: List<SteelPlate3D> = emptyList()
    ): PhysicsState {
        val startY = getTerrainHeight(80f, stage) - 100f
        val initialObstacles = generateObstaclesForStage(stage)
        val hasBoss = stage.hasBoss
        val bossHp = if (hasBoss) 3000f else 0f

        val report = calculateTankWeightMobility(blueprint, plates3D)
        val fuelCap = report.tankFuelCapacityLiters

        return PhysicsState(
            posX = 80f,
            posY = startY,
            vx = 0f,
            vy = 0f,
            angle = 0f,
            angularVelocity = 0f,
            activeBlocks = blueprint.map { it.copy() },
            plates3D = plates3D.map { it.copy() },
            obstacles = initialObstacles,
            bossHp = bossHp,
            bossMaxHp = bossHp,
            isControllable = true,
            isSplitInHalf = false,
            isIncapacitated = false,
            gunMountStress = 0f,
            isGunSnapped = false,
            gunSnapReason = "",
            currentFuelLiters = fuelCap,
            maxFuelLiters = fuelCap,
            isFuelDepleted = false,
            weightReport = report,
            mobilityTelemetry = RealTimeMobilityTelemetry(
                totalMassKg = report.totalMassKg,
                totalTons = report.totalTons,
                weightClass = report.weightClass,
                currentSpeedKmh = 0f,
                currentFuelLiters = fuelCap,
                maxFuelLiters = fuelCap,
                fuelPercent = 100f,
                powerToWeightRatio = report.powerToWeightHpPerTon,
                estimatedRemainingKm = report.estimatedRangeKm
            ),
            telemetry = LiveBallisticsTelemetry()
        )
    }

    private fun generateObstaclesForStage(stage: StageLevel): List<Obstacle> {
        val list = mutableListOf<Obstacle>()
        var idCounter = 1L
        val maxDist = stage.lengthMeters * 6f // meter to px ratio e.g. 250m = 1500px

        when (stage.terrainType) {
            "TESTING_GROUND" -> {
                // 1. Concrete Barrier Wall (Obstacle crossing test)
                list.add(
                    Obstacle(
                        id = idCounter++,
                        x = 350f,
                        y = getTerrainHeight(350f, stage) - 40f,
                        width = 45f,
                        height = 50f,
                        type = "CONCRETE_WALL",
                        hp = 500f,
                        maxHp = 500f,
                        armorThicknessMm = 180f,
                        dummyDistanceLabel = "🚧 กำแพงคอนกรีต [60m]"
                    )
                )

                // 2. Tank Traps / Czech Hedgehogs (Suspension & ground climb test)
                list.add(
                    Obstacle(
                        id = idCounter++,
                        x = 550f,
                        y = getTerrainHeight(550f, stage) - 30f,
                        width = 40f,
                        height = 36f,
                        type = "TANK_TRAP_HEDGEHOG",
                        hp = 400f,
                        maxHp = 400f,
                        armorThicknessMm = 160f,
                        dummyDistanceLabel = "🛡️ ขวากหนามเหล็ก [90m]"
                    )
                )

                // 3. Explosive Barrel cluster (Blast wave test)
                list.add(
                    Obstacle(
                        id = idCounter++,
                        x = 750f,
                        y = getTerrainHeight(750f, stage) - 25f,
                        width = 32f,
                        height = 36f,
                        type = "EXPLOSIVE_BARREL",
                        hp = 40f,
                        maxHp = 40f,
                        damageOnTouch = 75f,
                        armorThicknessMm = 15f,
                        dummyDistanceLabel = "💥 ถังระเบิด [125m]"
                    )
                )

                // 4. Close-Range Static Dummy (Quick target aim test)
                list.add(
                    Obstacle(
                        id = idCounter++,
                        x = 980f,
                        y = getTerrainHeight(980f, stage) - 40f,
                        width = 50f,
                        height = 50f,
                        type = "TARGET_DUMMY_STATIC",
                        hp = 450f,
                        maxHp = 450f,
                        armorThicknessMm = 45f,
                        dummyDistanceLabel = "🎯 DUMMY [160m]"
                    )
                )

                // 5. Heavy Armored MBT Dummy (Ballistic penetration APFSDS/HEAT test)
                list.add(
                    Obstacle(
                        id = idCounter++,
                        x = 1450f,
                        y = getTerrainHeight(1450f, stage) - 50f,
                        width = 75f,
                        height = 55f,
                        type = "TARGET_DUMMY_HEAVY",
                        hp = 1600f,
                        maxHp = 1600f,
                        armorThicknessMm = 250f,
                        armorAngleDeg = 60f,
                        dummyDistanceLabel = "🛡️ HEAVY MBT DUMMY [240m]"
                    )
                )

                // 6. Moving Target Dummy (Moving target deflection & tracking test)
                list.add(
                    Obstacle(
                        id = idCounter++,
                        x = 1950f,
                        y = getTerrainHeight(1950f, stage) - 45f,
                        width = 60f,
                        height = 45f,
                        type = "TARGET_DUMMY_MOVING",
                        hp = 850f,
                        maxHp = 850f,
                        armorThicknessMm = 90f,
                        moveSpeed = 65f,
                        moveRangeMinX = 1800f,
                        moveRangeMaxX = 2100f,
                        moveDir = 1f,
                        dummyDistanceLabel = "🏎️ MOVING TARGET [325m]"
                    )
                )

                // 7. Long-Range Precision Bullseye Target (Trajectory drop compensation test)
                list.add(
                    Obstacle(
                        id = idCounter++,
                        x = 2600f,
                        y = getTerrainHeight(2600f, stage) - 60f,
                        width = 55f,
                        height = 65f,
                        type = "TARGET_DUMMY_BULLSEYE",
                        hp = 350f,
                        maxHp = 350f,
                        armorThicknessMm = 20f,
                        dummyDistanceLabel = "🎯 BULLSEYE [430m]"
                    )
                )

                // 8. Super Titan Armor Dummy (Maximum DPS benchmark)
                list.add(
                    Obstacle(
                        id = idCounter++,
                        x = 3300f,
                        y = getTerrainHeight(3300f, stage) - 75f,
                        width = 110f,
                        height = 80f,
                        type = "TARGET_DUMMY_SUPER",
                        hp = 4500f,
                        maxHp = 4500f,
                        armorThicknessMm = 380f,
                        dummyDistanceLabel = "👑 TITAN DUMMY [550m]"
                    )
                )
            }
            "HILLS" -> {
                // Barrels and wood walls
                var currentX = 400f
                while (currentX < maxDist) {
                    val oType = if (Random.nextBoolean()) "EXPLOSIVE_BARREL" else "WOOD_WALL"
                    val hp = if (oType == "EXPLOSIVE_BARREL") 40f else 150f
                    list.add(
                        Obstacle(
                            id = idCounter++,
                            x = currentX,
                            y = getTerrainHeight(currentX, stage) - 30f,
                            width = 36f,
                            height = 36f,
                            type = oType,
                            hp = hp,
                            maxHp = hp,
                            damageOnTouch = if (oType == "EXPLOSIVE_BARREL") 60f else 15f
                        )
                    )
                    currentX += Random.nextFloat() * 350f + 250f
                }
            }
            "GAP_BRIDGE" -> {
                // Mines and explosive barrels
                var currentX = 300f
                while (currentX < maxDist) {
                    val isMine = Random.nextFloat() < 0.6f
                    val oType = if (isMine) "MINE" else "EXPLOSIVE_BARREL"
                    val hp = if (isMine) 20f else 40f
                    list.add(
                        Obstacle(
                            id = idCounter++,
                            x = currentX,
                            y = getTerrainHeight(currentX, stage) - 20f,
                            width = 30f,
                            height = 20f,
                            type = oType,
                            hp = hp,
                            maxHp = hp,
                            damageOnTouch = if (isMine) 90f else 60f
                        )
                    )
                    currentX += Random.nextFloat() * 280f + 180f
                }
            }
            "BARRICADE" -> {
                // Heavy barricades and enemy turrets
                var currentX = 400f
                while (currentX < maxDist) {
                    val oType = if (Random.nextFloat() < 0.4f) "ENEMY_TANK" else "STEEL_BUNKER"
                    val hp = if (oType == "ENEMY_TANK") 350f else 250f
                    list.add(
                        Obstacle(
                            id = idCounter++,
                            x = currentX,
                            y = getTerrainHeight(currentX, stage) - 40f,
                            width = 60f,
                            height = 45f,
                            type = oType,
                            hp = hp,
                            maxHp = hp,
                            damageOnTouch = 30f
                        )
                    )
                    currentX += Random.nextFloat() * 400f + 300f
                }
            }
            "FORTRESS" -> {
                // Enemies and final boss
                var currentX = 400f
                while (currentX < maxDist - 500f) {
                    list.add(
                        Obstacle(
                            id = idCounter++,
                            x = currentX,
                            y = getTerrainHeight(currentX, stage) - 40f,
                            width = 60f,
                            height = 45f,
                            type = "ENEMY_TANK",
                            hp = 400f,
                            maxHp = 400f,
                            damageOnTouch = 35f
                        )
                    )
                    currentX += 450f
                }
                if (stage.hasBoss) {
                    val bossX = maxDist - 150f
                    list.add(
                        Obstacle(
                            id = idCounter++,
                            x = bossX,
                            y = getTerrainHeight(bossX, stage) - 80f,
                            width = 160f,
                            height = 110f,
                            type = "BOSS_TANK",
                            hp = 3000f,
                            maxHp = 3000f,
                            damageOnTouch = 60f
                        )
                    )
                }
            }
            else -> {
                // Sandbox random obstacles
                var currentX = 400f
                while (currentX < 8000f) {
                    val oType = listOf("EXPLOSIVE_BARREL", "MINE", "WOOD_WALL", "ENEMY_TANK").random()
                    val hp = when (oType) {
                        "EXPLOSIVE_BARREL" -> 40f
                        "MINE" -> 20f
                        "WOOD_WALL" -> 150f
                        else -> 300f
                    }
                    list.add(
                        Obstacle(
                            id = idCounter++,
                            x = currentX,
                            y = getTerrainHeight(currentX, stage) - 30f,
                            width = 45f,
                            height = 35f,
                            type = oType,
                            hp = hp,
                            maxHp = hp
                        )
                    )
                    currentX += Random.nextFloat() * 500f + 300f
                }
            }
        }

        return list
    }

    fun stepSimulation(
        state: PhysicsState,
        stage: StageLevel,
        dt: Float,
        throttleInput: Float, // -1 (reverse) to 1 (forward)
        tiltInput: Float, // -1 (tilt back) to 1 (tilt forward)
        nitroTriggered: Boolean,
        onBlockSnapped: (String) -> Unit
    ) {
        if (state.isVictory || state.isDefeat) return

        // 1. Cooldowns & Timers
        if (state.cannonCooldown > 0f) state.cannonCooldown = max(0f, state.cannonCooldown - dt)
        if (state.rocketCooldown > 0f) state.rocketCooldown = max(0f, state.rocketCooldown - dt)
        if (state.shieldActiveRemaining > 0f) state.shieldActiveRemaining = max(0f, state.shieldActiveRemaining - dt)

        // 2. Identify active modules & wheel contacts
        val coreBlock = state.activeBlocks.find { it.partType.category == PartCategory.CORE }
        val wheels = state.activeBlocks.filter { it.partType.category == PartCategory.WHEEL && !it.isBroken }
        val hasCore = coreBlock != null && coreBlock.currentHp > 0f
        val hasWheels = wheels.isNotEmpty()

        // 3. Compute Real-Time Mass, Weight Class & Center of Gravity
        val liveReport = calculateTankWeightMobility(state.activeBlocks, state.plates3D)
        state.weightReport = liveReport
        val totalMassKg = liveReport.totalMassKg
        val totalTons = liveReport.totalTons
        val weightClass = liveReport.weightClass

        var sumRelX = 0f
        var sumRelY = 0f
        var totalBlockWeight = 0f
        state.activeBlocks.forEach { b ->
            val w = b.partType.weight
            totalBlockWeight += w
            sumRelX += b.gridX * BLOCK_SIZE * w
            sumRelY += b.gridY * BLOCK_SIZE * w
        }
        if (totalBlockWeight <= 0f) totalBlockWeight = 10f
        val comRelX = sumRelX / totalBlockWeight
        val comRelY = sumRelY / totalBlockWeight

        // 3.1 REAL-TIME FUEL CONSUMPTION & INCLINE DYNAMICS
        val inclineDeg = (state.angle * (180f / PI.toFloat()))
        val isClimbingUphill = state.angle > 0.05f
        val uphillLoadFactor = if (isClimbingUphill) {
            1.0f + (sin(state.angle) * 3.2f * (totalTons / 15f).coerceIn(0.5f, 3.5f))
        } else {
            1.0f
        }

        val effectiveThrottle = if (state.isFuelDepleted) 0f else throttleInput
        val idleRateLPerMin = 0.15f * (totalTons / 15f).coerceIn(0.4f, 3.0f)
        val throttleLoadRateLPerMin = abs(effectiveThrottle) * 1.55f * uphillLoadFactor * (totalTons / 15f).coerceIn(0.5f, 3.0f) * weightClass.baseFuelBurnMultiplier
        val nitroBurnRateLPerMin = if (nitroTriggered && state.nitroFuel > 0f && !state.isFuelDepleted) 4.2f * (totalTons / 15f).coerceIn(0.5f, 2.5f) else 0f

        val totalBurnRateLPerMin = if (hasCore && !state.isFuelDepleted) (idleRateLPerMin + throttleLoadRateLPerMin + nitroBurnRateLPerMin) else 0f
        val fuelBurntThisFrameLiters = (totalBurnRateLPerMin / 60f) * dt

        if (hasCore && state.currentFuelLiters > 0f) {
            state.currentFuelLiters = max(0f, state.currentFuelLiters - fuelBurntThisFrameLiters)
            state.isFuelDepleted = state.currentFuelLiters <= 0f
        } else if (state.currentFuelLiters <= 0f) {
            state.isFuelDepleted = true
        }

        // Out of fuel black sputtering smoke particles
        if (state.isFuelDepleted && Random.nextFloat() < 0.3f) {
            state.particles = state.particles + Particle(
                id = Random.nextLong(),
                x = state.posX - cos(state.angle) * 30f,
                y = state.posY - sin(state.angle) * 30f,
                vx = -cos(state.angle) * 20f + (Random.nextFloat() - 0.5f) * 25f,
                vy = -Random.nextFloat() * 40f - 15f,
                color = Color(0xFF1E293B),
                size = Random.nextFloat() * 10f + 6f,
                decayRate = 2.0f
            )
        }

        val burnRateFormatted = ((totalBurnRateLPerMin * 10).toInt() / 10f)
        val fuelReasonText = when {
            state.isFuelDepleted -> "⛽ เชื้อเพลิงหมดแล้ว! (Engine Stall)"
            state.isNitroActive -> "⚡ ไนโตรบูสต์! สูบน้ำมันเต็มพิกัด (+260%)"
            isClimbingUphill && abs(effectiveThrottle) > 0.3f -> "⛰️ ปีนเขาชัน! แบกน้ำหนัก ${totalTons.toInt()}T (+${((uphillLoadFactor - 1f) * 100).toInt()}%)"
            abs(effectiveThrottle) > 0.6f -> "🏎️ เร่งเครื่องเต็มพิกัด ($burnRateFormatted L/min)"
            abs(effectiveThrottle) > 0.1f -> "🚗 ขับเคลื่อนความเร็วคงที่"
            else -> "💤 เดินเบา (Idle Engine)"
        }

        // 4. Nitro Boost Logic
        var boostForce = 0f
        if (nitroTriggered && state.nitroFuel > 0f && hasCore && !state.isFuelDepleted) {
            state.isNitroActive = true
            state.nitroFuel = max(0f, state.nitroFuel - dt * 35f)
            boostForce = 1200f * weightClass.mobilityModifier
            // Emit booster flame particles behind tank
            val backX = state.posX - cos(state.angle) * 50f
            val backY = state.posY - sin(state.angle) * 50f
            repeat(3) {
                state.particles = state.particles + Particle(
                    id = Random.nextLong(),
                    x = backX + Random.nextFloat() * 10f - 5f,
                    y = backY + Random.nextFloat() * 10f - 5f,
                    vx = -cos(state.angle) * (200f + Random.nextFloat() * 150f),
                    vy = -sin(state.angle) * (200f + Random.nextFloat() * 150f) + (Random.nextFloat() - 0.5f) * 80f,
                    color = if (Random.nextBoolean()) Color(0xFF06B6D4) else Color(0xFFFBBF24),
                    size = Random.nextFloat() * 12f + 8f,
                    decayRate = 3.5f
                )
            }
        } else {
            state.isNitroActive = false
            // Slow recharge if stopped
            if (!nitroTriggered && state.nitroFuel < state.maxNitroFuel) {
                state.nitroFuel = min(state.maxNitroFuel, state.nitroFuel + dt * 10f)
            }
        }

        // 5. Wheel suspension & Ground contact physics
        var wheelsOnGround = 0
        var totalTractionForce = 0f
        val cosA = cos(state.angle)
        val sinA = sin(state.angle)

        wheels.forEach { wheelBlock ->
            val relX = wheelBlock.gridX * BLOCK_SIZE - comRelX
            val relY = wheelBlock.gridY * BLOCK_SIZE - comRelY

            val worldX = state.posX + (relX * cosA - relY * sinA)
            val worldY = state.posY + (relX * sinA + relY * cosA) + WHEEL_RADIUS

            val groundY = getTerrainHeight(worldX, stage)
            val penetration = worldY - groundY

            if (penetration > 0f) {
                wheelsOnGround++
                // Suspension Spring Force
                val springK = 3500f
                val damperC = 90f
                val springForceY = -penetration * springK - state.vy * damperC
                state.vy += (springForceY / totalBlockWeight) * dt

                // Push position out of deep terrain
                state.posY -= penetration * 0.4f * dt * 30f

                // Wheel Drive / Traction
                if (hasCore && state.isControllable && !state.isFuelDepleted) {
                    val baseDrivePower = when (wheelBlock.partType) {
                        PartType.TREAD_TRACK -> 1050f
                        PartType.WHEEL_HEAVY -> 850f
                        else -> 620f
                    }
                    val engineHpMultiplier = (liveReport.totalEngineHorsepower / 1000f).coerceIn(0.6f, 2.4f)
                    val targetTraction = effectiveThrottle * baseDrivePower * engineHpMultiplier * weightClass.mobilityModifier
                    totalTractionForce += targetTraction

                    // Ground friction
                    val (nx, ny) = getTerrainNormal(worldX, stage)
                    val tangentX = ny
                    val tangentY = -nx
                    state.vx += tangentX * targetTraction * dt
                    state.vy += tangentY * targetTraction * dt

                    // Rotational torque from wheel ground reaction
                    val torqueArm = relX
                    state.angularVelocity += (torqueArm * (springForceY * 0.0004f)) * dt

                    // Ground dust particles
                    if (abs(effectiveThrottle) > 0.1f && Random.nextFloat() < 0.35f) {
                        state.particles = state.particles + Particle(
                            id = Random.nextLong(),
                            x = worldX,
                            y = worldY - 5f,
                            vx = -tangentX * effectiveThrottle * 60f + (Random.nextFloat() - 0.5f) * 40f,
                            vy = -Random.nextFloat() * 40f - 10f,
                            color = Color(0xFF78716C),
                            size = Random.nextFloat() * 8f + 5f,
                            decayRate = 2.0f
                        )
                    }
                }
            }
        }

        // Real-time suspension compression & telemetry calculation
        val suspensionCompressionPercent = ((totalMassKg / (wheels.size.coerceAtLeast(1) * 2600f)) * 30f + (wheelsOnGround.toFloat() / wheels.size.coerceAtLeast(1) * 20f)).coerceIn(10f, 98f)
        val liveSpeedKmh = sqrt(state.vx * state.vx + state.vy * state.vy) * 0.16f
        val remainingKm = if (liveReport.baseBurnRateLPer100Km > 0.01f) {
            (state.currentFuelLiters / liveReport.baseBurnRateLPer100Km) * 100f
        } else 0f
        val inclineGravityResistanceN = totalMassKg * 9.81f * sin(state.angle)

        state.mobilityTelemetry = RealTimeMobilityTelemetry(
            totalMassKg = totalMassKg,
            totalTons = totalTons,
            weightClass = weightClass,
            currentSpeedKmh = liveSpeedKmh,
            currentFuelLiters = state.currentFuelLiters,
            maxFuelLiters = state.maxFuelLiters,
            fuelPercent = if (state.maxFuelLiters > 0f) (state.currentFuelLiters / state.maxFuelLiters * 100f).coerceIn(0f, 100f) else 0f,
            currentFuelBurnLPerMin = totalBurnRateLPerMin,
            fuelBurnStateReasonTh = fuelReasonText,
            suspensionCompressionPercent = suspensionCompressionPercent,
            inclineAngleDeg = inclineDeg,
            inclineGravityResistanceN = inclineGravityResistanceN,
            isFuelDepleted = state.isFuelDepleted,
            powerToWeightRatio = liveReport.powerToWeightHpPerTon,
            estimatedRemainingKm = remainingKm
        )

        // 6. Air Tilt Control & Aerodynamic Drag
        if (wheelsOnGround == 0 && hasCore && state.isControllable) {
            // Player can balance vehicle in the air
            state.angularVelocity += tiltInput * 4.5f * dt
            // Natural air drag
            state.angularVelocity *= (1f - dt * 0.8f)
        } else if (wheelsOnGround > 0) {
            // Ground angular damping
            state.angularVelocity *= (1f - dt * 3.5f)
        }

        // Apply Boost Impulse
        if (boostForce > 0f) {
            state.vx += cosA * boostForce * dt
            state.vy += sinA * boostForce * dt
        }

        // C++ Precision RK4 Integrator vs Euler Integrator
        if (state.useCppPrecisionSolver) {
            // RK4 4th-Order Integration for Linear & Angular Motion
            val netAccelX = -state.vx * 0.25f
            val netAccelY = GRAVITY
            val netAlpha = state.angularVelocity * -0.5f

            // k1
            val k1_vx = netAccelX; val k1_px = state.vx
            val k1_vy = netAccelY; val k1_py = state.vy
            val k1_w = netAlpha; val k1_th = state.angularVelocity

            // k2 (dt/2)
            val k2_vx = netAccelX; val k2_px = state.vx + k1_vx * (0.5f * dt)
            val k2_vy = netAccelY; val k2_py = state.vy + k1_vy * (0.5f * dt)
            val k2_w = netAlpha; val k2_th = state.angularVelocity + k1_w * (0.5f * dt)

            // k3 (dt/2)
            val k3_vx = netAccelX; val k3_px = state.vx + k2_vx * (0.5f * dt)
            val k3_vy = netAccelY; val k3_py = state.vy + k2_vy * (0.5f * dt)
            val k3_w = netAlpha; val k3_th = state.angularVelocity + k2_w * (0.5f * dt)

            // k4 (dt)
            val k4_vx = netAccelX; val k4_px = state.vx + k3_vx * dt
            val k4_vy = netAccelY; val k4_py = state.vy + k3_vy * dt
            val k4_w = netAlpha; val k4_th = state.angularVelocity + k3_w * dt

            // Update with weighted sum: (k1 + 2*k2 + 2*k3 + k4) / 6
            state.vx += (k1_vx + 2f * k2_vx + 2f * k3_vx + k4_vx) * (dt / 6f)
            state.vy += (k1_vy + 2f * k2_vy + 2f * k3_vy + k4_vy) * (dt / 6f)
            state.posX += (k1_px + 2f * k2_px + 2f * k3_px + k4_px) * (dt / 6f)
            state.posY += (k1_py + 2f * k2_py + 2f * k3_py + k4_py) * (dt / 6f)

            state.angularVelocity += (k1_w + 2f * k2_w + 2f * k3_w + k4_w) * (dt / 6f)
            state.angle += (k1_th + 2f * k2_th + 2f * k3_th + k4_th) * (dt / 6f)
        } else {
            // Standard Euler Integration
            state.vy += GRAVITY * dt
            state.vx *= (1f - dt * 0.25f)
            state.posX += state.vx * dt
            state.posY += state.vy * dt
            state.angle += state.angularVelocity * dt
        }

        // Normalize Angle between -PI and PI
        while (state.angle > PI) state.angle -= (2 * PI).toFloat()
        while (state.angle < -PI) state.angle += (2 * PI).toFloat()

        // 7. Chassis Body Ground Collision & Snap Joint Check
        var chassisImpactStress = 0f
        state.activeBlocks.forEach { b ->
            val relX = b.gridX * BLOCK_SIZE - comRelX
            val relY = b.gridY * BLOCK_SIZE - comRelY
            val blockWorldX = state.posX + (relX * cosA - relY * sinA)
            val blockWorldY = state.posY + (relX * sinA + relY * cosA)
            val terrainY = getTerrainHeight(blockWorldX, stage)

            if (blockWorldY + (BLOCK_SIZE * 0.5f) > terrainY) {
                // Hard chassis slam into terrain
                val overlap = (blockWorldY + BLOCK_SIZE * 0.5f) - terrainY
                state.posY -= overlap * 0.3f
                state.vy *= -0.3f // bouncy damp
                state.vx *= 0.85f

                val impactSpeed = sqrt(state.vx * state.vx + state.vy * state.vy)
                if (impactSpeed > 280f) {
                    val damage = (impactSpeed - 280f) * 0.35f
                    chassisImpactStress += damage
                    val updatedHp = max(0f, b.currentHp - damage)
                    b.copy(currentHp = updatedHp)

                    // Sparks & Debris particles
                    repeat(2) {
                        state.particles = state.particles + Particle(
                            id = Random.nextLong(),
                            x = blockWorldX,
                            y = terrainY,
                            vx = (Random.nextFloat() - 0.5f) * 120f,
                            vy = -Random.nextFloat() * 100f - 30f,
                            color = Color(0xFFF97316),
                            size = 6f,
                            decayRate = 3.0f
                        )
                    }
                }
            }
        }

        // 8. STRUCTURAL SNAPPING & BREAK IN HALF MECHANIC
        // If chassis took heavy damage, or any block broke, check graph connectivity!
        val damagedBlocks = state.activeBlocks.filter { it.currentHp <= 0f }
        val hasSevereImpact = chassisImpactStress > 200f

        if (damagedBlocks.isNotEmpty() || hasSevereImpact) {
            checkAndPerformStructuralBreak(state, onBlockSnapped)
        }

        // 9. Update Controllability Status (User's specific requirement!)
        val currentCore = state.activeBlocks.find { it.partType.category == PartCategory.CORE }
        val currentWheels = state.activeBlocks.filter { it.partType.category == PartCategory.WHEEL && it.currentHp > 0f }
        val isCoreAlive = currentCore != null && currentCore.currentHp > 0f
        val hasMotivePower = currentWheels.isNotEmpty() || state.isNitroActive

        if (!isCoreAlive) {
            state.isControllable = false
            state.isIncapacitated = true
            state.isDefeat = true
        } else if (!hasMotivePower) {
            // Tank lost all wheels / broke in half without wheels
            state.isControllable = false
            // If speed is almost zero, it cannot move anymore!
            val speed = sqrt(state.vx * state.vx + state.vy * state.vy)
            if (speed < 15f) {
                state.isIncapacitated = true
            }
        } else {
            // Still has core and wheels! Even if broke in half, user CAN STILL CONTROL IT!
            state.isControllable = true
            state.isIncapacitated = false
        }

        // 10. Update Broken Debris Physics
        val remainingDebris = mutableListOf<DebrisPiece>()
        state.brokenDebris.forEach { debris ->
            debris.lifetime -= dt
            if (debris.lifetime > 0f) {
                debris.vy += GRAVITY * dt
                debris.x += debris.vx * dt
                debris.y += debris.vy * dt
                debris.angle += debris.vAngle * dt

                val ground = getTerrainHeight(debris.x, stage)
                if (debris.y > ground) {
                    debris.y = ground
                    debris.vy *= -0.2f
                    debris.vx *= 0.7f
                    debris.vAngle *= 0.6f
                }

                // Smoke puff from broken module
                if (Random.nextFloat() < 0.25f) {
                    state.particles = state.particles + Particle(
                        id = Random.nextLong(),
                        x = debris.x,
                        y = debris.y - 10f,
                        vx = (Random.nextFloat() - 0.5f) * 30f,
                        vy = -Random.nextFloat() * 50f - 20f,
                        color = Color(0xFF475569),
                        size = 10f,
                        decayRate = 1.5f
                    )
                }
                remainingDebris.add(debris)
            }
        }
        state.brokenDebris = remainingDebris

        // 11. Update Moving Target Dummies & Obstacles
        val updatedObstacles = state.obstacles.map { obs ->
            if (obs.moveSpeed > 0f && !obs.isDestroyed) {
                var newX = obs.x + obs.moveSpeed * obs.moveDir * dt
                var newDir = obs.moveDir
                if (newX >= obs.moveRangeMaxX) {
                    newX = obs.moveRangeMaxX
                    newDir = -1f
                } else if (newX <= obs.moveRangeMinX) {
                    newX = obs.moveRangeMinX
                    newDir = 1f
                }
                obs.copy(x = newX, y = getTerrainHeight(newX, stage) - obs.height * 0.75f, moveDir = newDir)
            } else {
                obs
            }
        }
        state.obstacles = updatedObstacles

        // 12. Target Dummy Laser Rangefinder & Ballistic Drop Telemetry
        val forwardObstacles = state.obstacles.filter { !it.isDestroyed && it.x > state.posX }
        val nearestTarget = forwardObstacles.minByOrNull { it.x - state.posX }
        var targetLabel: String? = null
        var targetDistM: Float? = null
        var suggestedElevation = 0f

        if (nearestTarget != null) {
            val distPx = nearestTarget.x - state.posX
            val distM = distPx / 6f
            targetDistM = (distM * 10).toInt() / 10f
            targetLabel = when (nearestTarget.type) {
                "TARGET_DUMMY_STATIC" -> "🎯 หุ่นเป้าประชิด [${targetDistM.toInt()}m] เกราะ ${nearestTarget.armorThicknessMm.toInt()}mm"
                "TARGET_DUMMY_HEAVY" -> "🛡️ หุ่นรถถังหนัก MBT [${targetDistM.toInt()}m] เกราะ ${nearestTarget.armorThicknessMm.toInt()}mm"
                "TARGET_DUMMY_BULLSEYE" -> "🎯 เป้าตาวัวแม่นยำ [${targetDistM.toInt()}m] เกราะ ${nearestTarget.armorThicknessMm.toInt()}mm"
                "TARGET_DUMMY_MOVING" -> "🏎️ เป้าจำลองเคลื่อนที่ [${targetDistM.toInt()}m] เกราะ ${nearestTarget.armorThicknessMm.toInt()}mm"
                "TARGET_DUMMY_SUPER" -> "👑 ไททันดัมมี่ [${targetDistM.toInt()}m] เกราะ ${nearestTarget.armorThicknessMm.toInt()}mm"
                "CONCRETE_WALL" -> "🚧 กำแพงคอนกรีต [${targetDistM.toInt()}m]"
                "TANK_TRAP_HEDGEHOG" -> "🛡️ ขวากหนามเหล็ก [${targetDistM.toInt()}m]"
                "STEEL_BUNKER" -> "🏰 บังเกอร์เหล็ก [${targetDistM.toInt()}m]"
                "ENEMY_TANK" -> "⚔️ รถถังข้าศึก [${targetDistM.toInt()}m]"
                "BOSS_TANK" -> "💀 บอสใหญ่ [${targetDistM.toInt()}m]"
                else -> "📦 สิ่งกีดขวาง [${targetDistM.toInt()}m]"
            }
            // Ballistic drop compensation elevation (degrees)
            suggestedElevation = (distM * 0.052f).coerceIn(0f, 40f)
        }

        // 13. Acceleration 0-50 km/h Benchmark Timer
        var stats = state.testRangeStats
        val currentSpeed = abs(state.mobilityTelemetry.currentSpeedKmh)
        var accelTimer = stats.accel0To50TimerSec
        var isTimerRunning = stats.isAccelTimerRunning
        var elapsedSec = stats.currentAccelElapsedSec

        if (currentSpeed < 1.0f && effectiveThrottle > 0.1f && !isTimerRunning && accelTimer == null) {
            isTimerRunning = true
            elapsedSec = 0f
        } else if (isTimerRunning) {
            elapsedSec += dt
            if (currentSpeed >= 50f) {
                isTimerRunning = false
                accelTimer = (elapsedSec * 100).toInt() / 100f
                state.combatTexts = state.combatTexts + FloatingCombatText(
                    id = Random.nextLong(),
                    text = "⏱️ 0-50 km/h: ${accelTimer}s!",
                    x = state.posX,
                    y = state.posY - 60f,
                    color = Color(0xFF10B981)
                )
            }
        }

        state.testRangeStats = stats.copy(
            topSpeedKmh = max(stats.topSpeedKmh, currentSpeed),
            accel0To50TimerSec = accelTimer,
            isAccelTimerRunning = isTimerRunning,
            currentAccelElapsedSec = elapsedSec,
            targetedDummyName = targetLabel,
            targetedDummyDistanceM = targetDistM,
            suggestedElevationDeg = suggestedElevation
        )

        // 14. Update Projectiles & Obstacle Interactions
        updateProjectiles(state, stage, dt)

        // 15. Update Particles & Combat Texts
        updateParticlesAndCombatText(state, dt)

        // 16. Update Distance & Stage Progress
        state.currentDistanceMeters = max(0f, state.posX / 6f)
        state.stageProgressPercent = (state.currentDistanceMeters / stage.lengthMeters).coerceIn(0f, 1f)

        // 17. Check Victory / Defeat Conditions
        if (state.stageProgressPercent >= 1.0f && (!stage.hasBoss || state.bossHp <= 0f)) {
            state.isVictory = true
            state.totalGoldLooted += stage.rewardGold
            state.totalScrapLooted += stage.rewardScrap
        }
    }

    private fun checkAndPerformStructuralBreak(
        state: PhysicsState,
        onBlockSnapped: (String) -> Unit
    ) {
        val aliveBlocks = state.activeBlocks.filter { it.currentHp > 0f }
        if (aliveBlocks.isEmpty()) return

        // Build adjacency graph of blocks
        val blockMap = aliveBlocks.associateBy { Pair(it.gridX, it.gridY) }
        val visited = mutableSetOf<TankBlock>()
        val clusters = mutableListOf<List<TankBlock>>()

        aliveBlocks.forEach { block ->
            if (block !in visited) {
                val cluster = mutableListOf<TankBlock>()
                val queue = ArrayDeque<TankBlock>()
                queue.add(block)
                visited.add(block)

                while (queue.isNotEmpty()) {
                    val curr = queue.removeFirst()
                    cluster.add(curr)

                    // Neighbors (up, down, left, right)
                    val neighbors = listOf(
                        Pair(curr.gridX + 1, curr.gridY),
                        Pair(curr.gridX - 1, curr.gridY),
                        Pair(curr.gridX, curr.gridY + 1),
                        Pair(curr.gridX, curr.gridY - 1)
                    )
                    neighbors.forEach { coord ->
                        blockMap[coord]?.let { neighbor ->
                            if (neighbor !in visited) {
                                visited.add(neighbor)
                                queue.add(neighbor)
                            }
                        }
                    }
                }
                clusters.add(cluster)
            }
        }

        if (clusters.size > 1) {
            // TANK BROKE INTO MULTIPLE PIECES!
            state.isSplitInHalf = true
            val coreCluster = clusters.find { cl -> cl.any { it.partType.category == PartCategory.CORE } }
                ?: clusters.maxByOrNull { it.size } ?: clusters.first()

            val brokenClusters = clusters.filter { it != coreCluster }

            // Turn disconnected clusters into independent flying debris!
            brokenClusters.forEach { cluster ->
                val debPiece = DebrisPiece(
                    id = Random.nextLong(),
                    blocks = cluster,
                    x = state.posX,
                    y = state.posY,
                    vx = state.vx + (Random.nextFloat() - 0.5f) * 160f,
                    vy = state.vy - Random.nextFloat() * 120f - 50f,
                    angle = state.angle,
                    vAngle = (Random.nextFloat() - 0.5f) * 6f
                )
                state.brokenDebris = state.brokenDebris + debPiece

                // Explosion sound / snap feedback text
                state.combatTexts = state.combatTexts + FloatingCombatText(
                    id = Random.nextLong(),
                    text = "💥 รถถังหักครึ่ง!",
                    x = state.posX,
                    y = state.posY - 40f,
                    color = Color(0xFFEF4444)
                )
            }

            state.activeBlocks = coreCluster
            onBlockSnapped("⚠️ รถถังหักครึ่ง! ชิ้นส่วนโครงสร้างหลุดกระเด็น")
        }
    }

    fun firePlayerCannon(state: PhysicsState) {
        if (state.cannonCooldown > 0f || !state.isControllable) return
        if (state.isGunSnapped) {
            // Gun already broken from extreme recoil!
            state.combatTexts = state.combatTexts + FloatingCombatText(
                id = Random.nextLong(),
                text = "⚠️ ลำกล้องปืนหักแล้ว! ไม่สามารถยิงได้",
                x = state.posX,
                y = state.posY - 40f,
                color = Color(0xFFEF4444)
            )
            return
        }

        // Check if there are active 2D cannon blocks or 3D mounted weapons
        val weapons2D = state.activeBlocks.filter {
            (it.partType == PartType.CANNON_LIGHT || it.partType == PartType.CANNON_HEAVY) && it.currentHp > 0f
        }
        val platesWithWeapons = state.plates3D.filter { it.mountedWeapon != null && !it.mountedWeapon.isBarrelSnapped }

        if (weapons2D.isEmpty() && platesWithWeapons.isEmpty()) return

        state.cannonCooldown = 0.8f
        val cosA = cos(state.angle)
        val sinA = sin(state.angle)

        // Effective Gun Muzzle Angle with Elevation (-15 to +45 deg)
        val totalAimRad = state.angle - (state.aimElevationDeg * (PI.toFloat() / 180f))
        val cosAim = cos(totalAimRad)
        val sinAim = sin(totalAimRad)

        // Track test range shot counter
        state.testRangeStats = state.testRangeStats.copy(
            totalShotsFired = state.testRangeStats.totalShotsFired + 1
        )

        // 1. Fire 3D Plate Weapons (Advanced Physics)
        if (platesWithWeapons.isNotEmpty()) {
            platesWithWeapons.forEach { plate ->
                val wep = plate.mountedWeapon ?: return@forEach
                val wepType = wep.type
                val ammo = wep.ammoType

                // Vehicle Weight & Mount Thickness Structural Calculation
                val totalMassKg = (state.activeBlocks.sumOf { it.partType.weight.toDouble() } * 40.0 + state.plates3D.sumOf { it.massKg.toDouble() }).toFloat().coerceAtLeast(800f)
                val safetyReport = plate.evaluateWeaponSafety(wepType, totalMassKg)

                // Calculate Recoil Impulse & Vehicle Tip Torque (Newton's 3rd Law)
                val recoilForce = wepType.recoilForce
                val torqueArm = (plate.posY - 0.5f).coerceAtLeast(0.2f)
                val tipTorque = (recoilForce * torqueArm * 0.002f) / (totalMassKg / 1000f)

                // Apply Recoil Push & Angular Pitch Kick
                state.vx -= cosAim * (recoilForce / (totalMassKg / 400f))
                state.vy -= sinAim * (recoilForce / (totalMassKg / 400f))
                state.angularVelocity -= tipTorque * 0.8f // Rotates vehicle backwards

                // Accumulate Structural Stress
                state.gunMountStress += safetyReport.recoilStressPerShot

                // Muzzle position in world
                val startX = state.posX + cosA * (plate.posX * 40f + 40f)
                val startY = state.posY + sinA * (plate.posX * 40f + 40f) - 15f

                // Spawn Ballistic Projectile
                val muzzleSpeed = ammo.speedMps * 9f
                state.projectiles = state.projectiles + Projectile(
                    id = Random.nextLong(),
                    x = startX,
                    y = startY,
                    vx = state.vx + cosAim * muzzleSpeed,
                    vy = state.vy + sinAim * muzzleSpeed,
                    damage = wepType.baseDamage,
                    radius = wepType.barrelRadiusM * 40f + 4f,
                    isPlayer = true,
                    caliberMm = when (wepType) {
                        WeaponType3D.CANNON_120MM -> 120f
                        WeaponType3D.MORTAR_155MM -> 155f
                        WeaponType3D.AUTOCANNON_20MM -> 20f
                        WeaponType3D.RAILGUN_PLASMA -> 90f
                        WeaponType3D.FLAK_SCATTER -> 40f
                        else -> 70f
                    },
                    penetrationMm = ammo.penetrationMm,
                    ammoType = ammo
                )

                // Update Live Telemetry
                state.telemetry = state.telemetry.copy(
                    lastShotTypeTh = "${wepType.nameTh} (${ammo.nameTh})",
                    lastRecoilForceN = recoilForce,
                    barrelStressPercent = state.gunMountStress.coerceIn(0f, 100f),
                    vehicleTipTorqueNm = tipTorque * 1000f,
                    activeWeaponSafetyStatus = safetyReport.status
                )

                // CHECK FOR STRUCTURAL BARREL FAILURE & SNAPPING
                if (state.gunMountStress >= 100f) {
                    state.isGunSnapped = true
                    state.gunSnapReason = "💥 ลำกล้อง ${wepType.nameTh} หักสะบั้น! แรงถีบ ${recoilForce.toInt()}N เกินขีดจำกัดแผ่นเกราะ (${plate.thickness * 1000}mm)"
                    
                    // Create detached broken gun debris flying in air!
                    state.brokenDebris = state.brokenDebris + DebrisPiece(
                        id = Random.nextLong(),
                        blocks = emptyList(),
                        x = startX,
                        y = startY,
                        vx = state.vx - cosAim * 80f + (Random.nextFloat() - 0.5f) * 60f,
                        vy = state.vy - 160f,
                        angle = state.angle,
                        vAngle = (Random.nextFloat() - 0.5f) * 12f,
                        lifetime = 8.0f,
                        isGunBarrel = true,
                        labelText = "💥 ลำกล้องปืนหัก"
                    )

                    // Big backfire explosion
                    createExplosion(state, startX, startY, radius = 25f, isBig = true)
                    state.combatTexts = state.combatTexts + FloatingCombatText(
                        id = Random.nextLong(),
                        text = "💥 BARREL SNAPPED! ลำกล้องปืนหักกระเด็น!",
                        x = state.posX,
                        y = state.posY - 50f,
                        color = Color(0xFFEF4444)
                    )
                } else if (safetyReport.status == MountSafetyStatus.DANGEROUS) {
                    // Warning sparks
                    state.combatTexts = state.combatTexts + FloatingCombatText(
                        id = Random.nextLong(),
                        text = "⚠️ แรงถีบสูงเกินพิกัด! เค้น ${state.gunMountStress.toInt()}%",
                        x = startX,
                        y = startY - 25f,
                        color = Color(0xFFF59E0B)
                    )
                }

                // Muzzle flash particles
                repeat(6) {
                    state.particles = state.particles + Particle(
                        id = Random.nextLong(),
                        x = startX,
                        y = startY,
                        vx = cosAim * 220f + (Random.nextFloat() - 0.5f) * 70f,
                        vy = sinAim * 220f + (Random.nextFloat() - 0.5f) * 70f,
                        color = ammo.color,
                        size = 12f,
                        decayRate = 3.8f
                    )
                }
            }
        } else {
            // Standard 2D Block weapons
            weapons2D.forEach { wep ->
                val isHeavy = wep.partType == PartType.CANNON_HEAVY
                val muzzleSpeed = if (isHeavy) 750f else 600f
                val dmg = if (isHeavy) 190f else 95f
                val recoil = if (isHeavy) 260f else 110f
                val caliber = if (isHeavy) 120f else 75f
                val pen = if (isHeavy) 320f else 180f

                val startX = state.posX + (wep.gridX * BLOCK_SIZE * cosA - wep.gridY * BLOCK_SIZE * sinA) + cosA * 30f
                val startY = state.posY + (wep.gridX * BLOCK_SIZE * sinA + wep.gridY * BLOCK_SIZE * cosA) + sinA * 30f

                state.projectiles = state.projectiles + Projectile(
                    id = Random.nextLong(),
                    x = startX,
                    y = startY,
                    vx = state.vx + cosAim * muzzleSpeed,
                    vy = state.vy + sinAim * muzzleSpeed,
                    damage = dmg,
                    radius = 8f,
                    isPlayer = true,
                    caliberMm = caliber,
                    penetrationMm = pen,
                    ammoType = AmmoType.APFSDS
                )

                state.vx -= cosAim * (recoil * 0.6f)
                state.vy -= sinAim * (recoil * 0.6f)
                state.angularVelocity -= (recoil * 0.0015f)

                // Muzzle flash
                repeat(4) {
                    state.particles = state.particles + Particle(
                        id = Random.nextLong(),
                        x = startX,
                        y = startY,
                        vx = cosAim * 200f + (Random.nextFloat() - 0.5f) * 60f,
                        vy = sinAim * 200f + (Random.nextFloat() - 0.5f) * 60f,
                        color = Color(0xFFFBBF24),
                        size = 10f,
                        decayRate = 4.0f
                    )
                }
            }
        }
    }

    fun firePlayerRockets(state: PhysicsState) {
        if (state.rocketCooldown > 0f || !state.isControllable) return
        val rocketPods = state.activeBlocks.filter { it.partType == PartType.ROCKET_POD && it.currentHp > 0f }
        if (rocketPods.isEmpty()) return

        state.rocketCooldown = 2.2f
        val cosA = cos(state.angle)
        val sinA = sin(state.angle)

        val totalAimRad = state.angle - (state.aimElevationDeg * (PI.toFloat() / 180f))
        val cosAim = cos(totalAimRad)
        val sinAim = sin(totalAimRad)

        state.testRangeStats = state.testRangeStats.copy(
            totalShotsFired = state.testRangeStats.totalShotsFired + (rocketPods.size * 2)
        )

        rocketPods.forEach { pod ->
            repeat(2) { idx ->
                val startX = state.posX + (pod.gridX * BLOCK_SIZE * cosA) + cosA * 20f
                val startY = state.posY + (pod.gridY * BLOCK_SIZE * sinA) - 20f + idx * 15f

                state.projectiles = state.projectiles + Projectile(
                    id = Random.nextLong(),
                    x = startX,
                    y = startY,
                    vx = state.vx + cosAim * 480f + (Random.nextFloat() - 0.5f) * 50f,
                    vy = state.vy + sinAim * 480f - 120f - Random.nextFloat() * 60f,
                    damage = 240f,
                    radius = 12f,
                    isRocket = true,
                    isPlayer = true,
                    caliberMm = 70f,
                    penetrationMm = 240f,
                    ammoType = AmmoType.GUIDED_ROCKET
                )
            }
        }
    }

    fun respawnDummiesAndObstacles(state: PhysicsState, stage: StageLevel) {
        state.obstacles = generateObstaclesForStage(stage)
        state.combatTexts = state.combatTexts + FloatingCombatText(
            id = Random.nextLong(),
            text = "🎯 รีเซ็ตเป้าหมาย & สิ่งกีดขวางแล้ว!",
            x = state.posX,
            y = state.posY - 50f,
            color = Color(0xFF38BDF8)
        )
    }

    fun activateShield(state: PhysicsState) {
        val shieldGenerators = state.activeBlocks.filter { it.partType == PartType.SHIELD_GEN && it.currentHp > 0f }
        if (shieldGenerators.isEmpty() || state.shieldActiveRemaining > 0f) return

        state.shieldActiveRemaining = 4.0f
        state.combatTexts = state.combatTexts + FloatingCombatText(
            id = Random.nextLong(),
            text = "🛡️ SHIELD BARRIER ACTIVATED!",
            x = state.posX,
            y = state.posY - 50f,
            color = Color(0xFF38BDF8)
        )
    }

    private fun updateProjectiles(state: PhysicsState, stage: StageLevel, dt: Float) {
        val remainingProjectiles = mutableListOf<Projectile>()

        state.projectiles.forEach { p ->
            val updatedLifetime = p.lifetimeSec - dt
            if (updatedLifetime > 0f) {
                val newX = p.x + p.vx * dt
                val newY = p.y + p.vy * dt
                val gravityFactor = if (p.isRocket) 150f else 380f
                val newVy = p.vy + gravityFactor * dt

                // Rocket smoke trail
                if (p.isRocket && Random.nextFloat() < 0.4f) {
                    state.particles = state.particles + Particle(
                        id = Random.nextLong(),
                        x = newX,
                        y = newY,
                        vx = -p.vx * 0.2f,
                        vy = -p.vy * 0.2f,
                        color = Color(0xFFEF4444),
                        size = 8f,
                        decayRate = 3.0f
                    )
                }

                // Check Ground Collision
                val ground = getTerrainHeight(newX, stage)
                var hasHit = false
                if (newY >= ground) {
                    hasHit = true
                    createExplosion(state, newX, ground, radius = p.radius * 2.5f, isBig = p.isRocket)
                }

                // REALISTIC BALLISTIC ARMOR PENETRATION INTERACTION
                if (!hasHit && p.isPlayer) {
                    val hitObstacle = state.obstacles.find { obs ->
                        !obs.isDestroyed && abs(newX - obs.x) < obs.width * 0.5f + p.radius &&
                                abs(newY - obs.y) < obs.height * 0.5f + p.radius
                    }

                    if (hitObstacle != null) {
                        hasHit = true
                        val report = calculateBallisticPenetration(p, hitObstacle)

                        // Update Test Range Statistics
                        var tStats = state.testRangeStats.copy(
                            totalHitsLanded = state.testRangeStats.totalHitsLanded + 1,
                            totalDamageToDummies = state.testRangeStats.totalDamageToDummies + report.damageDealt
                        )

                        when (report.hitType) {
                            BallisticHitType.RICOCHET -> {
                                tStats = tStats.copy(ricochetsCount = tStats.ricochetsCount + 1)
                                // Ricochet: projectile bounces off with sparks, no major penetration damage
                                createRicochetSparks(state, newX, newY, p.vx, p.vy)
                                state.combatTexts = state.combatTexts + FloatingCombatText(
                                    id = Random.nextLong(),
                                    text = "⚡ RICOCHET! แฉลบมุม ${report.impactAngleDeg.toInt()}°",
                                    x = newX,
                                    y = newY - 25f,
                                    color = Color(0xFF38BDF8)
                                )
                                state.telemetry = state.telemetry.copy(
                                    lastPenetrationStatus = BallisticHitType.RICOCHET,
                                    lastImpactAngleDeg = report.impactAngleDeg,
                                    lastEffectiveArmorMm = report.effectiveArmorMm,
                                    lastDamageDealt = report.damageDealt
                                )
                            }
                            BallisticHitType.NON_PENETRATION -> {
                                tStats = tStats.copy(nonPensCount = tStats.nonPensCount + 1)
                                createExplosion(state, newX, newY, radius = p.radius * 1.5f, isBig = false)
                                state.combatTexts = state.combatTexts + FloatingCombatText(
                                    id = Random.nextLong(),
                                    text = "🛡️ เกราะหนาเกิน! (${report.effectiveArmorMm.toInt()}mm)",
                                    x = newX,
                                    y = newY - 25f,
                                    color = Color(0xFFF59E0B)
                                )
                                state.telemetry = state.telemetry.copy(
                                    lastPenetrationStatus = BallisticHitType.NON_PENETRATION,
                                    lastImpactAngleDeg = report.impactAngleDeg,
                                    lastEffectiveArmorMm = report.effectiveArmorMm,
                                    lastDamageDealt = report.damageDealt
                                )
                            }
                            BallisticHitType.PENETRATED, BallisticHitType.OVERMATCH_CRUSH, BallisticHitType.SPALL_FRAGMENT -> {
                                tStats = tStats.copy(penetrationsCount = tStats.penetrationsCount + 1)
                                val newHp = max(0f, hitObstacle.hp - report.damageDealt)
                                val isDestroyed = newHp <= 0f
                                if (isDestroyed) {
                                    tStats = tStats.copy(dummiesDestroyedCount = tStats.dummiesDestroyedCount + 1)
                                }
                                createExplosion(state, newX, newY, radius = p.radius * 3f, isBig = p.isRocket)

                                // Spall fragments flying behind armor
                                if (report.spallDamage > 0f) {
                                    createSpallShrapnel(state, newX, newY, p.vx, p.vy)
                                }

                                state.obstacles = state.obstacles.map { obs ->
                                    if (obs.id == hitObstacle.id) {
                                        obs.copy(hp = newHp, isDestroyed = isDestroyed)
                                    } else obs
                                }

                                val textLabel = if (report.hitType == BallisticHitType.OVERMATCH_CRUSH) {
                                    "💥 บดขยี้เกราะ! -${report.damageDealt.toInt()}"
                                } else {
                                    "🎯 ทะลวงเกราะ -${report.damageDealt.toInt()}"
                                }

                                state.combatTexts = state.combatTexts + FloatingCombatText(
                                    id = Random.nextLong(),
                                    text = textLabel,
                                    x = newX,
                                    y = newY - 20f,
                                    color = if (report.hitType == BallisticHitType.OVERMATCH_CRUSH) Color(0xFFEF4444) else Color(0xFF10B981)
                                )

                                state.telemetry = state.telemetry.copy(
                                    lastPenetrationStatus = report.hitType,
                                    lastImpactAngleDeg = report.impactAngleDeg,
                                    lastEffectiveArmorMm = report.effectiveArmorMm,
                                    lastDamageDealt = report.damageDealt
                                )

                                if (isDestroyed) {
                                    state.totalGoldLooted += 50
                                    state.totalScrapLooted += 4
                                }
                            }
                        }
                        state.testRangeStats = tStats
                    }
                }

                if (!hasHit) {
                    remainingProjectiles.add(p.copy(x = newX, y = newY, vy = newVy, lifetimeSec = updatedLifetime))
                }
            }
        }
        state.projectiles = remainingProjectiles
    }

    private fun calculateBallisticPenetration(projectile: Projectile, obstacle: Obstacle): BallisticHitReport {
        // Base armor thickness of target
        val nominalArmorMm = if (obstacle.armorThicknessMm > 0f) {
            obstacle.armorThicknessMm
        } else {
            when (obstacle.type) {
                "BOSS_TANK", "TARGET_DUMMY_SUPER" -> 350f
                "ENEMY_TANK", "TARGET_DUMMY_HEAVY" -> 220f
                "STEEL_BUNKER", "CONCRETE_WALL" -> 180f
                "TANK_TRAP_HEDGEHOG" -> 160f
                "TARGET_DUMMY_MOVING" -> 90f
                "TARGET_DUMMY_STATIC" -> 45f
                "TARGET_DUMMY_BULLSEYE" -> 20f
                "MINE" -> 20f
                "EXPLOSIVE_BARREL" -> 15f
                else -> 40f
            }
        }

        // Calculate Angle of Incidence from projectile trajectory
        val projSpeed = sqrt(projectile.vx * projectile.vx + projectile.vy * projectile.vy).coerceAtLeast(1f)
        val dirX = projectile.vx / projSpeed
        val impactAngleDeg = (abs(dirX) * 25f + Random.nextFloat() * 45f).coerceIn(0f, 85f)

        // Effective Line-of-Sight Armor formula: T_eff = T / cos(theta)
        val rad = Math.toRadians(impactAngleDeg.toDouble())
        val cosFactor = cos(rad).coerceAtLeast(0.18)
        val effectiveArmorMm = (nominalArmorMm / cosFactor).toFloat()

        // 1. Check 3-Caliber Overmatch Rule
        val isOvermatched = projectile.caliberMm > (nominalArmorMm * 2.8f)

        // 2. Check Ricochet Angle (angles > 70 deg ricochet unless overmatched)
        val isRicochet = !isOvermatched && impactAngleDeg >= 68f && projectile.ammoType == AmmoType.APFSDS

        if (isRicochet) {
            return BallisticHitReport(
                hitType = BallisticHitType.RICOCHET,
                impactAngleDeg = impactAngleDeg,
                nominalArmorMm = nominalArmorMm,
                effectiveArmorMm = effectiveArmorMm,
                projectilePenetrationMm = projectile.penetrationMm,
                damageDealt = projectile.damage * 0.08f,
                feedbackTextTh = "กระสุนแฉลบผิวนอกมุม $impactAngleDeg° ไม่สามารถเจาะทะลุได้"
            )
        }

        if (isOvermatched) {
            val dmg = projectile.damage * 1.35f
            return BallisticHitReport(
                hitType = BallisticHitType.OVERMATCH_CRUSH,
                impactAngleDeg = impactAngleDeg,
                nominalArmorMm = nominalArmorMm,
                effectiveArmorMm = effectiveArmorMm,
                projectilePenetrationMm = projectile.penetrationMm,
                damageDealt = dmg,
                spallDamage = 60f,
                feedbackTextTh = "กระสุนคาลิเบอร์ใหญ่กว่าเกราะ 3 เท่า บดขยี้เกราะฉีกขาดทันที!"
            )
        }

        // 3. Compare Penetration vs Effective Armor
        return if (projectile.penetrationMm >= effectiveArmorMm) {
            val penMargin = (projectile.penetrationMm - effectiveArmorMm) / projectile.penetrationMm
            val spallDmg = if (penMargin > 0.2f) 40f else 15f
            BallisticHitReport(
                hitType = if (spallDmg > 30f) BallisticHitType.SPALL_FRAGMENT else BallisticHitType.PENETRATED,
                impactAngleDeg = impactAngleDeg,
                nominalArmorMm = nominalArmorMm,
                effectiveArmorMm = effectiveArmorMm,
                projectilePenetrationMm = projectile.penetrationMm,
                damageDealt = projectile.damage + spallDmg,
                spallDamage = spallDmg,
                feedbackTextTh = "กระสุนทะลวงเกราะหนา ${effectiveArmorMm.toInt()}mm สำเร็จ!"
            )
        } else {
            // Non-penetration
            val bluntDamage = projectile.damage * 0.15f
            BallisticHitReport(
                hitType = BallisticHitType.NON_PENETRATION,
                impactAngleDeg = impactAngleDeg,
                nominalArmorMm = nominalArmorMm,
                effectiveArmorMm = effectiveArmorMm,
                projectilePenetrationMm = projectile.penetrationMm,
                damageDealt = bluntDamage,
                feedbackTextTh = "เกราะหนาเกินไป (${effectiveArmorMm.toInt()}mm) ป้องกันการเจาะทะลุได้"
            )
        }
    }

    private fun createRicochetSparks(state: PhysicsState, x: Float, y: Float, vx: Float, vy: Float) {
        repeat(12) {
            val bounceAngle = (Random.nextFloat() - 0.5f) * PI.toFloat() - PI.toFloat() * 0.5f
            val speed = Random.nextFloat() * 180f + 60f
            state.particles = state.particles + Particle(
                id = Random.nextLong(),
                x = x,
                y = y,
                vx = cos(bounceAngle) * speed,
                vy = sin(bounceAngle) * speed,
                color = Color(0xFF38BDF8),
                size = Random.nextFloat() * 6f + 3f,
                decayRate = 3.5f
            )
        }
    }

    private fun createSpallShrapnel(state: PhysicsState, x: Float, y: Float, vx: Float, vy: Float) {
        repeat(8) {
            val angle = Random.nextFloat() * 1.2f - 0.6f
            val speed = Random.nextFloat() * 200f + 80f
            state.particles = state.particles + Particle(
                id = Random.nextLong(),
                x = x,
                y = y,
                vx = cos(angle) * speed + vx * 0.3f,
                vy = sin(angle) * speed + vy * 0.3f,
                color = Color(0xFFEC4899),
                size = Random.nextFloat() * 8f + 4f,
                decayRate = 3.0f
            )
        }
    }

    private fun createExplosion(state: PhysicsState, x: Float, y: Float, radius: Float, isBig: Boolean) {
        val count = if (isBig) 18 else 10
        repeat(count) {
            val angle = Random.nextFloat() * 2 * PI.toFloat()
            val speed = Random.nextFloat() * (if (isBig) 240f else 140f) + 40f
            state.particles = state.particles + Particle(
                id = Random.nextLong(),
                x = x,
                y = y,
                vx = cos(angle) * speed,
                vy = sin(angle) * speed - 50f,
                color = if (Random.nextBoolean()) Color(0xFFEF4444) else Color(0xFFF59E0B),
                size = Random.nextFloat() * (if (isBig) 14f else 9f) + 5f,
                decayRate = 2.5f
            )
        }
    }

    private fun updateParticlesAndCombatText(state: PhysicsState, dt: Float) {
        val remainingParticles = mutableListOf<Particle>()
        state.particles.forEach { part ->
            val newLife = part.lifeRemaining - dt * part.decayRate
            if (newLife > 0f) {
                remainingParticles.add(
                    part.copy(
                        x = part.x + part.vx * dt,
                        y = part.y + part.vy * dt,
                        lifeRemaining = newLife,
                        alpha = newLife.coerceIn(0f, 1f)
                    )
                )
            }
        }
        state.particles = remainingParticles

        val remainingTexts = mutableListOf<FloatingCombatText>()
        state.combatTexts.forEach { text ->
            val newY = text.y + text.vy * dt
            val newAlpha = text.alpha - dt * 1.2f
            if (newAlpha > 0f) {
                remainingTexts.add(text.copy(y = newY, alpha = newAlpha))
            }
        }
        state.combatTexts = remainingTexts
    }
}
