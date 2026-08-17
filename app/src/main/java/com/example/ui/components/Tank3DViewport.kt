package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CenterFocusStrong
import androidx.compose.material.icons.filled.ElectricBolt
import androidx.compose.material.icons.filled.Engineering
import androidx.compose.material.icons.filled.GridOn
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.LocalGasStation
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.RotateRight
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.Whatshot
import androidx.compose.material.icons.filled.ZoomIn
import androidx.compose.material.icons.filled.ZoomOut
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.EngineeringComponentType
import com.example.model.SteelPlate3D
import com.example.physics.Math3D
import com.example.physics.Poly3D
import com.example.physics.Vec3
import com.example.ui.theme.ArtilleryRed
import com.example.ui.theme.CamoBorder
import com.example.ui.theme.CamoDark
import com.example.ui.theme.CamoGreenPrimary
import com.example.ui.theme.CamoSurface
import com.example.ui.theme.RadarCyan
import com.example.ui.theme.TacticalAmber

@Composable
fun Tank3DViewport(
    plates: List<SteelPlate3D>,
    selectedPlateId: String?,
    onSelectPlate: (String) -> Unit,
    centerOfMass: Vec3 = Vec3(0f, 0.6f, 0f),
    isNerdEngineerMode: Boolean = false,
    onToggleNerdEngineerMode: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    var cameraYaw by remember { mutableFloatStateOf(35f) }
    var cameraPitch by remember { mutableFloatStateOf(20f) }
    var cameraDist by remember { mutableFloatStateOf(4.8f) }
    var autoRotate by remember { mutableStateOf(false) }
    var showWireframe by remember { mutableStateOf(false) }
    var showCoM by remember { mutableStateOf(true) }

    val infiniteTransition = rememberInfiniteTransition(label = "3d_turntable")
    val animatedYaw by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(12000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "turntable_angle"
    )

    val currentYaw = if (autoRotate) animatedYaw else cameraYaw

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(
                Brush.radialGradient(
                    colors = if (isNerdEngineerMode) {
                        listOf(Color(0xFF0F2B3B), Color(0xFF040A14))
                    } else {
                        listOf(Color(0xFF1E293B), Color(0xFF090D16))
                    },
                    center = Offset(400f, 300f),
                    radius = 800f
                )
            )
            .pointerInput(autoRotate) {
                detectDragGestures { change, dragAmount ->
                    change.consume()
                    if (!autoRotate) {
                        cameraYaw = (cameraYaw + dragAmount.x * 0.45f) % 360f
                        cameraPitch = (cameraPitch - dragAmount.y * 0.35f).coerceIn(-60f, 80f)
                    }
                }
            }
    ) {
        // 3D Canvas
        Canvas(modifier = Modifier.fillMaxSize().testTag("canvas_3d_viewport")) {
            val screenW = size.width
            val screenH = size.height
            val target = Vec3(0f, 0.7f, 0f)

            // 1. Draw 3D Ground Grid Platform & Measurement Rings
            draw3DPlatform(currentYaw, cameraPitch, cameraDist, target, screenW, screenH, isNerdEngineerMode)

            // 2. Build and Render 3D Geometry
            val meshList = mutableListOf<Poly3D>()

            // Build Tank Hull and Plates with internal components in Nerd Mode
            val platesWithSelection = plates.map { p ->
                p.copy(isSelected = (p.id == selectedPlateId))
            }
            meshList.addAll(Math3D.createTankHullMesh(platesWithSelection, isNerdEngineerMode = isNerdEngineerMode))

            Math3D.renderPolygons(
                drawScope = this,
                polygons = meshList,
                cameraYaw = currentYaw,
                cameraPitch = cameraPitch,
                cameraDist = cameraDist,
                target = target,
                screenW = screenW,
                screenH = screenH,
                scale = 130f,
                wireframeMode = showWireframe,
                isNerdEngineerMode = isNerdEngineerMode
            )

            // 3. Draw Center of Mass (CoM) marker
            if (showCoM) {
                val (comPt, comDepth) = Math3D.projectToScreen(
                    centerOfMass, currentYaw, cameraPitch, cameraDist, target, screenW, screenH, 130f
                )
                if (comDepth > 0.1f) {
                    drawCircle(
                        color = if (isNerdEngineerMode) RadarCyan else TacticalAmber,
                        radius = 8f,
                        center = comPt
                    )
                    drawCircle(
                        color = Color.Black,
                        radius = 8f,
                        center = comPt,
                        style = Stroke(width = 2.5f)
                    )
                    drawLine(
                        color = (if (isNerdEngineerMode) RadarCyan else TacticalAmber).copy(alpha = 0.7f),
                        start = Offset(comPt.x - 14f, comPt.y),
                        end = Offset(comPt.x + 14f, comPt.y),
                        strokeWidth = 2f
                    )
                    drawLine(
                        color = (if (isNerdEngineerMode) RadarCyan else TacticalAmber).copy(alpha = 0.7f),
                        start = Offset(comPt.x, comPt.y - 14f),
                        end = Offset(comPt.x, comPt.y + 14f),
                        strokeWidth = 2f
                    )
                }
            }
        }

        // Overlay Controls (Top & Bottom)
        // Top Badges & Nerd Engineer Mode Toggle
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Left badge
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xFF0F172A).copy(alpha = 0.85f))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Layers,
                        contentDescription = null,
                        tint = if (isNerdEngineerMode) RadarCyan else CamoGreenPrimary,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isNerdEngineerMode) "🔬 โหมดวิศวะ (X-Ray Cutaway)" else "3D Realtime Mesh • ${plates.size} แผ่น",
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                        color = Color.White,
                        fontSize = 11.sp
                    )
                }

                // Right controls: Nerd Mode Toggle & Camera Reset
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    // Dedicated "โหมดวิศวะของเนิร์ด" Toggle Button
                    FilterChip(
                        selected = isNerdEngineerMode,
                        onClick = onToggleNerdEngineerMode,
                        label = {
                            Text(
                                text = if (isNerdEngineerMode) "🛠️ โหมดวิศวะ: เปิด" else "🛠️ โหมดวิศวะของเนิร์ด",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Engineering,
                                contentDescription = null,
                                modifier = Modifier.size(14.dp),
                                tint = if (isNerdEngineerMode) Color.Black else RadarCyan
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = RadarCyan,
                            selectedLabelColor = Color.Black,
                            containerColor = Color(0xFF0F172A).copy(alpha = 0.85f),
                            labelColor = Color.White
                        ),
                        modifier = Modifier.height(30.dp).testTag("btn_toggle_nerd_mode")
                    )

                    // Camera Reset Button
                    IconButton(
                        onClick = {
                            cameraYaw = 35f
                            cameraPitch = 20f
                            cameraDist = 4.8f
                            autoRotate = false
                        },
                        modifier = Modifier
                            .size(30.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF0F172A).copy(alpha = 0.85f))
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Reset Camera",
                            tint = TacticalAmber,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            // If Nerd Mode is Active: Show Component Color Classification Legend!
            AnimatedVisibility(visible = isNerdEngineerMode) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xFF090E17).copy(alpha = 0.92f))
                        .border(1.dp, RadarCyan.copy(alpha = 0.4f), RoundedCornerShape(8.dp))
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Green: Engine
                    LegendItem(color = Math3D.COLOR_ENGINE_MAIN, text = "🟢 เครื่องยนต์ (Engine)")
                    // Red: Ammo
                    LegendItem(color = Math3D.COLOR_AMMO_MAIN, text = "🔴 กระสุน (Ammo)")
                    // Gray: Steel Structure
                    LegendItem(color = Math3D.COLOR_STRUCTURE_LIGHT, text = "🔘 เหล็ก & โครงสร้าง (Steel/Chassis)")
                    // Amber: Fuel/Cooling
                    LegendItem(color = Math3D.COLOR_FUEL_MAIN, text = "🟡 เชื้อเพลิง & หม้อน้ำ (Fuel/Radiator)")
                    // Cyan: Optics/Plasma
                    LegendItem(color = Math3D.COLOR_OPTICS_MAIN, text = "🔵 ไฟฟ้า & พลาสม่า (Optics)")
                }
            }
        }

        // Bottom Controls Bar (Auto-rotate, Wireframe, Zoom)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .padding(8.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(Color(0xFF0F172A).copy(alpha = 0.90f))
                .padding(horizontal = 8.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                // Auto Rotate Button
                FilterChip(
                    selected = autoRotate,
                    onClick = { autoRotate = !autoRotate },
                    label = { Text("หมุน 360°", fontSize = 10.sp) },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.RotateRight,
                            contentDescription = null,
                            modifier = Modifier.size(14.dp)
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = RadarCyan,
                        selectedLabelColor = Color.Black
                    ),
                    modifier = Modifier.height(28.dp).testTag("chip_3d_autorotate")
                )

                // Wireframe Button
                FilterChip(
                    selected = showWireframe,
                    onClick = { showWireframe = !showWireframe },
                    label = { Text("โครงลวด", fontSize = 10.sp) },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.GridOn,
                            contentDescription = null,
                            modifier = Modifier.size(14.dp)
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = CamoGreenPrimary,
                        selectedLabelColor = Color.Black
                    ),
                    modifier = Modifier.height(28.dp).testTag("chip_3d_wireframe")
                )
            }

            // Zoom Controls (+ / -)
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = { cameraDist = (cameraDist + 0.5f).coerceAtMost(8.0f) },
                    modifier = Modifier.size(28.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.ZoomOut,
                        contentDescription = "Zoom Out",
                        tint = Color.LightGray,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Text(
                    text = "${((5.0f / cameraDist) * 100).toInt()}%",
                    color = Color.LightGray,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 4.dp)
                )
                IconButton(
                    onClick = { cameraDist = (cameraDist - 0.5f).coerceAtLeast(2.2f) },
                    modifier = Modifier.size(28.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.ZoomIn,
                        contentDescription = "Zoom In",
                        tint = Color.LightGray,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun LegendItem(color: Color, text: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(9.dp)
                .clip(CircleShape)
                .background(color)
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = text,
            fontSize = 9.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.draw3DPlatform(
    yaw: Float,
    pitch: Float,
    dist: Float,
    target: Vec3,
    screenW: Float,
    screenH: Float,
    isNerdMode: Boolean
) {
    val gridSize = 6
    val spacing = 0.6f
    val half = gridSize * spacing / 2f
    val gridColor = if (isNerdMode) RadarCyan.copy(alpha = 0.35f) else Color(0xFF334155).copy(alpha = 0.4f)
    val ringColor = if (isNerdMode) RadarCyan.copy(alpha = 0.45f) else RadarCyan.copy(alpha = 0.25f)

    // Draw Grid Lines on Y = 0 plane
    for (i in 0..gridSize) {
        val coord = -half + i * spacing
        val p1 = Vec3(coord, 0f, -half)
        val p2 = Vec3(coord, 0f, half)
        val p3 = Vec3(-half, 0f, coord)
        val p4 = Vec3(half, 0f, coord)

        val (s1, d1) = Math3D.projectToScreen(p1, yaw, pitch, dist, target, screenW, screenH, 130f)
        val (s2, d2) = Math3D.projectToScreen(p2, yaw, pitch, dist, target, screenW, screenH, 130f)
        val (s3, d3) = Math3D.projectToScreen(p3, yaw, pitch, dist, target, screenW, screenH, 130f)
        val (s4, d4) = Math3D.projectToScreen(p4, yaw, pitch, dist, target, screenW, screenH, 130f)

        if (d1 > 0.1f && d2 > 0.1f) {
            drawLine(gridColor, s1, s2, strokeWidth = 1f)
        }
        if (d3 > 0.1f && d4 > 0.1f) {
            drawLine(gridColor, s3, s4, strokeWidth = 1f)
        }
    }

    // Tactical measurement circle on ground
    val circleSteps = 24
    val radius = 1.8f
    val pts = mutableListOf<Offset>()
    for (i in 0..circleSteps) {
        val angle = i * (2f * Math.PI.toFloat() / circleSteps)
        val v = Vec3(kotlin.math.cos(angle) * radius, 0f, kotlin.math.sin(angle) * radius)
        val (pt, d) = Math3D.projectToScreen(v, yaw, pitch, dist, target, screenW, screenH, 130f)
        if (d > 0.1f) pts.add(pt)
    }

    for (i in 0 until pts.size - 1) {
        drawLine(
            color = ringColor,
            start = pts[i],
            end = pts[i + 1],
            strokeWidth = 1.5f,
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f))
        )
    }
}
