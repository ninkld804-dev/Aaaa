package com.example.ui.components

import androidx.compose.foundation.Image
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.LocalGasStation
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Upgrade
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.local.entities.ArmyUnitEntity
import com.example.ui.theme.ArtilleryRed
import com.example.ui.theme.CamoBorder
import com.example.ui.theme.CamoDark
import com.example.ui.theme.CamoGreenPrimary
import com.example.ui.theme.CamoSurface
import com.example.ui.theme.CamoSurfaceVariant
import com.example.ui.theme.GemPink
import com.example.ui.theme.RadarCyan
import com.example.ui.theme.TacticalAmber
import kotlin.math.roundToInt

@Composable
fun MilitaryUnitCard(
    unit: ArmyUnitEntity,
    currentGold: Double,
    currentSupplies: Double,
    currentOil: Double,
    currentGems: Long,
    onRecruit: (String, Int) -> Unit,
    onLevelUp: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val canAfford1 = currentGold >= unit.costGold && currentSupplies >= unit.costSupplies && currentOil >= unit.costOil
    val canAfford5 = currentGold >= (unit.costGold * 5) && currentSupplies >= (unit.costSupplies * 5) && currentOil >= (unit.costOil * 5)
    val canAfford10 = currentGold >= (unit.costGold * 10) && currentSupplies >= (unit.costSupplies * 10) && currentOil >= (unit.costOil * 10)

    val unitLevelUpGoldCost = unit.costGold * 3.0 * unit.level
    val unitLevelUpGemsCost = (unit.level * 2).toLong()
    val canAffordLevelUp = currentGold >= unitLevelUpGoldCost && currentGems >= unitLevelUpGemsCost

    val totalUnitPower = (unit.attackPower + unit.defensePower * 0.5) * unit.count

    val unitImageRes = when (unit.category) {
        "INFANTRY" -> R.drawable.tactical_soldier_unit_1786803402813
        "ARMOR" -> R.drawable.tactical_tank_unit_1786803388714
        "AIRFORCE" -> R.drawable.tactical_jet_unit_1786803414428
        else -> R.drawable.tactical_soldier_unit_1786803402813
    }

    val categoryLabel = when (unit.category) {
        "INFANTRY" -> "ทหารราบ"
        "ARMOR" -> "กองพลยานเกราะ"
        "AIRFORCE" -> "กองกำลังทางอากาศ"
        else -> "กองทัพ"
    }

    val categoryColor = when (unit.category) {
        "INFANTRY" -> CamoGreenPrimary
        "ARMOR" -> TacticalAmber
        "AIRFORCE" -> RadarCyan
        else -> Color.White
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .border(
                width = 1.dp,
                color = if (unit.isUnlocked) CamoBorder else CamoBorder.copy(alpha = 0.4f),
                shape = RoundedCornerShape(14.dp)
            )
            .testTag("unit_card_${unit.id}"),
        colors = CardDefaults.cardColors(
            containerColor = if (unit.isUnlocked) CamoSurface else CamoDark.copy(alpha = 0.6f)
        )
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            // Top Row: Unit Info and Thumbnail
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .border(1.dp, categoryColor.copy(alpha = 0.6f), RoundedCornerShape(10.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            painter = painterResource(id = unitImageRes),
                            contentDescription = unit.nameTh,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxWidth()
                        )
                        if (!unit.isUnlocked) {
                            Box(
                                modifier = Modifier
                                    .size(56.dp)
                                    .background(Color.Black.copy(alpha = 0.7f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Lock,
                                    contentDescription = "Locked",
                                    tint = ArtilleryRed,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = unit.nameTh,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, fontSize = 14.sp),
                                color = if (unit.isUnlocked) Color.White else Color.Gray
                            )
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(categoryColor.copy(alpha = 0.2f))
                                    .padding(horizontal = 4.dp, vertical = 1.dp)
                            ) {
                                Text(
                                    text = categoryLabel,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = categoryColor
                                    )
                                )
                            }
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Lv.${unit.level}",
                                style = MaterialTheme.typography.labelSmall.copy(color = TacticalAmber, fontWeight = FontWeight.Bold)
                            )
                        }
                    }
                }

                // Owned count badge
                if (unit.isUnlocked) {
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = "จำนวนประจำการ",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                            color = Color.Gray
                        )
                        Text(
                            text = "${unit.count} นาย/คัน",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.ExtraBold,
                                color = CamoGreenPrimary
                            )
                        )
                    }
                } else {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(ArtilleryRed.copy(alpha = 0.2f))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "ต้องการ HQ Lv.${unit.requiredHqLevel}",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = ArtilleryRed
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Stats Row: Attack, Defense, Total Power Contribution
            if (unit.isUnlocked) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(CamoDark)
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Attack
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("⚔️ โจมตี: ", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                        Text(
                            text = unit.attackPower.roundToInt().toString(),
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                            color = ArtilleryRed
                        )
                    }

                    // Defense
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Shield, contentDescription = "Defense", tint = RadarCyan, modifier = Modifier.size(12.dp))
                        Spacer(modifier = Modifier.width(2.dp))
                        Text("ป้องกัน: ", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                        Text(
                            text = unit.defensePower.roundToInt().toString(),
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                            color = RadarCyan
                        )
                    }

                    // Total Power
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("⚡ พลังรวม: ", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                        Text(
                            text = formatNumber(totalUnitPower),
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                            color = TacticalAmber
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Recruitment Cost Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "ต้นทุนเกณฑ์ต่อหน่วย:",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                            color = Color.Gray
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            if (unit.costGold > 0) {
                                CostBadge(
                                    icon = Icons.Default.MonetizationOn,
                                    amount = formatNumber(unit.costGold),
                                    hasEnough = currentGold >= unit.costGold,
                                    tint = TacticalAmber
                                )
                            }
                            if (unit.costSupplies > 0) {
                                CostBadge(
                                    icon = Icons.Default.Inventory2,
                                    amount = formatNumber(unit.costSupplies),
                                    hasEnough = currentSupplies >= unit.costSupplies,
                                    tint = CamoGreenPrimary
                                )
                            }
                            if (unit.costOil > 0) {
                                CostBadge(
                                    icon = Icons.Default.LocalGasStation,
                                    amount = formatNumber(unit.costOil),
                                    hasEnough = currentOil >= unit.costOil,
                                    tint = RadarCyan
                                )
                            }
                        }
                    }

                    // Upgrade Unit Level Button
                    OutlinedButton(
                        onClick = { onLevelUp(unit.id) },
                        enabled = canAffordLevelUp,
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = TacticalAmber,
                            disabledContentColor = Color.Gray
                        ),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .height(32.dp)
                            .testTag("upgrade_unit_level_${unit.id}")
                    ) {
                        Icon(Icons.Default.Upgrade, contentDescription = "Level Up", modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(3.dp))
                        Text(
                            text = "พัฒนา (+${unitLevelUpGemsCost}💎)",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Recruit Buttons (+1, +5, +10)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = { onRecruit(unit.id, 1) },
                        enabled = canAfford1,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = CamoGreenPrimary,
                            contentColor = Color(0xFF052E16),
                            disabledContainerColor = CamoSurfaceVariant,
                            disabledContentColor = Color.Gray
                        ),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(34.dp)
                            .testTag("recruit_1_${unit.id}")
                    ) {
                        Icon(Icons.Default.Add, contentDescription = "Add", modifier = Modifier.size(14.dp))
                        Text("+1", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold))
                    }

                    Button(
                        onClick = { onRecruit(unit.id, 5) },
                        enabled = canAfford5,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = CamoGreenPrimary.copy(alpha = 0.9f),
                            contentColor = Color(0xFF052E16),
                            disabledContainerColor = CamoSurfaceVariant,
                            disabledContentColor = Color.Gray
                        ),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(34.dp)
                            .testTag("recruit_5_${unit.id}")
                    ) {
                        Text("+5", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold))
                    }

                    Button(
                        onClick = { onRecruit(unit.id, 10) },
                        enabled = canAfford10,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = TacticalAmber,
                            contentColor = Color.Black,
                            disabledContainerColor = CamoSurfaceVariant,
                            disabledContentColor = Color.Gray
                        ),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(34.dp)
                            .testTag("recruit_10_${unit.id}")
                    ) {
                        Text("+10", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold))
                    }
                }
            }
        }
    }
}
