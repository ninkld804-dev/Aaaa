package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Engineering
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.Obstacle
import com.example.model.Projectile
import com.example.model.StageLevel
import com.example.model.SteelPlate3D
import com.example.physics.Math3D
import com.example.physics.PhysicsState
import com.example.physics.Poly3D
import com.example.physics.Vec3
import com.example.ui.theme.ArtilleryRed
import com.example.ui.theme.CamoGreenPrimary
import com.example.ui.theme.RadarCyan
import com.example.ui.theme.TacticalAmber

@Composable
fun Tank3DSimulationCanvas(
    physicsState: PhysicsState,
    stage: StageLevel,
    plates3D: List<SteelPlate3D>,
    modifier: Modifier = Modifier
) {
    val isNerdMode = physicsState.isNerdEngineerMode

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = if (isNerdMode) {
                        listOf(
                            Color(0xFF041221),
                            Color(0xFF091C30),
                            Color(0xFF020914)
                        )
                    } else {
                        listOf(
                            Color(0xFF0F172A),
                            Color(0xFF1E293B),
                            Color(0xFF0A0F1D)
                        )
                    }
                )
            )
    ) {
        Canvas(modifier = Modifier.fillMaxSize().testTag("canvas_3d_simulation")) {
            val screenW = size.width
            val screenH = size.height

            val tankPosX = physicsState.posX / 50f // Convert to 3D world meters
            val tankPosY = -(physicsState.posY - 400f) / 60f + 0.5f // Convert ground offset
            val tankPos = Vec3(tankPosX, tankPosY.coerceAtLeast(0.3f), 0f)

            // Dynamic 3D Chase Camera
            val cameraDist = 6.5f
            val cameraYaw = 40f
            val cameraPitch = 22f
            val cameraTarget = tankPos

            // 1. Draw 3D Ground Terrain & Distance Grid
            draw3DTerrainGrid(
                cameraYaw = cameraYaw,
                cameraPitch = cameraPitch,
                cameraDist = cameraDist,
                target = cameraTarget,
                tankX = tankPosX,
                stageLengthM = stage.lengthMeters,
                screenW = screenW,
                screenH = screenH,
                isNerdMode = isNerdMode
            )

            // 2. Draw 3D Obstacles & Enemies (Full 3D X-Ray Meshes)
            val obsPolys = mutableListOf<Poly3D>()
            for (obs in physicsState.obstacles) {
                if (!obs.isDestroyed) {
                    obsPolys.addAll(Math3D.create3DObstacleMesh(obs, isNerdEngineerMode = isNerdMode))
                }
            }
            Math3D.renderPolygons(
                drawScope = this,
                polygons = obsPolys,
                cameraYaw = cameraYaw,
                cameraPitch = cameraPitch,
                cameraDist = cameraDist,
                target = cameraTarget,
                screenW = screenW,
                screenH = screenH,
                scale = 140f,
                isNerdEngineerMode = isNerdMode
            )

            // 3. Render 3D Tank Hull and Steel Plates (With Green Engine & Red Ammo)
            val tankPolys = mutableListOf<Poly3D>()
            val tankMesh = Math3D.createTankHullMesh(plates3D, isNerdEngineerMode = isNerdMode)

            val tankAngleDeg = (physicsState.angle * 180f / Math.PI.toFloat())
            for (p in tankMesh) {
                val movedVerts = p.vertices.map { v ->
                    val rotatedZ = v.rotateZ(tankAngleDeg)
                    Vec3(tankPos.x + rotatedZ.x, tankPos.y + rotatedZ.y, tankPos.z + rotatedZ.z)
                }
                tankPolys.add(p.copy(vertices = movedVerts))
            }

            Math3D.renderPolygons(
                drawScope = this,
                polygons = tankPolys,
                cameraYaw = cameraYaw,
                cameraPitch = cameraPitch,
                cameraDist = cameraDist,
                target = cameraTarget,
                screenW = screenW,
                screenH = screenH,
                scale = 140f,
                isNerdEngineerMode = isNerdMode
            )

            // 4. Render Full 3D Projectiles (APFSDS Darts, Heavy Shells, Guided Rockets)
            val projPolys = mutableListOf<Poly3D>()
            for (p in physicsState.projectiles) {
                projPolys.addAll(Math3D.create3DProjectileMesh(p, isNerdEngineerMode = isNerdMode))
            }
            if (projPolys.isNotEmpty()) {
                Math3D.renderPolygons(
                    drawScope = this,
                    polygons = projPolys,
                    cameraYaw = cameraYaw,
                    cameraPitch = cameraPitch,
                    cameraDist = cameraDist,
                    target = cameraTarget,
                    screenW = screenW,
                    screenH = screenH,
                    scale = 140f,
                    isNerdEngineerMode = isNerdMode
                )
            }

            // 5. Draw Finish Line Banner in 3D
            val finishPos = Vec3(stage.lengthMeters, 0.5f, 0f)
            draw3DFinishLine(
                pos = finishPos,
                cameraYaw = cameraYaw,
                cameraPitch = cameraPitch,
                cameraDist = cameraDist,
                target = cameraTarget,
                screenW = screenW,
                screenH = screenH
            )
        }

        // 3D Top Overlay Badge & Nerd Mode Status
        Column(
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color(0xFF0F172A).copy(alpha = 0.85f))
                    .border(1.dp, if (isNerdMode) RadarCyan else Color.Transparent, RoundedCornerShape(8.dp))
                    .padding(horizontal = 10.dp, vertical = 5.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (isNerdMode) {
                        Icon(
                            imageVector = Icons.Default.Engineering,
                            contentDescription = null,
                            tint = RadarCyan,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                    }
                    Text(
                        text = if (isNerdMode) "🔬 โหมดวิศวะของเนิร์ด: 3D X-Ray Simulation" else "มุมมอง 3D เรียลไทม์ (3D Tactical Mesh)",
                        color = if (isNerdMode) RadarCyan else CamoGreenPrimary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // Classification Legend in 3D Drive
            AnimatedVisibility(visible = isNerdMode) {
                Row(
                    modifier = Modifier
                        .padding(top = 4.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(Color(0xFF090E17).copy(alpha = 0.90f))
                        .border(1.dp, RadarCyan.copy(alpha = 0.3f), RoundedCornerShape(6.dp))
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 6.dp, vertical = 3.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    LegendItemDrive(color = Math3D.COLOR_ENGINE_MAIN, text = "🟢 เครื่องยนต์")
                    LegendItemDrive(color = Math3D.COLOR_AMMO_MAIN, text = "🔴 ลูกกระสุน")
                    LegendItemDrive(color = Math3D.COLOR_STRUCTURE_LIGHT, text = "🔘 เหล็ก/โครงสร้าง")
                    LegendItemDrive(color = Math3D.COLOR_FUEL_MAIN, text = "🟡 ท่อหล่อเย็น")
                }
            }
        }
    }
}

@Composable
private fun LegendItemDrive(color: Color, text: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(7.dp)
                .clip(CircleShape)
                .background(color)
        )
        Spacer(modifier = Modifier.width(3.dp))
        Text(
            text = text,
            fontSize = 8.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )
    }
}

