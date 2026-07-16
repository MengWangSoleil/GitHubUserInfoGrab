package com.example.githubuserinfograb.data.model.local

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert

@Dao
interface RepositoryDao {
    @Upsert
    suspend fun upsert(repository: RepositoryEntity)

    @Upsert
    suspend fun upsertAll(repositories: List<RepositoryEntity>)

    @Query("SELECT * FROM repositories WHERE owner = :owner ORDER BY name COLLATE NOCASE")
    suspend fun getByOwner(owner: String): List<RepositoryEntity>

    @Query(
        "SELECT * FROM repositories " +
            "WHERE owner = :owner AND name = :name COLLATE NOCASE LIMIT 1"
    )
    suspend fun get(owner: String, name: String): RepositoryEntity?

    @Query("DELETE FROM repositories WHERE owner = :owner")
    suspend fun deleteByOwner(owner: String)

    @Transaction
    suspend fun replaceForOwner(owner: String, repositories: List<RepositoryEntity>) {
        deleteByOwner(owner)
        upsertAll(repositories)
    }
}
