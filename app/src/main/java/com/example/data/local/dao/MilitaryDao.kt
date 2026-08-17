package com.example.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.local.entities.ArmyUnitEntity
import com.example.data.local.entities.BaseBuildingEntity
import com.example.data.local.entities.GameProfileEntity
import com.example.data.local.entities.QuestEntity
import com.example.data.local.entities.ResearchTechEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface MilitaryDao {

    // Profile
    @Query("SELECT * FROM game_profile WHERE id = 1")
    fun getProfileFlow(): Flow<GameProfileEntity?>

    @Query("SELECT * FROM game_profile WHERE id = 1")
    suspend fun getProfile(): GameProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdateProfile(profile: GameProfileEntity)

    // Buildings
    @Query("SELECT * FROM base_buildings")
    fun getAllBuildingsFlow(): Flow<List<BaseBuildingEntity>>

    @Query("SELECT * FROM base_buildings")
    suspend fun getAllBuildings(): List<BaseBuildingEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBuildings(buildings: List<BaseBuildingEntity>)

    @Update
    suspend fun updateBuilding(building: BaseBuildingEntity)

    // Army Units
    @Query("SELECT * FROM army_units")
    fun getAllArmyUnitsFlow(): Flow<List<ArmyUnitEntity>>

    @Query("SELECT * FROM army_units")
    suspend fun getAllArmyUnits(): List<ArmyUnitEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertArmyUnits(units: List<ArmyUnitEntity>)

    @Update
    suspend fun updateArmyUnit(unit: ArmyUnitEntity)

    // Research Tech
    @Query("SELECT * FROM research_techs")
    fun getAllTechsFlow(): Flow<List<ResearchTechEntity>>

    @Query("SELECT * FROM research_techs")
    suspend fun getAllTechs(): List<ResearchTechEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTechs(techs: List<ResearchTechEntity>)

    @Update
    suspend fun updateTech(tech: ResearchTechEntity)

    // Quests
    @Query("SELECT * FROM game_quests")
    fun getAllQuestsFlow(): Flow<List<QuestEntity>>

    @Query("SELECT * FROM game_quests")
    suspend fun getAllQuests(): List<QuestEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQuests(quests: List<QuestEntity>)

    @Update
    suspend fun updateQuest(quest: QuestEntity)

    // Prestige / Reset Base
    @Query("DELETE FROM base_buildings")
    suspend fun clearBuildings()

    @Query("DELETE FROM army_units")
    suspend fun clearUnits()
}
