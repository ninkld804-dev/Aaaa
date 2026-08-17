package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.LocalGasStation
import androidx.compose.material.icons.filled.MilitaryTech
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Timer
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
import com.example.data.local.entities.QuestEntity
import com.example.ui.theme.ArtilleryRed
import com.example.ui.theme.CamoBorder
import com.example.ui.theme.CamoDark
import com.example.ui.theme.CamoGreenPrimary
import com.example.ui.theme.CamoSurface
import com.example.ui.theme.CamoSurfaceVariant
import com.example.ui.theme.GemPink
import com.example.ui.theme.RadarCyan
import com.example.ui.theme.TacticalAmber
import com.example.viewmodel.OfflineEarnings
import kotlin.math.roundToInt

@Composable
fun QuestsDialog(
    quests: List<QuestEntity>,
    onClaimQuest: (String) -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(containerColor = CamoGreenPrimary, contentColor = Color(0xFF052E16)),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.testTag("close_quests_dialog_btn")
            ) {
                Text("ปิดหน้าต่าง", fontWeight = FontWeight.Bold)
            }
        },
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Assignment, contentDescription = null, tint = TacticalAmber)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "ภารกิจและเควสต์ยุทธการ",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = Color.White
                    )
                }
                IconButton(onClick = onDismiss, modifier = Modifier.size(28.dp)) {
                    Icon(Icons.Default.Close, contentDescription = "Close", tint = Color.Gray)
                }
            }
        },
        text = {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(380.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(quests) { quest ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .border(1.dp, if (quest.isCompleted && !quest.isClaimed) TacticalAmber else CamoBorder, RoundedCornerShape(10.dp)),
                        colors = CardDefaults.cardColors(
                            containerColor = if (quest.isCompleted && !quest.isClaimed) Color(0xFF242211) else CamoDark
                        )
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = quest.titleTh,
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = Color.White
                                )
                                Text(
                                    text = "${quest.currentProgress.roundToInt()} / ${quest.targetCount.roundToInt()}",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = if (quest.isCompleted) CamoGreenPrimary else TacticalAmber
                                )
                            }

                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = quest.descriptionTh,
                                style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                                color = Color.LightGray
                            )

                            Spacer(modifier = Modifier.height(6.dp))
                            LinearProgressIndicator(
                                progress = { (quest.currentProgress / quest.targetCount).toFloat().coerceIn(0f, 1f) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(4.dp)
                                    .clip(CircleShape),
                                color = if (quest.isCompleted) CamoGreenPrimary else TacticalAmber,
                                trackColor = CamoSurfaceVariant
                            )

                            Spacer(modifier = Modifier.height(8.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    if (quest.rewardGold > 0) {
                                        CostBadge(Icons.Default.MonetizationOn, formatNumber(quest.rewardGold), true, TacticalAmber)
                                    }
                                    if (quest.rewardGems > 0) {
                                        CostBadge(Icons.Default.Diamond, "+${quest.rewardGems}💎", true, GemPink)
                                    }
                                    if (quest.rewardMedals > 0) {
                                        CostBadge(Icons.Default.EmojiEvents, "+${quest.rewardMedals}🎖️", true, TacticalAmber)
                                    }
                                }

                                if (quest.isClaimed) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Default.Check, contentDescription = null, tint = CamoGreenPrimary, modifier = Modifier.size(16.dp))
                                        Text("รับแล้ว", style = MaterialTheme.typography.labelSmall.copy(color = CamoGreenPrimary))
                                    }
                                } else {
                                    Button(
                                        onClick = { onClaimQuest(quest.id) },
                                        enabled = quest.isCompleted,
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = TacticalAmber,
                                            contentColor = Color.Black,
                                            disabledContainerColor = CamoSurfaceVariant,
                                            disabledContentColor = Color.Gray
                                        ),
                                        shape = RoundedCornerShape(6.dp),
                                        modifier = Modifier
                                            .height(28.dp)
                                            .testTag("claim_quest_${quest.id}")
                                    ) {
                                        Text("รับรางวัล", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, fontSize = 10.sp))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        },
        containerColor = CamoSurface,
        shape = RoundedCornerShape(16.dp)
    )
}

