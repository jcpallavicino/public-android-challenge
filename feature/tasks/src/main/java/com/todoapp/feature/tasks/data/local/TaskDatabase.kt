package com.todoapp.feature.tasks.data.local

import androidx.room.Database
import androidx.room.RoomDatabase

/**
 * Room database for tasks.
 */
@Database(
    entities = [TaskEntity::class],
    version = 1,
    exportSchema = false
)
abstract class TaskDatabase : RoomDatabase() {
    abstract fun taskDao(): TaskDao
}
