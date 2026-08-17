package com.example.model

import androidx.compose.ui.graphics.Color

enum class RenderViewMode(val titleTh: String, val icon: String) {
    MODE_2D_BLUEPRINT("แปลน 2D", "grid_view"),
    MODE_3D_MESH("โมเดล 3D เหล็กกล้า", "view_in_ar")
}

enum class EngineeringComponentType(
    val labelTh: String,
    val colorHex: Long,
    val descriptionTh: String,
    val badgeIcon: String
) {
    ENGINE("เครื่องยนต์ & ระบบส่งกำลัง", 0xFF10B981, "เครื่องยนต์ V12 ทวินเทอร์โบ, มอเตอร์ไฟฟ้า, ทรานสมิชชั่น, เพลาขับ", "electric_bolt"), // Green
    AMMO("กระสุน & ดินระเบิด", 0xFFEF4444, "คลังเก็บกระสุน, ลูกปืนใหญ่, หัวรบจรวด, ดินส่งกระสุน", "whatshot"), // Red
    STRUCTURE("เหล็ก & โครงสร้างแชสซี", 0xFF64748B, "โครงสร้างเหล็กกล้า, แผ่นเกราะป้องกัน, โครงแชสซี, คานรับน้ำหนัก", "shield"), // Gray
    FUEL_COOLING("ท่อหล่อเย็น & เชื้อเพลิง", 0xFFF59E0B, "ถังน้ำมันเชื้อเพลิง, หม้อน้ำระบายความร้อน, ท่อไอเสีย", "local_gas_station"), // Amber
    OPTICS_PLASMA("ระบบไฟฟ้า & เทคโนโลยีพลาสม่า", 0xFF06B6D4, "กล้องเล็งออปติก, คอยล์พลังงานพลาสม่า, คอนโทรลเลอร์", "radar") // Cyan
}

enum class PlateMaterial(
    val id: String,
    val nameTh: String,
    val nameEn: String,
    val densityKgPerM3: Float,
    val hardnessMultiplier: Float,
    val costPerM3: Int,
    val primaryColor: Color,
    val darkShadeColor: Color,
    val lightShadeColor: Color,
    val metallicShine: Float,
    val descriptionTh: String
) {
    MILD_STEEL(
        id = "mild_steel",
        nameTh = "เหล็กกล้าโครงสร้าง (Mild Steel)",
        nameEn = "Structural Mild Steel",
        densityKgPerM3 = 7850f,
        hardnessMultiplier = 1.0f,
        costPerM3 = 450,
        primaryColor = Color(0xFF64748B),
        darkShadeColor = Color(0xFF334155),
        lightShadeColor = Color(0xFF94A3B8),
        metallicShine = 0.6f,
        descriptionTh = "เหล็กกล้ามาตรฐาน แข็งแรงทนทาน น้ำหนักสมดุล เชื่อมต่อง่าย"
    ),
    HARDENED_ARMOR(
        id = "hardened_armor",
        nameTh = "แผ่นเกราะเหล็กกล้าชุบแข็ง (Hardened Armor)",
        nameEn = "Rolled Homogeneous Armor",
        densityKgPerM3 = 7900f,
        hardnessMultiplier = 1.6f,
        costPerM3 = 950,
        primaryColor = Color(0xFF475569),
        darkShadeColor = Color(0xFF1E293B),
        lightShadeColor = Color(0xFF64748B),
        metallicShine = 0.75f,
        descriptionTh = "เกราะเหล็กชุบแข็งคาร์บอนสูง ทนทานต่อกระสุนเจาะเกราะ AP ได้ดีเยี่ยม"
    ),
    TITANIUM_COMPOSITE(
        id = "titanium_comp",
        nameTh = "ไททาเนียมคอมโพสิต (Titanium Composite)",
        nameEn = "Titanium Matrix Armor",
        densityKgPerM3 = 4500f,
        hardnessMultiplier = 2.1f,
        costPerM3 = 2400,
        primaryColor = Color(0xFF38BDF8),
        darkShadeColor = Color(0xFF0369A1),
        lightShadeColor = Color(0xFF7DD3FC),
        metallicShine = 0.9f,
        descriptionTh = "โลหะผสมไททาเนียมน้ำหนักเบาเป็นพิเศษ แข็งแกร่งกว่าเหล็ก 2 เท่า"
    ),
    REACTIVE_CERAMIC(
        id = "reactive_tile",
        nameTh = "เกราะเซรามิกกันระเบิด (Reactive Ceramic)",
        nameEn = "Explosive Reactive Tile",
        densityKgPerM3 = 5800f,
        hardnessMultiplier = 2.4f,
        costPerM3 = 1900,
        primaryColor = Color(0xFF10B981),
        darkShadeColor = Color(0xFF047857),
        lightShadeColor = Color(0xFF34D399),
        metallicShine = 0.4f,
        descriptionTh = "แผ่นกระเบื้องเซรามิกสลายแรงระเบิด HE และสะเก็ดปืนใหญ่"
    ),
    CARBON_NANO(
        id = "carbon_nano",
        nameTh = "คาร์บอนไฟเบอร์เกราะเบา (Carbon Fiber)",
        nameEn = "Reinforced Carbon Polymer",
        densityKgPerM3 = 1750f,
        hardnessMultiplier = 1.4f,
        costPerM3 = 3200,
        primaryColor = Color(0xFF18181B),
        darkShadeColor = Color(0xFF09090B),
        lightShadeColor = Color(0xFF27272A),
        metallicShine = 0.3f,
        descriptionTh = "วัสดุเบาสุดขีด ทำให้รถถังวิ่งเร็วปีนเขาสะดวกแม้ตัวรถใหญ่"
    ),
    SPACED_MESH(
        id = "spaced_mesh",
        nameTh = "ตะแกรงเหล็กป้องกัน (Spaced Slat Mesh)",
        nameEn = "Spaced Anti-HEAT Slat",
        densityKgPerM3 = 3900f,
        hardnessMultiplier = 1.3f,
        costPerM3 = 700,
        primaryColor = Color(0xFFCBD5E1),
        darkShadeColor = Color(0xFF64748B),
        lightShadeColor = Color(0xFFF1F5F9),
        metallicShine = 0.8f,
        descriptionTh = "ตะแกรงเหล็กจุดชนวนกระสุนระเบิดก่อนสัมผัสตัวถังจริง"
    )
}

