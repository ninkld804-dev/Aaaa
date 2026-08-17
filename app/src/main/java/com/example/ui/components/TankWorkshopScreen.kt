package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Adjust
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.ElectricBolt
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.GridOn
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.LocalGasStation
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.RemoveCircle
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Terrain
import androidx.compose.material.icons.filled.Whatshot
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AmmoType
import com.example.model.PartCategory
import com.example.model.PartType
import com.example.model.RenderViewMode
import com.example.model.SteelPlate3D
import com.example.model.TankBlock
import com.example.model.TankBlueprint
import com.example.model.TankWeightClass
import com.example.model.TankWeightMobilityReport
import com.example.model.WeaponType3D
import com.example.model.calculateTankWeightMobility
import com.example.physics.Vec3
import com.example.ui.theme.ArtilleryRed
import com.example.ui.theme.CamoBorder
import com.example.ui.theme.CamoDark
import com.example.ui.theme.CamoGreenPrimary
import com.example.ui.theme.CamoGreenSecondary
import com.example.ui.theme.CamoSurface
import com.example.ui.theme.CamoSurfaceVariant
import com.example.ui.theme.MetalDark
import com.example.ui.theme.MetalGrey
import com.example.ui.theme.RadarCyan
import com.example.ui.theme.TacticalAmber

