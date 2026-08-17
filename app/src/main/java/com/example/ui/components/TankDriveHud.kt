package com.example.ui.components

import android.view.MotionEvent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.filled.Adjust
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CrisisAlert
import androidx.compose.material.icons.filled.ElectricBolt
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.GpsFixed
import androidx.compose.material.icons.filled.GridOn
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.LocalGasStation
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.RocketLaunch
import androidx.compose.material.icons.filled.Scale
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Terrain
import androidx.compose.material.icons.filled.TrackChanges
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.Whatshot
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInteropFilter
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.RenderViewMode
import com.example.model.StageLevel
import com.example.physics.PhysicsState
import com.example.ui.theme.ArtilleryRed
import com.example.ui.theme.CamoBorder
import com.example.ui.theme.CamoDark
import com.example.ui.theme.CamoGreenPrimary
import com.example.ui.theme.CamoSurface
import com.example.ui.theme.RadarCyan
import com.example.ui.theme.TacticalAmber
import kotlin.math.abs
import kotlin.math.sqrt

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun TankDriveHud(
    physicsState: PhysicsState,
    stage: StageLevel,
    renderViewMode: RenderViewMode,
    onToggleRenderViewMode: () -> Unit,
    onToggleNerdEngineerMode: () -> Unit = {},
    onSetThrottle: (Float) -> Unit,
    onSetTilt: (Float) -> Unit,
    onSetNitro: (Boolean) -> Unit,
    onFireCannon: () -> Unit,
    onFireRockets: () -> Unit,
    onActivateShield: () -> Unit,
    onSetGunElevation: (Float) -> Unit = {},
    onAdjustGunElevation: (Float) -> Unit = {},
    onRespawnDummies: () -> Unit = {},
    onResetBenchmarkStats: () -> Unit = {},
    onToggleCppPhysics: () -> Unit = {},
    onRestartDrive: () -> Unit,
    onReturnToWorkshop: () -> Unit,
    showVictoryDialog: Boolean,
    showDefeatDialog: Boolean
) {
    val speedKmh = (sqrt(physicsState.vx * physicsState.vx + physicsState.vy * physicsState.vy) * 0.15f).toInt()
    val isBrokenInHalf = physicsState.isSplitInHalf
    val isControllable = physicsState.isControllable
    val isIncapacitated = physicsState.isIncapacitated

    Box(modifier = Modifier.fillMaxSize()) {

        // 1. TOP HUD (Stage Progress, Speed, Nitro & Quick Action buttons)
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 6.dp)
                .align(Alignment.TopCenter),
            colors = CardDefaults.cardColors(containerColor = CamoDark.copy(alpha = 0.90f)),
            shape = RoundedCornerShape(12.dp)
        ) {
            Column(modifier = Modifier.padding(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = stage.titleTh,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = Color.White
                        )
                        Text(
                            text = "ระยะทาง: ${physicsState.currentDistanceMeters.toInt()}m / ${stage.lengthMeters.toInt()}m | ความเร็ว: $speedKmh km/h",
                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                            color = TacticalAmber
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        // C++ Physics Solver Button
                        Button(
                            onClick = onToggleCppPhysics,
                            modifier = Modifier.height(34.dp).testTag("btn_toggle_cpp_solver"),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (physicsState.useCppPrecisionSolver) RadarCyan else CamoSurface
                            ),
                            contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 7.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.ElectricBolt,
                                contentDescription = null,
                                tint = if (physicsState.useCppPrecisionSolver) Color.Black else RadarCyan,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(3.dp))
                            Text(
                                text = if (physicsState.useCppPrecisionSolver) "⚡ C++ RK4" else "Euler",
                                color = if (physicsState.useCppPrecisionSolver) Color.Black else Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.5.sp
                            )
                        }

                        // Nerd Mode Toggle Button
                        Button(
                            onClick = onToggleNerdEngineerMode,
                            modifier = Modifier.height(34.dp).testTag("btn_drive_nerd_mode"),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (physicsState.isNerdEngineerMode) RadarCyan else CamoSurface
                            ),
                            contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 8.dp)
                        ) {
                            Text(
                                text = if (physicsState.isNerdEngineerMode) "🔬 วิศวะ ON" else "🔬 วิศวะ",
                                color = if (physicsState.isNerdEngineerMode) Color.Black else Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp
                            )
                        }

                        // 2D / 3D Mode Toggle Button
                        Button(
                            onClick = onToggleRenderViewMode,
                            modifier = Modifier.height(34.dp).testTag("btn_drive_toggle_viewmode"),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (renderViewMode == RenderViewMode.MODE_3D_MESH) TacticalAmber else CamoSurface
                            ),
                            contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 8.dp)
                        ) {
                            Icon(
                                imageVector = if (renderViewMode == RenderViewMode.MODE_3D_MESH) Icons.Default.Layers else Icons.Default.GridOn,
                                contentDescription = null,
                                tint = if (renderViewMode == RenderViewMode.MODE_3D_MESH) Color.Black else Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = if (renderViewMode == RenderViewMode.MODE_3D_MESH) "3D" else "2D",
                                color = if (renderViewMode == RenderViewMode.MODE_3D_MESH) Color.Black else Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp
                            )
                        }

                        // Quick Restart Button
                        Button(
                            onClick = onRestartDrive,
                            modifier = Modifier.height(34.dp).testTag("btn_quick_restart"),
                            colors = ButtonDefaults.buttonColors(containerColor = TacticalAmber),
                            contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 10.dp)
                        ) {
                            Icon(imageVector = Icons.Default.Refresh, contentDescription = null, tint = Color(0xFF451A03), modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(text = "เริ่มใหม่", color = Color(0xFF451A03), fontWeight = FontWeight.Bold, fontSize = 11.sp)
                        }

                        // Back to Workshop Button
                        Button(
                            onClick = onReturnToWorkshop,
                            modifier = Modifier.height(34.dp).testTag("btn_return_workshop"),
                            colors = ButtonDefaults.buttonColors(containerColor = CamoGreenPrimary),
                            contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 10.dp)
                        ) {
                            Icon(imageVector = Icons.Default.Build, contentDescription = null, tint = Color(0xFF052E16), modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(text = "ไปประดิษฐ์", color = Color(0xFF052E16), fontWeight = FontWeight.Bold, fontSize = 11.sp)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                // Progress Bar
                LinearProgressIndicator(
                    progress = { physicsState.stageProgressPercent },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp)),
                    color = CamoGreenPrimary,
                    trackColor = Color(0xFF1E293B)
                )

                Spacer(modifier = Modifier.height(6.dp))

                // Status Alert Pill (The Core User Feature!)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(6.dp))
                        .background(
                            when {
                                physicsState.isFuelDepleted -> ArtilleryRed.copy(alpha = 0.35f)
                                isIncapacitated -> ArtilleryRed.copy(alpha = 0.25f)
                                physicsState.isGunSnapped -> ArtilleryRed.copy(alpha = 0.35f)
                                isBrokenInHalf && isControllable -> TacticalAmber.copy(alpha = 0.25f)
                                else -> CamoGreenPrimary.copy(alpha = 0.15f)
                            }
                        )
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = when {
                            physicsState.isFuelDepleted || isIncapacitated || physicsState.isGunSnapped -> Icons.Default.Warning
                            isBrokenInHalf && isControllable -> Icons.Default.CrisisAlert
                            else -> Icons.Default.CheckCircle
                        },
                        contentDescription = null,
                        tint = when {
                            physicsState.isFuelDepleted || isIncapacitated || physicsState.isGunSnapped -> ArtilleryRed
                            isBrokenInHalf && isControllable -> TacticalAmber
                            else -> CamoGreenPrimary
                        },
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = when {
                            physicsState.isFuelDepleted -> "⛽ เชื้อเพลิงหมดเกลี้ยง! เครื่องยนต์ดับสนิท ไม่สามารถเร่งความเร็วได้ (กดเริ่มใหม่หรือปรับแต่ง)"
                            isIncapacitated -> "🚨 ยานพาหนะหยุดนิ่ง / ควบคุมไม่ได้แล้ว! กด 'เริ่มใหม่' หรือ 'ไปประดิษฐ์เพิ่ม'"
                            physicsState.isGunSnapped -> "💥 ลำกล้องปืนหักสะบั้น! แรงถีบปืนใหญ่เกินพิกัดเกราะรองรับ (${physicsState.gunSnapReason.take(45)}...)"
                            isBrokenInHalf && isControllable -> "⚠️ รถถังหักครึ่ง! ยังคงควบคุมส่วนที่มีเครื่องยนต์/ล้อที่เหลือได้!"
                            else -> "✅ โครงสร้างรถถังปกติ พร้อมลุยสมรภูมิ"
                        },
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        color = when {
                            physicsState.isFuelDepleted || isIncapacitated || physicsState.isGunSnapped -> ArtilleryRed
                            isBrokenInHalf && isControllable -> TacticalAmber
                            else -> CamoGreenPrimary
                        }
                    )
                }

                // 2.5 REAL-TIME WEIGHT & FUEL CONSUMPTION TELEMETRY
                val mobTel = physicsState.mobilityTelemetry
                val fuelLitersFormatted = ((mobTel.currentFuelLiters * 10).toInt() / 10f)
                val maxFuelFormatted = mobTel.maxFuelLiters.toInt()
                val fuelPercent = mobTel.fuelPercent
                val fuelBurnRateFormatted = ((mobTel.currentFuelBurnLPerMin * 10).toInt() / 10f)

                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(6.dp))
                        .background(Color(0xFF0F172A).copy(alpha = 0.95f))
                        .border(1.dp, Color(0xFF334155), RoundedCornerShape(6.dp))
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Left: Fuel Gauge & Instant Burn Rate
                    Column(modifier = Modifier.weight(1.1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.LocalGasStation,
                                contentDescription = null,
                                tint = when {
                                    mobTel.isFuelDepleted -> ArtilleryRed
                                    fuelPercent < 25f -> ArtilleryRed
                                    fuelPercent < 55f -> TacticalAmber
                                    else -> CamoGreenPrimary
                                },
                                modifier = Modifier.size(12.dp)
                            )
                            Spacer(modifier = Modifier.width(3.dp))
                            Text(
                                text = "น้ำมัน: $fuelLitersFormatted / ${maxFuelFormatted}L (${fuelPercent.toInt()}%)",
                                style = MaterialTheme.typography.bodySmall.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold),
                                color = when {
                                    mobTel.isFuelDepleted -> ArtilleryRed
                                    fuelPercent < 25f -> ArtilleryRed
                                    fuelPercent < 55f -> TacticalAmber
                                    else -> Color.White
                                }
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "[$fuelBurnRateFormatted L/m]",
                                style = MaterialTheme.typography.bodySmall.copy(fontSize = 9.sp),
                                color = if (mobTel.currentFuelBurnLPerMin > 2.0f) TacticalAmber else Color.Gray
                            )
                        }
                        Spacer(modifier = Modifier.height(2.dp))
                        LinearProgressIndicator(
                            progress = { (fuelPercent / 100f).coerceIn(0f, 1f) },
                            modifier = Modifier
                                .fillMaxWidth(0.92f)
                                .height(4.dp)
                                .clip(RoundedCornerShape(2.dp)),
                            color = when {
                                mobTel.isFuelDepleted || fuelPercent < 25f -> ArtilleryRed
                                fuelPercent < 55f -> TacticalAmber
                                else -> CamoGreenPrimary
                            },
                            trackColor = Color(0xFF1E293B)
                        )
                        Text(
                            text = mobTel.fuelBurnStateReasonTh,
                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 8.5.sp),
                            color = if (mobTel.isFuelDepleted) ArtilleryRed else RadarCyan,
                            maxLines = 1
                        )
                    }

                    // Right: Live Weight Class, Incline Load & Suspension
                    Column(modifier = Modifier.weight(0.9f), horizontalAlignment = Alignment.End) {
                        val tonsFormatted = ((mobTel.totalTons * 10).toInt() / 10f)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Surface(
                                shape = RoundedCornerShape(4.dp),
                                color = Color(mobTel.weightClass.badgeColorHex).copy(alpha = 0.25f),
                                modifier = Modifier.padding(end = 4.dp)
                            ) {
                                Text(
                                    text = "${tonsFormatted}T ${mobTel.weightClass.titleEn.take(12)}",
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        fontSize = 8.5.sp,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = Color(mobTel.weightClass.badgeColorHex),
                                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                                )
                            }
                        }
                        Text(
                            text = "โช้คยุบ: ${mobTel.suspensionCompressionPercent.toInt()}% | ทางชัน: ${mobTel.inclineAngleDeg.toInt()}°",
                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 8.5.sp),
                            color = Color.LightGray
                        )
                        Text(
                            text = "แรงต้าน: ${((mobTel.inclineGravityResistanceN / 1000f) * 10).toInt() / 10f} kN | วิ่งได้: ~${mobTel.estimatedRemainingKm.toInt()} km",
                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 8.sp),
                            color = Color.Gray
                        )
                    }
                }

                // 3. LIVE BALLISTICS & GUN STRESS TELEMETRY
                val telemetry = physicsState.telemetry
                val stressPercent = physicsState.gunMountStress.coerceIn(0f, 100f)
                Spacer(modifier = Modifier.height(4.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(6.dp))
                        .background(Color(0xFF090E17))
                        .padding(horizontal = 8.dp, vertical = 5.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Left: Gun Barrel Stress
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "ความเค้นลำกล้อง (Barrel Stress): ",
                                style = MaterialTheme.typography.bodySmall.copy(fontSize = 9.sp),
                                color = Color.LightGray
                            )
                            Text(
                                text = if (physicsState.isGunSnapped) "💥 ปืนหักแล้ว!" else "${stressPercent.toInt()}%",
                                style = MaterialTheme.typography.bodySmall.copy(fontSize = 9.sp, fontWeight = FontWeight.Bold),
                                color = when {
                                    physicsState.isGunSnapped -> ArtilleryRed
                                    stressPercent > 70f -> ArtilleryRed
                                    stressPercent > 35f -> TacticalAmber
                                    else -> CamoGreenPrimary
                                }
                            )
                        }
                        Spacer(modifier = Modifier.height(2.dp))
                        LinearProgressIndicator(
                            progress = { stressPercent / 100f },
                            modifier = Modifier
                                .fillMaxWidth(0.9f)
                                .height(4.dp)
                                .clip(RoundedCornerShape(2.dp)),
                            color = when {
                                stressPercent > 70f -> ArtilleryRed
                                stressPercent > 35f -> TacticalAmber
                                else -> CamoGreenPrimary
                            },
                            trackColor = Color(0xFF1E293B)
                        )
                    }

                    // Right: Ballistics Telemetry
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = "ผลการยิง: ${telemetry.lastPenetrationStatus.labelTh.take(18)}",
                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 9.sp, fontWeight = FontWeight.Bold),
                            color = Color(telemetry.lastPenetrationStatus.colorHex)
                        )
                        Text(
                            text = "มุมตกกระทบ: ${telemetry.lastImpactAngleDeg.toInt()}° | เกราะลวง: ${telemetry.lastEffectiveArmorMm.toInt()}mm",
                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 8.sp),
                            color = Color.Gray
                        )
                    }
                }

                // 4. PROVING GROUNDS BENCHMARK & TARGET DUMMY TELEMETRY PANEL
                if (stage.terrainType == "TESTING_GROUND" || physicsState.isNerdEngineerMode) {
                    val tStats = physicsState.testRangeStats
                    Spacer(modifier = Modifier.height(4.dp))
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF0F172A).copy(alpha = 0.95f)),
                        shape = RoundedCornerShape(8.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, RadarCyan.copy(alpha = 0.6f))
                    ) {
                        Column(modifier = Modifier.padding(6.dp)) {
                            // Header Row
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(imageVector = Icons.Default.TrackChanges, contentDescription = null, tint = RadarCyan, modifier = Modifier.size(14.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "สนามทดสอบสมรรถนะ (PROVING GROUNDS BENCHMARK)",
                                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 10.sp, fontWeight = FontWeight.Black),
                                        color = RadarCyan
                                    )
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    // Respawn Dummies Button
                                    Button(
                                        onClick = onRespawnDummies,
                                        modifier = Modifier.height(24.dp).testTag("btn_respawn_dummies"),
                                        colors = ButtonDefaults.buttonColors(containerColor = TacticalAmber),
                                        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 6.dp)
                                    ) {
                                        Icon(imageVector = Icons.Default.RestartAlt, contentDescription = null, tint = Color.Black, modifier = Modifier.size(12.dp))
                                        Spacer(modifier = Modifier.width(2.dp))
                                        Text("เกิดเป้าใหม่", color = Color.Black, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                    }
                                    // Reset Benchmark Button
                                    Button(
                                        onClick = onResetBenchmarkStats,
                                        modifier = Modifier.height(24.dp).testTag("btn_reset_benchmark"),
                                        colors = ButtonDefaults.buttonColors(containerColor = CamoSurface),
                                        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 6.dp)
                                    ) {
                                        Text("รีเซ็ตสถิติ", color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(4.dp))

                            // Grid Stats
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                // Acceleration 0-50 km/h
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(text = "⏱️ อัตราเร่ง 0-50 km/h", fontSize = 8.5.sp, color = Color.Gray)
                                    val timerStr = when {
                                        tStats.accel0To50TimerSec != null -> "${((tStats.accel0To50TimerSec * 100).toInt() / 100f)} วินาที"
                                        speedKmh >= 50 -> "สำเร็จแล้ว"
                                        speedKmh > 0 -> "กำลังทดสอบ..."
                                        else -> "จอดนิ่ง (เร่งเพื่อจับเวลา)"
                                    }
                                    Text(
                                        text = timerStr,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (tStats.accel0To50TimerSec != null) CamoGreenPrimary else TacticalAmber
                                    )
                                    Text(
                                        text = "ความเร็วสูงสุด: ${tStats.topSpeedKmh.toInt()} km/h",
                                        fontSize = 8.5.sp,
                                        color = Color.LightGray
                                    )
                                }

                                // Target Dummy Lock & Distance
                                Column(modifier = Modifier.weight(1.2f)) {
                                    Text(text = "🎯 เป้าหมายข้างหน้า (Laser)", fontSize = 8.5.sp, color = Color.Gray)
                                    Text(
                                        text = tStats.targetedDummyName ?: "ไม่มีเป้าหมายในระยะยิง",
                                        fontSize = 9.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (tStats.targetedDummyName != null) Color.White else Color.Gray,
                                        maxLines = 1
                                    )
                                    Text(
                                        text = if (tStats.targetedDummyDistanceM != null)
                                            "ระยะห่าง: ${tStats.targetedDummyDistanceM.toInt()}m | ยกปืนแนะนำ: ${tStats.suggestedElevationDeg?.toInt() ?: 0}°"
                                        else "ระยะห่าง: -- | มุมยกปืน: ${physicsState.aimElevationDeg.toInt()}°",
                                        fontSize = 8.5.sp,
                                        color = RadarCyan
                                    )
                                }

                                // Hits & Penetration Score
                                Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.End) {
                                    Text(text = "📊 ยิงโดน / ทะลวง / แฉลบ", fontSize = 8.5.sp, color = Color.Gray)
                                    Text(
                                        text = "🎯 ${tStats.totalHitsLanded} นัด (ทะลวง ${tStats.penetrationsCount})",
                                        fontSize = 9.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = CamoGreenPrimary
                                    )
                                    Text(
                                        text = "แฉลบ: ${tStats.ricochetsCount} | ไม่เข้า: ${tStats.nonPensCount} | พัง: ${tStats.dummiesDestroyedCount}",
                                        fontSize = 8.sp,
                                        color = Color.LightGray
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // 2. BOTTOM DRIVE CONTROLS (Steering, Gun Elevation & Action Buttons)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .padding(horizontal = 14.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom
        ) {
            // Left D-Pad: Reverse / Brake & Drive Forward
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                // Reverse / Tilt Back
                ControlTouchButton(
                    icon = Icons.Default.ArrowBack,
                    label = "ถอยหลัง",
                    color = TacticalAmber,
                    testTag = "btn_touch_reverse",
                    onTouchChange = { pressed ->
                        onSetThrottle(if (pressed) -1f else 0f)
                        onSetTilt(if (pressed) -1f else 0f)
                    }
                )

                // Forward / Tilt Forward
                ControlTouchButton(
                    icon = Icons.Default.ArrowForward,
                    label = "เดินหน้า",
                    color = CamoGreenPrimary,
                    testTag = "btn_touch_forward",
                    onTouchChange = { pressed ->
                        onSetThrottle(if (pressed) 1f else 0f)
                        onSetTilt(if (pressed) 1f else 0f)
                    }
                )
            }

            // Center-Right: Gun Elevation Vertical Pitch Controls
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color(0xFF0F172A).copy(alpha = 0.85f))
                    .border(1.dp, RadarCyan.copy(alpha = 0.5f), RoundedCornerShape(8.dp))
                    .padding(4.dp)
            ) {
                Text(
                    text = "มุมยกปืน",
                    fontSize = 8.5.sp,
                    color = RadarCyan,
                    fontWeight = FontWeight.Bold
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    // Elevate Up (+3 deg)
                    IconButton(
                        onClick = { onAdjustGunElevation(3f) },
                        modifier = Modifier.size(32.dp).testTag("btn_gun_elevate_up")
                    ) {
                        Icon(imageVector = Icons.Default.KeyboardArrowUp, contentDescription = "Elevate Gun", tint = RadarCyan)
                    }

                    // Live Elevation Angle Badge
                    Surface(
                        shape = RoundedCornerShape(4.dp),
                        color = Color(0xFF1E293B),
                        modifier = Modifier.padding(horizontal = 2.dp)
                    ) {
                        Text(
                            text = "${physicsState.aimElevationDeg.toInt()}°",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }

                    // Depress Down (-3 deg)
                    IconButton(
                        onClick = { onAdjustGunElevation(-3f) },
                        modifier = Modifier.size(32.dp).testTag("btn_gun_depress_down")
                    ) {
                        Icon(imageVector = Icons.Default.KeyboardArrowDown, contentDescription = "Depress Gun", tint = RadarCyan)
                    }

                    // Reset 0 deg
                    IconButton(
                        onClick = { onSetGunElevation(0f) },
                        modifier = Modifier.size(28.dp).testTag("btn_gun_reset_zero")
                    ) {
                        Icon(imageVector = Icons.Default.Adjust, contentDescription = "Reset Angle", tint = TacticalAmber, modifier = Modifier.size(16.dp))
                    }
                }
            }

            // Right Action Cluster: Weapons & Nitro
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                // Nitro Booster (Hold to burn nitro)
                ControlTouchButton(
                    icon = Icons.Default.ElectricBolt,
                    label = "ไนโตร",
                    color = RadarCyan,
                    testTag = "btn_touch_nitro",
                    onTouchChange = { pressed -> onSetNitro(pressed) }
                )

                // Cannon Fire
                IconButton(
                    onClick = onFireCannon,
                    modifier = Modifier
                        .size(56.dp)
                        .clip(CircleShape)
                        .background(ArtilleryRed)
                        .border(2.dp, Color.White.copy(alpha = 0.4f), CircleShape)
                        .testTag("btn_touch_fire_cannon")
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(imageVector = Icons.Default.Whatshot, contentDescription = "Fire Cannon", tint = Color.White, modifier = Modifier.size(24.dp))
                        Text(text = "ปืนใหญ่", fontSize = 8.sp, color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }

                // Rocket Salvo
                IconButton(
                    onClick = onFireRockets,
                    modifier = Modifier
                        .size(56.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF8B5CF6))
                        .border(2.dp, Color.White.copy(alpha = 0.4f), CircleShape)
                        .testTag("btn_touch_fire_rockets")
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(imageVector = Icons.Default.RocketLaunch, contentDescription = "Rockets", tint = Color.White, modifier = Modifier.size(24.dp))
                        Text(text = "จรวด", fontSize = 8.sp, color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }

                // Barrier Shield
                IconButton(
                    onClick = onActivateShield,
                    modifier = Modifier
                        .size(56.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF0284C7))
                        .border(2.dp, Color.White.copy(alpha = 0.4f), CircleShape)
                        .testTag("btn_touch_shield")
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(imageVector = Icons.Default.Security, contentDescription = "Shield", tint = Color.White, modifier = Modifier.size(24.dp))
                        Text(text = "บาเรีย", fontSize = 8.sp, color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // 3. VICTORY DIALOG
        if (showVictoryDialog) {
            AlertDialog(
                onDismissRequest = { /* forced choose */ },
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(imageVector = Icons.Default.EmojiEvents, contentDescription = null, tint = TacticalAmber, modifier = Modifier.size(28.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("ชัยชนะอันยิ่งใหญ่!", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                },
                text = {
                    Column {
                        Text("คุณพิชิต ${stage.titleTh} สำเร็จแล้ว!", color = Color.LightGray, fontSize = 14.sp)
                        Spacer(modifier = Modifier.height(10.dp))
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = CamoDark)
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text("รางวัลที่ได้รับ:", color = CamoGreenPrimary, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                Spacer(modifier = Modifier.height(4.dp))
                                Text("🪙 ทองคำ: +${stage.rewardGold + physicsState.totalGoldLooted}", color = Color.White, fontSize = 13.sp)
                                Text("⚙️ เศษเหล็กยุทธการ: +${stage.rewardScrap + physicsState.totalScrapLooted}", color = Color.White, fontSize = 13.sp)
                                Text("🎖️ เหรียญเกียรติยศ: +${stage.rewardMedals}", color = TacticalAmber, fontSize = 13.sp)
                            }
                        }
                    }
                },
                confirmButton = {
                    Button(
                        onClick = onReturnToWorkshop,
                        colors = ButtonDefaults.buttonColors(containerColor = CamoGreenPrimary)
                    ) {
                        Text("กลับโรงประดิษฐ์ & อัปเกรด", color = Color(0xFF052E16), fontWeight = FontWeight.Bold)
                    }
                },
                dismissButton = {
                    OutlinedButton(onClick = onRestartDrive) {
                        Text("เล่นซ้ำ", color = TacticalAmber)
                    }
                },
                containerColor = CamoSurface
            )
        }

        // 4. DEFEAT / INCAPACITATED DIALOG (Direct implementation of user request!)
        if (showDefeatDialog) {
            AlertDialog(
                onDismissRequest = { /* forced choose */ },
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(imageVector = Icons.Default.Warning, contentDescription = null, tint = ArtilleryRed, modifier = Modifier.size(26.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("รถถังขาดการควบคุม!", color = ArtilleryRed, fontWeight = FontWeight.Bold)
                    }
                },
                text = {
                    Column {
                        Text(
                            text = if (isBrokenInHalf)
                                "รถถังหักครึ่งและสูญเสียชิ้นส่วนขับเคลื่อนจนไม่สามารถไปต่อได้!"
                            else
                                "รถถังติดหล่ม หลุดจากแนวถนน หรือเครื่องยนต์หลักพัง!",
                            color = Color.White,
                            fontSize = 13.sp
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "💡 คำแนะนำ: คุณสามารถกด 'เริ่มใหม่' เพื่อลองใหม่อีกครั้ง หรือกด 'ไปประดิษฐ์เพิ่ม' เพื่อเสริมเกราะและโครงสร้างให้แข็งแรงขึ้น!",
                            color = TacticalAmber,
                            fontSize = 12.sp
                        )
                    }
                },
                confirmButton = {
                    Button(
                        onClick = onReturnToWorkshop,
                        colors = ButtonDefaults.buttonColors(containerColor = CamoGreenPrimary)
                    ) {
                        Icon(imageVector = Icons.Default.Build, contentDescription = null, tint = Color(0xFF052E16), modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("ไปประดิษฐ์เพิ่ม", color = Color(0xFF052E16), fontWeight = FontWeight.Bold)
                    }
                },
                dismissButton = {
                    Button(
                        onClick = onRestartDrive,
                        colors = ButtonDefaults.buttonColors(containerColor = TacticalAmber)
                    ) {
                        Icon(imageVector = Icons.Default.Refresh, contentDescription = null, tint = Color(0xFF451A03), modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("กดเริ่มใหม่", color = Color(0xFF451A03), fontWeight = FontWeight.Bold)
                    }
                },
                containerColor = CamoSurface
            )
        }
    }
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun ControlTouchButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    color: Color,
    testTag: String,
    onTouchChange: (Boolean) -> Unit
) {
    Box(
        modifier = Modifier
            .size(60.dp)
            .clip(CircleShape)
            .background(color.copy(alpha = 0.25f))
            .border(2.dp, color, CircleShape)
            .pointerInteropFilter { event ->
                when (event.action) {
                    MotionEvent.ACTION_DOWN -> {
                        onTouchChange(true)
                        true
                    }
                    MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                        onTouchChange(false)
                        true
                    }
                    else -> false
                }
            }
            .testTag(testTag),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(imageVector = icon, contentDescription = label, tint = color, modifier = Modifier.size(24.dp))
            Text(text = label, fontSize = 9.sp, color = color, fontWeight = FontWeight.Bold)
        }
    }
}
