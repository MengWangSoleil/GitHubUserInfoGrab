package com.example.githubuserinfograb.data.model.local

import com.example.githubuserinfograb.data.model.local.RepositoryEntity
import com.example.githubuserinfograb.testutil.RoomDatabaseTest
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class RepositoryDaoTest : RoomDatabaseTest() {
    @Test
    fun upsert_andGet_returnsRepositoryCaseInsensitively() = runTest {
        val repository = repositoryEntity()

        database.repositoryDao().upsert(repository)

        assertEquals(
            repository,
            database.repositoryDao().get("octocat", "HELLO-WORLD")
        )
        assertNull(database.repositoryDao().get("octocat", "missing"))
    }

    @Test
    fun replaceForOwner_removesStaleRepositories() = runTest {
        val stale = repositoryEntity(id = 1L, name = "stale")
        val current = repositoryEntity(id = 2L, name = "current")
        database.repositoryDao().upsert(stale)

        database.repositoryDao().replaceForOwner("octocat", listOf(current))

        assertEquals(listOf(current), database.repositoryDao().getByOwner("octocat"))
        assertNull(database.repositoryDao().get("octocat", "stale"))
    }

    private fun repositoryEntity(id: Long = 1L, name: String = "hello-world") =
        RepositoryEntity(
            id = id,
            owner = "octocat",
            name = name,
            description = "Description",
            updatedAt = "2026-07-15T10:00:00Z",
            stars = 42,
            forks = 7
        )
}
