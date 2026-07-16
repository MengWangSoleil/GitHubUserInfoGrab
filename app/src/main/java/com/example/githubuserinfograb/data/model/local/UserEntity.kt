package com.example.githubuserinfograb.data.model.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey val id: Long,
    val login: String,
    val name: String? = null,
    val avatarUrl: String
)
