package com.example.physics

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.model.EngineeringComponentType
import com.example.model.MountedWeapon3D
import com.example.model.Obstacle
import com.example.model.Projectile
import com.example.model.SteelPlate3D
import com.example.model.WeaponType3D
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

data class Vec3(val x: Float, val y: Float, val z: Float) {
    operator fun plus(o: Vec3) = Vec3(x + o.x, y + o.y, z + o.z)
    operator fun minus(o: Vec3) = Vec3(x - o.x, y - o.y, z - o.z)
    operator fun times(s: Float) = Vec3(x * s, y * s, z * s)
    operator fun div(s: Float) = Vec3(x / s, y / s, z / s)

    fun dot(o: Vec3): Float = x * o.x + y * o.y + z * o.z
    fun cross(o: Vec3): Vec3 = Vec3(
        y * o.z - z * o.y,
        z * o.x - x * o.z,
        x * o.y - y * o.x
    )

    fun length(): Float = sqrt(x * x + y * y + z * z)
    fun normalize(): Vec3 {
        val l = length()
        return if (l > 0.0001f) this / l else Vec3(0f, 0f, 1f)
    }

    fun rotateX(deg: Float): Vec3 {
        val rad = deg * PI.toFloat() / 180f
        val c = cos(rad)
        val s = sin(rad)
        return Vec3(x, y * c - z * s, y * s + z * c)
    }

    fun rotateY(deg: Float): Vec3 {
        val rad = deg * PI.toFloat() / 180f
        val c = cos(rad)
        val s = sin(rad)
        return Vec3(x * c + z * s, y, -x * s + z * c)
    }

    fun rotateZ(deg: Float): Vec3 {
        val rad = deg * PI.toFloat() / 180f
        val c = cos(rad)
        val s = sin(rad)
        return Vec3(x * c - y * s, x * s + y * c, z)
    }

    fun rotateEuler(rx: Float, ry: Float, rz: Float): Vec3 {
        return this.rotateZ(rz).rotateX(rx).rotateY(ry)
    }
}

data class Poly3D(
    val vertices: List<Vec3>,
    val baseColor: Color,
    val outlineColor: Color? = Color(0xFF1E293B),
    val isSelected: Boolean = false,
    val tag: String = "",
    val componentType: EngineeringComponentType = EngineeringComponentType.STRUCTURE,
    val isInternalModule: Boolean = false,
    val isArmorPlate: Boolean = false
)

data class ProjectedPoly(
    val points: List<Offset>,
    val depth: Float,
    val shadeColor: Color,
    val outlineColor: Color?,
    val isSelected: Boolean,
    val componentType: EngineeringComponentType,
    val isArmorPlate: Boolean
)

object Math3D {

    private val LIGHT_DIR = Vec3(0.577f, 0.577f, -0.577f).normalize()

    // Engineering Nerd Mode Standard Colors
    val COLOR_ENGINE_MAIN = Color(0xFF10B981)      // Green 🟢
    val COLOR_ENGINE_SHADE = Color(0xFF065F46)
    val COLOR_ENGINE_GLOW = Color(0xFF34D399)

    val COLOR_AMMO_MAIN = Color(0xFFEF4444)        // Red 🔴
    val COLOR_AMMO_SHADE = Color(0xFF991B1B)
    val COLOR_AMMO_GLOW = Color(0xFFF87171)

    val COLOR_STRUCTURE_MAIN = Color(0xFF64748B)   // Steel Gray 🔘
    val COLOR_STRUCTURE_SHADE = Color(0xFF334155)
    val COLOR_STRUCTURE_LIGHT = Color(0xFF94A3B8)

    val COLOR_FUEL_MAIN = Color(0xFFF59E0B)        // Amber/Orange 🟡
    val COLOR_FUEL_SHADE = Color(0xFFB45309)

    val COLOR_OPTICS_MAIN = Color(0xFF06B6D4)      // Cyan 🔵
    val COLOR_OPTICS_SHADE = Color(0xFF0E7490)

    fun projectToScreen(
        v: Vec3,
        cameraYaw: Float,
        cameraPitch: Float,
        cameraDist: Float,
        target: Vec3,
        screenW: Float,
        screenH: Float,
        scale: Float = 140f
    ): Pair<Offset, Float> {
        val rel = v - target

        val radYaw = cameraYaw * PI.toFloat() / 180f
        val radPitch = cameraPitch * PI.toFloat() / 180f

        val cy = cos(radYaw)
        val sy = sin(radYaw)
        val cx = cos(radPitch)
        val sx = sin(radPitch)

        // Rotate Y
        val x1 = rel.x * cy + rel.z * sy
        val y1 = rel.y
        val z1 = -rel.x * sy + rel.z * cy

        // Rotate X
        val x2 = x1
        val y2 = y1 * cx - z1 * sx
        val z2 = y1 * sx + z1 * cx

        // Perspective division
        val camZ = z2 + cameraDist
        val fovFactor = if (camZ > 0.1f) cameraDist / camZ else 0.1f

        val screenX = screenW / 2f + x2 * scale * fovFactor
        val screenY = screenH / 2f - y2 * scale * fovFactor

        return Pair(Offset(screenX, screenY), camZ)
    }

    fun computeNormal(v0: Vec3, v1: Vec3, v2: Vec3): Vec3 {
        val edge1 = v1 - v0
        val edge2 = v2 - v0
        return edge1.cross(edge2).normalize()
    }

