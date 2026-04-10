package com.jashmadhani.gymtracker.model

import java.util.UUID

data class User(
    val id: String = UUID.randomUUID().toString(),
    val displayName: String,
    val colorHex: String
) {
    companion object {
        val colorPresets = listOf(
            "#3B82F6", "#22C55E", "#8B5CF6", "#F59E0B",
            "#EC4899", "#6366F1", "#14B8A6", "#EF4444"
        )
    }
}