enum class WeaponType3D(
    val id: String,
    val nameTh: String,
    val nameEn: String,
    val caliberDesc: String,
    val baseDamage: Float,
    val fireRateRpm: Float,
    val recoilForce: Float,
    val barrelLengthM: Float,
    val barrelRadiusM: Float,
    val minMountThicknessM: Float,
    val recoilTorqueImpulse: Float,
    val structuralStressPerShot: Float,
    val icon: String,
    val defaultAmmo: AmmoType
) {
    CANNON_120MM(
        id = "cannon_120mm",
        nameTh = "ปืนใหญ่ 120mm Smoothbore",
        nameEn = "120mm Main Battle Cannon",
        caliberDesc = "120mm High-Velocity",
        baseDamage = 280f,
        fireRateRpm = 20f,
        recoilForce = 520f,
        barrelLengthM = 2.4f,
        barrelRadiusM = 0.16f,
        minMountThicknessM = 0.055f, // ต้องการเกราะหนา >= 55mm
        recoilTorqueImpulse = 420f,
        structuralStressPerShot = 18f,
        icon = "crosshair",
        defaultAmmo = AmmoType.APFSDS
    ),
    AUTOCANNON_20MM(
        id = "autocannon_20mm",
        nameTh = "ปืนกลหนักแฝด 20mm Twin Vulcan",
        nameEn = "20mm Twin Rotary Gun",
        caliberDesc = "20mm Armor-Piercing",
        baseDamage = 50f,
        fireRateRpm = 280f,
        recoilForce = 70f,
        barrelLengthM = 1.6f,
        barrelRadiusM = 0.08f,
        minMountThicknessM = 0.020f, // เกราะบาง 20mm ติดได้
        recoilTorqueImpulse = 40f,
        structuralStressPerShot = 3f,
        icon = "fast_forward",
        defaultAmmo = AmmoType.APFSDS
    ),
    MORTAR_155MM(
        id = "mortar_155mm",
        nameTh = "ปืนครกหนัก 155mm Siege Howitzer",
        nameEn = "155mm Heavy Siege Mortar",
        caliberDesc = "155mm High Explosive",
        baseDamage = 450f,
        fireRateRpm = 10f,
        recoilForce = 850f,
        barrelLengthM = 1.8f,
        barrelRadiusM = 0.22f,
        minMountThicknessM = 0.085f, // ต้องการเกราะหนา >= 85mm
        recoilTorqueImpulse = 750f,
        structuralStressPerShot = 35f,
        icon = "adjust",
        defaultAmmo = AmmoType.HE_EXPLOSIVE
    ),
    MISSILE_POD_QUAD(
        id = "missile_quad",
        nameTh = "แท่นยิงจรวด Quad Missile Pod",
        nameEn = "4-Tube Guided Rocket Launcher",
        caliberDesc = "70mm Guided Missiles",
        baseDamage = 200f,
        fireRateRpm = 45f,
        recoilForce = 110f,
        barrelLengthM = 1.2f,
        barrelRadiusM = 0.18f,
        minMountThicknessM = 0.030f,
        recoilTorqueImpulse = 80f,
        structuralStressPerShot = 8f,
        icon = "rocket_launch",
        defaultAmmo = AmmoType.GUIDED_ROCKET
    ),
    RAILGUN_PLASMA(
        id = "plasma_railgun",
        nameTh = "ปืนเรลกันพลาสมาพลังงานสูง",
        nameEn = "Electromagnetic Plasma Railgun",
        caliberDesc = "Hyper-Velocity Ion Beam",
        baseDamage = 360f,
        fireRateRpm = 25f,
        recoilForce = 340f,
        barrelLengthM = 2.8f,
        barrelRadiusM = 0.14f,
        minMountThicknessM = 0.060f,
        recoilTorqueImpulse = 280f,
        structuralStressPerShot = 22f,
        icon = "bolt",
        defaultAmmo = AmmoType.PLASMA_DISCHARGE
    ),
    FLAK_SCATTER(
        id = "flak_scatter",
        nameTh = "ปืนลูกซองเกราะคู่ Twin Flak Gun",
        nameEn = "Twin Flak Anti-Armor Scattergun",
        caliberDesc = "Heavy Shrapnel Spread",
        baseDamage = 175f,
        fireRateRpm = 50f,
        recoilForce = 380f,
        barrelLengthM = 1.3f,
        barrelRadiusM = 0.15f,
        minMountThicknessM = 0.045f,
        recoilTorqueImpulse = 310f,
        structuralStressPerShot = 15f,
        icon = "grain",
        defaultAmmo = AmmoType.INCENDIARY_PHOSPHORUS
    )
}

