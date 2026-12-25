package com.example.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.SaffronGold
import com.example.ui.theme.fontForScript

/**
 * Lightweight, safe renderer for AI markdown-style formatting:
 * supports bold (**text**), italic (*text*), bullet points (• / -), and streaming cursor.
 */
@Composable
fun FormattedAiText(
    text: String,
    isStreaming: Boolean,
    textColor: Color = MaterialTheme.colorScheme.onSurface,
    accentColor: Color = SaffronGold,
    modifier: Modifier = Modifier,
) {
    val lines = remember(text) { text.split("\n") }
    val scriptFont = remember(text) { fontForScript(text) }

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        lines.forEachIndexed { index, rawLine ->
            val trimmed = rawLine.trim()
            val isLastLine = index == lines.lastIndex

            when {
                trimmed.isEmpty() -> {
                    Box(modifier = Modifier.size(4.dp))
                }

                trimmed.startsWith("• ") || trimmed.startsWith("- ") -> {
                    val body = trimmed.removePrefix("• ").removePrefix("- ")
                    val styled = buildInlineMarkdown(
                        text = body,
                        accentColor = accentColor,
                        appendCursor = isStreaming && isLastLine,
                    )
                    Row(
                        modifier = Modifier.padding(start = 4.dp),
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .padding(top = 9.dp)
                                .size(5.dp)
                                .clip(CircleShape)
                                .background(accentColor),
                        )
                        Text(
                            text = styled,
                            style = MaterialTheme.typography.bodyLarge.copy(
                                fontFamily = scriptFont,
                                lineHeight = 24.sp,
                            ),
                            color = textColor,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }

                else -> {
                    val styled = buildInlineMarkdown(
                        text = trimmed,
                        accentColor = accentColor,
                        appendCursor = isStreaming && isLastLine,
                    )
                    val isNoticeLine = trimmed.startsWith("[") && trimmed.endsWith("]") ||
                        trimmed.startsWith("**[") && trimmed.endsWith("]**")
                    Text(
                        text = styled,
                        style = if (isNoticeLine) {
                            MaterialTheme.typography.labelMedium.copy(
                                fontFamily = scriptFont,
                                lineHeight = 18.sp,
                            )
                        } else {
                            MaterialTheme.typography.bodyLarge.copy(
                                fontFamily = scriptFont,
                                lineHeight = 24.sp,
                            )
                        },
                        color = if (isNoticeLine) accentColor else textColor,
                    )
                }
            }
        }
    }
}

private fun buildInlineMarkdown(
    text: String,
    accentColor: Color,
    appendCursor: Boolean,
): AnnotatedString = buildAnnotatedString {
    var i = 0
    while (i < text.length) {
        when {
            text.startsWith("**", i) -> {
                val end = text.indexOf("**", i + 2)
                if (end != -1) {
                    pushStyle(SpanStyle(fontWeight = FontWeight.SemiBold))
                    append(text.substring(i + 2, end))
                    pop()
                    i = end + 2
                } else {
                    append(text[i])
                    i++
                }
            }

            text[i] == '*' -> {
                val end = text.indexOf('*', i + 1)
                if (end != -1) {
                    pushStyle(SpanStyle(fontStyle = FontStyle.Italic))
                    append(text.substring(i + 1, end))
                    pop()
                    i = end + 1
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

    if (appendCursor) {
        pushStyle(SpanStyle(color = accentColor, fontWeight = FontWeight.Bold))
        append(" ▍")
        pop()
    }
}
