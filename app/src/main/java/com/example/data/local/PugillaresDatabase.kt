package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        NoteEntity::class,
        ChecklistItemEntity::class,
        LabelEntity::class,
        NoteLabelCrossRef::class,
        NoteSearchFts::class
    ],
    version = 1,
    exportSchema = false
)
abstract class PugillaresDatabase : RoomDatabase() {
    abstract fun dao(): PugillaresDao

    companion object {
        private const val DB_NAME = "pugillares.db"

        @Volatile
        private var instance: PugillaresDatabase? = null

        fun getInstance(context: Context): PugillaresDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    PugillaresDatabase::class.java,
                    DB_NAME
                ).build().also { instance = it }
            }
        }

        fun createInMemory(context: Context): PugillaresDatabase {
            return Room.inMemoryDatabaseBuilder(
                context.applicationContext,
                PugillaresDatabase::class.java
            ).allowMainThreadQueries().build()
        }
    }
}
