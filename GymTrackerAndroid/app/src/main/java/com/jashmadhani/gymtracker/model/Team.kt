package com.jashmadhani.gymtracker.model

import java.util.UUID

data class Team(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val memberUserIds: List<String>,
    val totalSessions: Int = 12
)
