package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.data.local.dao.MilitaryDao
import com.example.data.local.entities.ArmyUnitEntity
import com.example.data.local.entities.BaseBuildingEntity
import com.example.data.local.entities.GameProfileEntity
import com.example.data.local.entities.QuestEntity
import com.example.data.local.entities.ResearchTechEntity

@Database(
    entities = [
        GameProfileEntity::class,
        BaseBuildingEntity::class,
        ArmyUnitEntity::class,
        ResearchTechEntity::class,
        QuestEntity::class
    ],
    version = 3,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun militaryDao(): MilitaryDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "military_tycoon_game.db"
                ).fallbackToDestructiveMigration().build()
                INSTANCE = instance
                instance
            }
        }
    }
}

