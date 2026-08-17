package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.local.entities.BaseBuildingEntity
import com.example.model.TapFloatingText
import com.example.ui.theme.ArtilleryRed
import com.example.ui.theme.CamoBorder
import com.example.ui.theme.CamoDark
import com.example.ui.theme.CamoGreenPrimary
import com.example.ui.theme.CamoSurface
import com.example.ui.theme.CamoSurfaceVariant
import com.example.ui.theme.RadarCyan
import com.example.ui.theme.TacticalAmber
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun BaseOverviewCanvas(
    buildings: List<BaseBuildingEntity>,
    floatingTexts: List<TapFloatingText>,
    comboCount: Int,
    onTapCommand: () -> Unit,
    onBuildingSelected: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "baseAnim")

    // Radar rotation
    val radarAngle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(4000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "radarSweep"
    )

    // Helicopter rotor
    val rotorAngle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(300, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "rotorSpin"
    )

    // Tank patrol offset
    val tankPatrolX by infiniteTransition.animateFloat(
        initialValue = 0.1f,
        targetValue = 0.85f,
        animationSpec = infiniteRepeatable(
            animation = tween(12000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "tankPatrol"
    )

    // Soldier march phase
    val marchPhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "marchPhase"
    )

    Card(
        modifier = modifier
            .fillMaxWidth()
            .height(230.dp)
            .clip(RoundedCornerShape(16.dp))
            .border(1.5.dp, CamoBorder, RoundedCornerShape(16.dp))
            .testTag("base_overview_canvas"),
        colors = CardDefaults.cardColors(containerColor = CamoDark)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            // Background Image Banner
            Image(
                painter = painterResource(id = R.drawable.military_base_banner_1786803347577),
                contentDescription = "Base Art Banner",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(16.dp)),
                alpha = 0.35f
            )

            // Animated Tactical Overlay Canvas
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(Unit) {
                        detectTapGestures {
                            onTapCommand()
                        }
                    }
            ) {
                drawTacticalGrid()
                drawRadarStation(radarAngle)
                drawHelipadAndChopper(rotorAngle)
                drawTankPatrol(tankPatrolX)
                drawSoldierPlatoon(marchPhase)
                drawDefenseTurrets()
            }

            // Floating Numbers Layer
            floatingTexts.forEach { ft ->
                Box(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(start = ft.xOffset.dp, top = ft.yOffset.dp)
                ) {
                    Text(
                        text = ft.text,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = if (ft.isCrit) 20.sp else 16.sp
                        ),
                        color = if (ft.isCrit) TacticalAmber else CamoGreenPrimary
                    )
                }
            }

            // Top Status HUD Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(CamoSurface.copy(alpha = 0.85f))
                        .border(0.8.dp, CamoGreenPrimary.copy(alpha = 0.5f), RoundedCornerShape(6.dp))
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(CamoGreenPrimary)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "ฐานทัพอยู่ในภาวะเตรียมพร้อมรบ (DEFCON 1)",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                            color = CamoGreenPrimary
                        )
                    }
                }

                if (comboCount > 1) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(TacticalAmber.copy(alpha = 0.9f))
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    ) {
                        Text(
                            text = "COMBO ${comboCount}X!",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.sp,
                                color = Color.Black
                            )
                        )
                    }
                }
            }

            // Bottom Tap Prompt Bar
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            listOf(Color.Transparent, CamoDark.copy(alpha = 0.95f))
                        )
                    )
                    .padding(horizontal = 12.dp, vertical = 8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.TouchApp,
                            contentDescription = "Tap",
                            tint = TacticalAmber,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "แตะที่ฐานทัพเพื่อระดมทุนฉุกเฉิน",
                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                            color = Color.White
                        )
                    }

                    Button(
                        onClick = onTapCommand,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = TacticalAmber,
                            contentColor = Color.Black
                        ),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .height(30.dp)
                            .testTag("tap_command_strike_btn")
                    ) {
                        Icon(Icons.Default.Bolt, contentDescription = "Order", modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(3.dp))
                        Text(
                            text = "สั่งการด่วน!",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, fontSize = 11.sp)
                        )
                    }
                }
            }
        }
    }
}

// Canvas Drawings for Base Simulation
private fun DrawScope.drawTacticalGrid() {
    val step = 40.dp.toPx()
    val lineColor = CamoBorder.copy(alpha = 0.3f)
    var x = 0f
    while (x < size.width) {
        drawLine(lineColor, Offset(x, 0f), Offset(x, size.height), strokeWidth = 0.5f)
        x += step
    }
    var y = 0f
    while (y < size.height) {
        drawLine(lineColor, Offset(0f, y), Offset(size.width, y), strokeWidth = 0.5f)
        y += step
    }
}

