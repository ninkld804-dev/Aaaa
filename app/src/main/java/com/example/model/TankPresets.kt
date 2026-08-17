package com.example.model

object TankPresets {

    val DEFAULT_SCOUT_ROVER = TankBlueprint(
        id = "preset_scout",
        name = "Scout Rover (รถลาดตระเวนเร็ว)",
        blocks = listOf(
            // Core
            TankBlock("b_core", PartType.CORE_STANDARD, 0, 0),
            // Chassis
            TankBlock("b_ch1", PartType.CHASSIS_STEEL, -1, 0),
            TankBlock("b_ch2", PartType.CHASSIS_STEEL, 1, 0),
            TankBlock("b_ch3", PartType.CHASSIS_WOOD, 2, 0),
            // Wheels
            TankBlock("b_wh1", PartType.WHEEL_SMALL, -1, -1),
            TankBlock("b_wh2", PartType.WHEEL_SMALL, 1, -1),
            // Weapons & modules
            TankBlock("b_wep", PartType.CANNON_LIGHT, 1, 1),
            TankBlock("b_bst", PartType.BOOSTER_NITRO, -1, 1)
        ),
        isDefault = true
    )

    val DEFAULT_RHINO_BREAKER = TankBlueprint(
        id = "preset_rhino",
        name = "Rhino Breaker (แรดเกราะเหล็ก)",
        blocks = listOf(
            // Core
            TankBlock("r_core", PartType.CORE_STANDARD, 0, 0),
            // Chassis
            TankBlock("r_c_left", PartType.CHASSIS_STEEL, -1, 0),
            TankBlock("r_c_farleft", PartType.CHASSIS_STEEL, -2, 0),
            TankBlock("r_c_right", PartType.CHASSIS_STEEL, 1, 0),
            TankBlock("r_c_front", PartType.CHASSIS_TITANIUM, 2, 0),
            // Wheels
            TankBlock("r_w1", PartType.WHEEL_HEAVY, -2, -1),
            TankBlock("r_w2", PartType.WHEEL_HEAVY, 0, -1),
            TankBlock("r_w3", PartType.WHEEL_HEAVY, 2, -1),
            // Weapons
            TankBlock("r_spk", PartType.SPIKE_ARMOR, 3, 0),
            TankBlock("r_can", PartType.CANNON_HEAVY, 0, 1)
        ),
        isDefault = true
    )

    val DEFAULT_ROCKET_CRAWLER = TankBlueprint(
        id = "preset_rocket",
        name = "Rocket Juggernaut (รถถังติดจรวด)",
        blocks = listOf(
            // Core
            TankBlock("rk_core", PartType.CORE_HEAVY, 0, 0),
            // Chassis
            TankBlock("rk_c1", PartType.CHASSIS_TITANIUM, -1, 0),
            TankBlock("rk_c2", PartType.CHASSIS_TITANIUM, -2, 0),
            TankBlock("rk_c3", PartType.CHASSIS_TITANIUM, 1, 0),
            TankBlock("rk_c4", PartType.CHASSIS_TITANIUM, 2, 0),
            // Wheels / Treads
            TankBlock("rk_tr1", PartType.TREAD_TRACK, -2, -1),
            TankBlock("rk_tr2", PartType.TREAD_TRACK, 0, -1),
            TankBlock("rk_tr3", PartType.TREAD_TRACK, 2, -1),
            // Weapons
            TankBlock("rk_rkt", PartType.ROCKET_POD, -1, 1),
            TankBlock("rk_can", PartType.CANNON_LIGHT, 1, 1),
            TankBlock("rk_shd", PartType.SHIELD_GEN, 0, 1)
        ),
        isDefault = true
    )

    val ALL_PRESETS = listOf(
        DEFAULT_SCOUT_ROVER,
        DEFAULT_RHINO_BREAKER,
        DEFAULT_ROCKET_CRAWLER
    )

    val STAGE_FIRING_RANGE = StageLevel(
        id = 0,
        titleTh = "🎯 สนามจำลองสมรภูมิ & ซ้อมยิง (Firing Range & Testing Grounds)",
        subtitleTh = "Proving Grounds with Target Dummies",
        terrainType = "TESTING_GROUND",
        lengthMeters = 600f,
        rewardGold = 300,
        rewardScrap = 15,
        rewardMedals = 2,
        descriptionTh = "สนามทดสอบสมรรถนะครบวงจร มีทั้งเนินลูกระนาด กำแพงคอนกรีต ขวากหนามเหล็ก และหุ่นจำลองเป้ายิง (Target Dummy) หลายระยะ พร้อมระบบปรับมุมเล็งปืนและวัดระยะเลเซอร์",
        dangerLevel = "SAFE"
    )