enum class AmmoType(
    val id: String,
    val nameTh: String,
    val nameEn: String,
    val speedMps: Float,
    val penetrationMm: Float,
    val blastRadiusM: Float,
    val color: Color,
    val glowColor: Color,
    val descriptionTh: String
) {
    APFSDS(
        id = "ammo_apfsds",
        nameTh = "กระสุนเจาะเกราะ APFSDS",
        nameEn = "Armor-Piercing Fin-Stabilized",
        speedMps = 95f,
        penetrationMm = 380f,
        blastRadiusM = 0.6f,
        color = Color(0xFFFBBF24),
        glowColor = Color(0xFFFEF08A),
        descriptionTh = "กระสุนแกนทังสเตนทะลวงเกราะหนาพิเศษ เจาะทะลุบล็อกเป้าหมายได้หลายชั้น"
    ),
    HE_EXPLOSIVE(
        id = "ammo_he",
        nameTh = "กระสุนระเบิดแรงสูง High Explosive (HE)",
        nameEn = "High-Explosive Anti-Fortification",
        speedMps = 60f,
        penetrationMm = 120f,
        blastRadiusM = 4.2f,
        color = Color(0xFFEF4444),
        glowColor = Color(0xFFFCA5A5),
        descriptionTh = "ระเบิดกระจายแรงอัดวงกว้าง ทำลายกำแพง หลุมหลบภัย และกลุ่มสิ่งกีดขวางในพริบตา"
    ),
    INCENDIARY_PHOSPHORUS(
        id = "ammo_incendiary",
        nameTh = "กระสุนเพลิงฟอสฟอรัสขาว (Incendiary)",
        nameEn = "White Phosphorus Incendiary",
        speedMps = 65f,
        penetrationMm = 160f,
        blastRadiusM = 2.8f,
        color = Color(0xFFF97316),
        glowColor = Color(0xFFFED7AA),
        descriptionTh = "สร้างสะเก็ดไฟลุกท่วมเผาไหม้เกราะอย่างต่อเนื่อง พร้อมเอฟเฟกต์ประกายไฟสว่างไสว"
    ),
    GUIDED_ROCKET(
        id = "ammo_rocket",
        nameTh = "จรวดนำวิถี Micro Guided Rocket",
        nameEn = "Laser-Guided Micro Rocket",
        speedMps = 50f,
        penetrationMm = 240f,
        blastRadiusM = 3.2f,
        color = Color(0xFF38BDF8),
        glowColor = Color(0xFFBAE6FD),
        descriptionTh = "จรวดขับเคลื่อนด้วยไอพ่น มีหางเสือนำวิถีพุ่งติดตามเป้าหมายอย่างแม่นยำ"
    ),
    PLASMA_DISCHARGE(
        id = "ammo_plasma",
        nameTh = "กระสุนพลาสมาความร้อนสูง (Ion Core)",
        nameEn = "Superheated Plasma Sphere",
        speedMps = 80f,
        penetrationMm = 310f,
        blastRadiusM = 2.4f,
        color = Color(0xFF06B6D4),
        glowColor = Color(0xFFA5F3FC),
        descriptionTh = "ลูกบอลพลาสมาความร้อนสูง ละลายโครงสร้างเหล็กกล้าและแผ่นเกราะทันทีที่สัมผัส"
    )
}

data class MountedWeapon3D(
    val id: String,
    val type: WeaponType3D,
    val ammoType: AmmoType = type.defaultAmmo,
    val localOffsetX: Float = 0f,
    val localOffsetY: Float = 0f,
    val localOffsetZ: Float = 0f,
    val elevationDeg: Float = 0f,
    val currentAmmo: Int = 100,
    val maxAmmo: Int = 100,
    val cooldownRemainingSec: Float = 0f,
    val structuralStressPercent: Float = 0f, // 0 to 100%
    val isBarrelSnapped: Boolean = false,
    val snapReasonTh: String = ""
)

enum class MountSafetyStatus(val labelTh: String, val colorHex: Long) {
    OPTIMAL("สมดุลดีเยี่ยม (Optimal)", 0xFF10B981),
    WARNING("เสี่ยงแรงเค้นสูง (High Stress)", 0xFFF59E0B),
    DANGEROUS("อันตราย! เสี่ยงปืนหัก (Critical Risk)", 0xFFEF4444)
}

data class WeaponMountSafetyReport(
    val status: MountSafetyStatus,
    val requiredThicknessMm: Float,
    val currentThicknessMm: Float,
    val recoilStressPerShot: Float,
    val riskPercent: Int,
    val vehicleTipRisk: Boolean,
    val warningMessageTh: String
)