@Composable
fun TankWorkshopScreen(
    blocks: List<TankBlock>,
    renderViewMode: RenderViewMode,
    steelPlates3D: List<SteelPlate3D>,
    selectedPlateId: String?,
    selectedCategory: PartCategory,
    selectedPartType: PartType,
    isEraseMode: Boolean,
    totalWeight: Float,
    totalHp: Float,
    totalFirepower: Float,
    speedRating: Float,
    wheelCount: Int,
    hasCore: Boolean,
    total3DSteelCost: Int,
    centerOfMass3D: Vec3,
    blueprints: List<TankBlueprint>,
    activeBlueprintName: String,
    isNerdEngineerMode: Boolean = false,
    onToggleNerdEngineerMode: () -> Unit = {},
    onToggleRenderViewMode: () -> Unit,
    onSelectPlate: (String) -> Unit,
    onAddPlate: () -> Unit,
    onUpdatePlate: (SteelPlate3D) -> Unit,
    onDeletePlate: (String) -> Unit,
    onDuplicatePlate: (SteelPlate3D) -> Unit,
    onAttachWeapon: (WeaponType3D, AmmoType) -> Unit,
    onRemoveWeapon: () -> Unit,
    onSelectCategory: (PartCategory) -> Unit,
    onSelectPartType: (PartType) -> Unit,
    onToggleEraseMode: () -> Unit,
    onGridCellClicked: (Int, Int) -> Unit,
    onClearWorkshop: () -> Unit,
    onLoadBlueprint: (TankBlueprint) -> Unit,
    onSaveNewBlueprint: (String) -> Unit,
    onStartTestDrive: () -> Unit
) {
    var showSaveDialog by remember { mutableStateOf(false) }
    var showBlueprintsListDialog by remember { mutableStateOf(false) }
    var showWeightMobilityDialog by remember { mutableStateOf(false) }
    var newBlueprintName by remember { mutableStateOf("") }

    val weightReport = remember(blocks, steelPlates3D) { calculateTankWeightMobility(blocks, steelPlates3D) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 10.dp, vertical = 4.dp)
    ) {
        // 1. Vehicle Specs Bar, 2D/3D Mode Switcher & Blueprint Controls
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .border(1.dp, CamoBorder, RoundedCornerShape(12.dp)),
            colors = CardDefaults.cardColors(containerColor = CamoSurface)
        ) {
            Column(modifier = Modifier.padding(8.dp)) {
                // Top Row: App Title/Blueprint & 2D/3D Switcher
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(RoundedCornerShape(6.dp))
                                .background(TacticalAmber.copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Bookmark,
                                contentDescription = null,
                                tint = TacticalAmber,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(6.dp))
                        Column {
                            Text(
                                text = activeBlueprintName,
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = Color.White,
                                maxLines = 1
                            )
                            Text(
                                text = if (renderViewMode == RenderViewMode.MODE_3D_MESH)
                                    "3D แผ่นเหล็ก: ${steelPlates3D.size} แผ่น | งบ: ฿$total3DSteelCost"
                                else
                                    "2D ชิ้นส่วน: ${blocks.size}/24 | ล้อ: $wheelCount",
                                style = MaterialTheme.typography.bodySmall.copy(fontSize = 10.sp),
                                color = if (renderViewMode == RenderViewMode.MODE_3D_MESH) RadarCyan else CamoGreenPrimary
                            )
                        }
                    }

                    // 2D <-> 3D Mode Toggle Switch Pill
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(0xFF0F172A))
                            .border(1.dp, CamoBorder, RoundedCornerShape(8.dp))
                            .padding(2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // 2D Button
                        val is2D = renderViewMode == RenderViewMode.MODE_2D_BLUEPRINT
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = if (is2D) CamoGreenPrimary else Color.Transparent,
                            modifier = Modifier
                                .clickable { if (!is2D) onToggleRenderViewMode() }
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                                .testTag("btn_mode_2d")
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.GridOn,
                                    contentDescription = null,
                                    tint = if (is2D) Color.Black else Color.Gray,
                                    modifier = Modifier.size(13.dp)
                                )
                                Spacer(modifier = Modifier.width(3.dp))
                                Text(
                                    text = "2D แปลน",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (is2D) Color.Black else Color.LightGray
                                )
                            }
                        }

                        // 3D Button
                        val is3D = renderViewMode == RenderViewMode.MODE_3D_MESH
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = if (is3D) RadarCyan else Color.Transparent,
                            modifier = Modifier
                                .clickable { if (!is3D) onToggleRenderViewMode() }
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                                .testTag("btn_mode_3d")
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Layers,
                                    contentDescription = null,
                                    tint = if (is3D) Color.Black else Color.Gray,
                                    modifier = Modifier.size(13.dp)
                                )
                                Spacer(modifier = Modifier.width(3.dp))
                                Text(
                                    text = "3D แผ่นเหล็ก",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (is3D) Color.Black else Color.LightGray
                                )
                            }
                        }
                    }

                    Row {
                        IconButton(
                            onClick = { showBlueprintsListDialog = true },
                            modifier = Modifier.size(28.dp).testTag("btn_open_blueprints")
                        ) {
                            Icon(
                                imageVector = Icons.Default.FolderOpen,
                                contentDescription = "Load Blueprint",
                                tint = RadarCyan,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                        IconButton(
                            onClick = {
                                newBlueprintName = "รถถังแต่ง #${(100..999).random()}"
                                showSaveDialog = true
                            },
                            modifier = Modifier.size(28.dp).testTag("btn_save_blueprint")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Save,
                                contentDescription = "Save Blueprint",
                                tint = CamoGreenPrimary,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                // Stats row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    StatBadge(label = "น้ำหนัก", value = "${totalWeight.toInt()} kg", icon = Icons.Default.DirectionsCar, color = MetalGrey)
                    StatBadge(label = "ความทนทาน", value = "${totalHp.toInt()} HP", icon = Icons.Default.Shield, color = CamoGreenPrimary)
                    StatBadge(label = "พลังยิง", value = "${totalFirepower.toInt()}", icon = Icons.Default.Whatshot, color = ArtilleryRed)
                    StatBadge(label = "ความเร็ว", value = "${speedRating.toInt()}%", icon = Icons.Default.Speed, color = RadarCyan)
                }

                Spacer(modifier = Modifier.height(4.dp))

                // Real-Time Weight Class & Fuel Consumption Quick Bar
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = Color(0xFF090E17),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF1E293B)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { showWeightMobilityDialog = true }
                        .testTag("banner_weight_mobility")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 5.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Left: Weight Class Badge & Tons
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Surface(
                                shape = RoundedCornerShape(4.dp),
                                color = Color(weightReport.weightClass.badgeColorHex).copy(alpha = 0.25f)
                            ) {
                                Text(
                                    text = "${((weightReport.totalTons * 10).toInt() / 10f)}T ${weightReport.weightClass.titleTh}",
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        fontSize = 9.5.sp,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = Color(weightReport.weightClass.badgeColorHex),
                                    modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(6.dp))
                            // Fuel efficiency estimate
                            Icon(
                                imageVector = Icons.Default.LocalGasStation,
                                contentDescription = null,
                                tint = when {
                                    weightReport.baseBurnRateLPer100Km > 150f -> ArtilleryRed
                                    weightReport.baseBurnRateLPer100Km > 100f -> TacticalAmber
                                    else -> CamoGreenPrimary
                                },
                                modifier = Modifier.size(12.dp)
                            )
                            Spacer(modifier = Modifier.width(2.dp))
                            Text(
                                text = "${weightReport.baseBurnRateLPer100Km.toInt()} L/100km",
                                style = MaterialTheme.typography.bodySmall.copy(fontSize = 9.sp, fontWeight = FontWeight.Bold),
                                color = when {
                                    weightReport.baseBurnRateLPer100Km > 150f -> ArtilleryRed
                                    weightReport.baseBurnRateLPer100Km > 100f -> TacticalAmber
                                    else -> Color.White
                                }
                            )
                        }

                        // Right: Acceleration & Power-to-weight + Dialog trigger
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "⚡ ${((weightReport.powerToWeightHpPerTon * 10).toInt() / 10f)} hp/t | ⛰️ ${weightReport.maxClimbGradeDeg.toInt()}°",
                                style = MaterialTheme.typography.bodySmall.copy(fontSize = 8.5.sp),
                                color = RadarCyan
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Surface(
                                shape = RoundedCornerShape(4.dp),
                                color = CamoGreenPrimary.copy(alpha = 0.2f)
                            ) {
                                Text(
                                    text = "📊 วิเคราะห์",
                                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 8.5.sp, fontWeight = FontWeight.Bold),
                                    color = CamoGreenPrimary,
                                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        // 2. MAIN WORKSHOP VIEWPORT (Switches dynamically between 2D Grid and 3D Mesh)
        if (renderViewMode == RenderViewMode.MODE_3D_MESH) {
            // === 3D WORKSHOP MODE ===
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                // Interactive 3D Canvas Viewport
                Tank3DViewport(
                    plates = steelPlates3D,
                    selectedPlateId = selectedPlateId,
                    onSelectPlate = onSelectPlate,
                    centerOfMass = centerOfMass3D,
                    isNerdEngineerMode = isNerdEngineerMode,
                    onToggleNerdEngineerMode = onToggleNerdEngineerMode,
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1.1f)
                )

                Spacer(modifier = Modifier.height(4.dp))

                // Steel Plates Horizontal Carousel Selector & [+] Add Plate Button
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Add Plate Button
                    OutlinedButton(
                        onClick = onAddPlate,
                        modifier = Modifier.height(34.dp).testTag("btn_add_plate"),
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = CamoGreenPrimary.copy(alpha = 0.2f),
                            contentColor = CamoGreenPrimary
                        )
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("+ แผ่นเหล็ก", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }

                    // List of existing plates
                    steelPlates3D.forEach { pl ->
                        val isSelected = pl.id == selectedPlateId
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = if (isSelected) Color(0xFF1E293B) else CamoSurfaceVariant,
                            modifier = Modifier
                                .border(
                                    1.dp,
                                    if (isSelected) TacticalAmber else CamoBorder,
                                    RoundedCornerShape(8.dp)
                                )
                                .clickable { onSelectPlate(pl.id) }
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(10.dp)
                                        .clip(CircleShape)
                                        .background(pl.material.primaryColor)
                                )
                                Spacer(modifier = Modifier.width(5.dp))
                                Column {
                                    Text(
                                        text = pl.name,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isSelected) TacticalAmber else Color.White
                                    )
                                    Text(
                                        text = "${pl.rotZ.toInt()}° | ฿${pl.baseCost}",
                                        fontSize = 8.sp,
                                        color = Color.LightGray
                                    )
                                }
                                if (pl.mountedWeapon != null) {
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Icon(
                                        imageVector = Icons.Default.Adjust,
                                        contentDescription = null,
                                        tint = ArtilleryRed,
                                        modifier = Modifier.size(12.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                // Plate Customizer Tool Sheet (Transform, Material, Mounted Guns & Ammunition)
                val activePlate = steelPlates3D.find { it.id == selectedPlateId } ?: steelPlates3D.firstOrNull()
                if (activePlate != null) {
                    PlateCustomizerSheet(
                        plate = activePlate,
                        totalBudgetEstimated = total3DSteelCost,
                        onUpdatePlate = onUpdatePlate,
                        onDeletePlate = onDeletePlate,
                        onDuplicatePlate = onDuplicatePlate,
                        onAttachWeapon = onAttachWeapon,
                        onRemoveWeapon = onRemoveWeapon,
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(0.9f)
                    )
                }
            }
        } else {
            // === 2D BLUEPRINT GRID MODE ===
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                // Interactive 2D Workshop Grid Canvas
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .border(1.dp, if (isEraseMode) ArtilleryRed else RadarCyan.copy(alpha = 0.6f), RoundedCornerShape(12.dp)),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF0F172A))
                ) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        WorkshopGridCanvas(
                            blocks = blocks,
                            isEraseMode = isEraseMode,
                            selectedPartType = selectedPartType,
                            onCellTap = onGridCellClicked
                        )

                        // Tool status pill overlay
                        Row(
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .padding(8.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(CamoDark.copy(alpha = 0.85f))
                                .padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(10.dp)
                                    .clip(CircleShape)
                                    .background(if (isEraseMode) ArtilleryRed else selectedPartType.color)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (isEraseMode) "โหมดยางลบ: แตะเพื่อลบชิ้นส่วน" else "กำลังเลือก: ${selectedPartType.nameTh}",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = Color.White,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                        }

                        // Erase mode toggle button
                        OutlinedButton(
                            onClick = onToggleEraseMode,
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(8.dp)
                                .height(32.dp)
                                .testTag("btn_toggle_erase"),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = if (isEraseMode) ArtilleryRed.copy(alpha = 0.3f) else CamoSurface,
                                contentColor = if (isEraseMode) ArtilleryRed else Color.White
                            ),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Icon(
                                imageVector = if (isEraseMode) Icons.Default.RemoveCircle else Icons.Default.Add,
                                contentDescription = null,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(text = if (isEraseMode) "ลบ (ON)" else "ยางลบ", fontSize = 10.sp)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                // Category Selector Bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    PartCategory.values().forEach { cat ->
                        val isSelected = selectedCategory == cat && !isEraseMode
                        Button(
                            onClick = { onSelectCategory(cat) },
                            modifier = Modifier.height(32.dp).testTag("cat_btn_${cat.name.lowercase()}"),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isSelected) CamoGreenPrimary else CamoSurfaceVariant,
                                contentColor = if (isSelected) Color(0xFF052E16) else Color.White
                            ),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(text = cat.titleTh, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, fontSize = 11.sp))
                        }
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                // Parts Palette Selector
                LazyRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val partsInCategory = PartType.values().filter { it.category == selectedCategory }
                    items(partsInCategory) { part ->
                        val isSelected = selectedPartType == part && !isEraseMode
                        PartSelectionCard(
                            part = part,
                            isSelected = isSelected,
                            onClick = { onSelectPartType(part) }
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        // 3. Main Primary Action: Start Drive Simulation
        Button(
            onClick = onStartTestDrive,
            modifier = Modifier
                .fillMaxWidth()
                .height(44.dp)
                .testTag("btn_start_test_drive"),
            colors = ButtonDefaults.buttonColors(
                containerColor = CamoGreenPrimary,
                contentColor = Color(0xFF052E16)
            ),
            shape = RoundedCornerShape(10.dp)
        ) {
            Icon(
                imageVector = Icons.Default.PlayArrow,
                contentDescription = null,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "ทดสอบขับ / ลงสมรภูมิ (Start Test Drive!)",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold, fontSize = 14.sp)
            )
        }
    }

    // Save Blueprint Dialog
    if (showSaveDialog) {
        AlertDialog(
            onDismissRequest = { showSaveDialog = false },
            title = { Text("บันทึกแบบแปลนรถถัง", color = Color.White) },
            text = {
                Column {
                    Text("ตั้งชื่อแบบแปลนสำหรับรถถังคันนี้:", color = Color.LightGray, fontSize = 13.sp)
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = newBlueprintName,
                        onValueChange = { newBlueprintName = it },
                        label = { Text("ชื่อแบบแปลน") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("input_blueprint_name")
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onSaveNewBlueprint(newBlueprintName)
                        showSaveDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CamoGreenPrimary)
                ) {
                    Text("บันทึก", color = Color(0xFF052E16), fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showSaveDialog = false }) {
                    Text("ยกเลิก", color = Color.Gray)
                }
            },
            containerColor = CamoSurface
        )
    }

    // Blueprints List Dialog
    if (showBlueprintsListDialog) {
        AlertDialog(
            onDismissRequest = { showBlueprintsListDialog = false },
            title = { Text("คลังแบบแปลนรถถัง (Blueprints)", color = Color.White) },
            text = {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text("เลือกแบบแปลนที่ต้องการนำมาประกอบ:", color = Color.LightGray, fontSize = 12.sp)
                    Spacer(modifier = Modifier.height(10.dp))
                    blueprints.forEach { bp ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                                .clickable {
                                    onLoadBlueprint(bp)
                                    showBlueprintsListDialog = false
                                },
                            colors = CardDefaults.cardColors(containerColor = CamoSurfaceVariant)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = bp.name,
                                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                        color = Color.White
                                    )
                                    Text(
                                        text = "${bp.blocks.size} ชิ้นส่วน ${if (bp.isDefault) "⭐ แบบเริ่มต้น" else "🛠️ ออกแบบเอง"}",
                                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 10.sp),
                                        color = TacticalAmber
                                    )
                                }
                                Icon(
                                    imageVector = Icons.Default.FolderOpen,
                                    contentDescription = null,
                                    tint = RadarCyan,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showBlueprintsListDialog = false }) {
                    Text("ปิด", color = Color.Gray)
                }
            },
            containerColor = CamoSurface
        )
    }

    // Weight & Fuel Mobility Analysis Dialog (Real-Time Physics & Fuel System)
    if (showWeightMobilityDialog) {
        AlertDialog(
            onDismissRequest = { showWeightMobilityDialog = false },
            title = {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(RoundedCornerShape(6.dp))
                                .background(RadarCyan.copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Analytics,
                                contentDescription = null,
                                tint = RadarCyan,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "วิเคราะห์ฟิสิกส์น้ำหนัก & น้ำมัน",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = Color.White
                        )
                    }
                }
            },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                ) {
                    // Header Weight Class Badge
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = Color(weightReport.weightClass.badgeColorHex).copy(alpha = 0.2f),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Color(weightReport.weightClass.badgeColorHex)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = weightReport.weightClass.titleTh,
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = Color(weightReport.weightClass.badgeColorHex)
                                )
                                Text(
                                    text = "${((weightReport.totalTons * 10).toInt() / 10f)} ตัน (${weightReport.totalMassKg.toInt()} kg)",
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Black),
                                    color = Color.White
                                )
                            }
                            Spacer(modifier = Modifier.height(3.dp))
                            Text(
                                text = weightReport.weightClass.descriptionTh,
                                style = MaterialTheme.typography.bodySmall.copy(fontSize = 10.5.sp),
                                color = Color.LightGray
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // 1. Weight Breakdown
                    Text(
                        text = "⚖️ การกระจายน้ำหนักชิ้นส่วน (Mass Breakdown)",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = TacticalAmber
                    )
                    Spacer(modifier = Modifier.height(4.dp))

                    val totalKg = weightReport.totalMassKg.coerceAtLeast(1f)
                    WeightBreakdownBar(label = "ตัวถัง/แชสซีส์ (Chassis)", kg = weightReport.chassisHullMassKg, totalKg = totalKg, color = MetalGrey)
                    WeightBreakdownBar(label = "แผ่นเกราะเหล็ก 3D (Armor)", kg = weightReport.armorPlatesMassKg, totalKg = totalKg, color = RadarCyan)
                    WeightBreakdownBar(label = "เครื่องยนต์ & กำลังขับ (Engine)", kg = weightReport.enginePowertrainMassKg, totalKg = totalKg, color = CamoGreenPrimary)
                    WeightBreakdownBar(label = "ปืนใหญ่ & กระสุน (Weapons)", kg = weightReport.weaponsAmmoMassKg, totalKg = totalKg, color = ArtilleryRed)
                    WeightBreakdownBar(label = "ล้อ/สายพาน & โช้ค (Suspension)", kg = weightReport.wheelsSuspensionMassKg, totalKg = totalKg, color = TacticalAmber)

                    Spacer(modifier = Modifier.height(10.dp))

                    // 2. Real-Time Fuel Impact
                    Text(
                        text = "⛽ ผลกระทบต่ออัตราสิ้นเปลืองน้ำมัน (Fuel Physics)",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = CamoGreenPrimary
                    )
                    Spacer(modifier = Modifier.height(4.dp))

                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF0F172A)),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("อัตรากินน้ำมันเฉลี่ย:", fontSize = 11.sp, color = Color.Gray)
                                Text(
                                    text = "${weightReport.baseBurnRateLPer100Km.toInt()} ลิตร / 100 กม.",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = when {
                                        weightReport.baseBurnRateLPer100Km > 150f -> ArtilleryRed
                                        weightReport.baseBurnRateLPer100Km > 100f -> TacticalAmber
                                        else -> CamoGreenPrimary
                                    }
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("ความจุถังน้ำมันเชื้อเพลิง:", fontSize = 11.sp, color = Color.Gray)
                                Text("${weightReport.tankFuelCapacityLiters.toInt()} ลิตร", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.White)
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("ระยะปฏิบัติการสูงสุด:", fontSize = 11.sp, color = Color.Gray)
                                Text("~${weightReport.estimatedRangeKm.toInt()} กิโลเมตร", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = RadarCyan)
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "💡 ยิ่งน้ำหนักตัวรถมาก ปั๊มน้ำมันต้องฉีดเชื้อเพลิงมากขึ้นตามแรงต้านความเฉื่อย โดยเฉพาะการปีนเขาชันหรือออกตัวจากจุดหยุดนิ่ง",
                                fontSize = 9.5.sp,
                                color = Color.LightGray
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // 3. Real-Time Mobility & Powertrain Performance
                    Text(
                        text = "🏎️ ผลกระทบต่อการขับเคลื่อน (Powertrain & Handling)",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = RadarCyan
                    )
                    Spacer(modifier = Modifier.height(4.dp))

                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF0F172A)),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("กำลังต่อน้ำหนัก (Power-to-Weight):", fontSize = 11.sp, color = Color.Gray)
                                Text("${((weightReport.powerToWeightHpPerTon * 10).toInt() / 10f)} hp/ตัน", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.White)
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("ความเร็วสูงสุด (Top Speed):", fontSize = 11.sp, color = Color.Gray)
                                Text("${weightReport.estimatedTopSpeedKmh.toInt()} km/h", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.White)
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("อัตราเร่ง 0-50 km/h:", fontSize = 11.sp, color = Color.Gray)
                                Text("${((weightReport.estimated0To50KmhSec * 10).toInt() / 10f)} วินาที", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = TacticalAmber)
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("ความชันสูงสุดที่ปีนไหว:", fontSize = 11.sp, color = Color.Gray)
                                Text("${weightReport.maxClimbGradeDeg.toInt()} องศา", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = CamoGreenPrimary)
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("ระยะเบรกฉุกเฉิน (50-0 km/h):", fontSize = 11.sp, color = Color.Gray)
                                Text("${((weightReport.brakingDistance50To0M * 10).toInt() / 10f)} เมตร", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = ArtilleryRed)
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = { showWeightMobilityDialog = false },
                    colors = ButtonDefaults.buttonColors(containerColor = CamoGreenPrimary)
                ) {
                    Text("เข้าใจแล้ว", color = Color(0xFF052E16), fontWeight = FontWeight.Bold)
                }
            },
            containerColor = CamoSurface
        )
    }
}

