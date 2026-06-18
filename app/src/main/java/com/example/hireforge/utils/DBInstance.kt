package com.example.hireforge.utils

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.hireforge.tables.ApplicationEntity
import com.example.hireforge.tables.JobEntity
import com.example.hireforge.tables.UserEntity
import com.example.hireforge.tables.UserProfile

@Database(entities = [UserEntity::class, JobEntity::class, ApplicationEntity::class, UserProfile::class], version = 5, exportSchema = false)
abstract class HireForgeDatabase : RoomDatabase() {
    abstract fun hireForgeDao(): HireForgeDao

    companion object {
        @Volatile
        private var INSTANCE: HireForgeDatabase? = null

        fun getDatabase(context: Context): HireForgeDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    HireForgeDatabase::class.java,
                    "hireforge_database"
                ).fallbackToDestructiveMigration().build()
                INSTANCE = instance
                instance
            }
        }
    }
}