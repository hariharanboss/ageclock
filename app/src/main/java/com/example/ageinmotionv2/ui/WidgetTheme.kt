package com.example.ageinmotionv2.ui

import com.example.ageinmotionv2.R

enum class WidgetTheme(
    val label: String,
    val bgDrawableRes: Int,
    val isLightText: Boolean
) {
    OledBlack(
        label = "OLED Black",
        bgDrawableRes = R.drawable.widget_bg_oled,
        isLightText = true
    ),
    FrostedDark(
        label = "Frosted Dark",
        bgDrawableRes = R.drawable.widget_bg_frosted_dark,
        isLightText = true
    ),
    FrostedLight(
        label = "Frosted Light",
        bgDrawableRes = R.drawable.widget_bg_frosted_light,
        isLightText = false
    ),
    Transparent(
        label = "Transparent",
        bgDrawableRes = R.drawable.widget_bg_transparent,
        isLightText = true
    );

    companion object {
        val Default = OledBlack
    }
}