@Composable
fun WorkshopGridCanvas(
    blocks: List<TankBlock>,
    isEraseMode: Boolean,
    selectedPartType: PartType,
    onCellTap: (Int, Int) -> Unit
) {
    Canvas(
        modifier = Modifier
            .fillMaxSize()
            .pointerInput(isEraseMode, selectedPartType) {
                detectTapGestures { offset ->
                    val centerX = size.width / 2f
                    val centerY = size.height / 2f
                    val cellSize = 38f

                    val gx = Math.round((offset.x - centerX) / cellSize)
                    val gy = Math.round((centerY - offset.y) / cellSize) // Invert Y so up is positive

                    if (gx in -4..4 && gy in -3..3) {
                        onCellTap(gx, gy)
                    }
                }
            }
    ) {
        val centerX = size.width / 2f
        val centerY = size.height / 2f
        val cellSize = 38f

        // Draw Blueprint Grid Lines
        val minGx = -4
        val maxGx = 4
        val minGy = -3
        val maxGy = 3

        for (gx in minGx..maxGx) {
            val px = centerX + gx * cellSize
            drawLine(
                color = Color(0xFF1E293B),
                start = Offset(px, centerY - maxGy * cellSize - cellSize / 2f),
                end = Offset(px, centerY - minGy * cellSize + cellSize / 2f),
                strokeWidth = 1f
            )
        }
        for (gy in minGy..maxGy) {
            val py = centerY - gy * cellSize
            drawLine(
                color = Color(0xFF1E293B),
                start = Offset(centerX + minGx * cellSize - cellSize / 2f, py),
                end = Offset(centerX + maxGx * cellSize + cellSize / 2f, py),
                strokeWidth = 1f
            )
        }

        // Ground Reference Line
        val groundPy = centerY - (-1) * cellSize + cellSize / 2f
        drawLine(
            color = Color(0xFF10B981).copy(alpha = 0.5f),
            start = Offset(0f, groundPy),
            end = Offset(size.width, groundPy),
            strokeWidth = 2f
        )

        // Center Crosshair
        drawCircle(
            color = TacticalAmber.copy(alpha = 0.6f),
            radius = 3f,
            center = Offset(centerX, centerY)
        )

        // Draw Placed Blocks
        blocks.forEach { block ->
            val px = centerX + block.gridX * cellSize
            val py = centerY - block.gridY * cellSize
            drawBlockInGrid(block, px, py, cellSize)
        }
    }
}

