package com.example.model

import com.example.data.local.entities.ArmyUnitEntity
import com.example.data.local.entities.BaseBuildingEntity
import com.example.data.local.entities.QuestEntity
import com.example.data.local.entities.ResearchTechEntity

data class Officer(
    val id: String,
    val nameTh: String,
    val titleTh: String,
    val bonusDescriptionTh: String,
    val unlockMedals: Long,
    val powerBonusMultiplier: Double,
    val incomeBonusMultiplier: Double,
    val airstrikeBonusMultiplier: Double
)

data class CampaignStage(
    val sector: Int,
    val stage: Int,
    val titleTh: String,
    val enemyNameTh: String,
    val enemyPower: Double,
    val rewardGold: Double,
    val rewardSupplies: Double,
    val rewardOil: Double,
    val rewardGems: Long,
    val rewardMedals: Long = 0,
    val isBoss: Boolean = false,
    val bossDescriptionTh: String = ""
)

data class TapFloatingText(
    val id: Long,
    val text: String,
    val xOffset: Float,
    val yOffset: Float,
    val isCrit: Boolean
)

object GameDefaults {

    val INITIAL_BUILDINGS = listOf(
        BaseBuildingEntity(
            id = "HQ",
            nameTh = "ศูนย์บัญชาการหลัก (HQ)",
            nameEn = "Headquarters",
            descriptionTh = "เพิ่มขีดจำกัดฐานทัพ ปลดล็อกสิ่งก่อสร้างและยุทโธปกรณ์ขั้นสูง",
            level = 1,
            maxLevel = 30,
            isUnlocked = true,
            baseCostGold = 100.0,
            baseCostSupplies = 50.0,
            baseCostOil = 0.0,
            productionType = "GOLD",
            baseOutputPerSec = 5.0,
            iconName = "shield"
        ),
        BaseBuildingEntity(
            id = "BARRACKS",
            nameTh = "ค่ายทหารราบ (Barracks)",
            nameEn = "Infantry Barracks",
            descriptionTh = "ฝึกฝนและเกณฑ์กำลังพลทหารราบ สไนเปอร์ และหน่วยรบพิเศษ",
            level = 1,
            maxLevel = 40,
            isUnlocked = true,
            baseCostGold = 150.0,
            baseCostSupplies = 80.0,
            baseCostOil = 0.0,
            productionType = "SUPPLIES",
            baseOutputPerSec = 4.0,
            iconName = "person"
        ),
        BaseBuildingEntity(
            id = "SUPPLY_DEPOT",
            nameTh = "คลังส่งกำลังบำรุง (Supply Depot)",
            nameEn = "Supply Logistics",
            descriptionTh = "ผลิตและลำเลียงเสบียงทางยุทธการสำหรับกองทัพ",
            level = 1,
            maxLevel = 50,
            isUnlocked = true,
            baseCostGold = 200.0,
            baseCostSupplies = 0.0,
            baseCostOil = 0.0,
            productionType = "SUPPLIES",
            baseOutputPerSec = 8.0,
            iconName = "inventory"
        ),
        BaseBuildingEntity(
            id = "OIL_REFINERY",
            nameTh = "โรงกลั่นน้ำมันยุทธการ (Oil Refinery)",
            nameEn = "Oil Refinery",
            descriptionTh = "ขุดเจาะและผลิตน้ำมันเชื้อเพลิงสำหรับยานเกราะและอากาศยาน",
            level = 0,
            maxLevel = 50,
            isUnlocked = false,
            baseCostGold = 500.0,
            baseCostSupplies = 250.0,
            baseCostOil = 0.0,
            productionType = "OIL",
            baseOutputPerSec = 5.0,
            iconName = "oil"
        ),
        BaseBuildingEntity(
            id = "TANK_FACTORY",
            nameTh = "โรงงานผลิตยานเกราะ (Tank Factory)",
            nameEn = "Armored Vehicle Factory",
            descriptionTh = "ประกอบรถเกราะลาดตระเวน รถถังประจัญบาน และปืนใหญ่จรวด",
            level = 0,
            maxLevel = 40,
            isUnlocked = false,
            baseCostGold = 1200.0,
            baseCostSupplies = 500.0,
            baseCostOil = 200.0,
            productionType = "POWER",
            baseOutputPerSec = 15.0,
            iconName = "tank"
        ),
        BaseBuildingEntity(
            id = "AIRFIELD",
            nameTh = "ลานบินและโรงเก็บอากาศยาน (Airbase)",
            nameEn = "Military Airbase",
            descriptionTh = "โรงเก็บโดรนรบ เฮลิคอปเตอร์โจมตี และเครื่องบินขับไล่ล่องหน",
            level = 0,
            maxLevel = 40,
            isUnlocked = false,
            baseCostGold = 3000.0,
            baseCostSupplies = 1000.0,
            baseCostOil = 600.0,
            productionType = "POWER",
            baseOutputPerSec = 30.0,
            iconName = "flight"
        ),
        BaseBuildingEntity(
            id = "RADAR_DISH",
            nameTh = "สถานีเรดาร์ตรวจการณ์ (Radar Station)",
            nameEn = "Radar Array",
            descriptionTh = "ตรวจจับเป้าหมาย เพิ่มความแม่นยำและการประสานงานการรบ",
            level = 0,
            maxLevel = 30,
            isUnlocked = false,
            baseCostGold = 2500.0,
            baseCostSupplies = 800.0,
            baseCostOil = 300.0,
            productionType = "GOLD",
            baseOutputPerSec = 20.0,
            iconName = "radar"
        ),
        BaseBuildingEntity(
            id = "TECH_LAB",
            nameTh = "ศูนย์วิจัยอาวุธขั้นสูง (Advanced Lab)",
            nameEn = "R&D Military Lab",
            descriptionTh = "วิจัยเทคโนโลยีทางยุทธวิธี อาวุธเลเซอร์ และระบบอัตโนมัติ",
            level = 0,
            maxLevel = 30,
            isUnlocked = false,
            baseCostGold = 5000.0,
            baseCostSupplies = 2000.0,
            baseCostOil = 1500.0,
            productionType = "RESEARCH",
            baseOutputPerSec = 10.0,
            iconName = "science"
        )
    )

