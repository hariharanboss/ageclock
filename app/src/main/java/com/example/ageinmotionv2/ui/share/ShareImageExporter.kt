package com.example.ageinmotionv2.ui.share

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.core.content.FileProvider
import com.example.ageinmotionv2.update.GitHubUpdater
import java.io.File
import java.io.FileOutputStream
import java.util.Locale

object ShareImageExporter {

    fun renderCardBitmap(
        data: ShareCardData,
        format: CardFormat,
        theme: CardTheme
    ): Bitmap {
        val width = format.exportWidth
        val height = format.exportHeight
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        // Palette setup based on selected theme
        val (bgStartColor, bgEndColor, accentColor, textColor, subTextColor, cardBgColor, cardBorderColor) = when (theme) {
            CardTheme.OLED_MIDNIGHT -> Tuple7(
                Color.parseColor("#090A0F"),
                Color.parseColor("#0F111A"),
                Color.parseColor("#00E5FF"), // Neon Cyan
                Color.parseColor("#FFFFFF"),
                Color.parseColor("#8E99A8"),
                Color.parseColor("#151824"),
                Color.parseColor("#262D3D")
            )
            CardTheme.COSMIC_NEBULA -> Tuple7(
                Color.parseColor("#0F0B1E"),
                Color.parseColor("#1D123A"),
                Color.parseColor("#B388FF"), // Electric Violet
                Color.parseColor("#FFFFFF"),
                Color.parseColor("#A89CC4"),
                Color.parseColor("#251944"),
                Color.parseColor("#3D2D68")
            )
            CardTheme.GOLDEN_HOUR -> Tuple7(
                Color.parseColor("#121110"),
                Color.parseColor("#1C1917"),
                Color.parseColor("#E5C07B"), // Champagne Gold
                Color.parseColor("#FFFFFF"),
                Color.parseColor("#A39E93"),
                Color.parseColor("#24201D"),
                Color.parseColor("#3E3832")
            )
            CardTheme.MINIMALIST_LIGHT -> Tuple7(
                Color.parseColor("#F5F6F8"),
                Color.parseColor("#FFFFFF"),
                Color.parseColor("#1A1D20"), // Obsidian Dark
                Color.parseColor("#111315"),
                Color.parseColor("#6B7280"),
                Color.parseColor("#EAEDF2"),
                Color.parseColor("#D4D8E2")
            )
        }

        // 1. Draw Background Gradient
        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                0f, 0f, 0f, height.toFloat(),
                bgStartColor, bgEndColor,
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), bgPaint)

        // Subtle decorative ambient radial glow at top
        val glowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = RadialGradient(
                width / 2f, height * 0.28f, width * 0.65f,
                accentColor and 0x33FFFFFF, Color.TRANSPARENT,
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawCircle(width / 2f, height * 0.28f, width * 0.65f, glowPaint)

        val isStory = format == CardFormat.STORY_9_16
        val paddingX = 80f
        var currentY = if (isStory) 160f else 100f

        // 2. Header Brand Badge
        val badgeHeight = 48f
        val badgeWidth = 320f
        val badgeX = (width - badgeWidth) / 2f
        val badgeRect = RectF(badgeX, currentY, badgeX + badgeWidth, currentY + badgeHeight)

        val badgePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = cardBgColor
            style = Paint.Style.FILL
        }
        val badgeBorderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = cardBorderColor
            style = Paint.Style.STROKE
            strokeWidth = 3f
        }
        canvas.drawRoundRect(badgeRect, 24f, 24f, badgePaint)
        canvas.drawRoundRect(badgeRect, 24f, 24f, badgeBorderPaint)

        val badgeTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = accentColor
            textSize = 22f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
            letterSpacing = 0.12f
        }
        canvas.drawText("⚡ AGE IN MOTION", width / 2f, currentY + 32f, badgeTextPaint)

        currentY += if (isStory) 130f else 85f

        // 3. Subtitle / Label
        val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = subTextColor
            textSize = 26f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
            letterSpacing = 0.15f
        }
        canvas.drawText("I HAVE BEEN ALIVE FOR", width / 2f, currentY, labelPaint)

        currentY += if (isStory) 100f else 80f

        // 4. Hero Decimal Age Digits
        val ageDigits = String.format(Locale.US, "%.9f", data.ageYears)
        val heroTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = textColor
            textSize = if (isStory) 82f else 74f
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText(ageDigits, width / 2f, currentY, heroTextPaint)

        currentY += if (isStory) 55f else 45f

        // "YEARS ON EARTH"
        val yearsLabelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = accentColor
            textSize = 30f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
            letterSpacing = 0.2f
        }
        canvas.drawText("YEARS ON EARTH", width / 2f, currentY, yearsLabelPaint)

        currentY += if (isStory) 120f else 85f

        // 5. Metric Grid Cards (Days, Hours, Seconds)
        val cardSpacing = 24f
        val availableWidth = width - (paddingX * 2)
        val cardWidth = (availableWidth - (cardSpacing * 2)) / 3f
        val metricCardHeight = if (isStory) 180f else 150f

        val metricLabels = listOf("DAYS", "HOURS", "SECONDS")
        val metricValues = listOf(
            String.format(Locale.US, "%,d", data.totalDays),
            String.format(Locale.US, "%,d", data.totalHours),
            String.format(Locale.US, "%,d", data.totalSeconds)
        )

        val cardBgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = cardBgColor
            style = Paint.Style.FILL
        }
        val cardBorderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = cardBorderColor
            style = Paint.Style.STROKE
            strokeWidth = 3f
        }
        val cardValPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = textColor
            textSize = if (isStory) 34f else 30f
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        val cardLblPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = subTextColor
            textSize = 20f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
            letterSpacing = 0.1f
        }

        for (i in 0..2) {
            val left = paddingX + (i * (cardWidth + cardSpacing))
            val right = left + cardWidth
            val top = currentY
            val bottom = top + metricCardHeight
            val rect = RectF(left, top, right, bottom)

            canvas.drawRoundRect(rect, 24f, 24f, cardBgPaint)
            canvas.drawRoundRect(rect, 24f, 24f, cardBorderPaint)

            canvas.drawText(metricValues[i], left + (cardWidth / 2f), top + (metricCardHeight * 0.48f), cardValPaint)
            canvas.drawText(metricLabels[i], left + (cardWidth / 2f), top + (metricCardHeight * 0.78f), cardLblPaint)
        }

        currentY += metricCardHeight + (if (isStory) 90f else 60f)

        // 6. Life Progress Bar
        val progressBoxWidth = availableWidth
        val progressBoxHeight = if (isStory) 140f else 110f
        val progressRect = RectF(paddingX, currentY, paddingX + progressBoxWidth, currentY + progressBoxHeight)

        canvas.drawRoundRect(progressRect, 24f, 24f, cardBgPaint)
        canvas.drawRoundRect(progressRect, 24f, 24f, cardBorderPaint)

        val progressTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = subTextColor
            textSize = 22f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            letterSpacing = 0.08f
        }
        val pctFormatted = String.format(Locale.US, "%.1f%% OF 80-YR LIFE JOURNEY", data.lifePercentage)
        canvas.drawText(pctFormatted, paddingX + 32f, currentY + 45f, progressTextPaint)

        // The actual bar
        val barTrackTop = currentY + (if (isStory) 72f else 60f)
        val barHeight = 22f
        val barMaxWidth = progressBoxWidth - 64f
        val trackRect = RectF(paddingX + 32f, barTrackTop, paddingX + 32f + barMaxWidth, barTrackTop + barHeight)

        val trackPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = cardBorderColor
            style = Paint.Style.FILL
        }
        canvas.drawRoundRect(trackRect, 11f, 11f, trackPaint)

        val fillWidth = (barMaxWidth * (data.lifePercentage / 100.0).coerceIn(0.02, 1.0)).toFloat()
        val fillRect = RectF(paddingX + 32f, barTrackTop, paddingX + 32f + fillWidth, barTrackTop + barHeight)
        val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = accentColor
            style = Paint.Style.FILL
        }
        canvas.drawRoundRect(fillRect, 11f, 11f, fillPaint)

        currentY += progressBoxHeight + (if (isStory) 110f else 65f)

        // 7. Reflective Quote (especially nice on Story format)
        if (isStory) {
            val quotePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = subTextColor
                textSize = 28f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.ITALIC)
                textAlign = Paint.Align.CENTER
            }
            canvas.drawText("“Every second is an unrepeatable chapter in motion.”", width / 2f, currentY, quotePaint)
            currentY += 80f
        }

        // 8. Footer Watermark / App Branding
        val footerY = height - (if (isStory) 100f else 70f)
        val footerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = subTextColor
            textSize = 24f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
            textAlign = Paint.Align.CENTER
            letterSpacing = 0.08f
        }
        canvas.drawText("AgeClock App • Born ${data.birthDateFormatted}", width / 2f, footerY, footerPaint)

        return bitmap
    }

    fun saveToCacheAndGetUri(context: Context, bitmap: Bitmap): Uri {
        val cacheFolder = File(context.cacheDir, "shared_images").apply { mkdirs() }
        val imageFile = File(cacheFolder, "AgeClock_Story_${System.currentTimeMillis()}.png")
        FileOutputStream(imageFile).use { out ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
        }
        return FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            imageFile
        )
    }

    fun shareCard(context: Context, bitmap: Bitmap) {
        val uri = saveToCacheAndGetUri(context, bitmap)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "image/png"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, "My Exact Age in Motion")
            putExtra(
                Intent.EXTRA_TEXT,
                "Tracking my life in continuous motion with AgeClock! ⏳\n${GitHubUpdater.WEBSITE_URL}"
            )
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        val chooser = Intent.createChooser(intent, "Share Your Age Card")
        chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(chooser)
    }

    fun saveToGallery(context: Context, bitmap: Bitmap): Boolean {
        val filename = "AgeClock_${System.currentTimeMillis()}.png"
        val resolver = context.contentResolver

        val values = ContentValues().apply {
            put(MediaStore.Images.Media.DISPLAY_NAME, filename)
            put(MediaStore.Images.Media.MIME_TYPE, "image/png")
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                put(MediaStore.Images.Media.RELATIVE_PATH, Environment.DIRECTORY_PICTURES + "/AgeClock")
                put(MediaStore.Images.Media.IS_PENDING, 1)
            }
        }

        val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values) ?: return false

        return try {
            resolver.openOutputStream(uri)?.use { stream ->
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, stream)
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                values.clear()
                values.put(MediaStore.Images.Media.IS_PENDING, 0)
                resolver.update(uri, values, null, null)
            }
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }
}

private data class Tuple7<A, B, C, D, E, F, G>(
    val a: A, val b: B, val c: C, val d: D, val e: E, val f: F, val g: G
)
