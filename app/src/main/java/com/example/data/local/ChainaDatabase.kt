package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        LeagueEntity::class,
        ClubEntity::class,
        PlayerEntity::class,
        FixtureEntity::class,
        StandingEntity::class,
        SeasonHistoryEntity::class,
        CareerStateEntity::class,
        TournamentMatchEntity::class,
    ],
    version = 1,
    exportSchema = false,
)
abstract class ChainaDatabase : RoomDatabase() {
    abstract fun chainaDao(): ChainaDao

    companion object {
        @Volatile
        private var INSTANCE: ChainaDatabase? = null

        fun getInstance(context: Context): ChainaDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    ChainaDatabase::class.java,
                    "chaina_football.db",
                )
                    .fallbackToDestructiveMigration(true)
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
