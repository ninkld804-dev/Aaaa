package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Adjust
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Cached
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ControlCamera
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.FastForward
import androidx.compose.material.icons.filled.Grain
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.OpenWith
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.RocketLaunch
import androidx.compose.material.icons.filled.RotateRight
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Whatshot
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AmmoType
import com.example.model.MountedWeapon3D
import com.example.model.PlateMaterial
import com.example.model.SteelPlate3D
import com.example.model.WeaponType3D
import com.example.ui.theme.ArtilleryRed
import com.example.ui.theme.CamoBorder
import com.example.ui.theme.CamoDark
import com.example.ui.theme.CamoGreenPrimary
import com.example.ui.theme.CamoSurface
import com.example.ui.theme.CamoSurfaceVariant
import com.example.ui.theme.MetalGrey
import com.example.ui.theme.RadarCyan
import com.example.ui.theme.TacticalAmber
import kotlin.math.roundToInt

@Composable
fun PlateCustomizerSheet(
    plate: SteelPlate3D,
    totalBudgetEstimated: Int,
    onUpdatePlate: (SteelPlate3D) -> Unit,
    onDeletePlate: (String) -> Unit,
    onDuplicatePlate: (SteelPlate3D) -> Unit,
    onAttachWeapon: (WeaponType3D, AmmoType) -> Unit,
    onRemoveWeapon: () -> Unit,
    modifier: Modifier = Modifier
) {
    var activeTab by remember { mutableStateOf("TRANSFORM") } // "TRANSFORM", "MATERIAL", "WEAPON"
    var showWeaponPicker by remember { mutableStateOf(false) }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp))
            .border(1.dp, CamoBorder, RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp)),
        colors = CardDefaults.cardColors(containerColor = CamoSurface)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp)
                .verticalScroll(rememberScrollState())
        ) {
            // Header: Plate Name & Action Buttons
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
                            .background(plate.material.primaryColor),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Layers,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = plate.name,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = Color.White
                        )
                        Text(
                            text = "${plate.material.nameTh} | หนา ${(plate.thickness * 1000).toInt()} mm",
                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 10.sp),
                            color = RadarCyan
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    IconButton(
                        onClick = { onDuplicatePlate(plate) },
                        modifier = Modifier.size(32.dp).testTag("btn_duplicate_plate")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Cached,
                            contentDescription = "Duplicate",
                            tint = CamoGreenPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    IconButton(
                        onClick = { onDeletePlate(plate.id) },
                        modifier = Modifier.size(32.dp).testTag("btn_delete_plate")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "Delete",
                            tint = ArtilleryRed,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Dynamic Cost & Live Physics HUD
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF090D16)),
                shape = RoundedCornerShape(8.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.MonetizationOn,
                                contentDescription = null,
                                tint = TacticalAmber,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "ต้นทุนแผ่น: ฿${plate.baseCost}",
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                                color = TacticalAmber,
                                fontSize = 11.sp
                            )
                        }
                        Text(
                            text = "งบประมาณ: ∞ (ไม่จำกัด)",
                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 9.sp),
                            color = CamoGreenPrimary
                        )
                    }

                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = "น้ำหนัก: ${plate.massKg.roundToInt()} kg",
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                            color = Color.White,
                            fontSize = 11.sp
                        )
                        Text(
                            text = "เกราะลาดเอียง: ${plate.effectiveArmorMm.roundToInt()} mm",
                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 9.sp),
                            color = RadarCyan
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Tab Selector Chips
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                FilterChip(
                    selected = activeTab == "TRANSFORM",
                    onClick = { activeTab = "TRANSFORM" },
                    label = { Text("ยืด-หด-หมุน", fontSize = 11.sp) },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.OpenWith,
                            contentDescription = null,
                            modifier = Modifier.size(14.dp)
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = TacticalAmber,
                        selectedLabelColor = Color.Black
                    ),
                    modifier = Modifier.weight(1f).testTag("tab_plate_transform")
                )

                FilterChip(
                    selected = activeTab == "MATERIAL",
                    onClick = { activeTab = "MATERIAL" },
                    label = { Text("เนื้อโลหะ", fontSize = 11.sp) },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Layers,
                            contentDescription = null,
                            modifier = Modifier.size(14.dp)
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = RadarCyan,
                        selectedLabelColor = Color.Black
                    ),
                    modifier = Modifier.weight(1f).testTag("tab_plate_material")
                )

                FilterChip(
                    selected = activeTab == "WEAPON",
                    onClick = { activeTab = "WEAPON" },
                    label = { Text("ปืน & กระสุน", fontSize = 11.sp) },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Adjust,
                            contentDescription = null,
                            modifier = Modifier.size(14.dp)
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = ArtilleryRed,
                        selectedLabelColor = Color.White
                    ),
                    modifier = Modifier.weight(1f).testTag("tab_plate_weapon")
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            when (activeTab) {
                "TRANSFORM" -> {
                    // Sliders for Width, Height, Thickness, Rotation Z, Position
                    DimensionSlider(
                        label = "ความกว้าง (Width)",
                        value = plate.width,
                        valueRange = 0.3f..3.5f,
                        unit = "m",
                        onValueChange = { onUpdatePlate(plate.copy(width = it)) }
                    )

                    DimensionSlider(
                        label = "ความสูง (Height)",
                        value = plate.height,
                        valueRange = 0.2f..2.5f,
                        unit = "m",
                        onValueChange = { onUpdatePlate(plate.copy(height = it)) }
                    )

                    DimensionSlider(
                        label = "ความหนาเกราะ (Thickness)",
                        value = plate.thickness * 1000f,
                        valueRange = 10f..200f,
                        unit = "mm",
                        onValueChange = { onUpdatePlate(plate.copy(thickness = it / 1000f)) }
                    )

                    // Rotation Angle with Quick Angle Presets
                    Column(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "องศาเอียงเกราะ (Slope Angle)",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.LightGray
                            )
                            Text(
                                text = "${plate.rotZ.roundToInt()}°",
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                                color = TacticalAmber
                            )
                        }

                        Slider(
                            value = plate.rotZ,
                            onValueChange = { onUpdatePlate(plate.copy(rotZ = it)) },
                            valueRange = -75f..75f,
                            colors = SliderDefaults.colors(
                                thumbColor = TacticalAmber,
                                activeTrackColor = TacticalAmber
                            ),
                            modifier = Modifier.height(24.dp).testTag("slider_plate_rotz")
                        )

                        // Quick angle buttons
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            listOf(0f, 15f, 30f, 45f, 60f).forEach { deg ->
                                OutlinedButton(
                                    onClick = { onUpdatePlate(plate.copy(rotZ = deg)) },
                                    modifier = Modifier.weight(1f).height(28.dp),
                                    shape = RoundedCornerShape(4.dp),
                                    contentPadding = androidx.compose.foundation.layout.PaddingValues(0.dp)
                                ) {
                                    Text("${deg.toInt()}°", fontSize = 9.sp, color = Color.White)
                                }
                            }
                        }
                    }

                    // Position Sliders (X & Y)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(modifier = Modifier.weight(1f)) {
                            DimensionSlider(
                                label = "ตำแหน่ง X",
                                value = plate.posX,
                                valueRange = -2.5f..2.5f,
                                unit = "m",
                                onValueChange = { onUpdatePlate(plate.copy(posX = it)) }
                            )
                        }
                        Box(modifier = Modifier.weight(1f)) {
                            DimensionSlider(
                                label = "ตำแหน่ง Y",
                                value = plate.posY,
                                valueRange = 0.2f..2.2f,
                                unit = "m",
                                onValueChange = { onUpdatePlate(plate.copy(posY = it)) }
                            )
                        }
                    }
                }

                "MATERIAL" -> {
                    // Material Grid / List
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        PlateMaterial.values().forEach { mat ->
                            val isSelected = plate.material == mat
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onUpdatePlate(plate.copy(material = mat)) }
                                    .border(
                                        1.dp,
                                        if (isSelected) TacticalAmber else CamoBorder,
                                        RoundedCornerShape(8.dp)
                                    ),
                                colors = CardDefaults.cardColors(
                                    containerColor = if (isSelected) Color(0xFF1E293B) else CamoSurfaceVariant
                                )
                            ) {
                                Row(
                                    modifier = Modifier.padding(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(24.dp)
                                            .clip(CircleShape)
                                            .background(mat.primaryColor)
                                            .border(1.dp, Color.White, CircleShape)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = mat.nameTh,
                                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                                            color = Color.White
                                        )
                                        Text(
                                            text = mat.descriptionTh,
                                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 9.sp),
                                            color = Color.Gray
                                        )
                                    }
                                    Column(horizontalAlignment = Alignment.End) {
                                        Text(
                                            text = "x${mat.hardnessMultiplier} เกราะ",
                                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold),
                                            color = CamoGreenPrimary
                                        )
                                        Text(
                                            text = "${mat.densityKgPerM3.toInt()} kg/m³",
                                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 9.sp),
                                            color = Color.LightGray
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                "WEAPON" -> {
                    // Mounted Weapon on this Plate
                    val weapon = plate.mountedWeapon
                    if (weapon != null) {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, ArtilleryRed, RoundedCornerShape(8.dp)),
                            colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1B2E))
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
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
                                                .background(ArtilleryRed.copy(alpha = 0.2f)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Adjust,
                                                contentDescription = null,
                                                tint = ArtilleryRed,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Column {
                                            Text(
                                                text = weapon.type.nameTh,
                                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                                                color = Color.White
                                            )
                                            Text(
                                                text = "พลังยิง: ${weapon.type.baseDamage.toInt()} | อัตรายิง: ${weapon.type.fireRateRpm.toInt()} RPM",
                                                style = MaterialTheme.typography.bodySmall.copy(fontSize = 9.sp),
                                                color = TacticalAmber
                                            )
                                        }
                                    }

                                    IconButton(
                                        onClick = onRemoveWeapon,
                                        modifier = Modifier.size(28.dp).testTag("btn_remove_weapon")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Close,
                                            contentDescription = "Remove Weapon",
                                            tint = ArtilleryRed,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }

                                // Mounted Weapon Physics & Structural Safety Inspection Card
                                val safetyReport = plate.evaluateWeaponSafety(weapon.type)
                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 4.dp)
                                        .border(
                                            1.dp,
                                            Color(safetyReport.status.colorHex),
                                            RoundedCornerShape(8.dp)
                                        ),
                                    colors = CardDefaults.cardColors(containerColor = Color(0xFF0D1522))
                                ) {
                                    Column(modifier = Modifier.padding(8.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Icon(
                                                    imageVector = Icons.Default.Security,
                                                    contentDescription = null,
                                                    tint = Color(safetyReport.status.colorHex),
                                                    modifier = Modifier.size(16.dp)
                                                )
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text(
                                                    text = "การวิเคราะห์ฟิสิกส์จุดยึด (Mount Physics):",
                                                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                                                    color = Color.White,
                                                    fontSize = 10.sp
                                                )
                                            }
                                            Text(
                                                text = safetyReport.status.labelTh,
                                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                                                color = Color(safetyReport.status.colorHex),
                                                fontSize = 9.sp
                                            )
                                        }

                                        Spacer(modifier = Modifier.height(6.dp))

                                        // Comparison metrics
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(
                                                text = "ความหนาเกราะปัจจุบัน: ${(plate.thickness * 1000).toInt()} mm",
                                                color = Color.LightGray,
                                                fontSize = 9.sp
                                            )
                                            Text(
                                                text = "ต้องการขั้นต่ำ: ${(weapon.type.minMountThicknessM * 1000).toInt()} mm",
                                                color = if (safetyReport.status == com.example.model.MountSafetyStatus.DANGEROUS) ArtilleryRed else RadarCyan,
                                                fontSize = 9.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }

                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(
                                                text = "แรงสะท้อนถอยหลัง (Recoil): ${weapon.type.recoilForce.toInt()} N",
                                                color = Color.LightGray,
                                                fontSize = 9.sp
                                            )
                                            Text(
                                                text = "แรงเค้นสะสม: +${safetyReport.recoilStressPerShot.toInt()}% / นัด",
                                                color = Color(safetyReport.status.colorHex),
                                                fontSize = 9.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }

                                        Spacer(modifier = Modifier.height(4.dp))

                                        // Warning message box
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(4.dp))
                                                .background(Color(safetyReport.status.colorHex).copy(alpha = 0.15f))
                                                .padding(6.dp)
                                        ) {
                                            Text(
                                                text = safetyReport.warningMessageTh,
                                                style = MaterialTheme.typography.bodySmall.copy(fontSize = 9.sp),
                                                color = Color(safetyReport.status.colorHex)
                                            )
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(6.dp))

                                // Ammo Selector for this Weapon
                                Text(
                                    text = "เลือกชนิดกระสุน (Ammunition Type):",
                                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                                    color = RadarCyan,
                                    fontSize = 10.sp
                                )

                                Spacer(modifier = Modifier.height(4.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    AmmoType.values().forEach { ammo ->
                                        val isAmmoSelected = weapon.ammoType == ammo
                                        FilterChip(
                                            selected = isAmmoSelected,
                                            onClick = {
                                                onUpdatePlate(
                                                    plate.copy(mountedWeapon = weapon.copy(ammoType = ammo))
                                                )
                                            },
                                            label = {
                                                Column {
                                                    Text(ammo.nameTh, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                                    Text("เจาะ: ${ammo.penetrationMm.toInt()}mm", fontSize = 8.sp)
                                                }
                                            },
                                            leadingIcon = {
                                                Box(
                                                    modifier = Modifier
                                                        .size(8.dp)
                                                        .clip(CircleShape)
                                                        .background(ammo.color)
                                                )
                                            },
                                            colors = FilterChipDefaults.filterChipColors(
                                                selectedContainerColor = ammo.color.copy(alpha = 0.3f),
                                                selectedLabelColor = Color.White
                                            )
                                        )
                                    }
                                }
                            }
                        }
                    } else {
                        // Prompt to add weapon
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "ยังไม่ได้ติดตั้งปืนบนแผ่นเหล็กนี้",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.Gray,
                                fontSize = 11.sp
                            )
                            Spacer(modifier = Modifier.height(6.dp))

                            Text(
                                text = "เลือกปืนที่ต้องการติดตั้ง:",
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                                color = Color.White,
                                fontSize = 11.sp,
                                modifier = Modifier.align(Alignment.Start)
                            )
                            Spacer(modifier = Modifier.height(6.dp))

                            // Weapon selection cards
                            WeaponType3D.values().forEach { wType ->
                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 3.dp)
                                        .clickable {
                                            onAttachWeapon(wType, wType.defaultAmmo)
                                        }
                                        .border(1.dp, CamoBorder, RoundedCornerShape(8.dp)),
                                    colors = CardDefaults.cardColors(containerColor = CamoSurfaceVariant)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = when (wType) {
                                                WeaponType3D.CANNON_120MM -> Icons.Default.Adjust
                                                WeaponType3D.AUTOCANNON_20MM -> Icons.Default.FastForward
                                                WeaponType3D.MORTAR_155MM -> Icons.Default.Whatshot
                                                WeaponType3D.MISSILE_POD_QUAD -> Icons.Default.RocketLaunch
                                                WeaponType3D.RAILGUN_PLASMA -> Icons.Default.Bolt
                                                WeaponType3D.FLAK_SCATTER -> Icons.Default.Grain
                                            },
                                            contentDescription = null,
                                            tint = ArtilleryRed,
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = wType.nameTh,
                                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                                                color = Color.White,
                                                fontSize = 11.sp
                                            )
                                            Text(
                                                text = "${wType.caliberDesc} • พลังทำลาย ${wType.baseDamage.toInt()}",
                                                style = MaterialTheme.typography.bodySmall.copy(fontSize = 9.sp),
                                                color = Color.LightGray
                                            )
                                        }
                                        Icon(
                                            imageVector = Icons.Default.Add,
                                            contentDescription = "Install",
                                            tint = CamoGreenPrimary,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DimensionSlider(
    label: String,
    value: Float,
    valueRange: ClosedFloatingPointRange<Float>,
    unit: String,
    onValueChange: (Float) -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = Color.LightGray,
                fontSize = 10.sp
            )
            Text(
                text = String.format("%.2f %s", value, unit),
                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                color = TacticalAmber,
                fontSize = 10.sp
            )
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            IconButton(
                onClick = {
                    val step = (valueRange.endInclusive - valueRange.start) / 20f
                    onValueChange((value - step).coerceIn(valueRange))
                },
                modifier = Modifier.size(24.dp)
            ) {
                Icon(Icons.Default.Remove, contentDescription = "Decrease", tint = Color.LightGray, modifier = Modifier.size(14.dp))
            }

            Slider(
                value = value,
                onValueChange = onValueChange,
                valueRange = valueRange,
                colors = SliderDefaults.colors(
                    thumbColor = TacticalAmber,
                    activeTrackColor = TacticalAmber
                ),
                modifier = Modifier.weight(1f).height(20.dp)
            )

            IconButton(
                onClick = {
                    val step = (valueRange.endInclusive - valueRange.start) / 20f
                    onValueChange((value + step).coerceIn(valueRange))
                },
                modifier = Modifier.size(24.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = "Increase", tint = Color.LightGray, modifier = Modifier.size(14.dp))
            }
        }
    }
}
