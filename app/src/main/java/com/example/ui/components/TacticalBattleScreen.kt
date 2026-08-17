package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AirplanemodeActive
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CrisisAlert
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Fireplace
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.LocalGasStation
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.CampaignStage
import com.example.model.GameDefaults
import com.example.ui.theme.ArtilleryRed
import com.example.ui.theme.CamoBorder
import com.example.ui.theme.CamoDark
import com.example.ui.theme.CamoGreenPrimary
import com.example.ui.theme.CamoSurface
import com.example.ui.theme.CamoSurfaceVariant
import com.example.ui.theme.GemPink
import com.example.ui.theme.HealthGreen
import com.example.ui.theme.HealthRed
import com.example.ui.theme.RadarCyan
import com.example.ui.theme.TacticalAmber
import com.example.viewmodel.BattleState
import kotlin.math.roundToInt

@Composable
fun TacticalBattleScreen(
    currentSector: Int,
    currentStage: Int,
    totalArmyPower: Double,
    battleState: BattleState?,
    onStartBattle: (CampaignStage) -> Unit,
    onCallAirstrike: () -> Unit,
    onCallArtillery: () -> Unit,
    onExitBattle: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (battleState != null) {
        // Active Real-time Combat Simulation Arena
        CombatArenaView(
            battle = battleState,
            totalArmyPower = totalArmyPower,
            onCallAirstrike = onCallAirstrike,
            onCallArtillery = onCallArtillery,
            onExitBattle = onExitBattle,
            modifier = modifier
        )
    } else {
        // Campaign Sector Map & Stage Selection
        CampaignSectorSelectView(
            currentSector = currentSector,
            currentStage = currentStage,
            totalArmyPower = totalArmyPower,
            onStartBattle = onStartBattle,
            modifier = modifier
        )
    }
}

@Composable
fun CampaignSectorSelectView(
    currentSector: Int,
    currentStage: Int,
    totalArmyPower: Double,
    onStartBattle: (CampaignStage) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedSectorIndex by remember { mutableIntStateOf((currentSector - 1).coerceIn(0, 2)) }

    val sectorStages = GameDefaults.CAMPAIGN_SECTORS.filter { it.sector == selectedSectorIndex + 1 }

    val sectorTitles = listOf(
        "Sector 1: กวาดล้างชายแดน",
        "Sector 2: ฐานทัพทะเลทราย",
        "Sector 3: ศึกจักรกลยักษ์"
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(14.dp)
    ) {
        // Sector Tabs
        TabRow(
            selectedTabIndex = selectedSectorIndex,
            containerColor = CamoSurface,
            contentColor = TacticalAmber,
            modifier = Modifier
                .clip(RoundedCornerShape(12.dp))
                .border(1.dp, CamoBorder, RoundedCornerShape(12.dp))
        ) {
            sectorTitles.forEachIndexed { index, title ->
                val isUnlocked = index + 1 <= currentSector
                Tab(
                    selected = selectedSectorIndex == index,
                    onClick = { if (isUnlocked) selectedSectorIndex = index },
                    enabled = isUnlocked,
                    text = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (!isUnlocked) {
                                Icon(Icons.Default.Lock, contentDescription = "Locked", modifier = Modifier.size(12.dp), tint = Color.Gray)
                                Spacer(modifier = Modifier.width(4.dp))
                            }
                            Text(
                                text = "Sector ${index + 1}",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = if (selectedSectorIndex == index) TacticalAmber else if (isUnlocked) Color.White else Color.Gray
                            )
                        }
                    },
                    modifier = Modifier.testTag("sector_tab_${index + 1}")
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Sector Banner Info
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
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = sectorTitles[selectedSectorIndex],
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = Color.White
                    )
                    Text(
                        text = "พลังรบกองทัพของคุณ: ${formatNumber(totalArmyPower)} ⚡",
                        style = MaterialTheme.typography.bodySmall,
                        color = CamoGreenPrimary
                    )
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(TacticalAmber.copy(alpha = 0.2f))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "5 ภารกิจย่อย",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = TacticalAmber
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Stages List
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(sectorStages) { stage ->
                val isUnlocked = (stage.sector < currentSector) || (stage.sector == currentSector && stage.stage <= currentStage)
                val isCompleted = (stage.sector < currentSector) || (stage.sector == currentSector && stage.stage < currentStage)
                val isPowerSufficient = totalArmyPower >= stage.enemyPower

                StageItemCard(
                    stage = stage,
                    isUnlocked = isUnlocked,
                    isCompleted = isCompleted,
                    isPowerSufficient = isPowerSufficient,
                    onStartBattle = { onStartBattle(stage) }
                )
            }
        }
    }
}