    fun renderPolygons(
        drawScope: DrawScope,
        polygons: List<Poly3D>,
        cameraYaw: Float,
        cameraPitch: Float,
        cameraDist: Float,
        target: Vec3,
        screenW: Float,
        screenH: Float,
        scale: Float = 140f,
        wireframeMode: Boolean = false,
        isNerdEngineerMode: Boolean = false
    ) {
        val projected = mutableListOf<ProjectedPoly>()

        for (poly in polygons) {
            if (poly.vertices.size < 3) continue

            var avgDepth = 0f
            val screenPts = mutableListOf<Offset>()

            for (vert in poly.vertices) {
                val (pt, depth) = projectToScreen(
                    vert, cameraYaw, cameraPitch, cameraDist, target, screenW, screenH, scale
                )
                screenPts.add(pt)
                avgDepth += depth
            }
            avgDepth /= poly.vertices.size

            // Normal & Shading calculation
            val normal = computeNormal(poly.vertices[0], poly.vertices[1], poly.vertices[2])
            val lightDot = normal.dot(LIGHT_DIR).coerceIn(-0.1f, 1.0f)
            val brightness = 0.45f + 0.55f * lightDot.coerceAtLeast(0f)

            val base = if (isNerdEngineerMode) {
                if (poly.isArmorPlate) {
                    // Semi-transparent X-ray armor shell
                    Color(0xFF38BDF8).copy(alpha = 0.22f)
                } else {
                    when (poly.componentType) {
                        EngineeringComponentType.ENGINE -> COLOR_ENGINE_MAIN
                        EngineeringComponentType.AMMO -> COLOR_AMMO_MAIN
                        EngineeringComponentType.STRUCTURE -> COLOR_STRUCTURE_MAIN
                        EngineeringComponentType.FUEL_COOLING -> COLOR_FUEL_MAIN
                        EngineeringComponentType.OPTICS_PLASMA -> COLOR_OPTICS_MAIN
                    }
                }
            } else {
                poly.baseColor
            }

            val shadedColor = if (base.alpha < 0.99f) {
                base
            } else {
                Color(
                    red = (base.red * brightness).coerceIn(0f, 1f),
                    green = (base.green * brightness).coerceIn(0f, 1f),
                    blue = (base.blue * brightness).coerceIn(0f, 1f),
                    alpha = base.alpha
                )
            }

            val outline = if (isNerdEngineerMode) {
                if (poly.isArmorPlate) Color(0xFF0284C7).copy(alpha = 0.55f)
                else when (poly.componentType) {
                    EngineeringComponentType.ENGINE -> COLOR_ENGINE_GLOW
                    EngineeringComponentType.AMMO -> COLOR_AMMO_GLOW
                    EngineeringComponentType.STRUCTURE -> COLOR_STRUCTURE_LIGHT
                    EngineeringComponentType.FUEL_COOLING -> COLOR_FUEL_MAIN
                    EngineeringComponentType.OPTICS_PLASMA -> COLOR_OPTICS_MAIN
                }
            } else {
                poly.outlineColor
            }

            projected.add(
                ProjectedPoly(
                    points = screenPts,
                    depth = avgDepth,
                    shadeColor = shadedColor,
                    outlineColor = outline,
                    isSelected = poly.isSelected,
                    componentType = poly.componentType,
                    isArmorPlate = poly.isArmorPlate
                )
            )
        }

        // Painter's Algorithm: Sort back to front (largest depth drawn first)
        // In Nerd mode, draw opaque internal modules before semi-transparent armor plates
        if (isNerdEngineerMode) {
            projected.sortWith(compareBy<ProjectedPoly> { it.isArmorPlate }.thenByDescending { it.depth })
        } else {
            projected.sortByDescending { it.depth }
        }

        for (p in projected) {
            if (p.points.size < 3) continue

            val path = Path().apply {
                moveTo(p.points[0].x, p.points[0].y)
                for (i in 1 until p.points.size) {
                    lineTo(p.points[i].x, p.points[i].y)
                }
                close()
            }

            if (!wireframeMode) {
                drawScope.drawPath(path, p.shadeColor, style = Fill)
            }

            // Draw edge outline or selected golden highlight
            if (p.isSelected) {
                drawScope.drawPath(path, Color(0xFFFBBF24), style = Stroke(width = 3.5f))
            } else if (p.outlineColor != null) {
                val strokeW = if (isNerdEngineerMode && !p.isArmorPlate) 1.8f else 1.1f
                drawScope.drawPath(path, p.outlineColor, style = Stroke(width = strokeW))
            }
        }
    }

