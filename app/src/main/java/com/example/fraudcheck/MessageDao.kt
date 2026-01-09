package com.example.fraudcheck

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface MessageDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(message: FraudMessage)

    @Query("SELECT * FROM messages ORDER BY time DESC")
    suspend fun getAll(): List<FraudMessage>

    @Query("SELECT * FROM messages WHERE isSpam = 1 ORDER BY time DESC")
    suspend fun getSpam(): List<FraudMessage>

    @Query("DELETE FROM messages WHERE id = :id")
    suspend fun deleteById(id: Int)

    @Query("DELETE FROM messages WHERE isSpam = 1")
    suspend fun clearSpam()
}
