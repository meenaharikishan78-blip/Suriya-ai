package com.example.ui.screens

import android.Manifest
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.speech.SpeechRecognizer
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AddComment
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.R
import com.example.model.ChatMessage
import com.example.model.VoiceLanguage
import com.example.ui.components.FloatingInputBar
import com.example.ui.components.MessageBubbleItem
import com.example.ui.components.SuryaSunIcon
import com.example.ui.theme.SaffronBorder
import com.example.ui.theme.SaffronGold
import com.example.ui.theme.SaffronPrimary
import com.example.ui.theme.SolarAmber
import com.example.ui.viewmodel.ChatViewModel
import com.example.voice.VoiceInputManager
import kotlinx.coroutines.launch

@Composable
fun SuryaChatScreen(
    viewModel: ChatViewModel = viewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()
    val listState = rememberLazyListState()

    val copiedSnackbar = stringResource(R.string.snackbar_copied)
    val newChatSnackbar = stringResource(R.string.snackbar_new_chat)
    val shareTitle = stringResource(R.string.share_chooser_title)
    val voiceUnavailable = stringResource(R.string.voice_unavailable)
    val voicePermissionDenied = stringResource(R.string.voice_permission_denied)
    val voiceNoMatch = stringResource(R.string.voice_no_match)

    val voiceManager = remember(context) {
        VoiceInputManager(
            context = context,
            onPartialResult = viewModel::onPartialVoiceResult,
            onFinalResult = viewModel::onFinalVoiceResult,
            onError = { errorCode ->
                val message = when (errorCode) {
                    SpeechRecognizer.ERROR_NO_MATCH,
                    SpeechRecognizer.ERROR_SPEECH_TIMEOUT,
                    -> voiceNoMatch
                    else -> voiceUnavailable
                }
                coroutineScope.launch { snackbarHostState.showSnackbar(message) }
            },
            onStateChanged = viewModel::onListeningStateChanged,
        )
    }

    DisposableEffect(voiceManager) {
        onDispose { voiceManager.stopListening() }
    }

    val recordAudioPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        if (granted) {
            if (voiceManager.isAvailable()) {
                voiceManager.startListening(uiState.voiceLanguage)
            } else {
                coroutineScope.launch { snackbarHostState.showSnackbar(voiceUnavailable) }
            }
        } else {
            coroutineScope.launch { snackbarHostState.showSnackbar(voicePermissionDenied) }
        }
    }

    val handleMicClick: () -> Unit = {
        if (uiState.isListening) {
            voiceManager.stopListening()
        } else {
            val hasPermission = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.RECORD_AUDIO,
            ) == PackageManager.PERMISSION_GRANTED
            if (hasPermission) {
                if (voiceManager.isAvailable()) {
                    keyboardController?.hide()
                    voiceManager.startListening(uiState.voiceLanguage)
                } else {
                    coroutineScope.launch { snackbarHostState.showSnackbar(voiceUnavailable) }
                }
            } else {
                recordAudioPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
            }
        }
    }

    val handleCopy: (ChatMessage) -> Unit = { msg ->
        copyToClipboard(context, msg.content)
        viewModel.markMessageCopied(msg.id)
        coroutineScope.launch {
            snackbarHostState.showSnackbar(copiedSnackbar)
        }
    }

    val handleShare: (ChatMessage) -> Unit = { msg ->
        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, msg.content)
        }
        val chooser = Intent.createChooser(sendIntent, shareTitle)
        context.startActivity(chooser)
    }

    // Smooth auto-scrolling as messages arrive and stream
    val lastMessageLength = uiState.messages.lastOrNull()?.content?.length ?: 0
    LaunchedEffect(uiState.messages.size, lastMessageLength) {
        if (uiState.messages.isNotEmpty()) {
            listState.animateScrollToItem(uiState.messages.lastIndex)
        }
    }

    val showScrollToBottom by remember {
        derivedStateOf {
            val lastVisible = listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0
            uiState.messages.isNotEmpty() && lastVisible < uiState.messages.lastIndex - 1
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = {
            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier
                    .imePadding()
                    .navigationBarsPadding()
                    .padding(bottom = 8.dp),
            )
        },
        topBar = {
            SuryaTopHeader(
                hasMessages = uiState.messages.isNotEmpty(),
                onNewChatClick = {
                    voiceManager.stopListening()
                    val hadMessages = uiState.messages.isNotEmpty()
                    viewModel.startNewChat()
                    if (hadMessages) {
                        coroutineScope.launch {
                            snackbarHostState.showSnackbar(newChatSnackbar)
                        }
                    }
                },
            )
        },
    ) { innerPadding ->
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            MaterialTheme.colorScheme.background,
                            MaterialTheme.colorScheme.surface.copy(alpha = 0.65f),
                            MaterialTheme.colorScheme.background,
                        ),
                    ),
                )
                .padding(innerPadding),
        ) {
            val contentMaxWidth = 720.dp

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = contentMaxWidth)
                    .align(Alignment.Center)
                    .imePadding()
                    .navigationBarsPadding(),
            ) {
                // Concise Preview Mode notice shown when Firebase was declined
                AnimatedVisibility(visible = uiState.showPreviewNotice) {
                    PreviewModeNoticeBanner(
                        onDismiss = viewModel::dismissPreviewNotice,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
                    )
                }

                // Main content switches cleanly between Welcome and active Chat
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                ) {
                    AnimatedContent(
                        targetState = uiState.messages.isEmpty(),
                        transitionSpec = { fadeIn() togetherWith fadeOut() },
                        label = "welcome_chat_switch",
                    ) { isEmpty ->
                        if (isEmpty) {
                            WelcomeSection(
                                onQuickPromptSelected = { prompt ->
                                    keyboardController?.hide()
                                    viewModel.sendMessage(overridePrompt = prompt)
                                },
                                modifier = Modifier.fillMaxSize(),
                            )
                        } else {
                            LazyColumn(
                                state = listState,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .testTag("chat_messages_list"),
                                contentPadding = PaddingValues(
                                    horizontal = 16.dp,
                                    vertical = 16.dp,
                                ),
                                verticalArrangement = Arrangement.spacedBy(20.dp),
                            ) {
                                items(
                                    items = uiState.messages,
                                    key = { it.id },
                                ) { message ->
                                    MessageBubbleItem(
                                        message = message,
                                        isCopied = uiState.copiedMessageId == message.id,
                                        onCopy = handleCopy,
                                        onShare = handleShare,
                                    )
                                }
                            }
                        }
                    }

                    // Scroll-to-latest pill button when scrolled up in a long chat
                    androidx.compose.animation.AnimatedVisibility(
                        visible = showScrollToBottom,
                        enter = scaleIn() + fadeIn(),
                        exit = scaleOut() + fadeOut(),
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = 12.dp),
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.surfaceContainerHigh,
                            border = BorderStroke(1.dp, SaffronBorder.copy(alpha = 0.6f)),
                            tonalElevation = 6.dp,
                            modifier = Modifier.testTag("scroll_to_bottom_button"),
                        ) {
                            IconButton(
                                onClick = {
                                    coroutineScope.launch {
                                        if (uiState.messages.isNotEmpty()) {
                                            listState.animateScrollToItem(uiState.messages.lastIndex)
                                        }
                                    }
                                },
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.KeyboardArrowDown,
                                    contentDescription = stringResource(R.string.cd_scroll_to_bottom),
                                    tint = SaffronGold,
                                    modifier = Modifier.size(22.dp),
                                )
                            }
                        }
                    }
                }

                // Bottom Floating Composer Bar
                FloatingInputBar(
                    inputText = uiState.inputText,
                    isGenerating = uiState.isGenerating,
                    isListening = uiState.isListening,
                    voiceLanguage = uiState.voiceLanguage,
                    partialVoiceText = uiState.partialVoiceText,
                    onInputChanged = viewModel::onInputChanged,
                    onSendClick = {
                        voiceManager.stopListening()
                        keyboardController?.hide()
                        viewModel.sendMessage()
                    },
                    onStopClick = viewModel::stopGenerating,
                    onMicClick = handleMicClick,
                    onToggleVoiceLanguage = {
                        val wasListening = uiState.isListening
                        val nextLang = if (uiState.voiceLanguage == VoiceLanguage.HINDI) {
                            VoiceLanguage.ENGLISH_INDIA
                        } else {
                            VoiceLanguage.HINDI
                        }
                        viewModel.toggleVoiceLanguage()
                        if (wasListening) {
                            voiceManager.startListening(nextLang)
                        }
                    },
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                )
            }
        }
    }
}

