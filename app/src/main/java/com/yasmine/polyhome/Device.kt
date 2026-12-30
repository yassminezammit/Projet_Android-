package com.yasmine.polyhome

data class Device(
    val id: String,
    val type: String,
    val availableCommands: List<String>,
    val opening: Double?,
    val power: Double?
)