package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.VoiceLanguage
import com.example.ui.theme.ListeningCoral
import com.example.ui.theme.SaffronBorder
import com.example.ui.theme.SaffronGold
import com.example.ui.theme.SaffronPrimary
import com.example.ui.theme.SolarAmber
import com.example.ui.theme.fontForScript

@Composable
fun FloatingInputBar(
    inputText: String,
    isGenerating: Boolean,
    isListening: Boolean,
    voiceLanguage: VoiceLanguage,
    partialVoiceText: String,
    onInputChanged: (String) -> Unit,
    onSendClick: () -> Unit,
    onStopClick: () -> Unit,
    onMicClick: () -> Unit,
    onToggleVoiceLanguage: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var isFocused by remember { mutableStateOf(false) }
    val canSend = inputText.isNotBlank()

    val borderColor by animateColorAsState(
        targetValue = when {
            isListening -> ListeningCoral.copy(alpha = 0.85f)
            isFocused -> SaffronPrimary.copy(alpha = 0.8f)
            else -> MaterialTheme.colorScheme.outlineVariant
        },
        label = "input_border_color",
    )

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        // Active voice listening ribbon with waveform & Hindi/English toggle
        AnimatedVisibility(
            visible = isListening,
            enter = expandVertically() + fadeIn(),
            exit = shrinkVertically() + fadeOut(),
        ) {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                border = BorderStroke(1.dp, ListeningCoral.copy(alpha = 0.45f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 14.dp, end = 6.dp, top = 4.dp, bottom = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    VoiceWaveformBars(color = SaffronPrimary)
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (voiceLanguage == VoiceLanguage.HINDI) {
                                stringResource(R.string.voice_listening_hi)
                            } else {
                                stringResource(R.string.voice_listening_en)
                            },
                            style = MaterialTheme.typography.labelLarge,
                            color = SolarAmber,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        if (partialVoiceText.isNotBlank()) {
                            Text(
                                text = partialVoiceText,
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontFamily = fontForScript(partialVoiceText),
                                ),
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                    VoiceLanguageTogglePill(
                        language = voiceLanguage,
                        onClick = onToggleVoiceLanguage,
                    )
                }
            }
        }

        // Main floating pill composer
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = MaterialTheme.colorScheme.surfaceContainer,
            border = BorderStroke(1.dp, borderColor),
            tonalElevation = 6.dp,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 18.dp, end = 6.dp, top = 6.dp, bottom = 6.dp),
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 44.dp, max = 128.dp)
                        .padding(vertical = 10.dp),
                    contentAlignment = Alignment.CenterStart,
                ) {
                    if (inputText.isEmpty()) {
                        Text(
                            text = stringResource(R.string.input_placeholder),
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    BasicTextField(
                        value = inputText,
                        onValueChange = onInputChanged,
                        modifier = Modifier
                            .fillMaxWidth()
                            .onFocusChanged { isFocused = it.isFocused }
                            .testTag("chat_input_field"),
                        textStyle = MaterialTheme.typography.bodyLarge.copy(
                            color = MaterialTheme.colorScheme.onBackground,
                            fontFamily = fontForScript(inputText),
                        ),
                        cursorBrush = SolidColor(SaffronGold),
                        maxLines = 5,
                        keyboardOptions = KeyboardOptions(
                            capitalization = KeyboardCapitalization.Sentences,
                            imeAction = ImeAction.Send,
                        ),
                        keyboardActions = KeyboardActions(
                            onSend = {
                                if (canSend && !isGenerating) onSendClick()
                            },
                        ),
                    )
                }

                // Voice dictation mic button (48.dp default IconButton target)
                IconButton(
                    onClick = onMicClick,
                    modifier = Modifier.testTag("voice_input_button"),
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(
                                if (isListening) ListeningCoral.copy(alpha = 0.2f)
                                else Color.Transparent,
                            )
                            .border(
                                width = if (isListening) 1.dp else 0.dp,
                                color = if (isListening) ListeningCoral else Color.Transparent,
                                shape = CircleShape,
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = if (isListening) Icons.Rounded.Stop else Icons.Rounded.Mic,
                            contentDescription = stringResource(
                                if (isListening) R.string.cd_voice_stop else R.string.cd_voice_input,
                            ),
                            tint = if (isListening) ListeningCoral else SaffronGold,
                            modifier = Modifier.size(21.dp),
                        )
                    }
                }

                // Send / Stop primary action button (48.dp default IconButton target)
                if (isGenerating) {
                    IconButton(
                        onClick = onStopClick,
                        modifier = Modifier.testTag("stop_button"),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.surfaceContainerHighest)
                                .border(1.dp, SaffronBorder, CircleShape),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Stop,
                                contentDescription = stringResource(R.string.cd_stop_generating),
                                tint = SaffronGold,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }
                } else {
                    IconButton(
                        onClick = onSendClick,
                        enabled = canSend,
                        modifier = Modifier.testTag("send_button"),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(
                                    brush = if (canSend) {
                                        Brush.linearGradient(listOf(SaffronPrimary, SolarAmber))
                                    } else {
                                        Brush.linearGradient(
                                            listOf(
                                                MaterialTheme.colorScheme.surfaceContainerHighest,
                                                MaterialTheme.colorScheme.surfaceContainerHighest,
                                            ),
                                        )
                                    },
                                ),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.Send,
                                contentDescription = stringResource(R.string.cd_send_message),
                                tint = if (canSend) {
                                    MaterialTheme.colorScheme.onPrimary
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                                },
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun VoiceLanguageTogglePill(
    language: VoiceLanguage,
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(50))
            .background(MaterialTheme.colorScheme.surfaceContainerHigh)
            .border(1.dp, SaffronBorder.copy(alpha = 0.5f), RoundedCornerShape(50))
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 6.dp)
            .testTag("voice_language_toggle"),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = if (language == VoiceLanguage.HINDI) {
                stringResource(R.string.voice_lang_hindi)
            } else {
                stringResource(R.string.voice_lang_english)
            },
            style = MaterialTheme.typography.labelMedium,
            color = SolarAmber,
        )
    }
}
