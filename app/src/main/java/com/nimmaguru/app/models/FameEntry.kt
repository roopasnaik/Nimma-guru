package com.nimmaguru.app.models

/**
 * Leaderboard row for Wall of Fame (dummy data until backend is wired).
 */
data class FameEntry(
    val rank: Int,
    val name: String,
    val subtitle: String,
    val points: Int,
    val badgeLabel: String,
    val tier: FameTier
)

enum class FameTier {
    GOLD,
    SILVER,
    BRONZE,
    STANDARD
}