    /**
     * Builds a 3D box/plate geometry for a custom steel plate
     */
    fun createSteelPlateMesh(plate: SteelPlate3D, isNerdEngineerMode: Boolean = false): List<Poly3D> {
        val polys = mutableListOf<Poly3D>()

        val hx = plate.width / 2f
        val hy = plate.height / 2f
        val hz = plate.thickness / 2f

        val corners = listOf(
            Vec3(-hx, -hy, -hz), // 0
            Vec3(hx, -hy, -hz),  // 1
            Vec3(hx, hy, -hz),   // 2
            Vec3(-hx, hy, -hz),  // 3
            Vec3(-hx, -hy, hz),  // 4
            Vec3(hx, -hy, hz),   // 5
            Vec3(hx, hy, hz),    // 6
            Vec3(-hx, hy, hz)    // 7
        )

        val transformed = corners.map { local ->
            val rotated = local.rotateEuler(plate.rotX, plate.rotY, plate.rotZ)
            Vec3(plate.posX + rotated.x, plate.posY + rotated.y, plate.posZ + rotated.z)
        }

        val baseCol = plate.material.primaryColor
        val darkCol = plate.material.darkShadeColor
        val lightCol = plate.material.lightShadeColor

        // 6 Faces
        polys.add(Poly3D(listOf(transformed[4], transformed[5], transformed[6], transformed[7]), lightCol, isSelected = plate.isSelected, tag = "plate_front", componentType = EngineeringComponentType.STRUCTURE, isArmorPlate = true))
        polys.add(Poly3D(listOf(transformed[1], transformed[0], transformed[3], transformed[2]), darkCol, isSelected = plate.isSelected, tag = "plate_back", componentType = EngineeringComponentType.STRUCTURE, isArmorPlate = true))
        polys.add(Poly3D(listOf(transformed[7], transformed[6], transformed[2], transformed[3]), baseCol, isSelected = plate.isSelected, tag = "plate_top", componentType = EngineeringComponentType.STRUCTURE, isArmorPlate = true))
        polys.add(Poly3D(listOf(transformed[0], transformed[1], transformed[5], transformed[4]), darkCol, isSelected = plate.isSelected, tag = "plate_bottom", componentType = EngineeringComponentType.STRUCTURE, isArmorPlate = true))
        polys.add(Poly3D(listOf(transformed[0], transformed[4], transformed[7], transformed[3]), baseCol, isSelected = plate.isSelected, tag = "plate_left", componentType = EngineeringComponentType.STRUCTURE, isArmorPlate = true))
        polys.add(Poly3D(listOf(transformed[5], transformed[1], transformed[2], transformed[6]), baseCol, isSelected = plate.isSelected, tag = "plate_right", componentType = EngineeringComponentType.STRUCTURE, isArmorPlate = true))

        // Add mounted weapon 3D mesh if present on this plate
        plate.mountedWeapon?.let { weapon ->
            val mountPos = Vec3(plate.posX, plate.posY + hy + 0.1f, plate.posZ)
            polys.addAll(createWeaponMesh(weapon, mountPos, plate.rotZ, isNerdEngineerMode))
        }

        return polys
    }

