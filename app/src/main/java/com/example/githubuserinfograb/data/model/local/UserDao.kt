package com.example.githubuserinfograb.data.model.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Upsert

@Dao
interface UserDao {
    @Upsert
    suspend fun upsert(user: UserEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAll(users: List<UserEntity>)

    @Query("SELECT * FROM users ORDER BY id")
    suspend fun getAll(): List<UserEntity>

    @Query("SELECT * FROM users WHERE login = :login COLLATE NOCASE LIMIT 1")
    suspend fun getByLogin(login: String): UserEntity?
}