data class SteelPlate3D(
    val id: String,
    val name: String,
    val posX: Float, // Center relative to vehicle in meters (-3m to +3m)
    val posY: Float, // Height in meters (0m to 2.5m)
    val posZ: Float, // Depth in meters (-1.5m to +1.5m)
    val width: Float, // Length along X in meters (0.2m to 4.0m)
    val height: Float, // Height along Y in meters (0.2m to 3.0m)
    val thickness: Float, // Plate thickness in meters (0.02m to 0.25m)
    val rotX: Float = 0f, // Rotation around X in degrees
    val rotY: Float = 0f, // Rotation around Y in degrees
    val rotZ: Float = 0f, // Rotation around Z (Slope angle) in degrees
    val material: PlateMaterial = PlateMaterial.HARDENED_ARMOR,
    val currentHp: Float = 500f,
    val maxHp: Float = 500f,
    val mountedWeapon: MountedWeapon3D? = null,
    val isSelected: Boolean = false
) {
    val volumeM3: Float get() = width * height * thickness
    val massKg: Float get() = volumeM3 * material.densityKgPerM3
    val baseCost: Int get() = (volumeM3 * material.costPerM3 * 10).toInt().coerceAtLeast(80)
    val effectiveArmorMm: Float get() {
        val rad = Math.toRadians(rotZ.toDouble().coerceIn(-75.0, 75.0))
        val slopeFactor = 1.0 / kotlin.math.cos(rad).coerceAtLeast(0.2)
        return (thickness * 1000f * material.hardnessMultiplier * slopeFactor.toFloat())
    }

    fun evaluateWeaponSafety(weapon: WeaponType3D, totalVehicleMassKg: Float = 5000f): WeaponMountSafetyReport {
        val reqMm = weapon.minMountThicknessM * 1000f
        val curMm = thickness * 1000f * material.hardnessMultiplier
        val thicknessRatio = curMm / reqMm

        // Tip-over check: weapon recoil torque vs vehicle inertia
        val isTipRisk = (weapon.recoilTorqueImpulse > 300f && totalVehicleMassKg < 4000f) ||
                (weapon.recoilForce > 600f && totalVehicleMassKg < 6000f)

        return when {
            thicknessRatio >= 1.0f && !isTipRisk -> {
                val stress = weapon.structuralStressPerShot * (1.0f / thicknessRatio).coerceIn(0.4f, 1.0f)
                WeaponMountSafetyReport(
                    status = MountSafetyStatus.OPTIMAL,
                    requiredThicknessMm = reqMm,
                    currentThicknessMm = curMm,
                    recoilStressPerShot = stress,
                    riskPercent = 5,
                    vehicleTipRisk = false,
                    warningMessageTh = "โครงสร้างหนาแน่นเพียงพอ รองรับแรงสะท้อนของ ${weapon.nameTh} ได้อย่างปลอดภัย"
                )
            }
            thicknessRatio >= 0.75f -> {
                val stress = weapon.structuralStressPerShot * 1.8f
                WeaponMountSafetyReport(
                    status = MountSafetyStatus.WARNING,
                    requiredThicknessMm = reqMm,
                    currentThicknessMm = curMm,
                    recoilStressPerShot = stress,
                    riskPercent = 40,
                    vehicleTipRisk = isTipRisk,
                    warningMessageTh = "แผ่นเกราะบางกว่าที่แนะนำ ($curMm mm < $reqMm mm) ถ้ายิงต่อเนื่องปืนอาจสะสมความเค้นจนเกิดรอยร้าว"
                )
            }
            else -> {
                val stress = weapon.structuralStressPerShot * 3.5f
                val risk = (100 - (thicknessRatio * 50)).toInt().coerceIn(75, 99)
                WeaponMountSafetyReport(
                    status = MountSafetyStatus.DANGEROUS,
                    requiredThicknessMm = reqMm,
                    currentThicknessMm = curMm,
                    recoilStressPerShot = stress,
                    riskPercent = risk,
                    vehicleTipRisk = isTipRisk,
                    warningMessageTh = "⚠️ อันตรายขั้นวิกฤต! แผ่นเกราะหนาเพียง ${curMm.toInt()}mm ไม่สามารถทนแรงถีบมหาศาล ${weapon.recoilForce.toInt()}N ได้ ปืนมีโอกาสหักสะบั้นและระเบิดย้อนกลับเมื่อยิง!"
                )
            }
        }
    }
}

enum class BallisticHitType(val labelTh: String, val colorHex: Long) {
    PENETRATED("🎯 เจาะทะลุเกราะสมบูรณ์ (Penetrated)", 0xFF10B981),
    RICOCHET("⚡ กระสุนแฉลบมุมเอียง (Ricochet)", 0xFF38BDF8),
    NON_PENETRATION("🛡️ เกราะหนาเกินไป กระสุนเด้งแตก (Non-Pen)", 0xFFF59E0B),
    OVERMATCH_CRUSH("💥 กระสุนลูกใหญ่บดขยี้เกราะ (3x Overmatch)", 0xFFEF4444),
    SPALL_FRAGMENT("💥 เกิดสะเก็ดเกราะแตกกระจายภายใน (Spalling)", 0xFFEC4899)
}

data class BallisticHitReport(
    val hitType: BallisticHitType,
    val impactAngleDeg: Float,
    val nominalArmorMm: Float,
    val effectiveArmorMm: Float,
    val projectilePenetrationMm: Float,
    val damageDealt: Float,
    val spallDamage: Float = 0f,
    val feedbackTextTh: String
)

enum class PartCategory(val titleTh: String, val icon: String) {
    CORE("ห้องเครื่องยนต์", "cpu"),
    CHASSIS("โครงตัวถัง", "square"),
    WHEEL("ล้อ & สายพาน", "circle"),
    WEAPON("อาวุธ & ปืน", "crosshair"),
    BOOSTER("อุปกรณ์เสริม", "zap")
}

