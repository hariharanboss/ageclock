package com.example.ageinmotionv2.ui

enum class ClockFace(
    val label: String,
    val summary: String
) {
    DecimalYears(
        label = "Decimal Years",
        summary = "Continuous real-time counter tracking your exact age in years with 9-decimal precision."
    ),
    Breakdown(
        label = "Breakdown",
        summary = "Comprehensive breakdown of your life into elapsed years, months, days, hours, and seconds."
    ),
    BigSeconds(
        label = "Big Seconds",
        summary = "Real-time stream of the total elapsed seconds of your life, ticking live at 20 FPS."
    ),
    NextBirthday(
        label = "Next Birthday",
        summary = "Live countdown displaying the exact time remaining until your next birthday milestone."
    );

    companion object {
        val Default = DecimalYears
    }
}