private fun DrawScope.drawBlockInGrid(
    block: TankBlock,
    px: Float,
    py: Float,
    cellSize: Float
) {
    val half = cellSize * 0.45f
    val part = block.partType

    when (part.category) {
        PartCategory.CORE -> {
            // Glowing engine core
            drawRoundRect(
                color = Color(0xFFF59E0B),
                topLeft = Offset(px - half, py - half),
                size = Size(half * 2, half * 2),
                cornerRadius = CornerRadius(6f, 6f)
            )
            drawCircle(
                color = Color(0xFFFEF3C7),
                radius = half * 0.45f,
                center = Offset(px, py)
            )
            drawCircle(
                color = Color(0xFFB45309),
                radius = half * 0.25f,
                center = Offset(px, py)
            )
        }
        PartCategory.CHASSIS -> {
            drawRoundRect(
                color = part.color,
                topLeft = Offset(px - half, py - half),
                size = Size(half * 2, half * 2),
                cornerRadius = CornerRadius(4f, 4f)
            )
            drawRoundRect(
                color = Color.White.copy(alpha = 0.25f),
                topLeft = Offset(px - half + 3f, py - half + 3f),
                size = Size(half * 2 - 6f, half * 2 - 6f),
                style = Stroke(width = 1.5f),
                cornerRadius = CornerRadius(3f, 3f)
            )
        }
        PartCategory.WHEEL -> {
            val wheelR = half * 0.95f
            drawCircle(
                color = Color(0xFF0F172A),
                radius = wheelR,
                center = Offset(px, py)
            )
            drawCircle(
                color = Color(0xFF475569),
                radius = wheelR * 0.65f,
                center = Offset(px, py)
            )
            drawCircle(
                color = Color(0xFF94A3B8),
                radius = wheelR * 0.25f,
                center = Offset(px, py)
            )
        }
        PartCategory.WEAPON -> {
            // Weapon base
            drawRoundRect(
                color = Color(0xFF334155),
                topLeft = Offset(px - half * 0.8f, py - half * 0.8f),
                size = Size(half * 1.6f, half * 1.6f),
                cornerRadius = CornerRadius(4f, 4f)
            )
            // Barrel pointing right
            drawRect(
                color = part.color,
                topLeft = Offset(px, py - half * 0.3f),
                size = Size(half * 1.5f, half * 0.6f)
            )
            drawCircle(
                color = Color(0xFFFBBF24),
                radius = 3f,
                center = Offset(px + half * 1.5f, py)
            )
        }
        PartCategory.BOOSTER -> {
            drawRoundRect(
                color = part.color,
                topLeft = Offset(px - half * 0.85f, py - half * 0.85f),
                size = Size(half * 1.7f, half * 1.7f),
                cornerRadius = CornerRadius(6f, 6f)
            )
            // Nozzle pointing left
            drawRect(
                color = Color(0xFF0284C7),
                topLeft = Offset(px - half * 1.2f, py - half * 0.35f),
                size = Size(half * 0.5f, half * 0.7f)
            )
        }
    }
}

