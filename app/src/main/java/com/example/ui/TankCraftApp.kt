package com.example.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CrisisAlert
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.MilitaryTech
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.SportsMotorsports
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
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
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.model.RenderViewMode
import com.example.ui.components.PartUpgradesScreen
import com.example.ui.components.StageSelectionScreen
import com.example.ui.components.Tank3DSimulationCanvas
import com.example.ui.components.TankDriveHud
import com.example.ui.components.TankSimulationCanvas
import com.example.ui.components.TankWorkshopScreen
import com.example.ui.theme.ArtilleryRed
import com.example.ui.theme.CamoBorder
import com.example.ui.theme.CamoDark
import com.example.ui.theme.CamoGreenPrimary
import com.example.ui.theme.CamoSurface
import com.example.ui.theme.RadarCyan
import com.example.ui.theme.TacticalAmber
import com.example.viewmodel.TankAppTab
import com.example.viewmodel.TankCraftViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TankCraftApp(
    viewModel: TankCraftViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.notificationMessage) {
        uiState.notificationMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.dismissNotification()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(CamoGreenPrimary),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.DirectionsCar,
                                    contentDescription = null,
                                    tint = Color(0xFF052E16),
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text(
                                    text = "TANK CRAFT",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black),
                                    color = Color.White
                                )
                                Text(
                                    text = "Physics Battle & Sandbox",
                                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 9.sp),
                                    color = CamoGreenPrimary
                                )
                            }
                        }

                        // Resource Pill Bar
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            ResourceBadge(icon = "🪙", amount = uiState.profile.gold.toString(), color = TacticalAmber)
                            ResourceBadge(icon = "⚙️", amount = uiState.profile.scrapMetal.toString(), color = Color.LightGray)
                            ResourceBadge(icon = "🎖️", amount = uiState.profile.medals.toString(), color = CamoGreenPrimary)
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = CamoDark
                )
            )
        },
        bottomBar = {
            // Show bottom navigation bar on all tabs except during active Drive simulation to maximize viewport
            if (uiState.currentTab != TankAppTab.DRIVE || !uiState.isSimulationRunning) {
                NavigationBar(
                    containerColor = CamoDark,
                    modifier = Modifier.border(0.5.dp, CamoBorder, RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp))
                ) {
                    TankAppTab.values().forEach { tab ->
                        val isSelected = uiState.currentTab == tab
                        NavigationBarItem(
                            selected = isSelected,
                            onClick = { viewModel.selectTab(tab) },
                            icon = {
                                Icon(
                                    imageVector = when (tab) {
                                        TankAppTab.WORKSHOP -> Icons.Default.Build
                                        TankAppTab.DRIVE -> Icons.Default.SportsMotorsports
                                        TankAppTab.STAGES -> Icons.Default.MilitaryTech
                                        TankAppTab.UPGRADES -> Icons.Default.Science
                                    },
                                    contentDescription = tab.titleTh,
                                    modifier = Modifier.size(20.dp)
                                )
                            },
                            label = {
                                Text(
                                    text = tab.titleTh,
                                    fontSize = 11.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                )
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = Color(0xFF052E16),
                                selectedTextColor = CamoGreenPrimary,
                                indicatorColor = CamoGreenPrimary,
                                unselectedIconColor = Color.Gray,
                                unselectedTextColor = Color.Gray
                            ),
                            modifier = Modifier.testTag("nav_tab_${tab.name.lowercase()}")
                        )
                    }
                }
            }
        },
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        containerColor = CamoDark
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            when (uiState.currentTab) {
                TankAppTab.WORKSHOP -> {
                    TankWorkshopScreen(
                        blocks = uiState.workshopBlocks,
                        renderViewMode = uiState.renderViewMode,
                        steelPlates3D = uiState.steelPlates3D,
                        selectedPlateId = uiState.selectedPlateId,
                        selectedCategory = uiState.selectedCategory,
                        selectedPartType = uiState.selectedPartType,
                        isEraseMode = uiState.isEraseMode,
                        totalWeight = uiState.totalWeight,
                        totalHp = uiState.totalHp,
                        totalFirepower = uiState.totalFirepower,
                        speedRating = uiState.speedRating,
                        wheelCount = uiState.wheelCount,
                        hasCore = uiState.hasCore,
                        total3DSteelCost = uiState.total3DSteelCost,
                        centerOfMass3D = uiState.centerOfMass3D,
                        blueprints = uiState.blueprints,
                        activeBlueprintName = uiState.activeBlueprint.name,
                        isNerdEngineerMode = uiState.isNerdEngineerMode,
                        onToggleNerdEngineerMode = { viewModel.toggleNerdEngineerMode() },
                        onToggleRenderViewMode = { viewModel.toggleRenderViewMode() },
                        onSelectPlate = { viewModel.selectPlate(it) },
                        onAddPlate = { viewModel.addCustomPlate() },
                        onUpdatePlate = { viewModel.updatePlate(it) },
                        onDeletePlate = { viewModel.deletePlate(it) },
                        onDuplicatePlate = { viewModel.duplicatePlate(it) },
                        onAttachWeapon = { type, ammo -> uiState.selectedPlateId?.let { id -> viewModel.attachWeaponToPlate(id, type, ammo) } },
                        onRemoveWeapon = { uiState.selectedPlateId?.let { id -> viewModel.removeWeaponFromPlate(id) } },
                        onSelectCategory = { viewModel.setSelectedCategory(it) },
                        onSelectPartType = { viewModel.setSelectedPartType(it) },
                        onToggleEraseMode = { viewModel.toggleEraseMode() },
                        onGridCellClicked = { gx, gy -> viewModel.onGridCellClicked(gx, gy) },
                        onClearWorkshop = { viewModel.clearWorkshop() },
                        onLoadBlueprint = { viewModel.loadBlueprint(it) },
                        onSaveNewBlueprint = { viewModel.saveCurrentAsNewBlueprint(it) },
                        onStartTestDrive = { viewModel.startDriveSimulation() }
                    )
                }

                TankAppTab.DRIVE -> {
                    val phys = uiState.physicsState
                    if (phys != null) {
                        Box(modifier = Modifier.fillMaxSize()) {
                            if (uiState.renderViewMode == RenderViewMode.MODE_3D_MESH) {
                                Tank3DSimulationCanvas(
                                    physicsState = phys,
                                    stage = uiState.selectedStage,
                                    plates3D = uiState.steelPlates3D
                                )
                            } else {
                                TankSimulationCanvas(
                                    physicsState = phys,
                                    stage = uiState.selectedStage
                                )
                            }
                            TankDriveHud(
                                physicsState = phys,
                                stage = uiState.selectedStage,
                                renderViewMode = uiState.renderViewMode,
                                onToggleRenderViewMode = { viewModel.toggleRenderViewMode() },
                                onToggleNerdEngineerMode = { viewModel.toggleNerdEngineerMode() },
                                onSetThrottle = { viewModel.setThrottle(it) },
                                onSetTilt = { viewModel.setTilt(it) },
                                onSetNitro = { viewModel.setNitro(it) },
                                onFireCannon = { viewModel.fireCannon() },
                                onFireRockets = { viewModel.fireRockets() },
                                onActivateShield = { viewModel.activateShield() },
                                onSetGunElevation = { viewModel.setGunElevation(it) },
                                onAdjustGunElevation = { viewModel.adjustGunElevation(it) },
                                onRespawnDummies = { viewModel.respawnTargetDummies() },
                                onResetBenchmarkStats = { viewModel.resetBenchmarkStats() },
                                onToggleCppPhysics = { viewModel.toggleCppPhysicsKernel() },
                                onRestartDrive = { viewModel.restartCurrentDrive() },
                                onReturnToWorkshop = { viewModel.returnToWorkshop() },
                                showVictoryDialog = uiState.showVictoryDialog,
                                showDefeatDialog = uiState.showDefeatDialog
                            )
                        }
                    } else {
                        // Empty drive state prompt
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = "พร้อมเริ่มการทดสอบขับขี่และสู้รบ!",
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                color = Color.White
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "ด่านที่เลือก: ${uiState.selectedStage.titleTh}",
                                color = TacticalAmber,
                                fontSize = 14.sp
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            androidx.compose.material3.Button(
                                onClick = { viewModel.startDriveSimulation() },
                                colors = androidx.compose.material3.ButtonDefaults.buttonColors(containerColor = CamoGreenPrimary)
                            ) {
                                Text("เริ่มขับขี่ (Start Drive)", color = Color(0xFF052E16), fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                TankAppTab.STAGES -> {
                    StageSelectionScreen(
                        currentUnlockedSector = uiState.profile.currentSector,
                        selectedStage = uiState.selectedStage,
                        onSelectStage = { viewModel.selectStage(it) },
                        onStartStage = {
                            viewModel.selectStage(it)
                            viewModel.startDriveSimulation()
                        }
                    )
                }

                TankAppTab.UPGRADES -> {
                    PartUpgradesScreen(
                        gold = uiState.profile.gold,
                        scrapMetal = uiState.profile.scrapMetal,
                        upgrades = uiState.upgrades,
                        onUpgradePart = { viewModel.upgradePart(it) }
                    )
                }
            }
        }
    }
}

@Composable
fun ResourceBadge(
    icon: String,
    amount: String,
    color: Color
) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(CamoSurface)
            .border(0.5.dp, CamoBorder, RoundedCornerShape(6.dp))
            .padding(horizontal = 6.dp, vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = icon, fontSize = 11.sp)
        Spacer(modifier = Modifier.width(3.dp))
        Text(
            text = amount,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, fontSize = 10.sp),
            color = color
        )
    }
}
