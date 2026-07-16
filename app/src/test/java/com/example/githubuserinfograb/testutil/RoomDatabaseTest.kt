package com.example.githubuserinfograb.testutil

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.githubuserinfograb.data.model.local.GitHubDatabase
import org.junit.After
import org.junit.Before

abstract class RoomDatabaseTest {
    protected lateinit var database: GitHubDatabase

    @Before
    fun createDatabase() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        database = Room.inMemoryDatabaseBuilder(
            context,
            GitHubDatabase::class.java
        ).build()
    }

    @After
    fun closeDatabase() {
        database.close()
    }
}
