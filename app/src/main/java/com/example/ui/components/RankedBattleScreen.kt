package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CrisisAlert
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.MilitaryTech
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.SportsMotorsports
import androidx.compose.material.icons.filled.Stars
import androidx.compose.material.icons.filled.Whatshot
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.entities.TankProfileEntity
import com.example.model.RankTier
import com.example.model.RankedCommanderOpponent
import com.example.model.SteelPlate3D
import com.example.model.TankBlock
import com.example.ui.theme.ArtilleryRed
import com.example.ui.theme.CamoBorder
import com.example.ui.theme.CamoDark
import com.example.ui.theme.CamoGreenPrimary
import com.example.ui.theme.CamoSurface
import com.example.ui.theme.CamoSurfaceVariant
import com.example.ui.theme.MetalGrey
import com.example.ui.theme.RadarCyan
import com.example.ui.theme.TacticalAmber

@Composable
fun RankedBattleScreen(
    profile: TankProfileEntity,
    activeBlueprintName: String,
    workshopBlocks: List<TankBlock>,
    steelPlates3D: List<SteelPlate3D>,
    onStartRankedDuel: (RankedCommanderOpponent) -> Unit,
    onNavigateToWorkshop: () -> Unit
) {
    val currentTier = profile.rankTier
    val nextTier = RankTier.values().getOrNull(currentTier.ordinal + 1)

    val currentTierMin = currentTier.minRp
    val currentTierMax = nextTier?.minRp ?: 10000
    val progress = if (currentTierMax > currentTierMin) {
        ((profile.rankPoints - currentTierMin).toFloat() / (currentTierMax - currentTierMin).toFloat()).coerceIn(0f, 1f)
    } else 1f

    val totalBattles = profile.winsCount + profile.lossesCount
    val winRate = if (totalBattles > 0) ((profile.winsCount.toFloat() / totalBattles) * 100f).toInt() else 100

    val opponents = remember(profile.rankPoints) {
        generateRankedOpponents(profile.rankPoints)
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 14.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // 1. Online Multiplayer Future Architecture Banner
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .border(1.dp, Color(0xFF0284C7).copy(alpha = 0.5f), RoundedCornerShape(12.dp)),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF031926))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Public,
                        contentDescription = null,
                        tint = RadarCyan,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = "🌐 สมรภูมิจัดอันดับ (Ranked Ladder & Arena)",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = Color.White
                        )
                        Text(
                            text = "ปลอดระบบทุนนิยม 100% — ไต่แรงค์ด้วยฝีมือการสร้างและทักษะการขับขี่ (เตรียมพร้อมระบบ Online ในอนาคต)",
                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 10.sp),
                            color = Color(0xFFBAE6FD)
                        )
                    }
                }
            }
        }

        // 2. Rank Tier Status Card
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .border(1.5.dp, Color(currentTier.colorHex), RoundedCornerShape(14.dp)),
                colors = CardDefaults.cardColors(
                    containerColor = CamoSurface
                )
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(Color(currentTier.colorHex).copy(alpha = 0.2f))
                                    .border(1.5.dp, Color(currentTier.colorHex), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = when (currentTier) {
                                        RankTier.RECRUIT -> Icons.Default.Shield
                                        RankTier.BRONZE -> Icons.Default.MilitaryTech
                                        RankTier.SILVER -> Icons.Default.MilitaryTech
                                        RankTier.GOLD -> Icons.Default.EmojiEvents
                                        RankTier.PLATINUM -> Icons.Default.Stars
                                        RankTier.DIAMOND -> Icons.Default.Security
                                        RankTier.MASTER -> Icons.Default.WorkspacePremium
                                        RankTier.LEGEND -> Icons.Default.AutoAwesome
                                    },
                                    contentDescription = null,
                                    tint = Color(currentTier.colorHex),
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = currentTier.titleTh,
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black),
                                    color = Color(currentTier.colorHex)
                                )
                                Text(
                                    text = "อันดับแต้มคะแนน RP: ${profile.rankPoints} แต้ม",
                                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                                    color = Color.LightGray
                                )
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = TacticalAmber.copy(alpha = 0.2f),
                            border = androidx.compose.foundation.BorderStroke(1.dp, TacticalAmber.copy(alpha = 0.5f))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(text = "🎖️ ${profile.medals} เหรียญ", fontWeight = FontWeight.Bold, fontSize = 11.sp, color = TacticalAmber)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Progress Bar to Next Rank
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "ความคืบหน้าสู่แรงค์ถัดไป",
                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 10.sp),
                            color = Color.Gray
                        )
                        Text(
                            text = if (nextTier != null) "${profile.rankPoints} / ${nextTier.minRp} RP" else "สูงสุด (MAX TIER)",
                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold),
                            color = RadarCyan
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    LinearProgressIndicator(
                        progress = progress,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(3.dp)),
                        color = Color(currentTier.colorHex),
                        trackColor = Color(0xFF1E293B)
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    // Combat Stats Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        CombatMetricBadge(label = "ชนะ", value = "${profile.winsCount} นัด", color = CamoGreenPrimary)
                        CombatMetricBadge(label = "แพ้", value = "${profile.lossesCount} นัด", color = ArtilleryRed)
                        CombatMetricBadge(label = "อัตราชนะ (Win Rate)", value = "$winRate%", color = RadarCyan)
                        CombatMetricBadge(label = "โบนัสคะแนน", value = "x${currentTier.tierMultiplier}", color = TacticalAmber)
                    }
                }
            }
        }

        // 3. Active Custom Tank Ready for Battle
        item {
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
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "🛠️ รถถังโมเดลที่ปรับแต่งพร้อมลงสนาม:",
                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 10.5.sp),
                            color = CamoGreenPrimary
                        )
                        Text(
                            text = activeBlueprintName,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = Color.White
                        )
                        Text(
                            text = "โครงสร้าง: ${workshopBlocks.size} บล็อก | แผ่นเกราะ 3D: ${steelPlates3D.size} ชิ้น (Creative Mode 100% Free)",
                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 10.sp),
                            color = Color.LightGray
                        )
                    }

                    Button(
                        onClick = onNavigateToWorkshop,
                        colors = ButtonDefaults.buttonColors(containerColor = CamoSurface),
                        border = androidx.compose.foundation.BorderStroke(1.dp, CamoGreenPrimary),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.height(34.dp).testTag("btn_edit_in_workshop")
                    ) {
                        Text(text = "แต่งเพิ่ม", fontSize = 11.sp, color = CamoGreenPrimary, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // 4. Opponents Section Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "⚔️ ท้าดวลผู้บัญชาการจัดอันดับ (Ranked Duels)",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = Color.White
                )
                Text(
                    text = "ชนะ = ได้รับ RP เพิ่มขึ้น",
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 10.sp),
                    color = RadarCyan
                )
            }
        }

        // 5. List of Matched Opponents
        items(opponents) { opponent ->
            OpponentDuelCard(
                opponent = opponent,
                onDuel = { onStartRankedDuel(opponent) }
            )
        }
    }
}