    /**
     * Builds full 3D tank hull, including 3D Engine, 3D Ammo racks, structural skeleton, and wheels
     */
    fun createTankHullMesh(plates: List<SteelPlate3D>, isNerdEngineerMode: Boolean = false): List<Poly3D> {
        val polys = mutableListOf<Poly3D>()

        // 1. Lower Chassis Hull Box (Structure 🔘 Gray)
        val hullW = 2.4f
        val hullH = 0.55f
        val hullD = 1.2f
        val hullCenter = Vec3(0f, 0.45f, 0f)

        polys.addAll(
            createBox(
                hullCenter, hullW, hullH, hullD,
                fillCol = Color(0xFF334155),
                darkCol = Color(0xFF1E293B),
                componentType = EngineeringComponentType.STRUCTURE,
                isArmorPlate = isNerdEngineerMode
            )
        )

        // 2. Left and Right Track Assemblies & Suspension Beams (Structure 🔘 Gray)
        val trackW = 2.6f
        val trackH = 0.38f
        val trackD = 0.3f

        polys.addAll(createBox(Vec3(0f, 0.22f, 0.75f), trackW, trackH, trackD, Color(0xFF1E293B), Color(0xFF0F172A), componentType = EngineeringComponentType.STRUCTURE))
        polys.addAll(createBox(Vec3(0f, 0.22f, -0.75f), trackW, trackH, trackD, Color(0xFF1E293B), Color(0xFF0F172A), componentType = EngineeringComponentType.STRUCTURE))

        // 3. Road Wheels (3D Cylinders)
        val wheelOffsetsX = listOf(-1.0f, -0.5f, 0.0f, 0.5f, 1.0f)
        for (wx in wheelOffsetsX) {
            polys.addAll(createCylinder(Vec3(wx, 0.22f, 0.75f), radius = 0.22f, length = 0.18f, axis = "Z", color = Color(0xFF475569), componentType = EngineeringComponentType.STRUCTURE))
            polys.addAll(createCylinder(Vec3(wx, 0.22f, -0.75f), radius = 0.22f, length = 0.18f, axis = "Z", color = Color(0xFF475569), componentType = EngineeringComponentType.STRUCTURE))
        }

        // 4. Armored Front Sloped Glacis
        val glacisPoints = listOf(
            Vec3(0.8f, 0.7f, -0.6f),
            Vec3(1.3f, 0.45f, -0.6f),
            Vec3(1.3f, 0.45f, 0.6f),
            Vec3(0.8f, 0.7f, 0.6f)
        )
        polys.add(Poly3D(glacisPoints, Color(0xFF475569), Color(0xFF0F172A), componentType = EngineeringComponentType.STRUCTURE, isArmorPlate = isNerdEngineerMode))

        // 5. Engine Exhaust Radiator Grill
        val grillPoints = listOf(
            Vec3(-1.0f, 0.72f, -0.4f),
            Vec3(-0.6f, 0.72f, -0.4f),
            Vec3(-0.6f, 0.72f, 0.4f),
            Vec3(-1.0f, 0.72f, 0.4f)
        )
        polys.add(Poly3D(grillPoints, COLOR_FUEL_MAIN, COLOR_FUEL_SHADE, componentType = EngineeringComponentType.FUEL_COOLING))

        // === 3D INTERNAL ENGINEERING COMPONENTS (Revealed in Nerd Engineer Mode) ===
        // A. 3D V12 ENGINE & TRANSMISSION (🟢 GREEN)
        val engineCenter = Vec3(-0.65f, 0.48f, 0f)
        // Engine block
        polys.addAll(createBox(engineCenter, sx = 0.75f, sy = 0.38f, sz = 0.55f, fillCol = COLOR_ENGINE_MAIN, darkCol = COLOR_ENGINE_SHADE, componentType = EngineeringComponentType.ENGINE, isInternalModule = true))
        // V12 Left cylinder bank
        polys.addAll(createBox(Vec3(engineCenter.x, engineCenter.y + 0.18f, 0.18f), sx = 0.65f, sy = 0.14f, sz = 0.22f, fillCol = COLOR_ENGINE_MAIN, darkCol = COLOR_ENGINE_SHADE, componentType = EngineeringComponentType.ENGINE, isInternalModule = true))
        // V12 Right cylinder bank
        polys.addAll(createBox(Vec3(engineCenter.x, engineCenter.y + 0.18f, -0.18f), sx = 0.65f, sy = 0.14f, sz = 0.22f, fillCol = COLOR_ENGINE_MAIN, darkCol = COLOR_ENGINE_SHADE, componentType = EngineeringComponentType.ENGINE, isInternalModule = true))
        // Twin Turbochargers (Dual Green cylinders)
        polys.addAll(createCylinder(Vec3(engineCenter.x - 0.35f, engineCenter.y + 0.12f, 0.22f), radius = 0.12f, length = 0.15f, axis = "X", color = COLOR_ENGINE_MAIN, componentType = EngineeringComponentType.ENGINE, isInternalModule = true))
        polys.addAll(createCylinder(Vec3(engineCenter.x - 0.35f, engineCenter.y + 0.12f, -0.22f), radius = 0.12f, length = 0.15f, axis = "X", color = COLOR_ENGINE_MAIN, componentType = EngineeringComponentType.ENGINE, isInternalModule = true))
        // Front Transmission Final Drive Gearbox (🟢 Green)
        polys.addAll(createBox(Vec3(0.85f, 0.35f, 0f), sx = 0.45f, sy = 0.32f, sz = 0.7f, fillCol = COLOR_ENGINE_MAIN, darkCol = COLOR_ENGINE_SHADE, componentType = EngineeringComponentType.ENGINE, isInternalModule = true))
        // Central Driveshaft linking Engine to Transmission (Green Cylinder)
        polys.addAll(createCylinder(Vec3(0.1f, 0.28f, 0f), radius = 0.06f, length = 0.95f, axis = "X", color = COLOR_ENGINE_MAIN, componentType = EngineeringComponentType.ENGINE, isInternalModule = true))

        // B. 3D AMMO STOWAGE & READY RACKS (🔴 RED)
        val ammoCenter = Vec3(0.1f, 0.48f, 0f)
        // Ammo Carousel Drum (Red)
        polys.addAll(createCylinder(ammoCenter, radius = 0.38f, length = 0.30f, axis = "Y", color = COLOR_AMMO_MAIN, componentType = EngineeringComponentType.AMMO, isInternalModule = true))
        // 6x 3D Tank Artillery Shells inside the ammo drum
        val shellRadius = 0.05f
        val shellLen = 0.28f
        for (i in 0 until 6) {
            val angle = i * (2f * PI.toFloat() / 6f)
            val sx = ammoCenter.x + cos(angle) * 0.24f
            val sz = ammoCenter.z + sin(angle) * 0.24f
            polys.addAll(createCylinder(Vec3(sx, ammoCenter.y, sz), radius = shellRadius, length = shellLen, axis = "Y", color = COLOR_AMMO_MAIN, componentType = EngineeringComponentType.AMMO, isInternalModule = true))
        }

        // C. 3D FUEL CELLS & RADIATOR (🟡 AMBER)
        val fuelLeft = Vec3(-0.65f, 0.48f, 0.45f)
        val fuelRight = Vec3(-0.65f, 0.48f, -0.45f)
        polys.addAll(createBox(fuelLeft, sx = 0.6f, sy = 0.3f, sz = 0.25f, fillCol = COLOR_FUEL_MAIN, darkCol = COLOR_FUEL_SHADE, componentType = EngineeringComponentType.FUEL_COOLING, isInternalModule = true))
        polys.addAll(createBox(fuelRight, sx = 0.6f, sy = 0.3f, sz = 0.25f, fillCol = COLOR_FUEL_MAIN, darkCol = COLOR_FUEL_SHADE, componentType = EngineeringComponentType.FUEL_COOLING, isInternalModule = true))

        // D. 3D STRUCTURAL BULKHEADS & CHASSIS RAILS (🔘 GRAY)
        // Firewall dividing Engine and Ammo
        polys.addAll(createBox(Vec3(-0.25f, 0.48f, 0f), sx = 0.05f, sy = 0.48f, sz = 1.15f, fillCol = COLOR_STRUCTURE_LIGHT, darkCol = COLOR_STRUCTURE_SHADE, componentType = EngineeringComponentType.STRUCTURE, isInternalModule = true))
        // Left & Right I-Beam Structural Chassis Rails
        polys.addAll(createBox(Vec3(0f, 0.25f, 0.5f), sx = 2.3f, sy = 0.12f, sz = 0.10f, fillCol = COLOR_STRUCTURE_LIGHT, darkCol = COLOR_STRUCTURE_SHADE, componentType = EngineeringComponentType.STRUCTURE, isInternalModule = true))
        polys.addAll(createBox(Vec3(0f, 0.25f, -0.5f), sx = 2.3f, sy = 0.12f, sz = 0.10f, fillCol = COLOR_STRUCTURE_LIGHT, darkCol = COLOR_STRUCTURE_SHADE, componentType = EngineeringComponentType.STRUCTURE, isInternalModule = true))

        // 6. User-Customized 3D Steel Plates (Translucent Glass in Nerd mode)
        for (p in plates) {
            polys.addAll(createSteelPlateMesh(p, isNerdEngineerMode))
        }

        return polys
    }

