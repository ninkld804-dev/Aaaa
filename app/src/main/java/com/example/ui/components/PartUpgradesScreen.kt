package com.example.ui.components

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Upgrade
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
import com.example.data.local.entities.PartUpgradeEntity
import com.example.model.PartType
import com.example.ui.theme.CamoBorder
import com.example.ui.theme.CamoGreenPrimary
import com.example.ui.theme.CamoSurface
import com.example.ui.theme.CamoSurfaceVariant
import com.example.ui.theme.RadarCyan
import com.example.ui.theme.TacticalAmber

@Composable
fun PartUpgradesScreen(
    gold: Int,
    scrapMetal: Int,
    upgrades: List<PartUpgradeEntity>,
    onUpgradePart: (String) -> Unit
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
                        imageVector = Icons.Default.Science,
                        contentDescription = null,
                        tint = RadarCyan,
                        modifier = Modifier.size(32.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "ศูนย์วิจัยและเสริมแกร่งชิ้นส่วน (R&D Lab)",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = Color.White
                        )
                        Text(
                            text = "อัปเกรดค่าความทนทาน (HP), แรงฉุดลาก (Torque) และพลังทำลายล้าง",
                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                            color = Color.LightGray
                        )
                    }
                }
            }
        }

        items(PartType.values()) { part ->
            val upgrade = upgrades.find { it.partId == part.id } ?: PartUpgradeEntity(part.id, 1, 10, 0f)
            val currentLevel = upgrade.level
            val isMaxLevel = currentLevel >= 10
            val costGold = (part.costGold * 1.5 * currentLevel).toInt().coerceAtLeast(100)
            val costScrap = (part.costScrap * currentLevel).coerceAtLeast(2)
            val canAfford = gold >= costGold && scrapMetal >= costScrap && !isMaxLevel

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .border(1.dp, CamoBorder, RoundedCornerShape(12.dp)),
                colors = CardDefaults.cardColors(containerColor = CamoSurfaceVariant)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(part.color.copy(alpha = 0.25f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(22.dp)
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(part.color)
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = part.nameTh,
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = Color.White
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(CamoGreenPrimary.copy(alpha = 0.2f))
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                ) {
                                    Text(
                                        text = "Lv.$currentLevel/10",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = CamoGreenPrimary
                                    )
                                }
                            }
                            Text(
                                text = "โบนัสสเตตัส: +${(currentLevel - 1) * 15}% ค่าสถานะทั้งหมด",
                                style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                                color = TacticalAmber
                            )
                        }
                    }

                    if (isMaxLevel) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(RadarCyan.copy(alpha = 0.2f))
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Text("MAX", color = RadarCyan, fontWeight = FontWeight.ExtraBold, fontSize = 12.sp)
                        }
                    } else {
                        Button(
                            onClick = { onUpgradePart(part.id) },
                            enabled = canAfford,
                            modifier = Modifier.height(38.dp).testTag("btn_upgrade_${part.id}"),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = CamoGreenPrimary,
                                disabledContainerColor = Color(0xFF1E293B)
                            ),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(imageVector = Icons.Default.Upgrade, contentDescription = null, modifier = Modifier.size(14.dp), tint = if (canAfford) Color(0xFF052E16) else Color.Gray)
                                    Spacer(modifier = Modifier.width(2.dp))
                                    Text(text = "อัปเกรด", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = if (canAfford) Color(0xFF052E16) else Color.Gray)
                                }
                                Text(
                                    text = "🪙 $costGold | ⚙️ $costScrap",
                                    fontSize = 9.sp,
                                    color = if (canAfford) Color(0xFF052E16) else Color.Gray
                                )
                            }
                        }
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}