    val INITIAL_UNITS = listOf(
        ArmyUnitEntity(
            id = "INFANTRY_RECRUIT",
            nameTh = "พลทหารราบประจำการ",
            nameEn = "Regular Infantry",
            descriptionTh = "กำลังพลราบพื้นฐาน อาวุธปืนเล็กยาวพร้อมรบ",
            category = "INFANTRY",
            count = 5,
            level = 1,
            attackPower = 10.0,
            defensePower = 8.0,
            costGold = 50.0,
            costSupplies = 30.0,
            costOil = 0.0,
            isUnlocked = true,
            requiredHqLevel = 1,
            iconName = "soldier"
        ),
        ArmyUnitEntity(
            id = "SNIPER_ELITE",
            nameTh = "พลแม่นปืนสไนเปอร์",
            nameEn = "Sniper Marksman",
            descriptionTh = "เด็ดชีพเป้าหมายสำคัญจากระยะไกลด้วยความแม่นยำสูง",
            category = "INFANTRY",
            count = 0,
            level = 1,
            attackPower = 35.0,
            defensePower = 12.0,
            costGold = 180.0,
            costSupplies = 80.0,
            costOil = 0.0,
            isUnlocked = true,
            requiredHqLevel = 2,
            iconName = "crosshair"
        ),
        ArmyUnitEntity(
            id = "SPECIAL_FORCES",
            nameTh = "หน่วยปฏิบัติการพิเศษ (Spec-Ops)",
            nameEn = "Special Forces",
            descriptionTh = "สุดยอดหน่วยรบจู่โจมพร้อมอาวุธไฮเทคครบมือ",
            category = "INFANTRY",
            count = 0,
            level = 1,
            attackPower = 90.0,
            defensePower = 50.0,
            costGold = 450.0,
            costSupplies = 200.0,
            costOil = 50.0,
            isUnlocked = false,
            requiredHqLevel = 4,
            iconName = "specops"
        ),
        ArmyUnitEntity(
            id = "ARMORED_CAR",
            nameTh = "ยานเกราะลาดตระเวนติดปืนกล",
            nameEn = "Light Armored Scout",
            descriptionTh = "ยานยนต์เกราะความเร็วสูง สนับสนุนการรุกคืบ",
            category = "ARMOR",
            count = 0,
            level = 1,
            attackPower = 140.0,
            defensePower = 110.0,
            costGold = 800.0,
            costSupplies = 300.0,
            costOil = 150.0,
            isUnlocked = false,
            requiredHqLevel = 3,
            iconName = "car"
        ),
        ArmyUnitEntity(
            id = "BATTLE_TANK",
            nameTh = "รถถังประจัญบานหลัก (Main Battle Tank)",
            nameEn = "Heavy Battle Tank",
            descriptionTh = "เกราะหนาพิเศษ ปืนใหญ่ลำกล้องโต ทำลายล้างสูง",
            category = "ARMOR",
            count = 0,
            level = 1,
            attackPower = 380.0,
            defensePower = 320.0,
            costGold = 2200.0,
            costSupplies = 600.0,
            costOil = 500.0,
            isUnlocked = false,
            requiredHqLevel = 5,
            iconName = "tank"
        ),
        ArmyUnitEntity(
            id = "HIMARS_ARTILLERY",
            nameTh = "รถยิงจรวดหลายลำกล้อง (MLRS)",
            nameEn = "Rocket Artillery System",
            descriptionTh = "ยิงจรวดถล่มปูพรมทำลายฐานทัพข้าศึกเป็นวงกว้าง",
            category = "ARMOR",
            count = 0,
            level = 1,
            attackPower = 750.0,
            defensePower = 200.0,
            costGold = 4500.0,
            costSupplies = 1200.0,
            costOil = 900.0,
            isUnlocked = false,
            requiredHqLevel = 7,
            iconName = "missile"
        ),
        ArmyUnitEntity(
            id = "SCOUT_DRONE",
            nameTh = "โดรนลาดตระเวนติดขีปนาวุธ",
            nameEn = "Combat Recon Drone",
            descriptionTh = "โจมตีทางอากาศจากระยะไกล ไร้พลขับ",
            category = "AIRFORCE",
            count = 0,
            level = 1,
            attackPower = 500.0,
            defensePower = 150.0,
            costGold = 3200.0,
            costSupplies = 800.0,
            costOil = 700.0,
            isUnlocked = false,
            requiredHqLevel = 6,
            iconName = "drone"
        ),
        ArmyUnitEntity(
            id = "ATTACK_CHOPPER",
            nameTh = "เฮลิคอปเตอร์โจมตีกันชิพ (Gunship)",
            nameEn = "Attack Helicopter",
            descriptionTh = "ครองน่านฟ้าระดับต่ำ กราดยิงด้วยปืนกลแกตลิ่งและจรวด",
            category = "AIRFORCE",
            count = 0,
            level = 1,
            attackPower = 1100.0,
            defensePower = 450.0,
            costGold = 7500.0,
            costSupplies = 2000.0,
            costOil = 1800.0,
            isUnlocked = false,
            requiredHqLevel = 8,
            iconName = "chopper"
        ),
        ArmyUnitEntity(
            id = "STEALTH_JET",
            nameTh = "เครื่องบินขับไล่ล่องหน (Stealth Fighter)",
            nameEn = "Next-Gen Stealth Jet",
            descriptionTh = "ความเร็วเหนือเสียง ทิ้งระเบิดนำวิถีแม่นยำสูง",
            category = "AIRFORCE",
            count = 0,
            level = 1,
            attackPower = 2800.0,
            defensePower = 900.0,
            costGold = 18000.0,
            costSupplies = 5000.0,
            costOil = 4500.0,
            isUnlocked = false,
            requiredHqLevel = 10,
            iconName = "jet"
        )
    )

