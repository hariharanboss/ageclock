package com.example.ageinmotionv2.ui.update

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.sp

/**
 * Converts GitHub Releases Markdown into styled [AnnotatedString] text without literal `*`, `#`, or backticks.
 */
fun formatReleaseNotes(
    markdown: String,
    headingColor: Color,
    emphasisColor: Color,
    codeColor: Color,
    codeBackground: Color
): AnnotatedString {
    val lines = markdown.replace("\r\n", "\n").trim().lines()
    return buildAnnotatedString {
        var needsBreak = false
        for (rawLine in lines) {
            val line = rawLine.trim()
            if (line.isBlank()) {
                if (length > 0 && !toString().endsWith("\n\n")) {
                    append("\n")
                    needsBreak = false
                }
                continue
            }

            if (needsBreak) {
                append("\n")
            }

            when {
                line.startsWith("#") -> {
                    val headingText = line.trimStart('#').trim()
                    if (headingText.isNotEmpty()) {
                        withStyle(
                            SpanStyle(
                                color = headingColor,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 13.5.sp
                            )
                        ) {
                            appendInlineMarkdown(headingText, emphasisColor, codeColor, codeBackground)
                        }
                    }
                }

                line.startsWith("- ") || line.startsWith("* ") -> {
                    val itemText = line.drop(2).trim()
                    withStyle(SpanStyle(color = headingColor, fontWeight = FontWeight.Bold)) {
                        append("• ")
                    }
                    appendInlineMarkdown(itemText, emphasisColor, codeColor, codeBackground)
                }

                else -> {
                    appendInlineMarkdown(line, emphasisColor, codeColor, codeBackground)
                }
            }
            needsBreak = true
        }
    }
}

private fun AnnotatedString.Builder.appendInlineMarkdown(
    text: String,
    emphasisColor: Color,
    codeColor: Color,
    codeBackground: Color
) {
    var i = 0
    while (i < text.length) {
        when {
            text.startsWith("**", i) -> {
                val close = text.indexOf("**", i + 2)
                if (close > i + 2) {
                    val inner = text.substring(i + 2, close)
                    withStyle(SpanStyle(color = emphasisColor, fontWeight = FontWeight.SemiBold)) {
                        appendInlineMarkdown(inner, emphasisColor, codeColor, codeBackground)
                    }
                    i = close + 2
                } else {
                    append(text[i])
                    i++
                }
            }

            text[i] == '`' -> {
                val close = text.indexOf('`', i + 1)
                if (close > i + 1) {
                    val code = text.substring(i + 1, close)
                    withStyle(
                        SpanStyle(
                            fontFamily = FontFamily.Monospace,
                            color = codeColor,
                            background = codeBackground,
                            fontSize = 11.5.sp
                        )
                    ) {
                        append(" $code ")
                    }
                    i = close + 1
                } else {
                    append(text[i])
                    i++
                }
            }

            text[i] == '[' -> {
                val labelClose = text.indexOf(']', i + 1)
                if (labelClose > i + 1 && labelClose + 1 < text.length && text[labelClose + 1] == '(') {
                    val urlClose = text.indexOf(')', labelClose + 2)
                    if (urlClose > labelClose + 2) {
                        val label = text.substring(i + 1, labelClose)
                        withStyle(SpanStyle(color = emphasisColor, fontWeight = FontWeight.Medium)) {
                            append(label)
                        }
                        i = urlClose + 1
                    } else {
                        append(text[i])
                        i++
                    }
                } else {
                    append(text[i])
                    i++
                }
            }

            text[i] == '*' -> {
                val close = text.indexOf('*', i + 1)
                if (close > i + 1) {
                    val inner = text.substring(i + 1, close)
                    withStyle(SpanStyle(fontStyle = FontStyle.Italic)) {
                        append(inner)
                    }
                    i = close + 1
                } else {
                    append(text[i])
                    i++
                }
            }

            else -> {
                append(text[i])
                i++
            }
        }
    }
}
