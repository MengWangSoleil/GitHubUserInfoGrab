package com.example.githubuserinfograb.data.model.remote

import com.google.gson.Gson
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class UserDetailDtoTest {
    private val gson = Gson()

    @Test
    fun fromJson_mapsGitHubUserFields() {
        val json = """
            {
              "id": 583231,
              "login": "octocat",
              "name": "The Octocat",
              "avatar_url": "https://example.com/avatar.png"
            }
        """.trimIndent()

        val user = gson.fromJson(json, UserDetailDto::class.java)

        assertEquals(583231L, user.id)
        assertEquals("octocat", user.login)
        assertEquals("The Octocat", user.name)
        assertEquals("https://example.com/avatar.png", user.avatarUrl)
    }

    @Test
    fun fromJson_allowsNullDisplayName() {
        val json = """
            {
              "id": 1,
              "login": "user",
              "name": null,
              "avatar_url": "https://example.com/avatar.png"
            }
        """.trimIndent()

        val user = gson.fromJson(json, UserDetailDto::class.java)

        assertNull(user.name)
    }
}
