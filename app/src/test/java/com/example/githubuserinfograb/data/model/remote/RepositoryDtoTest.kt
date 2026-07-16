package com.example.githubuserinfograb.data.model.remote

import com.google.gson.Gson
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class RepositoryDtoTest {
    private val gson = Gson()

    @Test
    fun fromJson_mapsGitHubRepositoryFields() {
        val json = """
            {
              "id": 1296269,
              "name": "Hello-World",
              "description": "My first repository",
              "updated_at": "2026-07-15T10:00:00Z",
              "stargazers_count": 42,
              "forks": 7
            }
        """.trimIndent()

        val repository = gson.fromJson(json, RepositoryDto::class.java)

        assertEquals(1296269L, repository.id)
        assertEquals("Hello-World", repository.name)
        assertEquals("My first repository", repository.description)
        assertEquals("2026-07-15T10:00:00Z", repository.updatedAt)
        assertEquals(42, repository.stars)
        assertEquals(7, repository.forks)
    }

    @Test
    fun fromJson_allowsNullDescription() {
        val json = """
            {
              "id": 1,
              "name": "empty-description",
              "description": null,
              "updated_at": "2026-07-15T10:00:00Z",
              "stargazers_count": 0,
              "forks": 0
            }
        """.trimIndent()

        val repository = gson.fromJson(json, RepositoryDto::class.java)

        assertNull(repository.description)
    }
}
