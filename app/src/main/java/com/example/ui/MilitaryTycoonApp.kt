package com.example.ui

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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Apartment
import androidx.compose.material.icons.filled.CrisisAlert
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.MilitaryTech
import androidx.compose.material.icons.filled.Science
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.components.BaseOverviewCanvas
import com.example.ui.components.BuildingUpgradeCard
import com.example.ui.components.MilitaryUnitCard
import com.example.ui.components.OfficersAndPrestigeScreen
import com.example.ui.components.OfflineEarningsDialog
import com.example.ui.components.PrestigeConfirmDialog
import com.example.ui.components.QuestsDialog
import com.example.ui.components.ResearchScreen
import com.example.ui.components.ResourceHeader
import com.example.ui.components.TacticalBattleScreen
import com.example.ui.theme.ArtilleryRed
import com.example.ui.theme.CamoBorder
import com.example.ui.theme.CamoDark
import com.example.ui.theme.CamoGreenPrimary
import com.example.ui.theme.CamoSurface
import com.example.ui.theme.CamoSurfaceVariant
import com.example.ui.theme.TacticalAmber
import com.example.viewmodel.GameTab
import com.example.viewmodel.MilitaryTycoonViewModel

@Composable
fun MilitaryTycoonApp(
    viewModel: MilitaryTycoonViewModel
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    var showQuestsDialog by remember { mutableStateOf(false) }

    LaunchedEffect(uiState.messageSnackbar) {
        uiState.messageSnackbar?.let { message ->
            snackbarHostState.showSnackbar(message)
            viewModel.dismissSnackbar()
        }
    }

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding(),
        containerColor = CamoDark,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            ResourceHeader(
                profile = uiState.profile,
                totalPower = uiState.totalPower,
                goldPerSec = uiState.goldPerSec,
                suppliesPerSec = uiState.suppliesPerSec,
                oilPerSec = uiState.oilPerSec,
                boostRemainingSec = uiState.boostRemainingSec,
                unclaimedQuestCount = uiState.quests.count { it.isCompleted && !it.isClaimed },
                onOpenQuests = { showQuestsDialog = true },
                onActivateBoost = { viewModel.activateBoost() }
            )
        },
        bottomBar = {
            // If in active battle, hide bottom bar for full focus immersion
            if (uiState.battleState == null) {
                TacticalBottomBar(
                    selectedTab = uiState.selectedTab,
                    onSelectTab = { viewModel.selectTab(it) }
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (uiState.selectedTab) {
                GameTab.BASE -> {
                    // Base Management & Buildings
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 14.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        item {
                            Spacer(modifier = Modifier.height(4.dp))
                            // Interactive 2.5D Base Canvas
                            BaseOverviewCanvas(
                                buildings = uiState.buildings,
                                floatingTexts = uiState.floatingTexts,
                                comboCount = uiState.tapComboCount,
                                onTapCommand = { viewModel.tapCommandStrike() },
                                onBuildingSelected = { /* select building */ }
                            )
                        }

                        item {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "สิ่งก่อสร้างในฐานทัพ (Base Facilities)",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = Color.White
                                )
                                Text(
                                    text = "${uiState.buildings.count { it.isUnlocked }} / ${uiState.buildings.size} ปลดล็อกแล้ว",
                                    style = MaterialTheme.typography.labelSmall.copy(color = CamoGreenPrimary, fontWeight = FontWeight.Bold)
                                )
                            }
                        }

                        items(uiState.buildings) { building ->
                            BuildingUpgradeCard(
                                building = building,
                                currentGold = uiState.profile.gold,
                                currentSupplies = uiState.profile.supplies,
                                currentOil = uiState.profile.oil,
                                onUpgrade = { viewModel.upgradeBuilding(it) }
                            )
                        }

                        item { Spacer(modifier = Modifier.height(16.dp)) }
                    }
                }

                GameTab.ARMY -> {
                    // Army Units Recruitment & Upgrade
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 14.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        item {
                            Spacer(modifier = Modifier.height(6.dp))
                            // Army Summary Card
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
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(
                                            text = "ศูนย์ระดมพลและกำลังรบ (Army Roster)",
                                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                            color = Color.White
                                        )
                                        Text(
                                            text = "เกณฑ์กำลังพลเพื่อเพิ่มแสนยานุภาพและพร้อมทำศึก",
                                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                                            color = Color.LightGray
                                        )
                                    }
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(ArtilleryRed.copy(alpha = 0.2f))
                                            .padding(horizontal = 8.dp, vertical = 4.dp)
                                    ) {
                                        Text(
                                            text = "กำลังพลรวม: ${uiState.armyUnits.sumOf { it.count }}",
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, color = ArtilleryRed)
                                        )
                                    }
                                }
                            }
                        }

                        items(uiState.armyUnits) { unit ->
                            MilitaryUnitCard(
                                unit = unit,
                                currentGold = uiState.profile.gold,
                                currentSupplies = uiState.profile.supplies,
                                currentOil = uiState.profile.oil,
                                currentGems = uiState.profile.gems,
                                onRecruit = { unitId, amount -> viewModel.recruitUnit(unitId, amount) },
                                onLevelUp = { unitId -> viewModel.upgradeUnitLevel(unitId) }
                            )
                        }

                        item { Spacer(modifier = Modifier.height(16.dp)) }
                    }
                }

                GameTab.BATTLE -> {
                    // Warfront Campaign Map & Combat Simulation
                    TacticalBattleScreen(
                        currentSector = uiState.profile.currentSector,
                        currentStage = uiState.profile.currentStage,
                        totalArmyPower = uiState.totalPower,
                        battleState = uiState.battleState,
                        onStartBattle = { viewModel.startBattle(it) },
                        onCallAirstrike = { viewModel.callAirstrike() },
                        onCallArtillery = { viewModel.callArtilleryBarrage() },
                        onExitBattle = { viewModel.exitBattle() }
                    )
                }

                GameTab.TECH -> {
                    // Research Tree
                    ResearchScreen(
                        techs = uiState.techs,
                        currentGold = uiState.profile.gold,
                        currentGems = uiState.profile.gems,
                        onResearch = { viewModel.researchTech(it) }
                    )
                }

                GameTab.OFFICERS -> {
                    // Officers & Prestige Rebirth
                    val calculatedMedals = viewModel.calculatePrestigeMedalsGained(uiState.profile.gold, uiState.totalPower)
                    OfficersAndPrestigeScreen(
                        profile = uiState.profile,
                        totalArmyPower = uiState.totalPower,
                        activeOfficer = uiState.activeOfficer,
                        onSelectOfficer = { viewModel.selectOfficer(it) },
                        onRequestPrestigeDialog = { viewModel.setPrestigeDialogVisible(true) },
                        calculatedMedals = calculatedMedals
                    )
                }
            }

            // Dialogs
            if (showQuestsDialog) {
                QuestsDialog(
                    quests = uiState.quests,
                    onClaimQuest = { viewModel.claimQuest(it) },
                    onDismiss = { showQuestsDialog = false }
                )
            }

            uiState.offlineEarnings?.let { earnings ->
                OfflineEarningsDialog(
                    earnings = earnings,
                    onClaim = { viewModel.claimOfflineReward() }
                )
            }

            if (uiState.showPrestigeDialog) {
                val medals = viewModel.calculatePrestigeMedalsGained(uiState.profile.gold, uiState.totalPower)
                PrestigeConfirmDialog(
                    medalsGained = medals,
                    onConfirm = { viewModel.confirmPrestige() },
                    onDismiss = { viewModel.setPrestigeDialogVisible(false) }
                )
            }
        }
    }
}

