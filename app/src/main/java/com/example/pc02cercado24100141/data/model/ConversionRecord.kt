package com.example.pc02cercado24100141.data.model

data class ConversionRecord(
    val userId: String = "",
    val timestamp: Long = System.currentTimeMillis(),
    val amount: Double = 0.0,
    val fromCurrency: String = "",
    val toCurrency: String = "",
    val result: Double = 0.0
)
