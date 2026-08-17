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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Psychology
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
import com.example.data.local.entities.ResearchTechEntity
import com.example.ui.theme.ArtilleryRed
import com.example.ui.theme.CamoBorder
import com.example.ui.theme.CamoDark
import com.example.ui.theme.CamoGreenPrimary
import com.example.ui.theme.CamoSurface
import com.example.ui.theme.CamoSurfaceVariant
import com.example.ui.theme.GemPink
import com.example.ui.theme.RadarCyan
import com.example.ui.theme.TacticalAmber
import kotlin.math.pow

@Composable
fun ResearchScreen(
    techs: List<ResearchTechEntity>,
    currentGold: Double,
    currentGems: Long,
    onResearch: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(14.dp)
    ) {
        // Research Header Card
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .border(1.dp, CamoBorder, RoundedCornerShape(14.dp)),
            colors = CardDefaults.cardColors(containerColor = CamoSurface)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF2E1065))
                        .border(1.dp, Color(0xFFA855F7), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Science, contentDescription = "R&D", tint = Color(0xFFA855F7), modifier = Modifier.size(24.dp))
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = "ศูนย์วิจัยเทคโนโลยีทางยุทธการ (Military R&D)",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = Color.White
                    )
                    Text(
                        text = "พัฒนาขีดความสามารถ เพิ่มพลังทำลายและผลผลิตถาวร",
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                        color = Color.LightGray
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Tech Items
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(techs) { tech ->
                val isMaxLevel = tech.level >= tech.maxLevel
                val costGold = tech.costGold * (1.4.pow(tech.level))
                val costGems = tech.costGems + (tech.level * 5L)

                val canAfford = currentGold >= costGold && currentGems >= costGems

                val icon: ImageVector = when (tech.category) {
                    "ATTACK" -> Icons.Default.Security
                    "DEFENSE" -> Icons.Default.Security
                    "ECONOMY" -> Icons.Default.MonetizationOn
                    else -> Icons.Default.Psychology
                }

                val tintColor = when (tech.category) {
                    "ATTACK" -> ArtilleryRed
                    "DEFENSE" -> RadarCyan
                    "ECONOMY" -> CamoGreenPrimary
                    else -> TacticalAmber
                }

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .border(1.dp, CamoBorder, RoundedCornerShape(12.dp))
                        .testTag("tech_card_${tech.id}"),
                    colors = CardDefaults.cardColors(containerColor = CamoSurface)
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
                                        .background(CamoDark)
                                        .border(1.dp, tintColor.copy(alpha = 0.5f), RoundedCornerShape(8.dp)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(icon, contentDescription = null, tint = tintColor, modifier = Modifier.size(20.dp))
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = tech.nameTh,
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        color = Color.White
                                    )
                                    Text(
                                        text = "โบนัสปัจจุบัน: +${(tech.level * tech.bonusPerLevelPercent).toInt()}%",
                                        style = MaterialTheme.typography.labelSmall.copy(color = tintColor, fontWeight = FontWeight.Bold)
                                    )
                                }
                            }

                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(CamoSurfaceVariant)
                                    .padding(horizontal = 6.dp, vertical = 3.dp)
                            ) {
                                Text(
                                    text = if (isMaxLevel) "MAX" else "Lv.${tech.level} / ${tech.maxLevel}",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, color = TacticalAmber)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        Text(
                            text = tech.descriptionTh,
                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                            color = Color.LightGray
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        LinearProgressIndicator(
                            progress = { (tech.level.toFloat() / tech.maxLevel).coerceIn(0f, 1f) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(4.dp)
                                .clip(CircleShape),
                            color = tintColor,
                            trackColor = CamoDark
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        // Cost & Research Button
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (!isMaxLevel) {
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    CostBadge(Icons.Default.MonetizationOn, formatNumber(costGold), currentGold >= costGold, TacticalAmber)
                                    CostBadge(Icons.Default.Diamond, "$costGems💎", currentGems >= costGems, GemPink)
                                }

                                Button(
                                    onClick = { onResearch(tech.id) },
                                    enabled = canAfford,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = Color(0xFFA855F7),
                                        contentColor = Color.White,
                                        disabledContainerColor = CamoSurfaceVariant,
                                        disabledContentColor = Color.Gray
                                    ),
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier
                                        .height(32.dp)
                                        .testTag("research_btn_${tech.id}")
                                ) {
                                    Icon(Icons.Default.Upgrade, contentDescription = "Upgrade", modifier = Modifier.size(14.dp))
                                    Spacer(modifier = Modifier.width(3.dp))
                                    Text("วิจัยพัฒนา", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold))
                                }
                            } else {
                                Text("วิจัยขั้นสูงสุดแล้ว", style = MaterialTheme.typography.bodySmall, color = TacticalAmber)
                            }
                        }
                    }
                }
            }
        }
    }
}
