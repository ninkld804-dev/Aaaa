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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Apartment
import androidx.compose.material.icons.filled.Flight
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.LocalGasStation
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Radar
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Upgrade
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.entities.BaseBuildingEntity
import com.example.ui.theme.ArtilleryRed
import com.example.ui.theme.CamoBorder
import com.example.ui.theme.CamoDark
import com.example.ui.theme.CamoGreenPrimary
import com.example.ui.theme.CamoSurface
import com.example.ui.theme.CamoSurfaceVariant
import com.example.ui.theme.RadarCyan
import com.example.ui.theme.TacticalAmber
import kotlin.math.pow
import kotlin.math.roundToInt

@Composable
fun BuildingUpgradeCard(
    building: BaseBuildingEntity,
    currentGold: Double,
    currentSupplies: Double,
    currentOil: Double,
    onUpgrade: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val currentLevel = building.level
    val isMaxLevel = currentLevel >= building.maxLevel

    // Cost calculations
    val costGold = building.baseCostGold * (1.25.pow(currentLevel))
    val costSupplies = building.baseCostSupplies * (1.20.pow(currentLevel))
    val costOil = building.baseCostOil * (1.20.pow(currentLevel))

    val canAfford = currentGold >= costGold && currentSupplies >= costSupplies && currentOil >= costOil

    // Current output
    val currentOutput = if (building.isUnlocked && currentLevel > 0) {
        building.baseOutputPerSec * (1.2.pow(currentLevel - 1))
    } else 0.0

    val nextOutput = building.baseOutputPerSec * (1.2.pow(currentLevel))

    val iconVector: ImageVector = when (building.id) {
        "HQ" -> Icons.Default.Security
        "BARRACKS" -> Icons.Default.Person
        "SUPPLY_DEPOT" -> Icons.Default.Inventory2
        "OIL_REFINERY" -> Icons.Default.LocalGasStation
        "TANK_FACTORY" -> Icons.Default.Apartment
        "AIRFIELD" -> Icons.Default.Flight
        "RADAR_DISH" -> Icons.Default.Radar
        "TECH_LAB" -> Icons.Default.Science
        else -> Icons.Default.Home
    }

    val iconTint: Color = when (building.productionType) {
        "GOLD" -> TacticalAmber
        "SUPPLIES" -> CamoGreenPrimary
        "OIL" -> RadarCyan
        "POWER" -> ArtilleryRed
        else -> Color(0xFFA855F7)
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .border(
                width = 1.dp,
                color = if (building.isUnlocked) CamoBorder else CamoBorder.copy(alpha = 0.4f),
                shape = RoundedCornerShape(14.dp)
            )
            .testTag("building_card_${building.id}"),
        colors = CardDefaults.cardColors(
            containerColor = if (building.isUnlocked) CamoSurface else CamoDark.copy(alpha = 0.6f)
        )
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            // Header Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(CamoDark)
                            .border(1.dp, iconTint.copy(alpha = 0.5f), RoundedCornerShape(10.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        if (building.isUnlocked) {
                            Icon(
                                imageVector = iconVector,
                                contentDescription = building.nameTh,
                                tint = iconTint,
                                modifier = Modifier.size(24.dp)
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Default.Lock,
                                contentDescription = "Locked",
                                tint = Color.Gray,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column {
                        Text(
                            text = building.nameTh,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, fontSize = 15.sp),
                            color = if (building.isUnlocked) Color.White else Color.Gray
                        )
                        Text(
                            text = building.nameEn,
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                            color = iconTint
                        )
                    }
                }

                // Level Badge
                if (building.isUnlocked) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(CamoSurfaceVariant)
                            .border(0.8.dp, CamoBorder, RoundedCornerShape(8.dp))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = if (isMaxLevel) "MAX LV" else "Lv.$currentLevel / ${building.maxLevel}",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = TacticalAmber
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
                            text = "ยังไม่ปลดล็อก",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = ArtilleryRed
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Description
            Text(
                text = building.descriptionTh,
                style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
                color = Color.LightGray
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Production Metrics
            if (building.isUnlocked) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(CamoDark)
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "อัตราการผลิต:",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.Gray
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "+${formatNumber(currentOutput)}/s",
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                            color = iconTint
                        )
                        if (!isMaxLevel) {
                            Text(
                                text = " ➔ +${formatNumber(nextOutput)}/s",
                                style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                                color = CamoGreenPrimary
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                // Progress Bar
                LinearProgressIndicator(
                    progress = { (currentLevel.toFloat() / building.maxLevel).coerceIn(0f, 1f) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(4.dp)
                        .clip(CircleShape),
                    color = iconTint,
                    trackColor = CamoDark,
                )

                Spacer(modifier = Modifier.height(10.dp))
            }

            // Upgrade Action & Cost Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Cost Tag list
                if (!isMaxLevel) {
                    Column {
                        Text(
                            text = "ทรัพยากรที่ต้องใช้:",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                            color = Color.Gray
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            if (costGold > 0) {
                                CostBadge(
                                    icon = Icons.Default.MonetizationOn,
                                    amount = formatNumber(costGold),
                                    hasEnough = currentGold >= costGold,
                                    tint = TacticalAmber
                                )
                            }
                            if (costSupplies > 0) {
                                CostBadge(
                                    icon = Icons.Default.Inventory2,
                                    amount = formatNumber(costSupplies),
                                    hasEnough = currentSupplies >= costSupplies,
                                    tint = CamoGreenPrimary
                                )
                            }
                            if (costOil > 0) {
                                CostBadge(
                                    icon = Icons.Default.LocalGasStation,
                                    amount = formatNumber(costOil),
                                    hasEnough = currentOil >= costOil,
                                    tint = RadarCyan
                                )
                            }
                        }
                    }
                } else {
                    Text(
                        text = "ระดับสูงสุดแล้ว",
                        style = MaterialTheme.typography.bodySmall,
                        color = TacticalAmber
                    )
                }

                // Action Button
                if (!isMaxLevel) {
                    Button(
                        onClick = { onUpgrade(building.id) },
                        enabled = canAfford,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = CamoGreenPrimary,
                            contentColor = Color(0xFF052E16),
                            disabledContainerColor = CamoSurfaceVariant,
                            disabledContentColor = Color.Gray
                        ),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .height(36.dp)
                            .testTag("upgrade_btn_${building.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Upgrade,
                            contentDescription = "Upgrade",
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (building.isUnlocked) "อัปเกรด" else "ปลดล็อก",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun CostBadge(
    icon: ImageVector,
    amount: String,
    hasEnough: Boolean,
    tint: Color,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(4.dp))
            .background(if (hasEnough) CamoDark else ArtilleryRed.copy(alpha = 0.15f))
            .padding(horizontal = 5.dp, vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (hasEnough) tint else ArtilleryRed,
            modifier = Modifier.size(12.dp)
        )
        Spacer(modifier = Modifier.width(2.dp))
        Text(
            text = amount,
            style = MaterialTheme.typography.labelSmall.copy(
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = if (hasEnough) Color.White else ArtilleryRed
            )
        )
    }
}