    val INITIAL_TECHS = listOf(
        ResearchTechEntity(
            id = "BALLISTICS",
            nameTh = "การวิจัยกระสุนเจาะเกราะความเร็วสูง",
            descriptionTh = "เพิ่มพลังโจมตีของหน่วยรบทุกหน่วย +8% ต่อเลเวล",
            category = "ATTACK",
            level = 0,
            maxLevel = 10,
            costGold = 500.0,
            costGems = 15,
            bonusType = "ALL_ATTACK",
            bonusPerLevelPercent = 8.0f
        ),
        ResearchTechEntity(
            id = "COMPOSITE_ARMOR",
            nameTh = "เกราะคอมโพสิตและแผ่นไททาเนียม",
            descriptionTh = "เพิ่มพลังป้องกันและความทนทานของกองทัพ +10% ต่อเลเวล",
            category = "DEFENSE",
            level = 0,
            maxLevel = 10,
            costGold = 700.0,
            costGems = 20,
            bonusType = "ALL_DEFENSE",
            bonusPerLevelPercent = 10.0f
        ),
        ResearchTechEntity(
            id = "LOGISTICS_SUPPLY",
            nameTh = "ระบบขนส่งเสบียงอัตโนมัติ",
            descriptionTh = "เพิ่มผลผลิตเสบียงต่อวินาที +12% ต่อเลเวล",
            category = "ECONOMY",
            level = 0,
            maxLevel = 10,
            costGold = 400.0,
            costGems = 10,
            bonusType = "SUPPLY_PRODUCTION",
            bonusPerLevelPercent = 12.0f
        ),
        ResearchTechEntity(
            id = "DRILL_TECH",
            nameTh = "เทคโนโลยีขุดเจาะน้ำมันประสิทธิภาพสูง",
            descriptionTh = "เพิ่มผลผลิตน้ำมันต่อวินาที +15% ต่อเลเวล",
            category = "ECONOMY",
            level = 0,
            maxLevel = 10,
            costGold = 1200.0,
            costGems = 25,
            bonusType = "OIL_PRODUCTION",
            bonusPerLevelPercent = 15.0f
        ),
        ResearchTechEntity(
            id = "AIRSTRIKE_AI",
            nameTh = "ระบบเล็งเป้าหมายการโจมตีทางอากาศ AI",
            descriptionTh = "เพิ่มความเสียหายสกิลทิ้งระเบิดทางอากาศ +20% ต่อเลเวล",
            category = "SPECIAL",
            level = 0,
            maxLevel = 10,
            costGold = 2500.0,
            costGems = 35,
            bonusType = "AIRSTRIKE_DAMAGE",
            bonusPerLevelPercent = 20.0f
        )
    )

