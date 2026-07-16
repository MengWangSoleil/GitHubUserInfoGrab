package com.example.githubuserinfograb.data.model.local

import com.example.githubuserinfograb.data.model.local.UserEntity
import com.example.githubuserinfograb.testutil.RoomDatabaseTest
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class UserDaoTest : RoomDatabaseTest() {
    @Test
    fun upsert_andGetByLogin_returnsStoredUserCaseInsensitively() = runTest {
        val user = detailedUser()

        database.userDao().upsert(user)

        assertEquals(user, database.userDao().getByLogin("OCTOCAT"))
        assertNull(database.userDao().getByLogin("missing"))
    }

    @Test
    fun insertAll_doesNotOverwriteExistingDetailedUser() = runTest {
        val detailed = detailedUser()
        database.userDao().upsert(detailed)

        database.userDao().insertAll(
            listOf(detailed.copy(name = null, bio = null))
        )

        assertEquals(detailed, database.userDao().getByLogin("octocat"))
        assertEquals(listOf(detailed), database.userDao().getAll())
    }

    private fun detailedUser() = UserEntity(
        id = 1L,
        login = "octocat",
        avatarUrl = "avatar",
        htmlUrl = "profile",
        type = "User",
        name = "The Octocat",
        bio = "GitHub mascot",
        publicRepos = 8,
        followers = 100,
        following = 2,
        createdAt = "2011-01-25T18:44:36Z"
    )
}