    /**
     * Builds 3D Weapons & Ammo Pods
     */
    fun createWeaponMesh(
        weapon: MountedWeapon3D,
        basePos: Vec3,
        parentRotZ: Float,
        isNerdEngineerMode: Boolean = false
    ): List<Poly3D> {
        val polys = mutableListOf<Poly3D>()
        val wType = weapon.type

        when (wType) {
            WeaponType3D.CANNON_120MM -> {
                // Turret Mantlet Block (Structure 🔘 Gray)
                polys.addAll(createBox(basePos, 0.5f, 0.4f, 0.5f, Color(0xFF475569), Color(0xFF1E293B), componentType = EngineeringComponentType.STRUCTURE))
                // Gun Breech Mechanism & Recoil Cylinder (🔴 Red in nerd mode)
                val breechPos = Vec3(basePos.x - 0.25f, basePos.y, basePos.z)
                polys.addAll(createBox(breechPos, 0.35f, 0.30f, 0.32f, COLOR_AMMO_MAIN, COLOR_AMMO_SHADE, componentType = EngineeringComponentType.AMMO, isInternalModule = true))
                // Long Barrel Cylinder (Structure 🔘 Gray)
                val barrelPos = Vec3(basePos.x + wType.barrelLengthM / 2f, basePos.y, basePos.z)
                polys.addAll(createCylinder(barrelPos, wType.barrelRadiusM, wType.barrelLengthM, axis = "X", Color(0xFF334155), componentType = EngineeringComponentType.STRUCTURE))
                // Muzzle Brake Ring
                val muzzlePos = Vec3(basePos.x + wType.barrelLengthM, basePos.y, basePos.z)
                polys.addAll(createBox(muzzlePos, 0.25f, 0.28f, 0.28f, Color(0xFF10B981), Color(0xFF064E3B), componentType = EngineeringComponentType.STRUCTURE))
            }
            WeaponType3D.AUTOCANNON_20MM -> {
                // Twin Barrels & Housing
                polys.addAll(createBox(basePos, 0.4f, 0.3f, 0.35f, Color(0xFF334155), Color(0xFF1E293B), componentType = EngineeringComponentType.STRUCTURE))
                val leftBarrel = Vec3(basePos.x + wType.barrelLengthM / 2f, basePos.y + 0.05f, basePos.z + 0.08f)
                val rightBarrel = Vec3(basePos.x + wType.barrelLengthM / 2f, basePos.y + 0.05f, basePos.z - 0.08f)
                polys.addAll(createCylinder(leftBarrel, wType.barrelRadiusM, wType.barrelLengthM, axis = "X", Color(0xFF64748B), componentType = EngineeringComponentType.STRUCTURE))
                polys.addAll(createCylinder(rightBarrel, wType.barrelRadiusM, wType.barrelLengthM, axis = "X", Color(0xFF64748B), componentType = EngineeringComponentType.STRUCTURE))
                // Ammo Magazine Box (🔴 Red)
                val drumPos = Vec3(basePos.x - 0.2f, basePos.y + 0.1f, basePos.z)
                polys.addAll(createBox(drumPos, 0.3f, 0.25f, 0.3f, COLOR_AMMO_MAIN, COLOR_AMMO_SHADE, componentType = EngineeringComponentType.AMMO))
            }
            WeaponType3D.MISSILE_POD_QUAD -> {
                // Quad Box Launcher (Structure 🔘 Gray)
                polys.addAll(createBox(basePos, wType.barrelLengthM, 0.45f, 0.45f, Color(0xFF1E293B), Color(0xFF0F172A), componentType = EngineeringComponentType.STRUCTURE))
                // 4 Missile Warhead Tips (🔴 Red)
                val tips = listOf(
                    Vec3(basePos.x + wType.barrelLengthM / 2f + 0.05f, basePos.y + 0.12f, basePos.z + 0.12f),
                    Vec3(basePos.x + wType.barrelLengthM / 2f + 0.05f, basePos.y + 0.12f, basePos.z - 0.12f),
                    Vec3(basePos.x + wType.barrelLengthM / 2f + 0.05f, basePos.y - 0.12f, basePos.z + 0.12f),
                    Vec3(basePos.x + wType.barrelLengthM / 2f + 0.05f, basePos.y - 0.12f, basePos.z - 0.12f)
                )
                for (tip in tips) {
                    polys.addAll(createBox(tip, 0.12f, 0.12f, 0.12f, COLOR_AMMO_MAIN, COLOR_AMMO_SHADE, componentType = EngineeringComponentType.AMMO))
                }
            }
            WeaponType3D.RAILGUN_PLASMA -> {
                // Railgun Housing & Dual Coils (Optics/Plasma 🔵 Cyan)
                polys.addAll(createBox(basePos, 0.6f, 0.4f, 0.4f, Color(0xFF0F172A), COLOR_OPTICS_MAIN, componentType = EngineeringComponentType.OPTICS_PLASMA))
                val railPos = Vec3(basePos.x + wType.barrelLengthM / 2f, basePos.y, basePos.z)
                polys.addAll(createBox(railPos, wType.barrelLengthM, 0.12f, 0.22f, Color(0xFF0284C7), Color(0xFF0369A1), componentType = EngineeringComponentType.OPTICS_PLASMA))
                // Cyan Glowing Energy Core Rings
                for (step in 1..4) {
                    val ringX = basePos.x + step * (wType.barrelLengthM / 4.5f)
                    polys.addAll(createBox(Vec3(ringX, basePos.y, basePos.z), 0.1f, 0.22f, 0.28f, COLOR_OPTICS_MAIN, COLOR_OPTICS_SHADE, componentType = EngineeringComponentType.OPTICS_PLASMA))
                }
            }
            WeaponType3D.MORTAR_155MM -> {
                polys.addAll(createBox(basePos, 0.5f, 0.5f, 0.5f, Color(0xFF334155), Color(0xFF1E293B), componentType = EngineeringComponentType.STRUCTURE))
                val mortarPos = Vec3(basePos.x + 0.6f, basePos.y + 0.5f, basePos.z)
                polys.addAll(createCylinder(mortarPos, wType.barrelRadiusM, wType.barrelLengthM, axis = "X", Color(0xFF475569), componentType = EngineeringComponentType.STRUCTURE))
            }
            WeaponType3D.FLAK_SCATTER -> {
                polys.addAll(createBox(basePos, 0.5f, 0.35f, 0.4f, Color(0xFF475569), Color(0xFF1E293B), componentType = EngineeringComponentType.STRUCTURE))
                val barrelPos = Vec3(basePos.x + wType.barrelLengthM / 2f, basePos.y, basePos.z)
                polys.addAll(createCylinder(barrelPos, wType.barrelRadiusM, wType.barrelLengthM, axis = "X", Color(0xFF64748B), componentType = EngineeringComponentType.STRUCTURE))
            }
        }

        return polys
    }