    val INITIAL_QUESTS = listOf(
        QuestEntity(
            id = "Q1",
            titleTh = "ขยายศูนย์บัญชาการ",
            descriptionTh = "อัปเกรดศูนย์บัญชาการ (HQ) ให้ถึงเลเวล 3",
            targetType = "HQ_LEVEL",
            targetCount = 3.0,
            currentProgress = 1.0,
            rewardGold = 300.0,
            rewardGems = 20,
            rewardMedals = 1
        ),
        QuestEntity(
            id = "Q2",
            titleTh = "เกณฑ์กำลังพลทหารราบ",
            descriptionTh = "เกณฑ์ทหารราบรวมทั้งหมด 15 นาย",
            targetType = "TOTAL_UNITS",
            targetCount = 15.0,
            currentProgress = 5.0,
            rewardGold = 500.0,
            rewardGems = 30,
            rewardMedals = 2
        ),
        QuestEntity(
            id = "Q3",
            titleTh = "ระดมทุนฉุกเฉิน",
            descriptionTh = "แตะปุ่มสั่งการระดมทุนครบ 20 ครั้ง",
            targetType = "TAP_COMMAND",
            targetCount = 20.0,
            currentProgress = 0.0,
            rewardGold = 250.0,
            rewardGems = 15,
            rewardMedals = 1
        ),
        QuestEntity(
            id = "Q4",
            titleTh = "เสริมสร้างแสนยานุภาพ",
            descriptionTh = "เพิ่มค่าพลังรบรวมของกองทัพให้ถึง 500 หน่วย",
            targetType = "TOTAL_POWER",
            targetCount = 500.0,
            currentProgress = 50.0,
            rewardGold = 1000.0,
            rewardGems = 40,
            rewardMedals = 3
        ),
        QuestEntity(
            id = "Q5",
            titleTh = "ชัยชนะในสมรภูมิ",
            descriptionTh = "พิชิตด่านที่ 3 ใน Sector 1 สำเร็จ",
            targetType = "REACH_SECTOR",
            targetCount = 3.0,
            currentProgress = 1.0,
            rewardGold = 1500.0,
            rewardGems = 50,
            rewardMedals = 5
        )
    )