enum class PartType(
    val id: String,
    val nameTh: String,
    val nameEn: String,
    val category: PartCategory,
    val baseHp: Float,
    val weight: Float,
    val costGold: Int,
    val costScrap: Int,
    val color: Color,
    val descriptionTh: String
) {
    // Core Engine
    CORE_STANDARD(
        id = "core_std",
        nameTh = "ห้องควบคุม & เครื่องยนต์หลัก",
        nameEn = "Core Command Engine",
        category = PartCategory.CORE,
        baseHp = 250f,
        weight = 15f,
        costGold = 0,
        costScrap = 0,
        color = Color(0xFFF59E0B),
        descriptionTh = "หัวใจสำคัญของรถถัง หากส่วนนี้ถูกทำลายรถถังจะหยุดทำงานทันที!"
    ),
    CORE_HEAVY(
        id = "core_heavy",
        nameTh = "เครื่องยนต์ดีเซลหุ้มเกราะหนัก",
        nameEn = "Heavy Armored Core",
        category = PartCategory.CORE,
        baseHp = 450f,
        weight = 30f,
        costGold = 1200,
        costScrap = 30,
        color = Color(0xFFD97706),
        descriptionTh = "เครื่องยนต์พลังสูงและทนทานพิเศษ เหมาะสำหรับรถถังขนาดใหญ่"
    ),

    // Chassis
    CHASSIS_WOOD(
        id = "chassis_wood",
        nameTh = "บล็อกโครงไม้เบา",
        nameEn = "Light Wood Block",
        category = PartCategory.CHASSIS,
        baseHp = 60f,
        weight = 4f,
        costGold = 50,
        costScrap = 0,
        color = Color(0xFFB45309),
        descriptionTh = "โครงสร้างน้ำหนักเบามาก เหมาะสำหรับทำโครงสร้างยืดหยุ่น แต่หักง่าย"
    ),
    CHASSIS_STEEL(
        id = "chassis_steel",
        nameTh = "บล็อกโครงเหล็กกล้า",
        nameEn = "Reinforced Steel Block",
        category = PartCategory.CHASSIS,
        baseHp = 160f,
        weight = 10f,
        costGold = 150,
        costScrap = 5,
        color = Color(0xFF64748B),
        descriptionTh = "โครงสร้างมาตรฐาน แข็งแรงทนทานต่อแรงกระแทกและการระเบิด"
    ),
    CHASSIS_TITANIUM(
        id = "chassis_titanium",
        nameTh = "บล็อกเกราะไททาเนียมคอมโพสิต",
        nameEn = "Titanium Armor Block",
        category = PartCategory.CHASSIS,
        baseHp = 320f,
        weight = 18f,
        costGold = 450,
        costScrap = 18,
        color = Color(0xFF334155),
        descriptionTh = "เกราะหนาพิเศษ ทนทานสูงสุด รับแรงกระแทกได้มหาศาล"
    ),

    // Wheels & Propulsion
    WHEEL_SMALL(
        id = "wheel_small",
        nameTh = "ล้อยางความเร็วสูง",
        nameEn = "Small Speed Tire",
        category = PartCategory.WHEEL,
        baseHp = 90f,
        weight = 5f,
        costGold = 100,
        costScrap = 2,
        color = Color(0xFF1E293B),
        descriptionTh = "ล้อยางคล่องตัวสูง ปีนป่ายเนินได้เร็ว"
    ),
    WHEEL_HEAVY(
        id = "wheel_heavy",
        nameTh = "ล้อออฟโรดเหล็กยักษ์",
        nameEn = "Heavy Off-Road Wheel",
        category = PartCategory.WHEEL,
        baseHp = 180f,
        weight = 12f,
        costGold = 250,
        costScrap = 8,
        color = Color(0xFF0F172A),
        descriptionTh = "ล้อขนาดใหญ่ มีแรงฉุดและเกาะถนนสูง ข้ามหลุมระเบิดได้ดี"
    ),
    TREAD_TRACK(
        id = "tread_track",
        nameTh = "สายพานตีนตะขาบ",
        nameEn = "Armored Tank Tread",
        category = PartCategory.WHEEL,
        baseHp = 260f,
        weight = 20f,
        costGold = 600,
        costScrap = 20,
        color = Color(0xFF374151),
        descriptionTh = "สายพานทหาร กระจายน้ำหนักยอดเยี่ยม ปีนเขาชันและลุยทุกอุปสรรค"
    ),

    // Weapons
    CANNON_LIGHT(
        id = "cannon_light",
        nameTh = "ปืนใหญ่จู่โจม 75mm",
        nameEn = "75mm Rapid Cannon",
        category = PartCategory.WEAPON,
        baseHp = 120f,
        weight = 12f,
        costGold = 350,
        costScrap = 10,
        color = Color(0xFF10B981),
        descriptionTh = "ปืนใหญ่ยิงเร็ว ยิงกระสุนทำลายสิ่งกีดขวางและรถถังศัตรู"
    ),
    CANNON_HEAVY(
        id = "cannon_heavy",
        nameTh = "ปืนใหญ่ทำลายล้าง 120mm",
        nameEn = "120mm Heavy Cannon",
        category = PartCategory.WEAPON,
        baseHp = 220f,
        weight = 25f,
        costGold = 850,
        costScrap = 25,
        color = Color(0xFF059669),
        descriptionTh = "ปืนใหญ่ลำกล้องโต มีแรงสะท้อนถอยหลัง (Recoil) สูง พลังทำลายล้างรุนแรง"
    ),
    ROCKET_POD(
        id = "rocket_pod",
        nameTh = "แท่นยิงจรวดมิสไซล์",
        nameEn = "Missile Rocket Pod",
        category = PartCategory.WEAPON,
        baseHp = 140f,
        weight = 16f,
        costGold = 1100,
        costScrap = 35,
        color = Color(0xFFEF4444),
        descriptionTh = "ยิงจรวดวิถีโค้งพุ่งถล่มเป้าหมายระยะไกลเป็นกลุ่ม"
    ),
    LASER_DRILL(
        id = "laser_drill",
        nameTh = "สว่านเจาะหุ้มเกราะหน้า",
        nameEn = "Front Impact Drill",
        category = PartCategory.WEAPON,
        baseHp = 300f,
        weight = 15f,
        costGold = 500,
        costScrap = 15,
        color = Color(0xFF8B5CF6),
        descriptionTh = "บดขยี้กำแพงและรถถังศัตรูเมื่อพุ่งชนด้านหน้า"
    ),

    // Boosters & Modules
    BOOSTER_NITRO(
        id = "booster_nitro",
        nameTh = "ไอพ่นไนโตรบูสเตอร์",
        nameEn = "Rocket Nitro Thruster",
        category = PartCategory.BOOSTER,
        baseHp = 110f,
        weight = 8f,
        costGold = 400,
        costScrap = 12,
        color = Color(0xFF06B6D4),
        descriptionTh = "กดเร่งความเร็วพุ่งทะยานข้ามหุบเหวหรือปีนเนินชันพิเศษ!"
    ),
    SHIELD_GEN(
        id = "shield_gen",
        nameTh = "เครื่องสร้างสนามพลังบาเรีย",
        nameEn = "Kinetic Barrier Gen",
        category = PartCategory.BOOSTER,
        baseHp = 180f,
        weight = 14f,
        costGold = 950,
        costScrap = 28,
        color = Color(0xFF38BDF8),
        descriptionTh = "เปิดบาเรียป้องกันความเสียหายและสะท้อนกระสุนชั่วขณะ"
    ),
    SPIKE_ARMOR(
        id = "spike_armor",
        nameTh = "เกราะหนามกันกระแทก",
        nameEn = "Heavy Battering Spike",
        category = PartCategory.BOOSTER,
        baseHp = 200f,
        weight = 10f,
        costGold = 250,
        costScrap = 6,
        color = Color(0xFF94A3B8),
        descriptionTh = "ป้องกันแรงกระแทกจากการชนและกระแทกเป้าหมายให้กระเด็น"
    )
}

