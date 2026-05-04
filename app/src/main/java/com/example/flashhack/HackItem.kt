package com.example.flashhack

data class HackItem(
    val statement: String,
    val isHack: Boolean, // true = Hack, false = Myth
    val explanation: String
)