    /**
     * Builds Full 3D Projectile Models:
     * - APFSDS Sabot Dart (Red warhead + 4 fins)
     * - High-Explosive Shell (Streamlined Artillery bullet)
     * - Guided Rocket (Fuselage + 4 cruciform fins + flame thruster)
     */
    fun create3DProjectileMesh(projectile: Projectile, isNerdEngineerMode: Boolean = false): List<Poly3D> {
        val polys = mutableListOf<Poly3D>()
        val projPos = Vec3(projectile.x / 50f, -(projectile.y - 400f) / 60f + 0.5f, 0f)

        if (projectile.isRocket) {
            // 3D GUIDED ROCKET MODEL (Fuselage + 4 Stabilizer Fins + Thruster Fire)
            val rocketLen = 0.75f
            val rocketRadius = 0.09f
            // Main Rocket Body (🔴 Red in nerd mode)
            polys.addAll(
                createCylinder(projPos, radius = rocketRadius, length = rocketLen, axis = "X", color = COLOR_AMMO_MAIN, componentType = EngineeringComponentType.AMMO)
            )
            // Rocket Warhead Cone (Bright Red)
            val nosePos = Vec3(projPos.x + rocketLen / 2f + 0.08f, projPos.y, projPos.z)
            polys.addAll(
                createBox(nosePos, sx = 0.16f, sy = 0.12f, sz = 0.12f, fillCol = COLOR_AMMO_MAIN, darkCol = COLOR_AMMO_SHADE, componentType = EngineeringComponentType.AMMO)
            )
            // 4 Stabilizer Tail Fins (🔘 Gray)
            val tailX = projPos.x - rocketLen / 2f + 0.05f
            // Top/Bottom Fins
            polys.addAll(createBox(Vec3(tailX, projPos.y, projPos.z), sx = 0.18f, sy = 0.32f, sz = 0.02f, fillCol = COLOR_STRUCTURE_LIGHT, darkCol = COLOR_STRUCTURE_SHADE, componentType = EngineeringComponentType.STRUCTURE))
            // Left/Right Fins
            polys.addAll(createBox(Vec3(tailX, projPos.y, projPos.z), sx = 0.18f, sy = 0.02f, sz = 0.32f, fillCol = COLOR_STRUCTURE_LIGHT, darkCol = COLOR_STRUCTURE_SHADE, componentType = EngineeringComponentType.STRUCTURE))
            // Rocket Exhaust Thruster Glow Flame (🟡 Amber Cone)
            val flamePos = Vec3(tailX - 0.22f, projPos.y, projPos.z)
            polys.addAll(createBox(flamePos, sx = 0.35f, sy = 0.14f, sz = 0.14f, fillCol = COLOR_FUEL_MAIN, darkCol = COLOR_AMMO_MAIN, componentType = EngineeringComponentType.FUEL_COOLING))
        } else {
            // 3D APFSDS / TANK ARTILLERY SHELL (Long Fin-Stabilized Penetrator Dart)
            val dartLen = 0.65f
            val dartRadius = 0.06f
            // Main Penetrator Core (🔴 Red in nerd mode)
            polys.addAll(
                createCylinder(projPos, radius = dartRadius, length = dartLen, axis = "X", color = COLOR_AMMO_MAIN, componentType = EngineeringComponentType.AMMO)
            )
            // Sharp Penetrator Tip (Silver/Gray)
            val tipPos = Vec3(projPos.x + dartLen / 2f + 0.06f, projPos.y, projPos.z)
            polys.addAll(
                createBox(tipPos, sx = 0.12f, sy = 0.08f, sz = 0.08f, fillCol = COLOR_STRUCTURE_LIGHT, darkCol = COLOR_STRUCTURE_SHADE, componentType = EngineeringComponentType.STRUCTURE)
            )
            // 4 Cruciform Dart Tail Fins (🔘 Gray)
            val finX = projPos.x - dartLen / 2f + 0.04f
            polys.addAll(createBox(Vec3(finX, projPos.y, projPos.z), sx = 0.12f, sy = 0.22f, sz = 0.02f, fillCol = COLOR_STRUCTURE_LIGHT, darkCol = COLOR_STRUCTURE_SHADE, componentType = EngineeringComponentType.STRUCTURE))
            polys.addAll(createBox(Vec3(finX, projPos.y, projPos.z), sx = 0.12f, sy = 0.02f, sz = 0.22f, fillCol = COLOR_STRUCTURE_LIGHT, darkCol = COLOR_STRUCTURE_SHADE, componentType = EngineeringComponentType.STRUCTURE))
        }

        return polys
    }