private fun DrawScope.drawRadarStation(angle: Float) {
    val center = Offset(size.width * 0.82f, size.height * 0.35f)
    val radius = 32.dp.toPx()

    // Radar dish circles
    drawCircle(
        color = CamoSurfaceVariant.copy(alpha = 0.8f),
        radius = radius,
        center = center
    )
    drawCircle(
        color = RadarCyan.copy(alpha = 0.4f),
        radius = radius,
        center = center,
        style = Stroke(width = 1.5.dp.toPx())
    )
    drawCircle(
        color = RadarCyan.copy(alpha = 0.25f),
        radius = radius * 0.6f,
        center = center,
        style = Stroke(width = 1.dp.toPx())
    )

    // Radar sweep line
    val rad = Math.toRadians(angle.toDouble())
    val sweepEnd = Offset(
        x = center.x + (radius * cos(rad)).toFloat(),
        y = center.y + (radius * sin(rad)).toFloat()
    )
    drawLine(
        color = RadarCyan,
        start = center,
        end = sweepEnd,
        strokeWidth = 2.dp.toPx()
    )

    // Blip ping
    drawCircle(
        color = ArtilleryRed,
        radius = 3.dp.toPx(),
        center = Offset(center.x - 12.dp.toPx(), center.y + 10.dp.toPx())
    )
}

private fun DrawScope.drawHelipadAndChopper(rotorAngle: Float) {
    val center = Offset(size.width * 0.20f, size.height * 0.40f)
    val padRadius = 24.dp.toPx()

    // Helipad "H"
    drawCircle(
        color = Color(0xFF222B24),
        radius = padRadius,
        center = center
    )
    drawCircle(
        color = TacticalAmber.copy(alpha = 0.6f),
        radius = padRadius,
        center = center,
        style = Stroke(width = 2.dp.toPx())
    )

    // Helicopter body
    drawOval(
        color = Color(0xFF3B483E),
        topLeft = Offset(center.x - 10.dp.toPx(), center.y - 6.dp.toPx()),
        size = Size(20.dp.toPx(), 12.dp.toPx())
    )
    // Tail
    drawLine(
        color = Color(0xFF3B483E),
        start = center,
        end = Offset(center.x - 18.dp.toPx(), center.y),
        strokeWidth = 3.dp.toPx()
    )

    // Spinning Rotor Blades
    val rotorRad = Math.toRadians(rotorAngle.toDouble())
    val rLen = 22.dp.toPx()
    val dx = (rLen * cos(rotorRad)).toFloat()
    val dy = (rLen * sin(rotorRad)).toFloat()

    drawLine(
        color = Color.White.copy(alpha = 0.8f),
        start = Offset(center.x - dx, center.y - dy),
        end = Offset(center.x + dx, center.y + dy),
        strokeWidth = 2.dp.toPx()
    )
    drawLine(
        color = Color.White.copy(alpha = 0.8f),
        start = Offset(center.x - dy, center.y + dx),
        end = Offset(center.x + dy, center.y - dx),
        strokeWidth = 2.dp.toPx()
    )
}

private fun DrawScope.drawTankPatrol(fraction: Float) {
    val startX = size.width * fraction
    val posY = size.height * 0.70f

    // Tank Body
    val tankWidth = 32.dp.toPx()
    val tankHeight = 16.dp.toPx()

    // Treads
    drawRoundRect(
        color = Color(0xFF1E281F),
        topLeft = Offset(startX - tankWidth / 2, posY - 2.dp.toPx()),
        size = Size(tankWidth, tankHeight),
        cornerRadius = androidx.compose.ui.geometry.CornerRadius(4.dp.toPx())
    )

    // Turret
    drawCircle(
        color = Color(0xFF2E4433),
        radius = 7.dp.toPx(),
        center = Offset(startX, posY + tankHeight / 2 - 2.dp.toPx())
    )

    // Cannon Barrel
    drawLine(
        color = Color(0xFF1A261C),
        start = Offset(startX, posY + tankHeight / 2 - 2.dp.toPx()),
        end = Offset(startX + 16.dp.toPx(), posY + tankHeight / 2 - 2.dp.toPx()),
        strokeWidth = 3.dp.toPx()
    )
}

private fun DrawScope.drawSoldierPlatoon(phase: Float) {
    val baseY = size.height * 0.82f
    val startX = size.width * 0.45f
    val soldierCount = 4

    for (i in 0 until soldierCount) {
        val sx = startX + (i * 18.dp.toPx())
        val bob = (sin((phase + i * 0.25) * Math.PI * 2) * 2.dp.toPx()).toFloat()

        // Soldier Head
        drawCircle(
            color = CamoGreenPrimary,
            radius = 3.dp.toPx(),
            center = Offset(sx, baseY + bob - 6.dp.toPx())
        )
        // Soldier Body
        drawLine(
            color = Color(0xFF385E3E),
            start = Offset(sx, baseY + bob - 3.dp.toPx()),
            end = Offset(sx, baseY + bob + 5.dp.toPx()),
            strokeWidth = 2.5.dp.toPx()
        )
        // Rifle
        drawLine(
            color = Color(0xFF1A1A1A),
            start = Offset(sx - 2.dp.toPx(), baseY + bob),
            end = Offset(sx + 6.dp.toPx(), baseY + bob - 2.dp.toPx()),
            strokeWidth = 1.5.dp.toPx()
        )
    }
}

private fun DrawScope.drawDefenseTurrets() {
    val turret1 = Offset(size.width * 0.08f, size.height * 0.72f)
    drawCircle(color = Color(0xFF2E3E31), radius = 8.dp.toPx(), center = turret1)
    drawLine(color = TacticalAmber, start = turret1, end = Offset(turret1.x + 10.dp.toPx(), turret1.y - 6.dp.toPx()), strokeWidth = 2.dp.toPx())
}
