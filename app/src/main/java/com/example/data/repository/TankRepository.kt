package com.example.data.repository

import com.example.data.local.dao.TankDao
import com.example.data.local.entities.PartUpgradeEntity
import com.example.data.local.entities.TankBlueprintEntity
import com.example.data.local.entities.TankProfileEntity
import com.example.model.PartType
import com.example.model.TankBlueprint
import com.example.model.TankPresets
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.map

class TankRepository(private val dao: TankDao) {

    val profileFlow: Flow<TankProfileEntity?> = dao.getProfile()

    val blueprintsFlow: Flow<List<TankBlueprint>> = dao.getAllBlueprints().map { list ->
        list.map { entity ->
            TankBlueprint(
                id = entity.id,
                name = entity.name,
                blocks = TankBlueprintEntity.decodeBlocks(entity.blocksData),
                createdTimestamp = entity.createdTimestamp,
                isDefault = entity.isDefault
            )
        }
    }

    val upgradesFlow: Flow<List<PartUpgradeEntity>> = dao.getAllUpgrades()

    suspend fun initializeIfEmpty() {
        val existingProfile = profileFlow.firstOrNull()
        if (existingProfile == null) {
            dao.insertProfile(TankProfileEntity())
        }

        val existingBlueprints = blueprintsFlow.firstOrNull() ?: emptyList()
        if (existingBlueprints.isEmpty()) {
            TankPresets.ALL_PRESETS.forEach { preset ->
                dao.insertBlueprint(
                    TankBlueprintEntity(
                        id = preset.id,
                        name = preset.name,
                        blocksData = TankBlueprintEntity.encodeBlocks(preset.blocks),
                        isDefault = preset.isDefault
                    )
                )
            }
        }

        val existingUpgrades = upgradesFlow.firstOrNull() ?: emptyList()
        if (existingUpgrades.isEmpty()) {
            PartType.values().forEach { part ->
                dao.insertUpgrade(
                    PartUpgradeEntity(
                        partId = part.id,
                        level = 1,
                        maxLevel = 10,
                        bonusStatPercent = 0f
                    )
                )
            }
        }
    }

    suspend fun updateProfile(profile: TankProfileEntity) {
        dao.updateProfile(profile)
    }

    suspend fun saveBlueprint(blueprint: TankBlueprint) {
        val entity = TankBlueprintEntity(
            id = blueprint.id,
            name = blueprint.name,
            blocksData = TankBlueprintEntity.encodeBlocks(blueprint.blocks),
            createdTimestamp = blueprint.createdTimestamp,
            isDefault = blueprint.isDefault
        )
        dao.insertBlueprint(entity)
    }

    suspend fun deleteBlueprint(id: String) {
        dao.deleteBlueprint(id)
    }

    suspend fun updateUpgrade(upgrade: PartUpgradeEntity) {
        dao.insertUpgrade(upgrade)
    }
}