@Composable
fun OfflineEarningsDialog(
    earnings: OfflineEarnings,
    onClaim: () -> Unit
) {
    val minutes = earnings.secondsElapsed / 60

    AlertDialog(
        onDismissRequest = onClaim,
        confirmButton = {
            Button(
                onClick = onClaim,
                colors = ButtonDefaults.buttonColors(containerColor = CamoGreenPrimary, contentColor = Color(0xFF052E16)),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("claim_offline_reward_btn")
            ) {
                Text("รับทรัพยากรทั้งหมด", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
            }
        },
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Timer, contentDescription = null, tint = TacticalAmber)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "ยินดีต้อนรับกลับสู่กองบัญชาการ!",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = Color.White
                )
            }
        },
        text = {
            Column {
                Text(
                    text = "ในขณะที่คุณออกจากการรบเป็นเวลา $minutes นาที กำลังพลและโรงงานได้ทำการผลิตทรัพยากรอย่างต่อเนื่อง:",
                    style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp),
                    color = Color.LightGray
                )
                Spacer(modifier = Modifier.height(14.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceAround
                ) {
                    CostBadge(Icons.Default.MonetizationOn, "+${formatNumber(earnings.goldEarned)}", true, TacticalAmber)
                    CostBadge(Icons.Default.Inventory2, "+${formatNumber(earnings.suppliesEarned)}", true, CamoGreenPrimary)
                    if (earnings.oilEarned > 0) {
                        CostBadge(Icons.Default.LocalGasStation, "+${formatNumber(earnings.oilEarned)}", true, RadarCyan)
                    }
                }
            }
        },
        containerColor = CamoSurface,
        shape = RoundedCornerShape(16.dp)
    )
}

@Composable
fun PrestigeConfirmDialog(
    medalsGained: Long,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        dismissButton = {
            OutlinedButton(
                onClick = onDismiss,
                shape = RoundedCornerShape(8.dp)
            ) {
                Text("ยกเลิก", color = Color.Gray)
            }
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                colors = ButtonDefaults.buttonColors(containerColor = TacticalAmber, contentColor = Color.Black),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.testTag("confirm_prestige_btn")
            ) {
                Icon(Icons.Default.Star, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("ยืนยันเลื่อนยศ", fontWeight = FontWeight.Bold)
            }
        },
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.MilitaryTech, contentDescription = null, tint = TacticalAmber)
                Spacer(modifier = Modifier.width(8.dp))
                Text("ยืนยันการเลื่อนยศกองทัพ?", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = TacticalAmber)
            }
        },
        text = {
            Column {
                Text(
                    text = "การเลื่อนยศจะทำการรีเซ็ตอาคารและจำนวนทหาร เพื่อรับ:",
                    style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp),
                    color = Color.White
                )
                Spacer(modifier = Modifier.height(10.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(CamoDark)
                        .padding(10.dp)
                ) {
                    Column {
                        Text(
                            text = "🎖️ เหรียญเกียรติยศใหม่: +$medalsGained เหรียญ",
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold, color = TacticalAmber)
                        )
                        Text(
                            text = "⚡ อัตราผลิตถาวรเพิ่มขึ้น +${medalsGained * 10}%!",
                            style = MaterialTheme.typography.bodySmall.copy(color = CamoGreenPrimary)
                        )
                        Text(
                            text = "💎 เพชร และงานวิจัยเทคโนโลยีทั้งหมดจะคงอยู่",
                            style = MaterialTheme.typography.labelSmall.copy(color = Color.LightGray)
                        )
                    }
                }
            }
        },
        containerColor = CamoSurface,
        shape = RoundedCornerShape(16.dp)
    )
}