@Composable
private fun SuryaTopHeader(
    hasMessages: Boolean,
    onNewChatClick: () -> Unit,
) {
    Surface(
        color = MaterialTheme.colorScheme.background.copy(alpha = 0.94f),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.windowInsetsPadding(WindowInsets.statusBars)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 10.dp, top = 8.dp, bottom = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                SuryaSunIcon(
                    size = 34.dp,
                    animateGlow = true,
                    contentDesc = stringResource(R.string.cd_surya_logo),
                )

                Spacer(modifier = Modifier.size(10.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.header_title),
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold,
                            brush = Brush.linearGradient(
                                listOf(SolarAmber, SaffronPrimary),
                            ),
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = stringResource(R.string.header_tagline),
                        style = MaterialTheme.typography.labelSmall.copy(
                            letterSpacing = 0.4.sp,
                        ),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                    )
                }

                // New Chat button with generous 48.dp touch target
                Surface(
                    shape = RoundedCornerShape(50),
                    color = if (hasMessages) {
                        MaterialTheme.colorScheme.surfaceContainerHigh
                    } else {
                        MaterialTheme.colorScheme.surfaceContainer
                    },
                    border = BorderStroke(
                        width = 1.dp,
                        color = if (hasMessages) SaffronBorder.copy(alpha = 0.65f)
                        else MaterialTheme.colorScheme.outline,
                    ),
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .clickable(onClick = onNewChatClick)
                        .testTag("new_chat_button"),
                ) {
                    Row(
                        modifier = Modifier
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.AddComment,
                            contentDescription = stringResource(R.string.cd_new_chat),
                            tint = if (hasMessages) SaffronGold else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(16.dp),
                        )
                        Text(
                            text = stringResource(R.string.action_new_chat),
                            style = MaterialTheme.typography.labelLarge,
                            color = if (hasMessages) {
                                MaterialTheme.colorScheme.onBackground
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            },
                            maxLines = 1,
                        )
                    }
                }
            }

            // Ultra-fine warm gradient divider line
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                Color.Transparent,
                                SaffronBorder.copy(alpha = 0.4f),
                                MaterialTheme.colorScheme.outline,
                                SaffronBorder.copy(alpha = 0.4f),
                                Color.Transparent,
                            ),
                        ),
                    ),
            )
        }
    }
}

@Composable
private fun PreviewModeNoticeBanner(
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(MaterialTheme.colorScheme.surfaceContainer)
            .border(1.dp, SaffronBorder.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
            .padding(start = 12.dp, end = 4.dp, top = 4.dp, bottom = 4.dp)
            .testTag("preview_mode_notice"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Icon(
            imageVector = Icons.Outlined.Info,
            contentDescription = null,
            tint = SaffronGold,
            modifier = Modifier.size(16.dp),
        )
        Text(
            text = stringResource(R.string.notice_preview_mode),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(1f),
        )
        IconButton(
            onClick = onDismiss,
            modifier = Modifier.testTag("dismiss_notice_button"),
        ) {
            Icon(
                imageVector = Icons.Rounded.Close,
                contentDescription = stringResource(R.string.cd_dismiss_notice),
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(16.dp),
            )
        }
    }
}

private fun copyToClipboard(context: Context, text: String) {
    val clipboard = context.getSystemService(ClipboardManager::class.java) ?: return
    val clip = ClipData.newPlainText("Surya AI", text)
    clipboard.setPrimaryClip(clip)
}
