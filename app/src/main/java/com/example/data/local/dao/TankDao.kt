package com.example.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.local.entities.PartUpgradeEntity
import com.example.data.local.entities.TankBlueprintEntity
import com.example.data.local.entities.TankProfileEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface TankDao {

    @Query("SELECT * FROM tank_profile WHERE id = 1")
    fun getProfile(): Flow<TankProfileEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProfile(profile: TankProfileEntity)

    @Update
    suspend fun updateProfile(profile: TankProfileEntity)

    @Query("SELECT * FROM tank_blueprints ORDER BY isDefault DESC, createdTimestamp DESC")
    fun getAllBlueprints(): Flow<List<TankBlueprintEntity>>

    @Query("SELECT * FROM tank_blueprints WHERE id = :id LIMIT 1")
    suspend fun getBlueprintById(id: String): TankBlueprintEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBlueprint(blueprint: TankBlueprintEntity)

    @Query("DELETE FROM tank_blueprints WHERE id = :id AND isDefault = 0")
    suspend fun deleteBlueprint(id: String)

    @Query("SELECT * FROM part_upgrades")
    fun getAllUpgrades(): Flow<List<PartUpgradeEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUpgrade(upgrade: PartUpgradeEntity)
}
