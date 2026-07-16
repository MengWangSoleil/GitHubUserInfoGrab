package com.example.githubuserinfograb.di

import android.content.Context
import androidx.room.Room
import com.example.githubuserinfograb.data.model.local.GitHubDatabase
import com.example.githubuserinfograb.data.model.local.RepositoryDao
import com.example.githubuserinfograb.data.model.local.UserDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {
    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): GitHubDatabase =
        Room.databaseBuilder(
            context,
            GitHubDatabase::class.java,
            "github_cache.db"
        ).addMigrations(GitHubDatabase.MIGRATION_1_2)
            .build()

    @Provides
    fun provideUserDao(database: GitHubDatabase): UserDao = database.userDao()

    @Provides
    fun provideRepositoryDao(database: GitHubDatabase): RepositoryDao =
        database.repositoryDao()
}