    /**
     * Builds 3D Obstacle Models (Explosive Barrels, Bunkers, Enemy Tanks with internal x-ray)
     */
    fun create3DObstacleMesh(obstacle: Obstacle, isNerdEngineerMode: Boolean = false): List<Poly3D> {
        val polys = mutableListOf<Poly3D>()
        val obsWorldX = obstacle.x / 50f
        val obsWorldY = 0.5f
        val obsCenter = Vec3(obsWorldX, obsWorldY, 0f)

        when (obstacle.type) {
            "EXPLOSIVE_BARREL" -> {
                // Steel Barrel (🔘 Gray)
                polys.addAll(
                    createCylinder(obsCenter, radius = 0.35f, length = 0.8f, axis = "Y", color = if (isNerdEngineerMode) Color(0xFF64748B).copy(alpha = 0.4f) else COLOR_AMMO_MAIN, componentType = EngineeringComponentType.STRUCTURE, isArmorPlate = isNerdEngineerMode)
                )
                // Internal TNT Explosive Core (🔴 Red in nerd mode)
                if (isNerdEngineerMode) {
                    polys.addAll(
                        createCylinder(obsCenter, radius = 0.26f, length = 0.65f, axis = "Y", color = COLOR_AMMO_MAIN, componentType = EngineeringComponentType.AMMO, isInternalModule = true)
                    )
                }
            }
            "WOOD_WALL", "BARRICADE" -> {
                polys.addAll(
                    createBox(obsCenter, sx = 0.4f, sy = 1.0f, sz = 2.0f, fillCol = Color(0xFFB45309), darkCol = Color(0xFF78350F), componentType = EngineeringComponentType.STRUCTURE)
                )
            }
            "STEEL_BUNKER", "FORTRESS" -> {
                polys.addAll(
                    createBox(obsCenter, sx = 1.2f, sy = 1.2f, sz = 2.4f, fillCol = COLOR_STRUCTURE_MAIN, darkCol = COLOR_STRUCTURE_SHADE, componentType = EngineeringComponentType.STRUCTURE)
                )
                // Internal Heavy Steel Rebar Frame (🔘 Gray)
                polys.addAll(
                    createBox(Vec3(obsCenter.x, obsCenter.y + 0.65f, obsCenter.z), sx = 1.0f, sy = 0.2f, sz = 2.2f, fillCol = COLOR_STRUCTURE_LIGHT, darkCol = COLOR_STRUCTURE_SHADE, componentType = EngineeringComponentType.STRUCTURE)
                )
            }
            "ENEMY_TANK", "BOSS_TANK" -> {
                // Enemy Hull (Translucent in nerd mode)
                polys.addAll(
                    createBox(obsCenter, sx = 2.2f, sy = 0.8f, sz = 1.4f, fillCol = if (isNerdEngineerMode) Color(0xFF991B1B).copy(alpha = 0.35f) else Color(0xFF991B1B), darkCol = Color(0xFF450A0A), componentType = EngineeringComponentType.STRUCTURE, isArmorPlate = isNerdEngineerMode)
                )
                // Enemy Gun Barrel
                val enemyGunPos = Vec3(obsCenter.x - 1.2f, obsCenter.y + 0.3f, 0f)
                polys.addAll(
                    createCylinder(enemyGunPos, radius = 0.12f, length = 1.5f, axis = "X", color = COLOR_STRUCTURE_MAIN, componentType = EngineeringComponentType.STRUCTURE)
                )
                // In Nerd mode: Enemy Internal Engine (🟢 Green) and Internal Ammo (🔴 Red)
                if (isNerdEngineerMode) {
                    val enemyEngine = Vec3(obsCenter.x + 0.55f, obsCenter.y, 0f)
                    polys.addAll(createBox(enemyEngine, sx = 0.65f, sy = 0.45f, sz = 0.65f, fillCol = COLOR_ENGINE_MAIN, darkCol = COLOR_ENGINE_SHADE, componentType = EngineeringComponentType.ENGINE, isInternalModule = true))
                    val enemyAmmo = Vec3(obsCenter.x - 0.3f, obsCenter.y, 0f)
                    polys.addAll(createCylinder(enemyAmmo, radius = 0.32f, length = 0.35f, axis = "Y", color = COLOR_AMMO_MAIN, componentType = EngineeringComponentType.AMMO, isInternalModule = true))
                }
            }
            else -> {
                polys.addAll(
                    createBox(obsCenter, sx = 0.6f, sy = 0.6f, sz = 1.2f, fillCol = COLOR_STRUCTURE_MAIN, darkCol = COLOR_STRUCTURE_SHADE, componentType = EngineeringComponentType.STRUCTURE)
                )
            }
        }

        return polys
    }

