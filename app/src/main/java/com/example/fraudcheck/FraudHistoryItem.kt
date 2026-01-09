package com.example.fraudcheck

data class FraudHistoryItem(
    val value: String = "",
    val message: String = "",
    val result: String = "",
    val timestamp: Long = 0L
)
