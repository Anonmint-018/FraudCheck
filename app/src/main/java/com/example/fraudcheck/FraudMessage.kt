package com.example.fraudcheck

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "messages")
data class FraudMessage(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    val sender: String,
    val body: String,
    val time: Long,
    val isSpam: Boolean
)
