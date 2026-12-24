package com.darkxwn.labtrack.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        DisciplineEntity::class,
        WorkItemEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class LabTrackDatabase : RoomDatabase() {
    abstract fun disciplineDao(): DisciplineDao
    abstract fun workItemDao(): WorkItemDao

    companion object {
        @Volatile
        private var INSTANCE: LabTrackDatabase? = null

        fun getInstance(context: Context): LabTrackDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    LabTrackDatabase::class.java,
                    "labtrack.db"
                ).build().also { INSTANCE = it }
            }
    }
}
