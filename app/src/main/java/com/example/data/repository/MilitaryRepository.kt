package com.example.data.repository

import com.example.data.local.dao.MilitaryDao
import com.example.data.local.entities.ArmyUnitEntity
import com.example.data.local.entities.BaseBuildingEntity
import com.example.data.local.entities.GameProfileEntity
import com.example.data.local.entities.QuestEntity
import com.example.data.local.entities.ResearchTechEntity
import com.example.model.GameDefaults
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

class MilitaryRepository(private val dao: MilitaryDao) {

    val profileFlow: Flow<GameProfileEntity?> = dao.getProfileFlow()
    val buildingsFlow: Flow<List<BaseBuildingEntity>> = dao.getAllBuildingsFlow()
    val armyUnitsFlow: Flow<List<ArmyUnitEntity>> = dao.getAllArmyUnitsFlow()
    val techsFlow: Flow<List<ResearchTechEntity>> = dao.getAllTechsFlow()
    val questsFlow: Flow<List<QuestEntity>> = dao.getAllQuestsFlow()

    suspend fun initializeIfEmpty() = withContext(Dispatchers.IO) {
        val existingProfile = dao.getProfile()
        if (existingProfile == null) {
            dao.insertOrUpdateProfile(GameProfileEntity())
        }

        val existingBuildings = dao.getAllBuildings()
        if (existingBuildings.isEmpty()) {
            dao.insertBuildings(GameDefaults.INITIAL_BUILDINGS)
        }

        val existingUnits = dao.getAllArmyUnits()
        if (existingUnits.isEmpty()) {
            dao.insertArmyUnits(GameDefaults.INITIAL_UNITS)
        }

        val existingTechs = dao.getAllTechs()
        if (existingTechs.isEmpty()) {
            dao.insertTechs(GameDefaults.INITIAL_TECHS)
        }

        val existingQuests = dao.getAllQuests()
        if (existingQuests.isEmpty()) {
            dao.insertQuests(GameDefaults.INITIAL_QUESTS)
        }
    }

    suspend fun updateProfile(profile: GameProfileEntity) = withContext(Dispatchers.IO) {
        dao.insertOrUpdateProfile(profile)
    }

    suspend fun updateBuilding(building: BaseBuildingEntity) = withContext(Dispatchers.IO) {
        dao.updateBuilding(building)
    }

    suspend fun updateArmyUnit(unit: ArmyUnitEntity) = withContext(Dispatchers.IO) {
        dao.updateArmyUnit(unit)
    }

    suspend fun updateTech(tech: ResearchTechEntity) = withContext(Dispatchers.IO) {
        dao.updateTech(tech)
    }

    suspend fun updateQuest(quest: QuestEntity) = withContext(Dispatchers.IO) {
        dao.updateQuest(quest)
    }

    suspend fun performPrestige(currentMedalsGained: Long) = withContext(Dispatchers.IO) {
        val profile = dao.getProfile() ?: GameProfileEntity()
        val newMedals = profile.medals + currentMedalsGained
        val newPrestigeMultiplier = 1.0 + (newMedals * 0.10) // +10% production per medal
        val newRankLevel = (profile.rankLevel + 1).coerceAtMost(10)
        val rankTitles = listOf(
            "พลทหารเอก", "ร้อยตรี", "ร้อยเอก", "พันตรี",
            "พันเอก", "พลตรี", "พลโท", "พลเอก", "จอมพลแห่งกองทัพ", "ผู้บัญชาการสูงสุดแห่งจักรวรรดิ"
        )
        val newRankName = rankTitles.getOrElse(newRankLevel - 1) { "จอมพลสูงสุด" }

        // Reset base buildings & units to seed values
        dao.clearBuildings()
        dao.insertBuildings(GameDefaults.INITIAL_BUILDINGS)

        dao.clearUnits()
        dao.insertArmyUnits(GameDefaults.INITIAL_UNITS)

        // Give starter gold with prestige bonus
        val starterGold = 500.0 * newPrestigeMultiplier
        val starterSupplies = 300.0 * newPrestigeMultiplier
        val starterOil = 100.0 * newPrestigeMultiplier

        val updatedProfile = profile.copy(
            gold = starterGold,
            supplies = starterSupplies,
            oil = starterOil,
            medals = newMedals,
            prestigeMultiplier = newPrestigeMultiplier,
            rankLevel = newRankLevel,
            commanderRank = newRankName,
            currentSector = 1,
            currentStage = 1,
            lastUpdatedTimestamp = System.currentTimeMillis()
        )
        dao.insertOrUpdateProfile(updatedProfile)
    }
}
