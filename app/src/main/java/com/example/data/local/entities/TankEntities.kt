package com.example.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.model.PartType
import com.example.model.RankTier
import com.example.model.TankBlock

@Entity(tableName = "tank_profile")
data class TankProfileEntity(
    @PrimaryKey val id: Int = 1,
    val gold: Int = 0, // Retained for DB schema compatibility
    val scrapMetal: Int = 0, // Retained for DB schema compatibility
    val medals: Int = 12,
    val rankPoints: Int = 450, // Pure Rank Points (RP)
    val winsCount: Int = 4,
    val lossesCount: Int = 1,
    val currentSector: Int = 1,
    val unlockedPartsCsv: String = "ALL_UNLOCKED_CREATIVE",
    val activeBlueprintId: String = "preset_scout",
    val soundEnabled: Boolean = true
) {
    val rankTier: RankTier
        get() = RankTier.values().firstOrNull { rankPoints in it.minRp..it.maxRp } ?: RankTier.RECRUIT
}

@Entity(tableName = "tank_blueprints")
data class TankBlueprintEntity(
    @PrimaryKey val id: String,
    val name: String,
    val blocksData: String, // encoded format: id|type|gx|gy|hp|maxHp|rot;...
    val createdTimestamp: Long = System.currentTimeMillis(),
    val isDefault: Boolean = false
) {
    companion object {
        fun encodeBlocks(blocks: List<TankBlock>): String {
            return blocks.joinToString(";") { b ->
                "${b.id}|${b.partType.name}|${b.gridX}|${b.gridY}|${b.currentHp}|${b.maxHp}|${b.rotationDeg}"
            }
        }

        fun decodeBlocks(data: String): List<TankBlock> {
            if (data.isBlank()) return emptyList()
            return data.split(";").mapNotNull { token ->
                val parts = token.split("|")
                if (parts.size >= 7) {
                    val pType = try {
                        PartType.valueOf(parts[1])
                    } catch (e: Exception) {
                        PartType.CHASSIS_STEEL
                    }
                    TankBlock(
                        id = parts[0],
                        partType = pType,
                        gridX = parts[2].toIntOrNull() ?: 0,
                        gridY = parts[3].toIntOrNull() ?: 0,
                        currentHp = parts[4].toFloatOrNull() ?: pType.baseHp,
                        maxHp = parts[5].toFloatOrNull() ?: pType.baseHp,
                        rotationDeg = parts[6].toFloatOrNull() ?: 0f
                    )
                } else null
            }
        }
    }
}

@Entity(tableName = "part_upgrades")
data class PartUpgradeEntity(
    @PrimaryKey val partId: String,
    val level: Int = 1,
    val maxLevel: Int = 10,
    val bonusStatPercent: Float = 0f
)
