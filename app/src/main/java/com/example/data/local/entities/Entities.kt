package com.example.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "game_profile")
data class GameProfileEntity(
    @PrimaryKey val id: Int = 1,
    val baseName: String = "ฐานทัพพยัคฆ์ทมิฬ (Vanguard Base)",
    val commanderName: String = "ผู้บัญชาการใหญ่",
    val commanderRank: String = "พันเอก (Colonel)",
    val rankLevel: Int = 1,
    val gold: Double = 500.0,
    val supplies: Double = 300.0,
    val oil: Double = 100.0,
    val gems: Long = 50,
    val medals: Long = 0,
    val prestigeMultiplier: Double = 1.0,
    val lastUpdatedTimestamp: Long = System.currentTimeMillis(),
    val currentSector: Int = 1,
    val currentStage: Int = 1,
    val totalEnemiesDefeated: Long = 0,
    val boostActiveUntil: Long = 0L,
    val selectedCommanderId: String = "GENERAL_IRONCLAD"
)

@Entity(tableName = "base_buildings")
data class BaseBuildingEntity(
    @PrimaryKey val id: String,
    val nameTh: String,
    val nameEn: String,
    val descriptionTh: String,
    val level: Int = 1,
    val maxLevel: Int = 50,
    val isUnlocked: Boolean = false,
    val baseCostGold: Double,
    val baseCostOil: Double = 0.0,
    val baseCostSupplies: Double = 0.0,
    val productionType: String, // "GOLD", "SUPPLIES", "OIL", "POWER", "RESEARCH"
    val baseOutputPerSec: Double,
    val iconName: String
)

@Entity(tableName = "army_units")
data class ArmyUnitEntity(
    @PrimaryKey val id: String,
    val nameTh: String,
    val nameEn: String,
    val descriptionTh: String,
    val category: String, // "INFANTRY", "ARMOR", "AIRFORCE"
    val count: Int = 0,
    val level: Int = 1,
    val attackPower: Double,
    val defensePower: Double,
    val costGold: Double,
    val costSupplies: Double,
    val costOil: Double,
    val isUnlocked: Boolean = false,
    val requiredHqLevel: Int = 1,
    val iconName: String
)

@Entity(tableName = "research_techs")
data class ResearchTechEntity(
    @PrimaryKey val id: String,
    val nameTh: String,
    val descriptionTh: String,
    val category: String, // "ATTACK", "DEFENSE", "ECONOMY", "SPECIAL"
    val level: Int = 0,
    val maxLevel: Int = 10,
    val costGold: Double,
    val costGems: Long,
    val bonusType: String, // "ALL_ATTACK", "GOLD_PRODUCTION", "SUPPLY_PRODUCTION", "OIL_PRODUCTION", "RECRUIT_COST_REDUCTION", "AIRSTRIKE_DAMAGE"
    val bonusPerLevelPercent: Float = 5.0f,
    val isUnlocked: Boolean = true
)

@Entity(tableName = "game_quests")
data class QuestEntity(
    @PrimaryKey val id: String,
    val titleTh: String,
    val descriptionTh: String,
    val targetType: String, // "HQ_LEVEL", "TOTAL_UNITS", "REACH_SECTOR", "TAP_COMMAND", "ACCUMULATE_GOLD", "TOTAL_POWER"
    val targetCount: Double,
    val currentProgress: Double = 0.0,
    val rewardGold: Double = 0.0,
    val rewardGems: Long = 0,
    val rewardMedals: Long = 0,
    val isCompleted: Boolean = false,
    val isClaimed: Boolean = false
)
