package com.example.githubuserinfograb.data.model.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "repositories",
    indices = [Index("owner")]
)
data class RepositoryEntity(
    @PrimaryKey val id: Long,
    val owner: String,
    val name: String,
    val description: String?,
    val updatedAt: String,
    val stars: Int,
    val forks: Int
)
