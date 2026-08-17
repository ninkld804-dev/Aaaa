package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CrisisAlert
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.StageLevel
import com.example.model.TankPresets
import com.example.ui.theme.ArtilleryRed
import com.example.ui.theme.CamoBorder
import com.example.ui.theme.CamoGreenPrimary
import com.example.ui.theme.CamoSurface
import com.example.ui.theme.CamoSurfaceVariant
import com.example.ui.theme.RadarCyan
import com.example.ui.theme.TacticalAmber

@Composable
fun StageSelectionScreen(
    currentUnlockedSector: Int,
    selectedStage: StageLevel,
    onSelectStage: (StageLevel) -> Unit,
    onStartStage: (StageLevel) -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 14.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .border(1.dp, CamoBorder, RoundedCornerShape(12.dp)),
                colors = CardDefaults.cardColors(containerColor = CamoSurface)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.CrisisAlert,
                        contentDescription = null,
                        tint = TacticalAmber,
                        modifier = Modifier.size(32.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "เลือกสมรภูมิและสนามทดสอบรถถัง",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = Color.White
                        )
                        Text(
                            text = "ทดสอบการรับน้ำหนัก การหักพังของชิ้นส่วน และปะทะข้าศึก",
                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                            color = Color.LightGray
                        )
                    }
                }
            }
        }

        items(TankPresets.STAGES) { stage ->
            val isUnlocked = stage.id == 0 || stage.id == 99 || stage.id <= currentUnlockedSector
            val isSelected = selectedStage.id == stage.id

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .border(
                        if (isSelected) 2.dp else 1.dp,
                        if (isSelected) CamoGreenPrimary else CamoBorder,
                        RoundedCornerShape(12.dp)
                    )
                    .clickable(enabled = isUnlocked) {
                        onSelectStage(stage)
                    }
                    .testTag("stage_card_${stage.id}"),
                colors = CardDefaults.cardColors(
                    containerColor = if (isSelected) CamoSurfaceVariant else CamoSurface
                )
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(
                                        when {
                                            stage.id == 0 -> RadarCyan.copy(alpha = 0.25f)
                                            stage.dangerLevel == "EXTREME" -> ArtilleryRed.copy(alpha = 0.25f)
                                            stage.dangerLevel == "HIGH" -> TacticalAmber.copy(alpha = 0.25f)
                                            else -> CamoGreenPrimary.copy(alpha = 0.25f)
                                        }
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = when (stage.id) {
                                        0 -> "🎯"
                                        99 -> "♾️"
                                        else -> "#${stage.id}"
                                    },
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color.White,
                                    fontSize = 14.sp
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = stage.titleTh,
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = Color.White
                                )
                                Text(
                                    text = stage.subtitleTh,
                                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 10.sp),
                                    color = Color.Gray
                                )
                            }
                        }

                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(
                                    when (stage.dangerLevel) {
                                        "EXTREME" -> ArtilleryRed
                                        "HIGH" -> TacticalAmber
                                        else -> CamoGreenPrimary
                                    }.copy(alpha = 0.2f)
                                )
                                .padding(horizontal = 8.dp, vertical = 3.dp)
                        ) {
                            Text(
                                text = "ระดับ: ${stage.dangerLevel}",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = when (stage.dangerLevel) {
                                    "EXTREME" -> ArtilleryRed
                                    "HIGH" -> TacticalAmber
                                    else -> CamoGreenPrimary
                                }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = stage.descriptionTh,
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
                        color = Color.LightGray
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    // Rewards & Distance row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(text = "📏 ${stage.lengthMeters.toInt()}m", fontSize = 11.sp, color = RadarCyan)
                            Text(text = "🪙 +${stage.rewardGold}", fontSize = 11.sp, color = TacticalAmber)
                            Text(text = "⚙️ +${stage.rewardScrap}", fontSize = 11.sp, color = Color.LightGray)
                            if (stage.rewardMedals > 0) {
                                Text(text = "🎖️ +${stage.rewardMedals}", fontSize = 11.sp, color = CamoGreenPrimary)
                            }
                        }

                        Button(
                            onClick = {
                                onSelectStage(stage)
                                onStartStage(stage)
                            },
                            modifier = Modifier.height(34.dp).testTag("btn_play_stage_${stage.id}"),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = CamoGreenPrimary,
                                contentColor = Color(0xFF052E16)
                            ),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Icon(imageVector = Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(text = "เริ่มขับ", fontWeight = FontWeight.Bold, fontSize = 11.sp)
                        }
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}