data class TankBlock(
    val id: String,
    val partType: PartType,
    val gridX: Int, // e.g. -4 to +4 from center (0 is center)
    val gridY: Int, // e.g. -3 to +3 (0 is ground level)
    val currentHp: Float = partType.baseHp,
    val maxHp: Float = partType.baseHp,
    val rotationDeg: Float = 0f,
    val isBroken: Boolean = false
)

data class TankBlueprint(
    val id: String,
    val name: String,
    val blocks: List<TankBlock>,
    val createdTimestamp: Long = System.currentTimeMillis(),
    val isDefault: Boolean = false
)

data class StageLevel(
    val id: Int,
    val titleTh: String,
    val subtitleTh: String,
    val terrainType: String, // "HILLS", "GAP_BRIDGE", "BARRICADE", "FORTRESS", "SANDBOX"
    val lengthMeters: Float,
    val rewardGold: Int,
    val rewardScrap: Int,
    val rewardMedals: Int,
    val descriptionTh: String,
    val dangerLevel: String, // "LOW", "MEDIUM", "HIGH", "EXTREME"
    val hasBoss: Boolean = false
)

data class Projectile(
    val id: Long,
    val x: Float,
    val y: Float,
    val vx: Float,
    val vy: Float,
    val damage: Float,
    val radius: Float,
    val isRocket: Boolean = false,
    val isPlayer: Boolean = true,
    val lifetimeSec: Float = 4.0f,
    val caliberMm: Float = 120f,
    val penetrationMm: Float = 300f,
    val ammoType: AmmoType = AmmoType.APFSDS,
    val isRicocheted: Boolean = false
)

data class LiveBallisticsTelemetry(
    val lastShotTypeTh: String = "120mm APFSDS",
    val lastPenetrationStatus: BallisticHitType = BallisticHitType.PENETRATED,
    val lastImpactAngleDeg: Float = 0f,
    val lastEffectiveArmorMm: Float = 0f,
    val lastDamageDealt: Float = 0f,
    val lastRecoilForceN: Float = 0f,
    val barrelStressPercent: Float = 0f,
    val vehicleTipTorqueNm: Float = 0f,
    val activeWeaponSafetyStatus: MountSafetyStatus = MountSafetyStatus.OPTIMAL,
    val isGunSnapped: Boolean = false,
    val snapReasonTh: String = ""
)

data class Particle(
    val id: Long,
    val x: Float,
    val y: Float,
    val vx: Float,
    val vy: Float,
    val color: Color,
    val size: Float,
    val alpha: Float = 1.0f,
    val lifeRemaining: Float = 1.0f,
    val decayRate: Float = 1.8f
)

data class FloatingCombatText(
    val id: Long,
    val text: String,
    val x: Float,
    val y: Float,
    val color: Color,
    val vy: Float = -40f,
    val alpha: Float = 1f
)

data class Obstacle(
    val id: Long,
    val x: Float,
    val y: Float,
    val width: Float,
    val height: Float,
    val type: String, // "EXPLOSIVE_BARREL", "MINE", "WOOD_WALL", "CONCRETE_WALL", "TANK_TRAP_HEDGEHOG", "TARGET_DUMMY_STATIC", "TARGET_DUMMY_HEAVY", "TARGET_DUMMY_BULLSEYE", "TARGET_DUMMY_MOVING", "TARGET_DUMMY_SUPER", "STEEL_BUNKER", "ENEMY_TANK", "BOSS_TANK"
    val hp: Float,
    val maxHp: Float,
    val damageOnTouch: Float = 0f,
    val isDestroyed: Boolean = false,
    val scoreReward: Int = 100,
    val enemyAttackCooldown: Float = 0f,
    val armorThicknessMm: Float = 50f,
    val armorAngleDeg: Float = 0f,
    val dummyDistanceLabel: String = "",
    val moveSpeed: Float = 0f,
    val moveRangeMinX: Float = 0f,
    val moveRangeMaxX: Float = 0f,
    val moveDir: Float = 1f
)

data class TestRangeBenchmarkStats(
    val totalShotsFired: Int = 0,
    val totalHitsLanded: Int = 0,
    val totalDamageToDummies: Float = 0f,
    val dummiesDestroyedCount: Int = 0,
    val penetrationsCount: Int = 0,
    val ricochetsCount: Int = 0,
    val nonPensCount: Int = 0,
    val topSpeedKmh: Float = 0f,
    val accel0To50TimerSec: Float? = null,
    val isAccelTimerRunning: Boolean = false,
    val currentAccelElapsedSec: Float = 0f,
    val targetedDummyName: String? = null,
    val targetedDummyDistanceM: Float? = null,
    val suggestedElevationDeg: Float = 0f
)

data class BrokenVehicleModule(
    val id: String,
    val blocks: List<TankBlock>,
    val posX: Float,
    val posY: Float,
    val vx: Float,
    val vy: Float,
    val angle: Float,
    val angularVelocity: Float,
    val hasCore: Boolean,
    val hasWheels: Boolean,
    val totalHp: Float,
    val maxHp: Float
)