@Composable
fun OpponentDuelCard(
    opponent: RankedCommanderOpponent,
    onDuel: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .border(1.dp, Color(opponent.rankTier.colorHex).copy(alpha = 0.4f), RoundedCornerShape(12.dp))
            .testTag("opponent_card_${opponent.id}"),
        colors = CardDefaults.cardColors(containerColor = CamoSurface)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(modifier = Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(Color(opponent.rankTier.colorHex).copy(alpha = 0.25f))
                        .border(1.dp, Color(opponent.rankTier.colorHex), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.DirectionsCar,
                        contentDescription = null,
                        tint = Color(opponent.rankTier.colorHex),
                        modifier = Modifier.size(20.dp)
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = opponent.name,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = Color.White
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Surface(
                            shape = RoundedCornerShape(3.dp),
                            color = Color(opponent.rankTier.colorHex).copy(alpha = 0.3f)
                        ) {
                            Text(
                                text = opponent.rankTier.titleEn,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(opponent.rankTier.colorHex),
                                modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                            )
                        }
                    }
                    Text(
                        text = "โมเดล: ${opponent.tankModelName} (${opponent.tankWeightTons}T) | อาวุธ: ${opponent.mainWeaponName}",
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 10.sp),
                        color = Color.LightGray
                    )
                    Text(
                        text = "คะแนน ${opponent.rp} RP | อัตราชนะ ${opponent.winRatePercent}% | ระดับ: ${opponent.difficultyTh}",
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 9.5.sp),
                        color = RadarCyan
                    )
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            Button(
                onClick = onDuel,
                modifier = Modifier
                    .height(38.dp)
                    .testTag("btn_duel_${opponent.id}"),
                colors = ButtonDefaults.buttonColors(
                    containerColor = ArtilleryRed,
                    contentColor = Color.White
                ),
                shape = RoundedCornerShape(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Whatshot,
                    contentDescription = null,
                    modifier = Modifier.size(15.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(text = "ประลอง", fontWeight = FontWeight.Bold, fontSize = 11.sp)
            }
        }
    }
}

@Composable
fun CombatMetricBadge(label: String, value: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = label, style = MaterialTheme.typography.bodySmall.copy(fontSize = 9.sp), color = Color.Gray)
        Text(text = value, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, fontSize = 11.sp), color = color)
    }
}

private fun generateRankedOpponents(playerRp: Int): List<RankedCommanderOpponent> {
    return listOf(
        RankedCommanderOpponent(
            id = "opp_1",
            name = "Ace Raven",
            tankModelName = "VX-70 Striker",
            rankTier = if (playerRp < 800) RankTier.BRONZE else RankTier.SILVER,
            rp = (playerRp - 40).coerceAtLeast(100),
            winRatePercent = 58,
            tankWeightTons = 18.5f,
            mainWeaponName = "75mm Rapid Cannon",
            difficultyTh = "ปานกลาง (+60 RP)"
        ),
        RankedCommanderOpponent(
            id = "opp_2",
            name = "Commander Volkov",
            tankModelName = "T-84 Black Iron",
            rankTier = if (playerRp < 1500) RankTier.SILVER else RankTier.GOLD,
            rp = playerRp + 25,
            winRatePercent = 67,
            tankWeightTons = 36.0f,
            mainWeaponName = "120mm Smoothbore",
            difficultyTh = "ท้าทาย (+85 RP)"
        ),
        RankedCommanderOpponent(
            id = "opp_3",
            name = "General Ironclad",
            tankModelName = "Goliath Behemoth",
            rankTier = if (playerRp < 2500) RankTier.GOLD else RankTier.PLATINUM,
            rp = playerRp + 90,
            winRatePercent = 78,
            tankWeightTons = 62.0f,
            mainWeaponName = "155mm Siege Howitzer",
            difficultyTh = "บอสจัดอันดับ (+120 RP)"
        )
    )
}
