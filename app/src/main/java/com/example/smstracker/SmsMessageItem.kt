package com.example.smstracker

data class SmsMessageItem(
    val id: String,
    val sender: String,
    val body: String,
    val timestamp: Long
)