    val STAGES = listOf(
        STAGE_FIRING_RANGE,
        StageLevel(
            id = 1,
            titleTh = "Sector 1: เนินเขาทดสอบโครงสร้าง",
            subtitleTh = "Hill Climb & Stress Test",
            terrainType = "HILLS",
            lengthMeters = 250f,
            rewardGold = 250,
            rewardScrap = 10,
            rewardMedals = 1,
            descriptionTh = "เส้นทางเนินเขาสูงชันและหลุมระเบิด ระวังโครงสร้างรับน้ำหนักไม่ไหวจนรถถังหักครึ่งกลางทาง!",
            dangerLevel = "LOW"
        ),
        StageLevel(
            id = 2,
            titleTh = "Sector 2: สะพานพัง & ดงทุ่นระเบิด",
            subtitleTh = "Rickety Bridge & Minefield",
            terrainType = "GAP_BRIDGE",
            lengthMeters = 350f,
            rewardGold = 450,
            rewardScrap = 20,
            rewardMedals = 2,
            descriptionTh = "สะพานแคบข้ามหุบเหวและทุ่นระเบิด หากแรงระเบิดทำให้ล้อหลุด ยังต้องเร่งเครื่องลากตัวถังให้ถึงเส้นชัย!",
            dangerLevel = "MEDIUM"
        ),
        StageLevel(
            id = 3,
            titleTh = "Sector 3: บุกป้อมปราการข้าศึก",
            subtitleTh = "Outpost Siege & Barricades",
            terrainType = "BARRICADE",
            lengthMeters = 480f,
            rewardGold = 800,
            rewardScrap = 35,
            rewardMedals = 3,
            descriptionTh = "ฝ่าแนวกระสอบทราย กำแพงไม้ และบังเกอร์ปืนใหญ่ ใช้ปืนใหญ่ยิงเปิดทางและใช้เกราะหนามพุ่งชน",
            dangerLevel = "HIGH"
        ),
        StageLevel(
            id = 4,
            titleTh = "Sector 4: กองพลรถถังลาดตระเวน",
            subtitleTh = "Armored Convoy Ambush",
            terrainType = "FORTRESS",
            lengthMeters = 600f,
            rewardGold = 1300,
            rewardScrap = 50,
            rewardMedals = 5,
            descriptionTh = "ปะทะรถถังลาดตระเวนของข้าศึกที่ยิงตอบโต้ตลอดทาง ติดตั้งเกราะไททาเนียมและบาเรียเพื่อความอยู่รอด",
            dangerLevel = "EXTREME"
        ),
        StageLevel(
            id = 5,
            titleTh = "Sector 5 [BOSS]: ไอร์ออน โคโลสซัส",
            subtitleTh = "Final Boss: Mega Titan Tank",
            terrainType = "FORTRESS",
            lengthMeters = 750f,
            rewardGold = 2500,
            rewardScrap = 100,
            rewardMedals = 10,
            descriptionTh = "สุดยอดบอสรถถังยักษ์ 3 ป้อมปืนใหญ่ ทำลายชิ้นส่วนบอสทีละส่วนเพื่อคว้าชัยชนะสูงสุด!",
            dangerLevel = "EXTREME",
            hasBoss = true
        ),
        StageLevel(
            id = 99,
            titleTh = "สนามทดสอบอิสระ (Sandbox)",
            subtitleTh = "Infinite Proving Grounds",
            terrainType = "SANDBOX",
            lengthMeters = 2000f,
            rewardGold = 500,
            rewardScrap = 25,
            rewardMedals = 2,
            descriptionTh = "สนามทดสอบขับไร้ขีดจำกัด ปรับแต่งรถถังแล้วมาทดสอบความทนทาน แรงชน และความเร็วได้ไม่จำกัด",
            dangerLevel = "LOW"
        )
    )

    val DEFAULT_3D_STEEL_PLATES = listOf(
        SteelPlate3D(
            id = "plate_glacis",
            name = "แผ่นเกราะลาดเอียงหน้า (Front Glacis)",
            posX = 0.65f,
            posY = 0.95f,
            posZ = 0.0f,
            width = 1.4f,
            height = 0.8f,
            thickness = 0.08f,
            rotX = 0f,
            rotY = 0f,
            rotZ = 45f,
            material = PlateMaterial.HARDENED_ARMOR,
            mountedWeapon = MountedWeapon3D(
                id = "gun_main",
                type = WeaponType3D.CANNON_120MM,
                ammoType = AmmoType.APFSDS
            )
        ),
        SteelPlate3D(
            id = "plate_roof",
            name = "แผ่นเกราะหลังคาป้อมปืน (Turret Roof)",
            posX = -0.1f,
            posY = 1.25f,
            posZ = 0.0f,
            width = 1.3f,
            height = 0.7f,
            thickness = 0.05f,
            rotX = 0f,
            rotY = 0f,
            rotZ = 0f,
            material = PlateMaterial.TITANIUM_COMPOSITE,
            mountedWeapon = MountedWeapon3D(
                id = "gun_missile",
                type = WeaponType3D.MISSILE_POD_QUAD,
                ammoType = AmmoType.GUIDED_ROCKET
            )
        ),
        SteelPlate3D(
            id = "plate_skirt_l",
            name = "แผ่นเกราะข้างซ้าย (Left Slat Skirt)",
            posX = 0.0f,
            posY = 0.55f,
            posZ = 0.82f,
            width = 2.4f,
            height = 0.45f,
            thickness = 0.035f,
            rotX = 0f,
            rotY = 0f,
            rotZ = 0f,
            material = PlateMaterial.SPACED_MESH,
            mountedWeapon = MountedWeapon3D(
                id = "gun_vulcan",
                type = WeaponType3D.AUTOCANNON_20MM,
                ammoType = AmmoType.APFSDS
            )
        ),
        SteelPlate3D(
            id = "plate_skirt_r",
            name = "แผ่นเกราะข้างขวา (Right Slat Skirt)",
            posX = 0.0f,
            posY = 0.55f,
            posZ = -0.82f,
            width = 2.4f,
            height = 0.45f,
            thickness = 0.035f,
            rotX = 0f,
            rotY = 0f,
            rotZ = 0f,
            material = PlateMaterial.SPACED_MESH
        ),
        SteelPlate3D(
            id = "plate_rear",
            name = "แผ่นเกราะท้ายเครื่องยนต์ (Rear Engine Plate)",
            posX = -1.15f,
            posY = 0.75f,
            posZ = 0.0f,
            width = 1.2f,
            height = 0.6f,
            thickness = 0.06f,
            rotX = 0f,
            rotY = 0f,
            rotZ = -15f,
            material = PlateMaterial.REACTIVE_CERAMIC
        )
    )
}