@Composable
fun PartSelectionCard(
    part: PartType,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .width(115.dp)
            .clip(RoundedCornerShape(10.dp))
            .border(
                1.5.dp,
                if (isSelected) CamoGreenPrimary else CamoBorder,
                RoundedCornerShape(10.dp)
            )
            .clickable { onClick() }
            .testTag("part_card_${part.id}"),
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) CamoSurfaceVariant else CamoSurface
        )
    ) {
        Column(
            modifier = Modifier.padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(part.color.copy(alpha = 0.25f)),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(16.dp)
                        .clip(RoundedCornerShape(3.dp))
                        .background(part.color)
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = part.nameTh,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, fontSize = 10.sp),
                color = Color.White,
                maxLines = 1
            )
            Text(
                text = "${part.baseHp.toInt()} HP | ${part.weight.toInt()}kg",
                style = MaterialTheme.typography.bodySmall.copy(fontSize = 9.sp),
                color = Color.LightGray
            )
        }
    }
}

@Composable
fun StatBadge(
    label: String,
    value: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    color: Color
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = color,
            modifier = Modifier.size(13.dp)
        )
        Spacer(modifier = Modifier.width(3.dp))
        Column {
            Text(text = label, style = MaterialTheme.typography.bodySmall.copy(fontSize = 9.sp), color = Color.Gray)
            Text(text = value, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, fontSize = 11.sp), color = Color.White)
        }
    }
}

@Composable
fun WeightBreakdownBar(
    label: String,
    kg: Float,
    totalKg: Float,
    color: Color
) {
    val pct = if (totalKg > 0.01f) (kg / totalKg).coerceIn(0f, 1f) else 0f
    val pctFormatted = (pct * 100f).toInt()
    val tonsFormatted = ((kg / 1000f) * 10).toInt() / 10f

    Column(modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = label, fontSize = 10.sp, color = Color.White)
            Text(
                text = "${kg.toInt()} kg ($tonsFormatted ตัน) • $pctFormatted%",
                fontSize = 9.5.sp,
                fontWeight = FontWeight.Bold,
                color = color
            )
        }
        Spacer(modifier = Modifier.height(2.dp))
        LinearProgressIndicator(
            progress = { pct },
            modifier = Modifier
                .fillMaxWidth()
                .height(4.dp)
                .clip(RoundedCornerShape(2.dp)),
            color = color,
            trackColor = Color(0xFF1E293B)
        )
    }
}
