package com.northfield.shotdial.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        CoffeeBeanEntity::class,
        GrinderProfileEntity::class,
        ShotLogEntity::class,
    ],
    version = 1,
    exportSchema = true,
)
abstract class ShotDialDatabase : RoomDatabase() {
    abstract fun shotDialDao(): ShotDialDao

    companion object {
        @Volatile
        private var instance: ShotDialDatabase? = null

        fun getInstance(context: Context): ShotDialDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    ShotDialDatabase::class.java,
                    "shotdial.db",
                ).build().also { instance = it }
            }
        }
    }
}