@Composable
fun StageItemCard(
    stage: CampaignStage,
    isUnlocked: Boolean,
    isCompleted: Boolean,
    isPowerSufficient: Boolean,
    onStartBattle: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .border(
                1.dp,
                if (stage.isBoss) ArtilleryRed.copy(alpha = 0.8f) else CamoBorder,
                RoundedCornerShape(12.dp)
            )
            .testTag("stage_card_${stage.sector}_${stage.stage}"),
        colors = CardDefaults.cardColors(
            containerColor = if (stage.isBoss) Color(0xFF221111) else CamoSurface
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
                            .size(38.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (stage.isBoss) ArtilleryRed else CamoDark)
                            .border(1.dp, if (stage.isBoss) TacticalAmber else CamoBorder, RoundedCornerShape(8.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        if (stage.isBoss) {
                            Icon(Icons.Default.Warning, contentDescription = "Boss", tint = Color.White, modifier = Modifier.size(22.dp))
                        } else {
                            Text(
                                text = "${stage.stage}",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = if (isCompleted) CamoGreenPrimary else Color.White
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(10.dp))

                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = stage.titleTh,
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = if (stage.isBoss) TacticalAmber else Color.White
                            )
                            if (isCompleted) {
                                Spacer(modifier = Modifier.width(6.dp))
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(CamoGreenPrimary.copy(alpha = 0.2f))
                                        .padding(horizontal = 4.dp, vertical = 1.dp)
                                ) {
                                    Text(
                                        text = "พิชิตแล้ว",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontSize = 9.sp,
                                            color = CamoGreenPrimary,
                                            fontWeight = FontWeight.Bold
                                        )
                                    )
                                }
                            }
                        }
                        Text(
                            text = "เป้าหมาย: ${stage.enemyNameTh}",
                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                            color = Color.LightGray
                        )
                    }
                }

                // Enemy Power Badge
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(if (isPowerSufficient) CamoDark else ArtilleryRed.copy(alpha = 0.2f))
                        .border(
                            0.8.dp,
                            if (isPowerSufficient) CamoGreenPrimary.copy(alpha = 0.5f) else ArtilleryRed,
                            RoundedCornerShape(6.dp)
                        )
                        .padding(horizontal = 6.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = "พลังรบ: ${formatNumber(stage.enemyPower)}",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isPowerSufficient) CamoGreenPrimary else ArtilleryRed
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Rewards Preview Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("รางวัล:", style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp), color = Color.Gray)
                    CostBadge(Icons.Default.MonetizationOn, formatNumber(stage.rewardGold), true, TacticalAmber)
                    CostBadge(Icons.Default.Inventory2, formatNumber(stage.rewardSupplies), true, CamoGreenPrimary)
                    if (stage.rewardOil > 0) {
                        CostBadge(Icons.Default.LocalGasStation, formatNumber(stage.rewardOil), true, RadarCyan)
                    }
                    if (stage.rewardGems > 0) {
                        CostBadge(Icons.Default.Diamond, "+${stage.rewardGems}", true, GemPink)
                    }
                    if (stage.rewardMedals > 0) {
                        CostBadge(Icons.Default.EmojiEvents, "+${stage.rewardMedals}", true, TacticalAmber)
                    }
                }

                Button(
                    onClick = onStartBattle,
                    enabled = isUnlocked,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (stage.isBoss) ArtilleryRed else CamoGreenPrimary,
                        contentColor = if (stage.isBoss) Color.White else Color(0xFF052E16),
                        disabledContainerColor = CamoSurfaceVariant,
                        disabledContentColor = Color.Gray
                    ),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier
                        .height(32.dp)
                        .testTag("start_battle_btn_${stage.sector}_${stage.stage}")
                ) {
                    Icon(
                        imageVector = if (isUnlocked) Icons.Default.PlayArrow else Icons.Default.Lock,
                        contentDescription = "Attack",
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(3.dp))
                    Text(
                        text = if (isCompleted) "สู้ซ้ำ" else "เข้าโจมตี",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold)
                    )
                }
            }
        }
    }
}