@Composable
fun TacticalBottomBar(
    selectedTab: GameTab,
    onSelectTab: (GameTab) -> Unit,
    modifier: Modifier = Modifier
) {
    NavigationBar(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp))
            .border(1.dp, CamoBorder, RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp)),
        containerColor = CamoSurface,
        contentColor = Color.White,
        tonalElevation = 8.dp
    ) {
        GameTab.values().forEach { tab ->
            val isSelected = selectedTab == tab
            val icon: ImageVector = when (tab) {
                GameTab.BASE -> Icons.Default.Apartment
                GameTab.ARMY -> Icons.Default.Group
                GameTab.BATTLE -> Icons.Default.CrisisAlert
                GameTab.TECH -> Icons.Default.Science
                GameTab.OFFICERS -> Icons.Default.MilitaryTech
            }

            NavigationBarItem(
                selected = isSelected,
                onClick = { onSelectTab(tab) },
                icon = {
                    Icon(
                        imageVector = icon,
                        contentDescription = tab.titleTh,
                        modifier = Modifier.size(20.dp)
                    )
                },
                label = {
                    Text(
                        text = tab.titleTh,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                            fontSize = 10.sp
                        )
                    )
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = Color(0xFF052E16),
                    selectedTextColor = TacticalAmber,
                    indicatorColor = CamoGreenPrimary,
                    unselectedIconColor = Color.Gray,
                    unselectedTextColor = Color.Gray
                ),
                modifier = Modifier.testTag("nav_tab_${tab.name.lowercase()}")
            )
        }
    }
}
