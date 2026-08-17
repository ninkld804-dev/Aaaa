package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.LocalGasStation
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.MilitaryTech
import androidx.compose.material.icons.filled.Security
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.entities.GameProfileEntity
import com.example.ui.theme.ArtilleryRed
import com.example.ui.theme.CamoBorder
import com.example.ui.theme.CamoDark
import com.example.ui.theme.CamoGreenPrimary
import com.example.ui.theme.CamoSurface
import com.example.ui.theme.GemPink
import com.example.ui.theme.RadarCyan
import com.example.ui.theme.TacticalAmber
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ResourceHeader(
    profile: GameProfileEntity,
    totalPower: Double,
    goldPerSec: Double,
    suppliesPerSec: Double,
    oilPerSec: Double,
    boostRemainingSec: Int,
    unclaimedQuestCount: Int,
    onOpenQuests: () -> Unit,
    onActivateBoost: () -> Unit,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val boostGlowScale by infiniteTransition.animateFloat(
        initialValue = 1.0f,
        targetValue = 1.06f,
        animationSpec = infiniteRepeatable(
            animation = tween(800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "boostScale"
    )

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .border(1.dp, CamoBorder, RoundedCornerShape(bottomStart = 16.dp, bottomEnd = 16.dp)),
        color = CamoSurface,
        shape = RoundedCornerShape(bottomStart = 16.dp, bottomEnd = 16.dp),
        shadowElevation = 6.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp)
        ) {
            // Top Row: Commander Info & Action Badges
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(Brush.radialGradient(listOf(TacticalAmber, CamoDark)))
                            .border(1.5.dp, TacticalAmber, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.MilitaryTech,
                            contentDescription = "Rank",
                            tint = Color.White,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = profile.baseName,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = Color.White,
                            maxLines = 1
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "${profile.commanderRank} • ยศ Lv.${profile.rankLevel}",
                                style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                                color = TacticalAmber
                            )
                            if (profile.prestigeMultiplier > 1.0) {
                                Spacer(modifier = Modifier.width(4.dp))
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(TacticalAmber.copy(alpha = 0.2f))
                                        .padding(horizontal = 4.dp, vertical = 1.dp)
                                ) {
                                    Text(
                                        text = "${String.format("%.1f", profile.prestigeMultiplier)}x ผลิต",
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, fontWeight = FontWeight.Bold),
                                        color = TacticalAmber
                                    )
                                }
                            }
                        }
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    // 2X Speed Boost Button
                    if (boostRemainingSec > 0) {
                        Box(
                            modifier = Modifier
                                .scale(boostGlowScale)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Brush.horizontalGradient(listOf(TacticalAmber, ArtilleryRed)))
                                .clickable { onActivateBoost() }
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                                .testTag("active_boost_indicator"),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Bolt, contentDescription = "Boost", tint = Color.White, modifier = Modifier.size(16.dp))
                                Text(
                                    text = "2X (${boostRemainingSec}s)",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = Color.White
                                )
                            }
                        }
                    } else {
                        Button(
                            onClick = onActivateBoost,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = TacticalAmber.copy(alpha = 0.2f),
                                contentColor = TacticalAmber
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .height(32.dp)
                                .border(1.dp, TacticalAmber.copy(alpha = 0.6f), RoundedCornerShape(12.dp))
                                .testTag("activate_boost_button")
                        ) {
                            Icon(Icons.Default.Bolt, contentDescription = "Boost", modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(2.dp))
                            Text("เร่ง 2X (10💎)", style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp))
                        }
                    }

                    Spacer(modifier = Modifier.width(6.dp))

                    // Quests Badge
                    IconButton(
                        onClick = onOpenQuests,
                        modifier = Modifier
                            .size(36.dp)
                            .testTag("quests_button")
                    ) {
                        BadgedBox(
                            badge = {
                                if (unclaimedQuestCount > 0) {
                                    Badge(
                                        containerColor = ArtilleryRed,
                                        contentColor = Color.White
                                    ) {
                                        Text(unclaimedQuestCount.toString())
                                    }
                                }
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Default.Assignment,
                                contentDescription = "Quests",
                                tint = if (unclaimedQuestCount > 0) TacticalAmber else Color.White
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Resource Grid
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
                maxItemsInEachRow = 3
            ) {
                // Gold
                ResourceChip(
                    icon = Icons.Default.MonetizationOn,
                    iconColor = TacticalAmber,
                    value = formatNumber(profile.gold),
                    rate = "+${formatNumber(goldPerSec)}/s",
                    label = "เงินทุน"
                )

                // Supplies
                ResourceChip(
                    icon = Icons.Default.Inventory2,
                    iconColor = CamoGreenPrimary,
                    value = formatNumber(profile.supplies),
                    rate = "+${formatNumber(suppliesPerSec)}/s",
                    label = "เสบียง"
                )

                // Oil
                ResourceChip(
                    icon = Icons.Default.LocalGasStation,
                    iconColor = RadarCyan,
                    value = formatNumber(profile.oil),
                    rate = "+${formatNumber(oilPerSec)}/s",
                    label = "น้ำมัน"
                )

                // Gems
                ResourceChip(
                    icon = Icons.Default.Diamond,
                    iconColor = GemPink,
                    value = formatNumber(profile.gems.toDouble()),
                    rate = "เพชร",
                    label = "เพชรยุทธวิธี"
                )

                // Medals
                ResourceChip(
                    icon = Icons.Default.EmojiEvents,
                    iconColor = TacticalAmber,
                    value = profile.medals.toString(),
                    rate = "เหรียญยศ",
                    label = "เกียรติยศ"
                )

                // Army Power
                ResourceChip(
                    icon = Icons.Default.Security,
                    iconColor = ArtilleryRed,
                    value = formatNumber(totalPower),
                    rate = "พลังรบ",
                    label = "แสนยานุภาพ"
                )
            }
        }
    }
}

@Composable
fun ResourceChip(
    icon: ImageVector,
    iconColor: Color,
    value: String,
    rate: String,
    label: String,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(CamoDark)
            .border(0.8.dp, CamoBorder, RoundedCornerShape(8.dp))
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = iconColor,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(5.dp))
            Column {
                Text(
                    text = value,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        fontFamily = FontFamily.Monospace
                    ),
                    color = Color.White
                )
                Text(
                    text = rate,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 9.sp,
                        color = iconColor.copy(alpha = 0.85f)
                    )
                )
            }
        }
    }
}

fun formatNumber(value: Double): String {
    return when {
        value >= 1_000_000_000 -> String.format("%.2fB", value / 1_000_000_000.0)
        value >= 1_000_000 -> String.format("%.2fM", value / 1_000_000.0)
        value >= 1_000 -> String.format("%.1fK", value / 1_000.0)
        else -> value.roundToInt().toString()
    }
}