@Composable
fun CombatArenaView(
    battle: BattleState,
    totalArmyPower: Double,
    onCallAirstrike: () -> Unit,
    onCallArtillery: () -> Unit,
    onExitBattle: () -> Unit,
    modifier: Modifier = Modifier
) {
    val listState = rememberLazyListState()
    val infiniteTransition = rememberInfiniteTransition(label = "battlePulse")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 1.0f,
        targetValue = 1.05f,
        animationSpec = infiniteRepeatable(
            animation = tween(600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "combatPulse"
    )

    LaunchedEffect(battle.combatLogs.size) {
        if (battle.combatLogs.isNotEmpty()) {
            listState.animateScrollToItem(battle.combatLogs.size - 1)
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(14.dp)
    ) {
        // Top Arena Bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onExitBattle,
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(CamoSurface)
                    .testTag("exit_battle_btn")
            ) {
                Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = battle.stage.titleTh,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = Color.White
                )
                Text(
                    text = if (battle.isFighting) "⚡ สมรภูมิกำลังปะทะดุเดือด!" else if (battle.isVictory) "🏆 ได้รับชัยชนะ!" else "💀 กองทัพพ่ายแพ้",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (battle.isVictory) CamoGreenPrimary else if (battle.isDefeat) ArtilleryRed else TacticalAmber
                )
            }

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .background(ArtilleryRed.copy(alpha = 0.3f))
                    .padding(horizontal = 6.dp, vertical = 3.dp)
            ) {
                Text("COMBAT", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, color = ArtilleryRed))
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Versus Health Bars Card
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .border(1.dp, CamoBorder, RoundedCornerShape(16.dp)),
            colors = CardDefaults.cardColors(containerColor = CamoDark)
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                // Enemy Section (Top)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(ArtilleryRed),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Warning, contentDescription = "Enemy", tint = Color.White, modifier = Modifier.size(18.dp))
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = battle.stage.enemyNameTh,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = ArtilleryRed
                        )
                    }

                    Text(
                        text = "HP: ${battle.enemyCurrentHp.roundToInt()} / ${battle.enemyMaxHp.roundToInt()}",
                        style = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold),
                        color = Color.White
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                LinearProgressIndicator(
                    progress = { (battle.enemyCurrentHp / battle.enemyMaxHp).toFloat().coerceIn(0f, 1f) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp)
                        .clip(CircleShape),
                    color = HealthRed,
                    trackColor = CamoSurfaceVariant
                )

                Spacer(modifier = Modifier.height(16.dp))

                // VS Badge in Center
                Box(
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                        .scale(pulseScale)
                        .clip(CircleShape)
                        .background(TacticalAmber)
                        .padding(horizontal = 12.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = "VS",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black, color = Color.Black)
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Player Army Section (Bottom)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(CamoGreenPrimary),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Security, contentDescription = "Ally", tint = Color.Black, modifier = Modifier.size(18.dp))
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "กองทัพของเรา (Vanguard Army)",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = CamoGreenPrimary
                        )
                    }

                    Text(
                        text = "HP: ${battle.playerCurrentHp.roundToInt()} / ${battle.playerMaxHp.roundToInt()}",
                        style = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold),
                        color = Color.White
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                LinearProgressIndicator(
                    progress = { (battle.playerCurrentHp / battle.playerMaxHp).toFloat().coerceIn(0f, 1f) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp)
                        .clip(CircleShape),
                    color = HealthGreen,
                    trackColor = CamoSurfaceVariant
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Tactical Support Skills Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Airstrike Skill
            val isAirstrikeReady = battle.isFighting && battle.airstrikeCooldownSec == 0
            Button(
                onClick = onCallAirstrike,
                enabled = isAirstrikeReady,
                colors = ButtonDefaults.buttonColors(
                    containerColor = TacticalAmber,
                    contentColor = Color.Black,
                    disabledContainerColor = CamoSurfaceVariant,
                    disabledContentColor = Color.Gray
                ),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .weight(1f)
                    .height(42.dp)
                    .testTag("call_airstrike_btn")
            ) {
                Icon(Icons.Default.AirplanemodeActive, contentDescription = "Airstrike", modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = if (battle.airstrikeCooldownSec > 0) "ทิ้งระเบิด (${battle.airstrikeCooldownSec}s)" else "✈️ ทิ้งระเบิด",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
                )
            }

            // Artillery Barrage Skill
            val isArtilleryReady = battle.isFighting && battle.artilleryCooldownSec == 0
            Button(
                onClick = onCallArtillery,
                enabled = isArtilleryReady,
                colors = ButtonDefaults.buttonColors(
                    containerColor = ArtilleryRed,
                    contentColor = Color.White,
                    disabledContainerColor = CamoSurfaceVariant,
                    disabledContentColor = Color.Gray
                ),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .weight(1f)
                    .height(42.dp)
                    .testTag("call_artillery_btn")
            ) {
                Icon(Icons.Default.CrisisAlert, contentDescription = "Artillery", modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = if (battle.artilleryCooldownSec > 0) "ปืนใหญ่ (${battle.artilleryCooldownSec}s)" else "💥 ระดมยิง",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Combat Logs Box
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .clip(RoundedCornerShape(12.dp))
                .border(1.dp, CamoBorder, RoundedCornerShape(12.dp)),
            colors = CardDefaults.cardColors(containerColor = CamoSurface)
        ) {
            Column(modifier = Modifier.padding(10.dp)) {
                Text(
                    text = "📡 รายงานยุทธการเรียลไทม์:",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = RadarCyan
                )
                Spacer(modifier = Modifier.height(6.dp))
                LazyColumn(
                    state = listState,
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    items(battle.combatLogs) { log ->
                        Text(
                            text = log,
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontSize = 11.sp,
                                fontFamily = FontFamily.Monospace
                            ),
                            color = when {
                                log.contains("🏆") -> CamoGreenPrimary
                                log.contains("✈️") -> TacticalAmber
                                log.contains("💥") -> Color(0xFFFCA5A5)
                                log.contains("💀") -> ArtilleryRed
                                else -> Color.LightGray
                            }
                        )
                    }
                }
            }
        }

        // Post-Battle Result Banner (Victory / Defeat)
        if (battle.isVictory) {
            Spacer(modifier = Modifier.height(10.dp))
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .border(1.5.dp, CamoGreenPrimary, RoundedCornerShape(12.dp)),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF0F2E1B))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "🏆 ได้รับชัยชนะในสมรภูมิ! ได้รับของรางวัลยุทธการ:",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = CamoGreenPrimary
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        CostBadge(Icons.Default.MonetizationOn, "+${formatNumber(battle.stage.rewardGold)}", true, TacticalAmber)
                        CostBadge(Icons.Default.Inventory2, "+${formatNumber(battle.stage.rewardSupplies)}", true, CamoGreenPrimary)
                        if (battle.stage.rewardOil > 0) {
                            CostBadge(Icons.Default.LocalGasStation, "+${formatNumber(battle.stage.rewardOil)}", true, RadarCyan)
                        }
                        if (battle.stage.rewardGems > 0) {
                            CostBadge(Icons.Default.Diamond, "+${battle.stage.rewardGems}💎", true, GemPink)
                        }
                        if (battle.stage.rewardMedals > 0) {
                            CostBadge(Icons.Default.EmojiEvents, "+${battle.stage.rewardMedals}🎖️", true, TacticalAmber)
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Button(
                        onClick = onExitBattle,
                        colors = ButtonDefaults.buttonColors(containerColor = CamoGreenPrimary, contentColor = Color(0xFF052E16)),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth().height(36.dp)
                    ) {
                        Text("กลับสู่แผนที่ยุทธการ", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold))
                    }
                }
            }
        } else if (battle.isDefeat) {
            Spacer(modifier = Modifier.height(10.dp))
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .border(1.5.dp, ArtilleryRed, RoundedCornerShape(12.dp)),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF2E1111))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "💀 กองทัพพ่ายแพ้! กรุณาเกณฑ์ทหารและอัปเกรดอาวุธเพิ่มเติม",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = ArtilleryRed
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Button(
                        onClick = onExitBattle,
                        colors = ButtonDefaults.buttonColors(containerColor = ArtilleryRed, contentColor = Color.White),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth().height(36.dp)
                    ) {
                        Text("ถอยทัพเพื่อจัดกระบวนรบใหม่", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold))
                    }
                }
            }
        }
    }
}