    /**
     * Helper to create a 3D Box/Cuboid
     */
    fun createBox(
        center: Vec3,
        sx: Float,
        sy: Float,
        sz: Float,
        fillCol: Color,
        darkCol: Color,
        componentType: EngineeringComponentType = EngineeringComponentType.STRUCTURE,
        isInternalModule: Boolean = false,
        isArmorPlate: Boolean = false
    ): List<Poly3D> {
        val hx = sx / 2f
        val hy = sy / 2f
        val hz = sz / 2f

        val c = listOf(
            Vec3(center.x - hx, center.y - hy, center.z - hz),
            Vec3(center.x + hx, center.y - hy, center.z - hz),
            Vec3(center.x + hx, center.y + hy, center.z - hz),
            Vec3(center.x - hx, center.y + hy, center.z - hz),
            Vec3(center.x - hx, center.y - hy, center.z + hz),
            Vec3(center.x + hx, center.y - hy, center.z + hz),
            Vec3(center.x + hx, center.y + hy, center.z + hz),
            Vec3(center.x - hx, center.y + hy, center.z + hz)
        )

        return listOf(
            Poly3D(listOf(c[4], c[5], c[6], c[7]), fillCol, componentType = componentType, isInternalModule = isInternalModule, isArmorPlate = isArmorPlate),
            Poly3D(listOf(c[1], c[0], c[3], c[2]), darkCol, componentType = componentType, isInternalModule = isInternalModule, isArmorPlate = isArmorPlate),
            Poly3D(listOf(c[7], c[6], c[2], c[3]), fillCol, componentType = componentType, isInternalModule = isInternalModule, isArmorPlate = isArmorPlate),
            Poly3D(listOf(c[0], c[1], c[5], c[4]), darkCol, componentType = componentType, isInternalModule = isInternalModule, isArmorPlate = isArmorPlate),
            Poly3D(listOf(c[0], c[4], c[7], c[3]), fillCol, componentType = componentType, isInternalModule = isInternalModule, isArmorPlate = isArmorPlate),
            Poly3D(listOf(c[5], c[1], c[2], c[6]), fillCol, componentType = componentType, isInternalModule = isInternalModule, isArmorPlate = isArmorPlate)
        )
    }

    /**
     * Helper to create a polygonal cylinder (6 sides)
     */
    fun createCylinder(
        center: Vec3,
        radius: Float,
        length: Float,
        axis: String,
        color: Color,
        componentType: EngineeringComponentType = EngineeringComponentType.STRUCTURE,
        isInternalModule: Boolean = false,
        isArmorPlate: Boolean = false
    ): List<Poly3D> {
        val polys = mutableListOf<Poly3D>()
        val sides = 6
        val hl = length / 2f

        val ring1 = mutableListOf<Vec3>()
        val ring2 = mutableListOf<Vec3>()

        for (i in 0 until sides) {
            val angle = i * (2f * PI.toFloat() / sides)
            val u = cos(angle) * radius
            val v = sin(angle) * radius

            when (axis) {
                "X" -> {
                    ring1.add(Vec3(center.x - hl, center.y + u, center.z + v))
                    ring2.add(Vec3(center.x + hl, center.y + u, center.z + v))
                }
                "Y" -> {
                    ring1.add(Vec3(center.x + u, center.y - hl, center.z + v))
                    ring2.add(Vec3(center.x + u, center.y + hl, center.z + v))
                }
                else -> { // "Z"
                    ring1.add(Vec3(center.x + u, center.y + v, center.z - hl))
                    ring2.add(Vec3(center.x + u, center.y + v, center.z + hl))
                }
            }
        }

        // Side quads
        for (i in 0 until sides) {
            val next = (i + 1) % sides
            polys.add(Poly3D(listOf(ring1[i], ring2[i], ring2[next], ring1[next]), color, componentType = componentType, isInternalModule = isInternalModule, isArmorPlate = isArmorPlate))
        }

        // End caps
        polys.add(Poly3D(ring1, color, componentType = componentType, isInternalModule = isInternalModule, isArmorPlate = isArmorPlate))
        polys.add(Poly3D(ring2.reversed(), color, componentType = componentType, isInternalModule = isInternalModule, isArmorPlate = isArmorPlate))

        return polys
    }
}