    val OFFICERS = listOf(
        Officer(
            id = "GENERAL_IRONCLAD",
            nameTh = "พลเอก เหล็กกล้า (General Ironclad)",
            titleTh = "ผู้เชี่ยวชาญยุทธวิธีหน่วยเกราะ",
            bonusDescriptionTh = "พลังรบกองทัพ +25% | ผลิตน้ำมัน +15%",
            unlockMedals = 0,
            powerBonusMultiplier = 1.25,
            incomeBonusMultiplier = 1.15,
            airstrikeBonusMultiplier = 1.0
        ),
        Officer(
            id = "ADMIRAL_EAGLE",
            nameTh = "จอมพล ฟอลคอน (Marshal Falcon)",
            titleTh = "เจ้าแห่งเวหาและยุทธวิธีทางอากาศ",
            bonusDescriptionTh = "ความเสียหายโจมตีทางอากาศ +50% | พลังรบ +35%",
            unlockMedals = 15,
            powerBonusMultiplier = 1.35,
            incomeBonusMultiplier = 1.20,
            airstrikeBonusMultiplier = 1.50
        ),
        Officer(
            id = "CHIEF_MIDAS",
            nameTh = "ผู้บัญชาการส่งกำลังบำรุง ไมดาส",
            titleTh = "อัจฉริยะด้านการเงินและโลจิสติกส์",
            bonusDescriptionTh = "ผลิตทองและเสบียงทั้งหมด +60% | ลดต้นทุนเกณฑ์พล 20%",
            unlockMedals = 40,
            powerBonusMultiplier = 1.10,
            incomeBonusMultiplier = 1.60,
            airstrikeBonusMultiplier = 1.10
        ),
        Officer(
            id = "SUPREME_OVERLORD",
            nameTh = "ผู้บัญชาการสูงสุด ไททัน (Supreme Titan)",
            titleTh = "จอมทัพสงครามเบ็ดเสร็จ",
            bonusDescriptionTh = "พลังรบรวม +100% | รายได้ทั้งหมด +100% | ทิ้งระเบิดแรงขึ้น 100%",
            unlockMedals = 100,
            powerBonusMultiplier = 2.0,
            incomeBonusMultiplier = 2.0,
            airstrikeBonusMultiplier = 2.0
        )
    )