enum class TankWeightClass(
    val titleTh: String,
    val titleEn: String,
    val minMassKg: Float,
    val maxMassKg: Float,
    val badgeColorHex: Long,
    val descriptionTh: String,
    val mobilityModifier: Float,
    val baseFuelBurnMultiplier: Float
) {
    ULTRA_LIGHT(
        titleTh = "⚡ รถถังลาดตระเวนเบาพิเศษ (Ultra-Light)",
        titleEn = "Ultra-Light Recon",
        minMassKg = 0f,
        maxMassKg = 6000f,
        badgeColorHex = 0xFF38BDF8,
        descriptionTh = "น้ำหนักเบามาก คล่องตัวสูง ปีนเขาสบาย อัตรากินน้ำมันต่ำสุด แต่เกราะบาง",
        mobilityModifier = 1.35f,
        baseFuelBurnMultiplier = 0.65f
    ),
    LIGHT(
        titleTh = "🏎️ รถถังเบาจู่โจมเร็ว (Light Cavalry)",
        titleEn = "Light Fast Tank",
        minMassKg = 6000f,
        maxMassKg = 15000f,
        badgeColorHex = 0xFF10B981,
        descriptionTh = "อัตราเร่งดีเยี่ยม ความเร็วสูง คล่องตัวในทุกสมรภูมิ สิ้นเปลืองน้ำมันปานกลาง",
        mobilityModifier = 1.15f,
        baseFuelBurnMultiplier = 0.85f
    ),
    MEDIUM(
        titleTh = "🛡️ รถถังหลักมาตรฐาน (Main Battle Tank)",
        titleEn = "Medium MBT",
        minMassKg = 15000f,
        maxMassKg = 35000f,
        badgeColorHex = 0xFFF59E0B,
        descriptionTh = "สมดุลระหว่างพลังเกราะ อำนาจการยิง ความเร็ว และอัตรากินน้ำมันที่คุ้มค่า",
        mobilityModifier = 1.0f,
        baseFuelBurnMultiplier = 1.0f
    ),
    HEAVY(
        titleTh = "🏰 รถถังหนักเกราะป้อมปราการ (Heavy Armor)",
        titleEn = "Heavy Breakthrough",
        minMassKg = 35000f,
        maxMassKg = 60000f,
        badgeColorHex = 0xFFEA580C,
        descriptionTh = "เกราะหนาพิเศษ ทนทานสูง อัตราเร่งหน่วง กินน้ำมันมาก ต้องใช้แรงบิดสูงในการปีนเขา",
        mobilityModifier = 0.78f,
        baseFuelBurnMultiplier = 1.55f
    ),
    SUPER_HEAVY(
        titleTh = "🗿 มหาป้อมปราการจักรกล (Super-Heavy Behemoth)",
        titleEn = "Super-Heavy Behemoth",
        minMassKg = 60000f,
        maxMassKg = Float.MAX_VALUE,
        badgeColorHex = 0xFFEF4444,
        descriptionTh = "น้ำหนักมหาศาล เกราะทมิฬ อัตราเร่งต่ำมาก สูบน้ำมันมหาศาล ปีนทางชันลำบาก แต่บดขยี้ทุกสิ่ง",
        mobilityModifier = 0.58f,
        baseFuelBurnMultiplier = 2.4f
    )
}

data class TankWeightMobilityReport(
    val totalMassKg: Float,
    val totalTons: Float,
    val weightClass: TankWeightClass,
    // Weight Breakdown
    val chassisHullMassKg: Float,
    val armorPlatesMassKg: Float,
    val enginePowertrainMassKg: Float,
    val weaponsAmmoMassKg: Float,
    val wheelsSuspensionMassKg: Float,
    // Engine & Mobility Specs
    val totalEngineHorsepower: Float,
    val powerToWeightHpPerTon: Float,
    val estimatedTopSpeedKmh: Float,
    val estimated0To50KmhSec: Float,
    val maxClimbGradeDeg: Float,
    val brakingDistance50To0M: Float,
    // Fuel Economy Specs
    val tankFuelCapacityLiters: Float,
    val baseBurnRateLPer100Km: Float,
    val estimatedRangeKm: Float,
    val fuelEfficiencyRatingTh: String
)

data class RealTimeMobilityTelemetry(
    val totalMassKg: Float = 15000f,
    val totalTons: Float = 15f,
    val weightClass: TankWeightClass = TankWeightClass.MEDIUM,
    val currentSpeedKmh: Float = 0f,
    val currentFuelLiters: Float = 120f,
    val maxFuelLiters: Float = 120f,
    val fuelPercent: Float = 100f,
    val currentFuelBurnLPerMin: Float = 1.2f,
    val fuelBurnStateReasonTh: String = "เดินเครื่องปกติ",
    val suspensionCompressionPercent: Float = 25f,
    val inclineAngleDeg: Float = 0f,
    val inclineGravityResistanceN: Float = 0f,
    val isFuelDepleted: Boolean = false,
    val powerToWeightRatio: Float = 25f,
    val estimatedRemainingKm: Float = 80f
)

