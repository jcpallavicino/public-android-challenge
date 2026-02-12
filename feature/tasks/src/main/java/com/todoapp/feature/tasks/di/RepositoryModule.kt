package com.todoapp.feature.tasks.di

import com.todoapp.feature.tasks.data.repository.TasksRepositoryImpl
import com.todoapp.feature.tasks.domain.repository.TasksRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * Hilt module for providing repository dependencies
 */
@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindTasksRepository(
        impl: TasksRepositoryImpl
    ): TasksRepository
}
