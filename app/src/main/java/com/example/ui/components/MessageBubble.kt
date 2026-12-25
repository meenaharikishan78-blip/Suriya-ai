package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.ChatMessage
import com.example.model.MessageSender
import com.example.ui.theme.SaffronBorder
import com.example.ui.theme.SaffronContainerDark
import com.example.ui.theme.SaffronGold
import com.example.ui.theme.SuccessEmerald
import com.example.ui.theme.fontForScript

@Composable
fun MessageBubbleItem(
    message: ChatMessage,
    isCopied: Boolean,
    onCopy: (ChatMessage) -> Unit,
    onShare: (ChatMessage) -> Unit,
    modifier: Modifier = Modifier,
) {
    if (message.sender == MessageSender.USER) {
        UserMessageBubble(
            message = message,
            modifier = modifier,
        )
    } else {
        AssistantMessageBubble(
            message = message,
            isCopied = isCopied,
            onCopy = onCopy,
            onShare = onShare,
            modifier = modifier,
        )
    }
}

@Composable
private fun UserMessageBubble(
    message: ChatMessage,
    modifier: Modifier = Modifier,
) {
    val scriptFont = remember(message.content) { fontForScript(message.content) }

    Box(
        modifier = modifier.fillMaxWidth(),
        contentAlignment = Alignment.CenterEnd,
    ) {
        Surface(
            shape = RoundedCornerShape(
                topStart = 20.dp,
                topEnd = 20.dp,
                bottomStart = 20.dp,
                bottomEnd = 6.dp,
            ),
            color = SaffronContainerDark,
            border = BorderStroke(1.dp, SaffronBorder.copy(alpha = 0.55f)),
            modifier = Modifier
                .widthIn(max = 310.dp)
                .testTag("user_message_bubble"),
        ) {
            Text(
                text = message.content,
                style = MaterialTheme.typography.bodyLarge.copy(fontFamily = scriptFont),
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            )
        }
    }
}

@Composable
private fun AssistantMessageBubble(
    message: ChatMessage,
    isCopied: Boolean,
    onCopy: (ChatMessage) -> Unit,
    onShare: (ChatMessage) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .testTag("assistant_message_bubble"),
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // Radiant mini Surya avatar
        Box(
            modifier = Modifier
                .padding(top = 2.dp)
                .size(32.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                .border(1.dp, SaffronBorder.copy(alpha = 0.5f), CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            SuryaSunIcon(
                size = 24.dp,
                animateGlow = message.isStreaming,
            )
        }

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            if (message.content.isBlank() && message.isStreaming) {
                SuryaTypingIndicator(
                    modifier = Modifier.padding(top = 6.dp, bottom = 6.dp),
                )
            } else {
                FormattedAiText(
                    text = message.content,
                    isStreaming = message.isStreaming,
                    textColor = MaterialTheme.colorScheme.onBackground,
                    accentColor = SaffronGold,
                )
            }

            // Copy, Share & sample-mode notice bar once streaming completes
            if (!message.isStreaming && message.content.isNotBlank()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    IconButton(
                        onClick = { onCopy(message) },
                        modifier = Modifier.testTag("copy_response_button"),
                    ) {
                        AnimatedContent(
                            targetState = isCopied,
                            transitionSpec = { fadeIn() togetherWith fadeOut() },
                            label = "copy_icon_state",
                        ) { copied ->
                            Icon(
                                imageVector = if (copied) Icons.Rounded.Check else Icons.Outlined.ContentCopy,
                                contentDescription = stringResource(
                                    if (copied) R.string.cd_copied_response else R.string.cd_copy_response,
                                ),
                                tint = if (copied) SuccessEmerald else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(19.dp),
                            )
                        }
                    }

                    IconButton(
                        onClick = { onShare(message) },
                        modifier = Modifier.testTag("share_response_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Share,
                            contentDescription = stringResource(R.string.cd_share_response),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(19.dp),
                        )
                    }

                    Spacer(modifier = Modifier.weight(1f))

                    if (message.isSampleResponse) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(MaterialTheme.colorScheme.surfaceContainer)
                                .border(
                                    width = 0.8.dp,
                                    color = MaterialTheme.colorScheme.outline,
                                    shape = RoundedCornerShape(50),
                                )
                                .padding(horizontal = 8.dp, vertical = 4.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Info,
                                contentDescription = null,
                                tint = SaffronGold,
                                modifier = Modifier.size(12.dp),
                            )
                            Text(
                                text = stringResource(R.string.badge_sample_short),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                            )
                        }
                    }
                }
            }
        }
    }
}
