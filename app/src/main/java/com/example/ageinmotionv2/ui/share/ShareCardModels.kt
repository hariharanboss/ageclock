package com.example.ageinmotionv2.ui.share

enum class CardFormat(val displayName: String, val aspectRatio: Float, val exportWidth: Int, val exportHeight: Int) {
    STORY_9_16("9:16 Story", 9f / 16f, 1080, 1920),
    SQUARE_1_1("1:1 Square", 1f, 1080, 1080)
}

enum class CardTheme(val displayName: String) {
    OLED_MIDNIGHT("OLED Dark"),
    COSMIC_NEBULA("Cosmic Purple"),
    GOLDEN_HOUR("Champagne Gold"),
    MINIMALIST_LIGHT("Clean Light")
}

data class ShareCardData(
    val ageYears: Double,
    val totalDays: Long,
    val totalHours: Long,
    val totalSeconds: Long,
    val birthDateFormatted: String,
    val lifePercentage: Double
)
