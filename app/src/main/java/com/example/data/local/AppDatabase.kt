package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.data.local.dao.MilitaryDao
import com.example.data.local.dao.TankDao
import com.example.data.local.entities.ArmyUnitEntity
import com.example.data.local.entities.BaseBuildingEntity
import com.example.data.local.entities.GameProfileEntity
import com.example.data.local.entities.PartUpgradeEntity
import com.example.data.local.entities.QuestEntity
import com.example.data.local.entities.ResearchTechEntity
import com.example.data.local.entities.TankBlueprintEntity
import com.example.data.local.entities.TankProfileEntity

@Database(
    entities = [
        GameProfileEntity::class,
        BaseBuildingEntity::class,
        ArmyUnitEntity::class,
        ResearchTechEntity::class,
        QuestEntity::class,
        TankProfileEntity::class,
        TankBlueprintEntity::class,
        PartUpgradeEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun militaryDao(): MilitaryDao
    abstract fun tankDao(): TankDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "tank_craft_game.db"
                ).fallbackToDestructiveMigration().build()
                INSTANCE = instance
                instance
            }
        }
    }
}