    val CAMPAIGN_SECTORS = listOf(
        // Sector 1
        CampaignStage(
            sector = 1, stage = 1,
            titleTh = "Sector 1-1: ขับไล่โจรติดอาวุธชายแดน",
            enemyNameTh = "กลุ่มกองโจรลาดตระเวน",
            enemyPower = 40.0,
            rewardGold = 200.0, rewardSupplies = 100.0, rewardOil = 20.0, rewardGems = 10
        ),
        CampaignStage(
            sector = 1, stage = 2,
            titleTh = "Sector 1-2: ยึดจุดตรวจหุบเขา",
            enemyNameTh = "กองกำลังติดอาวุธติดปืนกลหนัก",
            enemyPower = 110.0,
            rewardGold = 450.0, rewardSupplies = 220.0, rewardOil = 50.0, rewardGems = 15
        ),
        CampaignStage(
            sector = 1, stage = 3,
            titleTh = "Sector 1-3: ถล่มคลังอาวุธเถื่อน",
            enemyNameTh = "หน่วยป้องกันคลังแสง",
            enemyPower = 260.0,
            rewardGold = 900.0, rewardSupplies = 400.0, rewardOil = 120.0, rewardGems = 20
        ),
        CampaignStage(
            sector = 1, stage = 4,
            titleTh = "Sector 1-4: ขบวนยานเกราะศัตรู",
            enemyNameTh = "ขบวนรบรถหุ้มเกราะเถื่อน",
            enemyPower = 550.0,
            rewardGold = 1800.0, rewardSupplies = 750.0, rewardOil = 280.0, rewardGems = 30
        ),
        CampaignStage(
            sector = 1, stage = 5,
            titleTh = "Sector 1-5 [BOSS]: นายพลเถื่อนแห่งทะเลทราย",
            enemyNameTh = "บอส: รถถังดัดแปลงยักษ์ 'เดธสโตน'",
            enemyPower = 1200.0,
            rewardGold = 4000.0, rewardSupplies = 1800.0, rewardOil = 800.0, rewardGems = 60,
            rewardMedals = 5,
            isBoss = true,
            bossDescriptionTh = "รถถังดัดแปลงติดปืนคู่ เกราะหนาพิเศษพร้อมกองหนุน"
        ),

        // Sector 2
        CampaignStage(
            sector = 2, stage = 1,
            titleTh = "Sector 2-1: บุกฐานที่มั่นทะเลทราย",
            enemyNameTh = "กองพลรถถังเบาข้าศึก",
            enemyPower = 2200.0,
            rewardGold = 6000.0, rewardSupplies = 2500.0, rewardOil = 1500.0, rewardGems = 40
        ),
        CampaignStage(
            sector = 2, stage = 2,
            titleTh = "Sector 2-2: ตีฝ่าแนวปืนใหญ่ข้าศึก",
            enemyNameTh = "ฐานปืนใหญ่วิถีโค้งศัตรู",
            enemyPower = 3800.0,
            rewardGold = 9500.0, rewardSupplies = 3800.0, rewardOil = 2400.0, rewardGems = 50
        ),
        CampaignStage(
            sector = 2, stage = 3,
            titleTh = "Sector 2-3: ศึกชิงบ่อน้ำมันยุทธศาสตร์",
            enemyNameTh = "กองกำลังพิทักษ์แหล่งพลังงาน",
            enemyPower = 6500.0,
            rewardGold = 16000.0, rewardSupplies = 6000.0, rewardOil = 4500.0, rewardGems = 70
        ),
        CampaignStage(
            sector = 2, stage = 4,
            titleTh = "Sector 2-4: ศึกน่านฟ้าทะเลทราย",
            enemyNameTh = "ฝูงบินเฮลิคอปเตอร์จู่โจมศัตรู",
            enemyPower = 11000.0,
            rewardGold = 28000.0, rewardSupplies = 10000.0, rewardOil = 8000.0, rewardGems = 90
        ),
        CampaignStage(
            sector = 2, stage = 5,
            titleTh = "Sector 2-5 [BOSS]: ป้อมปราการทรายเหล็ก",
            enemyNameTh = "บอส: ป้อมปราการปืนเรลกัน 'ไอร์ออนสตรอม'",
            enemyPower = 20000.0,
            rewardGold = 60000.0, rewardSupplies = 22000.0, rewardOil = 18000.0, rewardGems = 150,
            rewardMedals = 12,
            isBoss = true,
            bossDescriptionTh = "ป้อมปืนยักษ์ติดตั้งเรลกันพลังงานสูงและโดรนคุ้มกัน"
        ),

        // Sector 3
        CampaignStage(
            sector = 3, stage = 1,
            titleTh = "Sector 3-1: บุกป้อมกบฏเทือกเขาหิมะ",
            enemyNameTh = "หน่วยรบพิเศษกบฏอัลไพน์",
            enemyPower = 32000.0,
            rewardGold = 100000.0, rewardSupplies = 35000.0, rewardOil = 28000.0, rewardGems = 120
        ),
        CampaignStage(
            sector = 3, stage = 2,
            titleTh = "Sector 3-2: ยุทธการยึดไซโลขีปนาวุธ",
            enemyNameTh = "กองพลจรวดนำวิถีไฮเปอร์โซนิก",
            enemyPower = 50000.0,
            rewardGold = 160000.0, rewardSupplies = 55000.0, rewardOil = 45000.0, rewardGems = 160
        ),
        CampaignStage(
            sector = 3, stage = 3,
            titleTh = "Sector 3-3: การรบแห่งเกาะยุทธศาสตร์",
            enemyNameTh = "กองทัพผสมสะเทินน้ำสะเทินบก",
            enemyPower = 80000.0,
            rewardGold = 260000.0, rewardSupplies = 90000.0, rewardOil = 75000.0, rewardGems = 200
        ),
        CampaignStage(
            sector = 3, stage = 4,
            titleTh = "Sector 3-4: ศึกฝูงบินสเตลธ์ศัตรู",
            enemyNameTh = "กองบินเครื่องบินรบล่องหนยุคที่ 6",
            enemyPower = 130000.0,
            rewardGold = 450000.0, rewardSupplies = 150000.0, rewardOil = 120000.0, rewardGems = 250
        ),
        CampaignStage(
            sector = 3, stage = 5,
            titleTh = "Sector 3-5 [BOSS FINAL]: มหาสงครามหุ่นรบยักษ์",
            enemyNameTh = "บอสสูงสุด: หุ่นยนต์รบยักษ์ 'ไททัน อัลติเมต'",
            enemyPower = 250000.0,
            rewardGold = 1000000.0, rewardSupplies = 350000.0, rewardOil = 300000.0, rewardGems = 500,
            rewardMedals = 30,
            isBoss = true,
            bossDescriptionTh = "จักรกลสงครามไร้เทียมทาน บาเรียพลังงานและปืนใหญ่ทำลายล้าง"
        )
    )
}
