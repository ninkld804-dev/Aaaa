package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.sp
import com.example.model.Obstacle
import com.example.model.PartCategory
import com.example.model.PartType
import com.example.model.StageLevel
import com.example.model.TankBlock
import com.example.physics.DebrisPiece
import com.example.physics.PhysicsState
import com.example.physics.TankPhysicsEngine
import com.example.ui.theme.ArtilleryRed
import com.example.ui.theme.CamoDark
import com.example.ui.theme.CamoGreenPrimary
import com.example.ui.theme.MetalDark
import com.example.ui.theme.RadarCyan
import com.example.ui.theme.TacticalAmber
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun TankSimulationCanvas(
    physicsState: PhysicsState,
    stage: StageLevel,
    modifier: Modifier = Modifier
) {
    val textMeasurer = rememberTextMeasurer()

    Canvas(modifier = modifier.fillMaxSize().background(CamoDark)) {
        val screenW = size.width
        val screenH = size.height

        // Camera smoothly follows player tank
        val cameraX = physicsState.posX - screenW * 0.35f
        val cameraY = physicsState.posY - screenH * 0.65f

        translate(-cameraX, -cameraY) {
            // 1. Draw Sky & Mountain Backdrop
            drawTacticalBackground(cameraX, cameraY, screenW, screenH)

            // 2. Draw Terrain Spline
            drawTerrain(stage, cameraX, cameraY, screenW, screenH)

            // 3. Draw Finish Line Flag
            val finishX = stage.lengthMeters * 6f
            val finishY = TankPhysicsEngine().getTerrainHeight(finishX, stage)
            drawFinishBanner(finishX, finishY, textMeasurer)

            // 4. Draw Obstacles & Enemies
            physicsState.obstacles.forEach { obs ->
                if (!obs.isDestroyed) {
                    drawObstacle(obs, textMeasurer)
                }
            }

            // 5. Draw Broken Debris (Modules that snapped off / broke in half!)
            physicsState.brokenDebris.forEach { debris ->
                drawDebrisModule(debris)
            }

            // 6. Draw Player Controllable Tank
            drawPlayerTank(physicsState)

            // 6.5 Draw Laser Rangefinder & Ballistic Arc in Testing Grounds
            if (stage.terrainType == "TESTING_GROUND" || physicsState.isNerdEngineerMode) {
                drawBallisticAimTrajectory(physicsState, stage, textMeasurer)
            }

            // 7. Draw Projectiles
            physicsState.projectiles.forEach { proj ->
                drawCircle(
                    color = if (proj.isRocket) Color(0xFFEF4444) else Color(0xFFFBBF24),
                    radius = proj.radius,
                    center = Offset(proj.x, proj.y)
                )
                if (proj.isRocket) {
                    drawCircle(
                        color = Color(0xFFFFFFFF),
                        radius = proj.radius * 0.4f,
                        center = Offset(proj.x, proj.y)
                    )
                }
            }

            // 8. Draw Particles (Smoke, fire, sparks)
            physicsState.particles.forEach { part ->
                drawCircle(
                    color = part.color.copy(alpha = part.alpha),
                    radius = part.size,
                    center = Offset(part.x, part.y)
                )
            }

            // 9. Draw Floating Combat Texts
            physicsState.combatTexts.forEach { ct ->
                val layout = textMeasurer.measure(
                    text = AnnotatedString(ct.text),
                    style = TextStyle(
                        color = ct.color.copy(alpha = ct.alpha),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                )
                drawText(
                    textLayoutResult = layout,
                    topLeft = Offset(ct.x, ct.y)
                )
            }
        }
    }
}

private fun DrawScope.drawTacticalBackground(
    camX: Float,
    camY: Float,
    screenW: Float,
    screenH: Float
) {
    // Distant mountain silhouette parallax (0.2x speed)
    val parallaxOffset = camX * 0.2f
    val bgPath = Path()
    bgPath.moveTo(camX - 200f, camY + screenH + 200f)

    var currentX = camX - 200f
    while (currentX < camX + screenW + 400f) {
        val peakH = 180f + sin((currentX + parallaxOffset) * 0.002f) * 90f + cos((currentX + parallaxOffset) * 0.005f) * 50f
        bgPath.lineTo(currentX, camY + screenH * 0.5f - peakH)
        currentX += 120f
    }
    bgPath.lineTo(camX + screenW + 400f, camY + screenH + 200f)
    bgPath.close()

    drawPath(
        path = bgPath,
        brush = Brush.verticalGradient(
            colors = listOf(Color(0xFF0F2318), Color(0xFF0A150F)),
            startY = camY,
            endY = camY + screenH
        )
    )
}

private fun DrawScope.drawTerrain(
    stage: StageLevel,
    camX: Float,
    camY: Float,
    screenW: Float,
    screenH: Float
) {
    val engine = TankPhysicsEngine()
    val startX = camX - 100f
    val endX = camX + screenW + 100f
    val step = 15f

    val terrainPath = Path()
    terrainPath.moveTo(startX, camY + screenH + 400f)

    var x = startX
    while (x <= endX) {
        val y = engine.getTerrainHeight(x, stage)
        terrainPath.lineTo(x, y)
        x += step
    }
    terrainPath.lineTo(endX, camY + screenH + 400f)
    terrainPath.close()

    // Fill under terrain with dark soil gradient
    drawPath(
        path = terrainPath,
        brush = Brush.verticalGradient(
            colors = listOf(Color(0xFF1E3A2B), Color(0xFF111E16)),
            startY = 200f,
            endY = 700f
        )
    )

    // Green tactical surface line
    val surfacePath = Path()
    var sx = startX
    surfacePath.moveTo(sx, engine.getTerrainHeight(sx, stage))
    while (sx <= endX) {
        surfacePath.lineTo(sx, engine.getTerrainHeight(sx, stage))
        sx += step
    }

    drawPath(
        path = surfacePath,
        color = CamoGreenPrimary,
        style = Stroke(width = 4f)
    )
}

private fun DrawScope.drawFinishBanner(
    finishX: Float,
    finishY: Float,
    textMeasurer: TextMeasurer
) {
    // Flag pole
    drawLine(
        color = Color.White,
        start = Offset(finishX, finishY),
        end = Offset(finishX, finishY - 90f),
        strokeWidth = 4f
    )
    // Checkered banner
    drawRect(
        color = TacticalAmber,
        topLeft = Offset(finishX, finishY - 90f),
        size = Size(45f, 28f)
    )
    val goalLayout = textMeasurer.measure(
        text = AnnotatedString("🏁 GOAL"),
        style = TextStyle(color = Color(0xFF052E16), fontWeight = FontWeight.Bold, fontSize = 10.sp)
    )
    drawText(
        textLayoutResult = goalLayout,
        topLeft = Offset(finishX + 4f, finishY - 86f)
    )
}

private fun DrawScope.drawObstacle(
    obs: Obstacle,
    textMeasurer: TextMeasurer
) {
    when (obs.type) {
        "EXPLOSIVE_BARREL" -> {
            drawRoundRect(
                color = ArtilleryRed,
                topLeft = Offset(obs.x - obs.width * 0.5f, obs.y - obs.height * 0.5f),
                size = Size(obs.width, obs.height),
                cornerRadius = CornerRadius(6f, 6f)
            )
            drawCircle(
                color = Color(0xFFFBBF24),
                radius = 6f,
                center = Offset(obs.x, obs.y)
            )
        }
        "MINE" -> {
            drawRoundRect(
                color = Color(0xFF334155),
                topLeft = Offset(obs.x - obs.width * 0.5f, obs.y - obs.height * 0.5f),
                size = Size(obs.width, obs.height),
                cornerRadius = CornerRadius(4f, 4f)
            )
            // Flashing Red LED
            drawCircle(
                color = ArtilleryRed,
                radius = 3f,
                center = Offset(obs.x, obs.y - 4f)
            )
        }
        "WOOD_WALL" -> {
            drawRect(
                color = Color(0xFF92400E),
                topLeft = Offset(obs.x - obs.width * 0.5f, obs.y - obs.height * 0.5f),
                size = Size(obs.width, obs.height)
            )
        }
        "CONCRETE_WALL" -> {
            // Concrete Wall with hazard warning stripes
            drawRoundRect(
                color = Color(0xFF64748B),
                topLeft = Offset(obs.x - obs.width * 0.5f, obs.y - obs.height * 0.5f),
                size = Size(obs.width, obs.height),
                cornerRadius = CornerRadius(4f, 4f)
            )
            // Yellow & Black Diagonal Caution Stripes
            drawRect(
                color = Color(0xFFFBBF24),
                topLeft = Offset(obs.x - obs.width * 0.5f, obs.y - obs.height * 0.5f),
                size = Size(obs.width, 10f)
            )
            drawRect(
                color = Color(0xFF0F172A),
                topLeft = Offset(obs.x - obs.width * 0.2f, obs.y - obs.height * 0.5f),
                size = Size(obs.width * 0.4f, 10f)
            )
            // Label & Armor badge
            val label = textMeasurer.measure(
                text = AnnotatedString("🚧 180mm"),
                style = TextStyle(color = Color.White, fontWeight = FontWeight.Bold, fontSize = 9.sp)
            )
            drawText(textLayoutResult = label, topLeft = Offset(obs.x - 20f, obs.y - obs.height * 0.5f - 18f))
            drawHealthBar(obs.hp, obs.maxHp, obs.x, obs.y - obs.height * 0.5f - 6f, 40f, CamoGreenPrimary)
        }
        "TANK_TRAP_HEDGEHOG" -> {
            // Steel Czech Hedgehog 3-Beam Tank Trap
            val cx = obs.x
            val cy = obs.y
            val hw = obs.width * 0.5f
            val hh = obs.height * 0.5f
            drawLine(color = Color(0xFF475569), start = Offset(cx - hw, cy - hh), end = Offset(cx + hw, cy + hh), strokeWidth = 8f)
            drawLine(color = Color(0xFF334155), start = Offset(cx - hw, cy + hh), end = Offset(cx + hw, cy - hh), strokeWidth = 8f)
            drawLine(color = Color(0xFF64748B), start = Offset(cx, cy - hh * 1.2f), end = Offset(cx, cy + hh), strokeWidth = 8f)
            drawCircle(color = Color(0xFF94A3B8), radius = 5f, center = Offset(cx, cy))

            val label = textMeasurer.measure(
                text = AnnotatedString("🛡️ 160mm"),
                style = TextStyle(color = Color(0xFF38BDF8), fontWeight = FontWeight.Bold, fontSize = 9.sp)
            )
            drawText(textLayoutResult = label, topLeft = Offset(obs.x - 18f, obs.y - obs.height * 0.5f - 18f))
            drawHealthBar(obs.hp, obs.maxHp, obs.x, obs.y - obs.height * 0.5f - 6f, 36f, Color(0xFF38BDF8))
        }
        "TARGET_DUMMY_STATIC" -> {
            // Close Range Target Dummy with Wooden / Steel Armor stand
            val cx = obs.x
            val cy = obs.y
            // Stand Pole
            drawLine(color = Color(0xFF78716C), start = Offset(cx, cy), end = Offset(cx, cy + obs.height * 0.7f), strokeWidth = 6f)
            // Torso Target Silhouette
            drawRoundRect(
                color = Color(0xFFD97706),
                topLeft = Offset(cx - obs.width * 0.4f, cy - obs.height * 0.5f),
                size = Size(obs.width * 0.8f, obs.height * 0.8f),
                cornerRadius = CornerRadius(6f, 6f)
            )
            // Center Hit Target Ring
            drawCircle(color = Color.White, radius = 10f, center = Offset(cx, cy - 4f))
            drawCircle(color = ArtilleryRed, radius = 5f, center = Offset(cx, cy - 4f))

            val badge = textMeasurer.measure(
                text = AnnotatedString(obs.dummyDistanceLabel.ifEmpty { "🎯 45mm" }),
                style = TextStyle(color = TacticalAmber, fontWeight = FontWeight.Bold, fontSize = 9.sp)
            )
            drawText(textLayoutResult = badge, topLeft = Offset(cx - 30f, cy - obs.height * 0.5f - 20f))
            drawHealthBar(obs.hp, obs.maxHp, cx, cy - obs.height * 0.5f - 6f, 40f, TacticalAmber)
        }
        "TARGET_DUMMY_HEAVY" -> {
            // Heavy MBT Target Dummy with Sloped 60 deg Armor
            val cx = obs.x
            val cy = obs.y
            drawRoundRect(
                color = Color(0xFF1E293B),
                topLeft = Offset(cx - obs.width * 0.5f, cy - obs.height * 0.4f),
                size = Size(obs.width, obs.height * 0.8f),
                cornerRadius = CornerRadius(8f, 8f)
            )
            // Sloped Heavy Front Plate
            drawRoundRect(
                color = Color(0xFF475569),
                topLeft = Offset(cx - obs.width * 0.5f, cy - obs.height * 0.5f),
                size = Size(obs.width * 0.45f, obs.height * 0.9f),
                cornerRadius = CornerRadius(4f, 4f)
            )
            // Reactive armor bricks
            drawRect(color = Color(0xFF0D9488), topLeft = Offset(cx - obs.width * 0.4f, cy - 10f), size = Size(12f, 8f))
            drawRect(color = Color(0xFF0D9488), topLeft = Offset(cx - obs.width * 0.4f, cy + 2f), size = Size(12f, 8f))

            val badge = textMeasurer.measure(
                text = AnnotatedString(obs.dummyDistanceLabel.ifEmpty { "🛡️ MBT 250mm" }),
                style = TextStyle(color = Color(0xFF34D399), fontWeight = FontWeight.Bold, fontSize = 9.sp)
            )
            drawText(textLayoutResult = badge, topLeft = Offset(cx - 45f, cy - obs.height * 0.5f - 22f))
            drawHealthBar(obs.hp, obs.maxHp, cx, cy - obs.height * 0.5f - 6f, 60f, Color(0xFF10B981))
        }
        "TARGET_DUMMY_MOVING" -> {
            // Moving Rail Dummy with Wheels and Warning Lights
            val cx = obs.x
            val cy = obs.y
            // Rail track underneath
            drawLine(color = Color(0xFF475569), start = Offset(obs.moveRangeMinX, cy + obs.height * 0.45f), end = Offset(obs.moveRangeMaxX, cy + obs.height * 0.45f), strokeWidth = 4f)
            // Rail Cart
            drawRoundRect(
                color = Color(0xFF0284C7),
                topLeft = Offset(cx - obs.width * 0.5f, cy - obs.height * 0.4f),
                size = Size(obs.width, obs.height * 0.7f),
                cornerRadius = CornerRadius(6f, 6f)
            )
            // Wheels
            drawCircle(color = Color(0xFF0F172A), radius = 6f, center = Offset(cx - obs.width * 0.3f, cy + obs.height * 0.35f))
            drawCircle(color = Color(0xFF0F172A), radius = 6f, center = Offset(cx + obs.width * 0.3f, cy + obs.height * 0.35f))
            // Flashing beacon light
            drawCircle(color = Color(0xFFF59E0B), radius = 4f, center = Offset(cx, cy - obs.height * 0.45f))

            val badge = textMeasurer.measure(
                text = AnnotatedString(obs.dummyDistanceLabel.ifEmpty { "🏎️ MOVING 90mm" }),
                style = TextStyle(color = Color(0xFF38BDF8), fontWeight = FontWeight.Bold, fontSize = 9.sp)
            )
            drawText(textLayoutResult = badge, topLeft = Offset(cx - 40f, cy - obs.height * 0.5f - 22f))
            drawHealthBar(obs.hp, obs.maxHp, cx, cy - obs.height * 0.5f - 6f, 50f, Color(0xFF0284C7))
        }
        "TARGET_DUMMY_BULLSEYE" -> {
            // Concentric Precision Target Ring Board
            val cx = obs.x
            val cy = obs.y
            // Target Post
            drawLine(color = Color(0xFF78716C), start = Offset(cx, cy), end = Offset(cx, cy + obs.height * 0.6f), strokeWidth = 5f)
            // Concentric Rings
            val r = obs.width * 0.45f
            drawCircle(color = Color.White, radius = r, center = Offset(cx, cy - 5f))
            drawCircle(color = Color(0xFF0F172A), radius = r * 0.8f, center = Offset(cx, cy - 5f))
            drawCircle(color = Color(0xFF38BDF8), radius = r * 0.6f, center = Offset(cx, cy - 5f))
            drawCircle(color = ArtilleryRed, radius = r * 0.4f, center = Offset(cx, cy - 5f))
            drawCircle(color = Color(0xFFFBBF24), radius = r * 0.2f, center = Offset(cx, cy - 5f))

            val badge = textMeasurer.measure(
                text = AnnotatedString(obs.dummyDistanceLabel.ifEmpty { "🎯 BULLSEYE 20mm" }),
                style = TextStyle(color = Color(0xFFFBBF24), fontWeight = FontWeight.Bold, fontSize = 9.sp)
            )
            drawText(textLayoutResult = badge, topLeft = Offset(cx - 35f, cy - obs.height * 0.5f - 22f))
            drawHealthBar(obs.hp, obs.maxHp, cx, cy - obs.height * 0.5f - 6f, 45f, Color(0xFFFBBF24))
        }
        "TARGET_DUMMY_SUPER" -> {
            // Super Titan Fortress Armor Dummy
            val cx = obs.x
            val cy = obs.y
            drawRoundRect(
                color = Color(0xFF312E81),
                topLeft = Offset(cx - obs.width * 0.5f, cy - obs.height * 0.5f),
                size = Size(obs.width, obs.height),
                cornerRadius = CornerRadius(10f, 10f)
            )
            // Gold Trim Heavy Plates
            drawRoundRect(
                color = Color(0xFFD97706),
                topLeft = Offset(cx - obs.width * 0.45f, cy - obs.height * 0.45f),
                size = Size(obs.width * 0.9f, obs.height * 0.9f),
                style = Stroke(3f),
                cornerRadius = CornerRadius(8f, 8f)
            )
            // Energy Shield Core Glow
            drawCircle(color = RadarCyan.copy(alpha = 0.5f), radius = 18f, center = Offset(cx, cy))
            drawCircle(color = Color.White, radius = 8f, center = Offset(cx, cy))

            val badge = textMeasurer.measure(
                text = AnnotatedString(obs.dummyDistanceLabel.ifEmpty { "👑 TITAN DUMMY 380mm" }),
                style = TextStyle(color = Color(0xFFFBBF24), fontWeight = FontWeight.Bold, fontSize = 10.sp)
            )
            drawText(textLayoutResult = badge, topLeft = Offset(cx - 55f, cy - obs.height * 0.5f - 24f))
            drawHealthBar(obs.hp, obs.maxHp, cx, cy - obs.height * 0.5f - 6f, 80f, Color(0xFFA855F7))
        }
        "ENEMY_TANK" -> {
            drawRoundRect(
                color = Color(0xFF991B1B),
                topLeft = Offset(obs.x - obs.width * 0.5f, obs.y - obs.height * 0.5f),
                size = Size(obs.width, obs.height),
                cornerRadius = CornerRadius(6f, 6f)
            )
            // Cannon pointing left towards player
            drawRect(
                color = Color(0xFF450A0A),
                topLeft = Offset(obs.x - obs.width * 0.8f, obs.y - 4f),
                size = Size(obs.width * 0.4f, 8f)
            )
            // HP Bar
            val hpPct = (obs.hp / obs.maxHp).coerceIn(0f, 1f)
            drawRect(
                color = Color.Black,
                topLeft = Offset(obs.x - 20f, obs.y - obs.height * 0.5f - 12f),
                size = Size(40f, 5f)
            )
            drawRect(
                color = CamoGreenPrimary,
                topLeft = Offset(obs.x - 20f, obs.y - obs.height * 0.5f - 12f),
                size = Size(40f * hpPct, 5f)
            )
        }
        "BOSS_TANK" -> {
            // Giant Fortress Boss
            drawRoundRect(
                color = Color(0xFF581C87),
                topLeft = Offset(obs.x - obs.width * 0.5f, obs.y - obs.height * 0.5f),
                size = Size(obs.width, obs.height),
                cornerRadius = CornerRadius(12f, 12f)
            )
            // 3 Heavy Turrets
            drawRect(
                color = Color(0xFF3B0764),
                topLeft = Offset(obs.x - obs.width * 0.65f, obs.y - 20f),
                size = Size(obs.width * 0.4f, 12f)
            )
            drawRect(
                color = Color(0xFF3B0764),
                topLeft = Offset(obs.x - obs.width * 0.65f, obs.y + 10f),
                size = Size(obs.width * 0.4f, 12f)
            )
            // Boss HP Bar
            val hpPct = (obs.hp / obs.maxHp).coerceIn(0f, 1f)
            drawRect(
                color = Color.Black,
                topLeft = Offset(obs.x - 50f, obs.y - obs.height * 0.5f - 20f),
                size = Size(100f, 10f)
            )
            drawRect(
                color = ArtilleryRed,
                topLeft = Offset(obs.x - 50f, obs.y - obs.height * 0.5f - 20f),
                size = Size(100f * hpPct, 10f)
            )
            val bossLayout = textMeasurer.measure(
                text = AnnotatedString("👑 BOSS: MEGA TITAN TANK"),
                style = TextStyle(color = TacticalAmber, fontWeight = FontWeight.Bold, fontSize = 10.sp)
            )
            drawText(
                textLayoutResult = bossLayout,
                topLeft = Offset(obs.x - 60f, obs.y - obs.height * 0.5f - 38f)
            )
        }
    }
}

private fun DrawScope.drawPlayerTank(state: PhysicsState) {
    val cosA = cos(state.angle)
    val sinA = sin(state.angle)
    val blockSize = TankPhysicsEngine.BLOCK_SIZE

    var sumWeight = 0f
    var sumRelX = 0f
    var sumRelY = 0f
    state.activeBlocks.forEach { b ->
        val w = b.partType.weight
        sumWeight += w
        sumRelX += b.gridX * blockSize * w
        sumRelY += b.gridY * blockSize * w
    }
    val comRelX = if (sumWeight > 0f) sumRelX / sumWeight else 0f
    val comRelY = if (sumWeight > 0f) sumRelY / sumWeight else 0f

    rotate(degrees = (state.angle * 180f / PI).toFloat(), pivot = Offset(state.posX, state.posY)) {
        // Draw each block in the active vehicle graph
        state.activeBlocks.forEach { block ->
            val localX = block.gridX * blockSize - comRelX
            val localY = -(block.gridY * blockSize - comRelY) // Invert Y for canvas orientation
            val px = state.posX + localX
            val py = state.posY + localY

            val half = blockSize * 0.45f
            when (block.partType.category) {
                PartCategory.CORE -> {
                    drawRoundRect(
                        color = Color(0xFFF59E0B),
                        topLeft = Offset(px - half, py - half),
                        size = Size(half * 2, half * 2),
                        cornerRadius = CornerRadius(6f, 6f)
                    )
                    drawCircle(
                        color = Color(0xFFFEF3C7),
                        radius = half * 0.45f,
                        center = Offset(px, py)
                    )
                }
                PartCategory.CHASSIS -> {
                    drawRoundRect(
                        color = block.partType.color,
                        topLeft = Offset(px - half, py - half),
                        size = Size(half * 2, half * 2),
                        cornerRadius = CornerRadius(4f, 4f)
                    )
                    drawRoundRect(
                        color = Color.White.copy(alpha = 0.2f),
                        topLeft = Offset(px - half + 2f, py - half + 2f),
                        size = Size(half * 2 - 4f, half * 2 - 4f),
                        style = Stroke(1.5f),
                        cornerRadius = CornerRadius(3f, 3f)
                    )
                }
                PartCategory.WHEEL -> {
                    val wheelR = half * 0.95f
                    drawCircle(
                        color = Color(0xFF0F172A),
                        radius = wheelR,
                        center = Offset(px, py)
                    )
                    drawCircle(
                        color = Color(0xFF475569),
                        radius = wheelR * 0.6f,
                        center = Offset(px, py)
                    )
                    drawCircle(
                        color = CamoGreenPrimary,
                        radius = wheelR * 0.2f,
                        center = Offset(px, py)
                    )
                }
                PartCategory.WEAPON -> {
                    drawRoundRect(
                        color = Color(0xFF334155),
                        topLeft = Offset(px - half * 0.8f, py - half * 0.8f),
                        size = Size(half * 1.6f, half * 1.6f),
                        cornerRadius = CornerRadius(4f, 4f)
                    )
                    // Barrel pointing forward with gun elevation angle
                    rotate(degrees = -state.aimElevationDeg, pivot = Offset(px, py)) {
                        drawRect(
                            color = block.partType.color,
                            topLeft = Offset(px, py - half * 0.3f),
                            size = Size(half * 2.2f, half * 0.6f)
                        )
                        // Muzzle Brake
                        drawRect(
                            color = Color(0xFF0F172A),
                            topLeft = Offset(px + half * 2.0f, py - half * 0.45f),
                            size = Size(half * 0.35f, half * 0.9f)
                        )
                    }
                }
                PartCategory.BOOSTER -> {
                    drawRoundRect(
                        color = block.partType.color,
                        topLeft = Offset(px - half * 0.8f, py - half * 0.8f),
                        size = Size(half * 1.6f, half * 1.6f),
                        cornerRadius = CornerRadius(6f, 6f)
                    )
                }
            }
        }

        // Forcefield Barrier Bubble if active
        if (state.shieldActiveRemaining > 0f) {
            drawCircle(
                color = RadarCyan.copy(alpha = 0.35f),
                radius = blockSize * 2.8f,
                center = Offset(state.posX, state.posY)
            )
            drawCircle(
                color = Color.White.copy(alpha = 0.8f),
                radius = blockSize * 2.8f,
                center = Offset(state.posX, state.posY),
                style = Stroke(width = 3f)
            )
        }
    }
}

private fun DrawScope.drawBallisticAimTrajectory(
    state: PhysicsState,
    stage: StageLevel,
    textMeasurer: TextMeasurer
) {
    val totalAimRad = state.angle - (state.aimElevationDeg * (PI.toFloat() / 180f))
    val cosAim = cos(totalAimRad)
    val sinAim = sin(totalAimRad)

    val muzzleX = state.posX + cos(state.angle) * 35f
    val muzzleY = state.posY + sin(state.angle) * 35f - 10f

    // Calculate Trajectory Path (simulating gravity drop for 25 points)
    val muzzleSpeed = 650f
    var currX = muzzleX
    var currY = muzzleY
    var currVx = cosAim * muzzleSpeed
    var currVy = sinAim * muzzleSpeed
    val dtStep = 0.05f

    for (i in 0 until 24) {
        val nextX = currX + currVx * dtStep
        val nextVy = currVy + TankPhysicsEngine.GRAVITY * dtStep
        val nextY = currY + currVy * dtStep

        val isTargetInRange = (i % 2 == 0)
        if (isTargetInRange) {
            drawLine(
                color = RadarCyan.copy(alpha = 0.85f - (i * 0.03f)),
                start = Offset(currX, currY),
                end = Offset(nextX, nextY),
                strokeWidth = 2.5f
            )
        }

        currX = nextX
        currY = nextY
        currVy = nextVy

        if (currY >= TankPhysicsEngine().getTerrainHeight(currX, stage)) {
            // Impact point marker on ground / target
            drawCircle(
                color = TacticalAmber,
                radius = 5f,
                center = Offset(currX, currY)
            )
            break
        }
    }

    // Laser Rangefinder Target Lock Crosshair
    state.testRangeStats.targetedDummyDistanceM?.let { distM ->
        val targetObs = state.obstacles.find { !it.isDestroyed && it.x > state.posX }
        if (targetObs != null) {
            // Tactical targeting square around dummy
            drawRoundRect(
                color = RadarCyan.copy(alpha = 0.8f),
                topLeft = Offset(targetObs.x - targetObs.width * 0.6f, targetObs.y - targetObs.height * 0.6f),
                size = Size(targetObs.width * 1.2f, targetObs.height * 1.2f),
                style = Stroke(width = 1.5f),
                cornerRadius = CornerRadius(4f, 4f)
            )

            val tagText = "🎯 LOCKED [${distM.toInt()}m] ${targetObs.armorThicknessMm.toInt()}mm"
            val textLayout = textMeasurer.measure(
                text = AnnotatedString(tagText),
                style = TextStyle(color = RadarCyan, fontWeight = FontWeight.Bold, fontSize = 9.sp)
            )
            drawText(
                textLayoutResult = textLayout,
                topLeft = Offset(targetObs.x - 45f, targetObs.y + targetObs.height * 0.6f + 4f)
            )
        }
    }
}

private fun DrawScope.drawHealthBar(
    hp: Float,
    maxHp: Float,
    x: Float,
    y: Float,
    width: Float,
    barColor: Color
) {
    val hpPct = (hp / maxHp).coerceIn(0f, 1f)
    drawRoundRect(
        color = Color(0xFF0F172A),
        topLeft = Offset(x - width * 0.5f, y),
        size = Size(width, 4f),
        cornerRadius = CornerRadius(2f, 2f)
    )
    drawRoundRect(
        color = barColor,
        topLeft = Offset(x - width * 0.5f, y),
        size = Size(width * hpPct, 4f),
        cornerRadius = CornerRadius(2f, 2f)
    )
}

private fun DrawScope.drawDebrisModule(debris: DebrisPiece) {
    val blockSize = TankPhysicsEngine.BLOCK_SIZE
    rotate(degrees = (debris.angle * 180f / PI).toFloat(), pivot = Offset(debris.x, debris.y)) {
        if (debris.isGunBarrel) {
            // Render detached snapped gun barrel tumbling in air!
            val barrelLen = 38f
            val barrelThick = 12f
            drawRoundRect(
                color = Color(0xFF334155),
                topLeft = Offset(debris.x - barrelLen * 0.5f, debris.y - barrelThick * 0.5f),
                size = Size(barrelLen, barrelThick),
                cornerRadius = CornerRadius(3f, 3f)
            )
            // Broken jagged edge in red/orange glow
            drawCircle(
                color = ArtilleryRed,
                radius = 6f,
                center = Offset(debris.x - barrelLen * 0.5f, debris.y)
            )
            drawCircle(
                color = TacticalAmber,
                radius = 3f,
                center = Offset(debris.x - barrelLen * 0.5f, debris.y)
            )
        } else {
            debris.blocks.forEach { block ->
                val px = debris.x + block.gridX * (blockSize * 0.8f)
                val py = debris.y - block.gridY * (blockSize * 0.8f)
                val half = blockSize * 0.35f

                drawRoundRect(
                    color = block.partType.color.copy(alpha = 0.85f),
                    topLeft = Offset(px - half, py - half),
                    size = Size(half * 2, half * 2),
                    cornerRadius = CornerRadius(4f, 4f)
                )
            }
        }
    }
}
