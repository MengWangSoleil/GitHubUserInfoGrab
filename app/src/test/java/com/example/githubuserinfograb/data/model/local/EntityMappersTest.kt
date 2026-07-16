package com.example.githubuserinfograb.data.model.local

import com.example.githubuserinfograb.data.model.remote.RepositoryDto
import com.example.githubuserinfograb.data.model.remote.UserDetailDto
import org.junit.Assert.assertEquals
import org.junit.Test

class EntityMappersTest {
    @Test
    fun userDto_convertsToEntityAndBack() {
        val dto = UserDetailDto(
            id = 1L,
            login = "octocat",
            name = "The Octocat",
            avatarUrl = "https://example.com/avatar.png"
        )

        assertEquals(dto, dto.toEntity().toUserDetailDto())
    }

    @Test
    fun repositoryDto_convertsToEntityAndBack() {
        val dto = RepositoryDto(
            id = 1L,
            name = "hello-world",
            description = "Test repository",
            updatedAt = "2026-07-15T10:00:00Z",
            stars = 42,
            forks = 7
        )

        val entity = dto.toEntity(owner = "octocat")

        assertEquals("octocat", entity.owner)
        assertEquals(dto, entity.toDto())
    }
}