private fun DrawScope.draw3DTerrainGrid(
    cameraYaw: Float,
    cameraPitch: Float,
    cameraDist: Float,
    target: Vec3,
    tankX: Float,
    stageLengthM: Float,
    screenW: Float,
    screenH: Float,
    isNerdMode: Boolean
) {
    val startX = (tankX - 15f).coerceAtLeast(0f)
    val endX = (tankX + 25f).coerceAtMost(stageLengthM + 10f)
    val widthZ = 5.0f

    // Longitudinal boundary lines
    listOf(-widthZ, -widthZ / 2f, 0f, widthZ / 2f, widthZ).forEach { zCoord ->
        val p1 = Vec3(startX, 0f, zCoord)
        val p2 = Vec3(endX, 0f, zCoord)
        val (s1, d1) = Math3D.projectToScreen(p1, cameraYaw, cameraPitch, cameraDist, target, screenW, screenH)
        val (s2, d2) = Math3D.projectToScreen(p2, cameraYaw, cameraPitch, cameraDist, target, screenW, screenH)

        if (d1 > 0.1f && d2 > 0.1f) {
            val isCenter = zCoord == 0f
            drawLine(
                color = if (isCenter) RadarCyan.copy(alpha = if (isNerdMode) 0.6f else 0.4f) else Color(0xFF334155).copy(alpha = 0.35f),
                start = s1,
                end = s2,
                strokeWidth = if (isCenter) 2f else 1f
            )
        }
    }

    // Cross section runway lines every 2 meters
    var curX = (startX.toInt() / 2) * 2f
    while (curX <= endX) {
        val p1 = Vec3(curX, 0f, -widthZ)
        val p2 = Vec3(curX, 0f, widthZ)
        val (s1, d1) = Math3D.projectToScreen(p1, cameraYaw, cameraPitch, cameraDist, target, screenW, screenH)
        val (s2, d2) = Math3D.projectToScreen(p2, cameraYaw, cameraPitch, cameraDist, target, screenW, screenH)

        if (d1 > 0.1f && d2 > 0.1f) {
            val isMilestone = (curX.toInt() % 10 == 0)
            drawLine(
                color = if (isMilestone) TacticalAmber.copy(alpha = 0.6f) else Color(0xFF334155).copy(alpha = 0.25f),
                start = s1,
                end = s2,
                strokeWidth = if (isMilestone) 2.5f else 1f
            )
        }
        curX += 2f
    }
}

private fun DrawScope.draw3DFinishLine(
    pos: Vec3,
    cameraYaw: Float,
    cameraPitch: Float,
    cameraDist: Float,
    target: Vec3,
    screenW: Float,
    screenH: Float
) {
    val leftPole = Vec3(pos.x, 2.5f, -2.5f)
    val rightPole = Vec3(pos.x, 2.5f, 2.5f)
    val groundLeft = Vec3(pos.x, 0f, -2.5f)
    val groundRight = Vec3(pos.x, 0f, 2.5f)

    val (sL, dL) = Math3D.projectToScreen(leftPole, cameraYaw, cameraPitch, cameraDist, target, screenW, screenH)
    val (sR, dR) = Math3D.projectToScreen(rightPole, cameraYaw, cameraPitch, cameraDist, target, screenW, screenH)
    val (gL, gdL) = Math3D.projectToScreen(groundLeft, cameraYaw, cameraPitch, cameraDist, target, screenW, screenH)
    val (gR, gdR) = Math3D.projectToScreen(groundRight, cameraYaw, cameraPitch, cameraDist, target, screenW, screenH)

    if (dL > 0.1f && dR > 0.1f) {
        drawLine(CamoGreenPrimary, gL, sL, strokeWidth = 4f)
        drawLine(CamoGreenPrimary, gR, sR, strokeWidth = 4f)
        drawLine(Color(0xFFFBBF24), sL, sR, strokeWidth = 6f)
    }
}