fun calculateTankWeightMobility(
    blocks: List<TankBlock>,
    steelPlates3D: List<SteelPlate3D>
): TankWeightMobilityReport {
    // 1. Calculate Component Masses
    var engineMass = 0f
    var engineHp = 450f // Baseline engine
    var fuelCapacity = 80f

    var chassisMass = 1200f // Baseline steel frame
    var wheelsMass = 0f
    var weaponsMass = 0f

    blocks.forEach { b ->
        val wKg = b.partType.weight * 100f // 1 block weight unit = 100 kg
        when (b.partType.category) {
            PartCategory.CORE -> {
                engineMass += wKg
                if (b.partType == PartType.CORE_HEAVY) {
                    engineHp += 1200f
                    fuelCapacity += 80f
                } else {
                    engineHp += 650f
                    fuelCapacity += 40f
                }
            }
            PartCategory.CHASSIS -> {
                chassisMass += wKg
            }
            PartCategory.WHEEL -> {
                wheelsMass += wKg
            }
            PartCategory.WEAPON -> {
                weaponsMass += wKg
            }
            PartCategory.BOOSTER -> {
                engineMass += wKg * 0.5f
                weaponsMass += wKg * 0.5f
                engineHp += 150f
            }
        }
    }

    // 2. 3D Steel Plates Mass
    var armorPlatesMass = 0f
    steelPlates3D.forEach { plate ->
        armorPlatesMass += plate.massKg
        plate.mountedWeapon?.let { mw ->
            weaponsMass += when (mw.type) {
                WeaponType3D.CANNON_120MM -> 2400f
                WeaponType3D.MORTAR_155MM -> 3800f
                WeaponType3D.MISSILE_POD_QUAD -> 1200f
                WeaponType3D.AUTOCANNON_20MM -> 800f
                WeaponType3D.RAILGUN_PLASMA -> 2800f
                WeaponType3D.FLAK_SCATTER -> 1600f
            }
        }
    }

    val totalMassKg = (chassisMass + armorPlatesMass + engineMass + weaponsMass + wheelsMass).coerceAtLeast(2000f)
    val totalTons = totalMassKg / 1000f

    // 3. Determine Weight Class
    val weightClass = when {
        totalMassKg < TankWeightClass.ULTRA_LIGHT.maxMassKg -> TankWeightClass.ULTRA_LIGHT
        totalMassKg < TankWeightClass.LIGHT.maxMassKg -> TankWeightClass.LIGHT
        totalMassKg < TankWeightClass.MEDIUM.maxMassKg -> TankWeightClass.MEDIUM
        totalMassKg < TankWeightClass.HEAVY.maxMassKg -> TankWeightClass.HEAVY
        else -> TankWeightClass.SUPER_HEAVY
    }

    // 4. Power-to-weight & Mobility Dynamics (Unconstrained Physics & Limitless Sandbox)
    val pToW = (engineHp / totalTons).coerceAtLeast(1f)
    val topSpeedKmh = (22f + pToW * 1.45f * weightClass.mobilityModifier).coerceAtLeast(10f)
    val accel0To50Sec = (75f / (pToW * weightClass.mobilityModifier)).coerceAtLeast(0.5f)
    val climbGradeDeg = (12f + (pToW * 0.85f) * weightClass.mobilityModifier).coerceIn(10f, 85f)
    val brakingDistM = (totalTons * 0.35f + 4f).coerceAtLeast(2f)

    // 5. Fuel Economy & Range
    val burnRateLPer100Km = (25f + totalTons * 2.85f) * weightClass.baseFuelBurnMultiplier
    val rangeKm = ((fuelCapacity / burnRateLPer100Km) * 100f).coerceAtLeast(10f)

    val fuelRating = when {
        burnRateLPer100Km < 45f -> "🟢 ประหยัดเยี่ยม (Eco-Efficient)"
        burnRateLPer100Km < 90f -> "🟡 ปานกลาง (Standard Consumption)"
        burnRateLPer100Km < 160f -> "🟠 กินน้ำมันสูง (High Heavy Burn)"
        else -> "🔴 สูบน้ำมันมหาศาล (Extreme Fuel Hog)"
    }

    return TankWeightMobilityReport(
        totalMassKg = totalMassKg,
        totalTons = totalTons,
        weightClass = weightClass,
        chassisHullMassKg = chassisMass,
        armorPlatesMassKg = armorPlatesMass,
        enginePowertrainMassKg = engineMass,
        weaponsAmmoMassKg = weaponsMass,
        wheelsSuspensionMassKg = wheelsMass,
        totalEngineHorsepower = engineHp,
        powerToWeightHpPerTon = pToW,
        estimatedTopSpeedKmh = topSpeedKmh,
        estimated0To50KmhSec = accel0To50Sec,
        maxClimbGradeDeg = climbGradeDeg,
        brakingDistance50To0M = brakingDistM,
        tankFuelCapacityLiters = fuelCapacity,
        baseBurnRateLPer100Km = burnRateLPer100Km,
        estimatedRangeKm = rangeKm,
        fuelEfficiencyRatingTh = fuelRating
    )
}

enum class RankTier(
    val titleTh: String,
    val titleEn: String,
    val minRp: Int,
    val maxRp: Int,
    val badgeIcon: String,
    val colorHex: Long,
    val tierMultiplier: Float
) {
    RECRUIT("พลทหารใหม่ (Recruit)", "Recruit", 0, 299, "shield", 0xFF94A3B8, 1.0f),
    BRONZE("บรอนซ์ (Bronze Commander)", "Bronze", 300, 799, "military_tech", 0xFFCD7F32, 1.2f),
    SILVER("ซิลเวอร์ (Silver Ace)", "Silver", 800, 1499, "military_tech", 0xFFC0C0C0, 1.5f),
    GOLD("โกลด์ (Gold Tactician)", "Gold", 1500, 2499, "emoji_events", 0xFFF59E0B, 1.8f),
    PLATINUM("แพลตตินัม (Platinum Vanguard)", "Platinum", 2500, 3999, "stars", 0xFF06B6D4, 2.2f),
    DIAMOND("ไดมอนด์ (Diamond Juggernaut)", "Diamond", 4000, 5999, "diamond", 0xFF38BDF8, 2.8f),
    MASTER("มาสเตอร์ (Master Strategist)", "Master", 6000, 8499, "workspace_premium", 0xFFA855F7, 3.5f),
    LEGEND("มหาผู้บัญชาการตำนาน (Legend Grandmaster)", "Legend", 8500, Int.MAX_VALUE, "auto_awesome", 0xFFEF4444, 4.5f)
}

data class RankedCommanderOpponent(
    val id: String,
    val name: String,
    val tankModelName: String,
    val rankTier: RankTier,
    val rp: Int,
    val winRatePercent: Int,
    val tankWeightTons: Float,
    val mainWeaponName: String,
    val difficultyTh: String,
    val isOnlineBotSimulated: Boolean = true
)


