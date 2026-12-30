package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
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
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.model.ActiveSheet
import com.example.model.AvatarState
import com.example.ui.components.AlexAvatarStage
import com.example.ui.components.NoticeBanner
import com.example.ui.components.SettingsBottomSheet
import com.example.ui.components.TranscriptBottomSheet
import com.example.ui.components.VoiceStudioBottomSheet
import com.example.ui.components.emotionAccentColor
import com.example.ui.theme.CosmicDeep
import com.example.ui.theme.CosmicOutline
import com.example.ui.theme.CosmicSurface
import com.example.ui.theme.CosmicSurfaceHigh
import com.example.ui.theme.CosmicVoid
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmotionHappyMint
import com.example.ui.theme.HologramIndigo
import com.example.ui.theme.HologramViolet
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.OnCyanDark
import com.example.ui.theme.StatusErrorCoral
import com.example.viewmodel.AlexCompanionViewModel
import com.example.viewmodel.AlexUiState

@Composable
fun AlexCompanionScreen(
    viewModel: AlexCompanionViewModel,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val focusManager = LocalFocusManager.current
    var showPermissionDeniedNote by remember { mutableStateOf(false) }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        if (granted) {
            showPermissionDeniedNote = false
            viewModel.startListeningAfterPermission()
        } else {
            showPermissionDeniedNote = true
            viewModel.setMicPermissionGranted(false)
        }
    }

    LaunchedEffect(Unit) {
        val granted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.RECORD_AUDIO,
        ) == PackageManager.PERMISSION_GRANTED
        viewModel.setMicPermissionGranted(granted)
    }

    BackHandler(enabled = state.activeSheet != ActiveSheet.NONE) {
        viewModel.closeSheet()
    }

    val onMicClick: () -> Unit = {
        focusManager.clearFocus()
        val hasPermission = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.RECORD_AUDIO,
        ) == PackageManager.PERMISSION_GRANTED
        if (hasPermission) {
            showPermissionDeniedNote = false
            viewModel.toggleMicrophone()
        } else {
            micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
        }
    }

    Scaffold(
        containerColor = CosmicVoid,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
    ) { _ ->
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        colors = listOf(CosmicDeep, CosmicVoid, CosmicVoid),
                    ),
                )
                .statusBarsPadding()
                .navigationBarsPadding()
                .imePadding(),
        ) {
            val isWideScreen = maxWidth >= 800.dp
            val compactHeight = maxHeight < 680.dp

            if (isWideScreen) {
                ExpandedCompanionLayout(
                    state = state,
                    showPermissionDeniedNote = showPermissionDeniedNote,
                    onMicClick = onMicClick,
                    onSend = {
                        focusManager.clearFocus()
                        viewModel.sendDraft()
                    },
                    onQuickPrompt = viewModel::submitQuickPrompt,
                    onDraftChange = viewModel::onDraftChanged,
                    onOpenSheet = viewModel::openSheet,
                    onToggleMute = viewModel::toggleMute,
                    onStopSpeaking = viewModel::stopSpeaking,
                    onRepeat = viewModel::repeatLastResponse,
                    onRetry = viewModel::retryLastFailedPrompt,
                    onDismissError = viewModel::dismissError,
                    onRequestMic = { micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO) },
                    avatarSize = minOf(maxHeight * 0.72f, maxWidth * 0.42f, 400.dp),
                )
            } else {
                val computedAvatarSize = minOf(
                    maxWidth * 0.80f,
                    if (compactHeight) maxHeight * 0.36f else maxHeight * 0.43f,
                    320.dp,
                )
                CompactCompanionLayout(
                    state = state,
                    avatarSize = computedAvatarSize,
                    showPermissionDeniedNote = showPermissionDeniedNote,
                    onMicClick = onMicClick,
                    onSend = {
                        focusManager.clearFocus()
                        viewModel.sendDraft()
                    },
                    onQuickPrompt = viewModel::submitQuickPrompt,
                    onDraftChange = viewModel::onDraftChanged,
                    onOpenSheet = viewModel::openSheet,
                    onToggleMute = viewModel::toggleMute,
                    onStopSpeaking = viewModel::stopSpeaking,
                    onRepeat = viewModel::repeatLastResponse,
                    onRetry = viewModel::retryLastFailedPrompt,
                    onDismissError = viewModel::dismissError,
                    onRequestMic = { micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO) },
                )
            }
        }
    }

    when (state.activeSheet) {
        ActiveSheet.TRANSCRIPT -> {
            TranscriptBottomSheet(
                messages = state.messages,
                aiNoticeMessage = state.aiNoticeMessage,
                onReplayMessage = viewModel::replayMessage,
                onClearConversation = viewModel::clearConversation,
                onDismiss = viewModel::closeSheet,
            )
        }

        ActiveSheet.VOICE_STUDIO -> {
            VoiceStudioBottomSheet(
                settings = state.voiceSettings,
                availableVoices = state.availableVoices,
                engineStatus = state.voiceEngineStatus,
                isSpeaking = state.avatarState == AvatarState.SPEAKING,
                hasLastMessage = state.lastAlexMessage != null,
                onLanguageSelected = viewModel::setLanguage,
                onPresetSelected = viewModel::setVoicePreset,
                onDeviceVoiceSelected = viewModel::setDeviceVoice,
                onSpeedChanged = viewModel::setSpeechSpeed,
                onPitchChanged = viewModel::setSpeechPitch,
                onVolumeChanged = viewModel::setVolume,
                onToggleMute = viewModel::toggleMute,
                onStop = viewModel::stopSpeaking,
                onRepeat = viewModel::repeatLastResponse,
                onPreviewVoice = viewModel::previewVoice,
                onDismiss = viewModel::closeSheet,
            )
        }

        ActiveSheet.SETTINGS -> {
            SettingsBottomSheet(
                settings = state.voiceSettings,
                systemReducedMotion = state.systemReducedMotion,
                messageCount = state.messages.size,
                onReducedMotionChanged = viewModel::setReducedMotion,
                onParticlesChanged = viewModel::setParticlesEnabled,
                onAutoListenChanged = viewModel::setAutoListen,
                onClearConversation = viewModel::clearConversation,
                onDismiss = viewModel::closeSheet,
            )
        }

        ActiveSheet.NONE -> Unit
    }
}

@Composable
private fun CompactCompanionLayout(
    state: AlexUiState,
    avatarSize: Dp,
    showPermissionDeniedNote: Boolean,
    onMicClick: () -> Unit,
    onSend: () -> Unit,
    onQuickPrompt: (String) -> Unit,
    onDraftChange: (String) -> Unit,
    onOpenSheet: (ActiveSheet) -> Unit,
    onToggleMute: () -> Unit,
    onStopSpeaking: () -> Unit,
    onRepeat: () -> Unit,
    onRetry: () -> Unit,
    onDismissError: () -> Unit,
    onRequestMic: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        TopCompanionBar(
            state = state,
            onOpenSheet = onOpenSheet,
        )

        // Short transparent Firebase requirement notice when running placeholder AI
        if (state.aiNoticeMessage != null) {
            Spacer(modifier = Modifier.height(6.dp))
            NoticeBanner(text = stringResource(R.string.firebase_notice_short))
        }

        AnimatedVisibility(visible = showPermissionDeniedNote) {
            PermissionBanner(
                onRequestMic = onRequestMic,
                modifier = Modifier.padding(top = 6.dp),
            )
        }

        AnimatedVisibility(visible = state.errorBanner != null) {
            ErrorBanner(
                message = state.errorBanner.orEmpty(),
                showRetry = state.lastFailedPrompt != null,
                onRetry = onRetry,
                onDismiss = onDismissError,
                modifier = Modifier.padding(top = 6.dp),
            )
        }

        Spacer(modifier = Modifier.weight(1f))

        // Centerpiece: Full Circular Animated ALEX Holographic Avatar
        AlexAvatarStage(
            avatarState = state.avatarState,
            emotion = state.emotion,
            viseme = state.viseme,
            audioRms = state.audioRms,
            reducedMotion = state.effectiveReducedMotion,
            particlesEnabled = state.voiceSettings.particlesEnabled,
            outerSize = avatarSize,
        )

        Spacer(modifier = Modifier.height(8.dp))

        // Dynamic Status + Emotion + Latest Caption
        StatusAndCaptionBlock(
            state = state,
            onQuickPrompt = onQuickPrompt,
            onReplayLast = onRepeat,
            onOpenTranscript = { onOpenSheet(ActiveSheet.TRANSCRIPT) },
        )

        Spacer(modifier = Modifier.weight(1f))

        // Bottom Controls: Glowing Microphone + Quick Controls + Text Input
        BottomCompanionDock(
            state = state,
            onMicClick = onMicClick,
            onSend = onSend,
            onDraftChange = onDraftChange,
            onToggleMute = onToggleMute,
            onStopSpeaking = onStopSpeaking,
            onRepeat = onRepeat,
            modifier = Modifier
                .widthIn(max = 560.dp)
                .padding(bottom = 12.dp),
        )
    }
}

@Composable
private fun ExpandedCompanionLayout(
    state: AlexUiState,
    avatarSize: Dp,
    showPermissionDeniedNote: Boolean,
    onMicClick: () -> Unit,
    onSend: () -> Unit,
    onQuickPrompt: (String) -> Unit,
    onDraftChange: (String) -> Unit,
    onOpenSheet: (ActiveSheet) -> Unit,
    onToggleMute: () -> Unit,
    onStopSpeaking: () -> Unit,
    onRepeat: () -> Unit,
    onRetry: () -> Unit,
    onDismissError: () -> Unit,
    onRequestMic: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp),
    ) {
        TopCompanionBar(
            state = state,
            onOpenSheet = onOpenSheet,
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(32.dp),
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
                contentAlignment = Alignment.Center,
            ) {
                AlexAvatarStage(
                    avatarState = state.avatarState,
                    emotion = state.emotion,
                    viseme = state.viseme,
                    audioRms = state.audioRms,
                    reducedMotion = state.effectiveReducedMotion,
                    particlesEnabled = state.voiceSettings.particlesEnabled,
                    outerSize = avatarSize,
                )
            }
            Column(
                modifier = Modifier
                    .weight(1f)
                    .widthIn(max = 520.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                if (state.aiNoticeMessage != null) {
                    NoticeBanner(text = stringResource(R.string.firebase_notice_short))
                }
                if (showPermissionDeniedNote) {
                    PermissionBanner(onRequestMic = onRequestMic)
                }
                if (state.errorBanner != null) {
                    ErrorBanner(
                        message = state.errorBanner,
                        showRetry = state.lastFailedPrompt != null,
                        onRetry = onRetry,
                        onDismiss = onDismissError,
                    )
                }
                StatusAndCaptionBlock(
                    state = state,
                    onQuickPrompt = onQuickPrompt,
                    onReplayLast = onRepeat,
                    onOpenTranscript = { onOpenSheet(ActiveSheet.TRANSCRIPT) },
                )
                Spacer(modifier = Modifier.height(8.dp))
                BottomCompanionDock(
                    state = state,
                    onMicClick = onMicClick,
                    onSend = onSend,
                    onDraftChange = onDraftChange,
                    onToggleMute = onToggleMute,
                    onStopSpeaking = onStopSpeaking,
                    onRepeat = onRepeat,
                )
            }
        }
    }
}

@Composable
private fun TopCompanionBar(
    state: AlexUiState,
    onOpenSheet: (ActiveSheet) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // UltraAI holographic brand badge
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(CircleShape)
                .background(
                    Brush.linearGradient(
                        colors = listOf(ElectricCyan.copy(alpha = 0.22f), HologramViolet.copy(alpha = 0.25f)),
                    ),
                )
                .border(1.2.dp, ElectricCyan.copy(alpha = 0.7f), CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = "U",
                style = MaterialTheme.typography.titleMedium,
                color = ElectricCyan,
                fontWeight = FontWeight.Bold,
            )
        }
        Spacer(modifier = Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = stringResource(R.string.app_name),
                    style = MaterialTheme.typography.titleLarge,
                    color = InkPrimary,
                )
                Spacer(modifier = Modifier.width(8.dp))
                Surface(
                    color = if (state.isLiveAiConnected) {
                        EmotionHappyMint.copy(alpha = 0.16f)
                    } else {
                        ElectricCyan.copy(alpha = 0.14f)
                    },
                    shape = RoundedCornerShape(50),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .background(
                                    if (state.isLiveAiConnected) EmotionHappyMint else ElectricCyan,
                                    CircleShape,
                                ),
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = if (state.isLiveAiConnected) {
                                stringResource(R.string.online_status)
                            } else {
                                stringResource(R.string.offline_preview_status)
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = if (state.isLiveAiConnected) EmotionHappyMint else ElectricCyan,
                        )
                    }
                }
            }
            Text(
                text = "ALEX · ${state.voiceSettings.language.badge} · ${state.voiceSettings.voicePreset.title}",
                style = MaterialTheme.typography.labelSmall,
                color = InkSecondary,
            )
        }

        IconButton(
            onClick = { onOpenSheet(ActiveSheet.TRANSCRIPT) },
            modifier = Modifier.testTag("open_transcript_button"),
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.Chat,
                contentDescription = stringResource(R.string.action_transcript),
                tint = InkPrimary,
            )
        }
        IconButton(
            onClick = { onOpenSheet(ActiveSheet.VOICE_STUDIO) },
            modifier = Modifier.testTag("open_voice_studio_button"),
        ) {
            Icon(
                imageVector = Icons.Default.GraphicEq,
                contentDescription = stringResource(R.string.action_voice_studio),
                tint = ElectricCyan,
            )
        }
        IconButton(
            onClick = { onOpenSheet(ActiveSheet.SETTINGS) },
            modifier = Modifier.testTag("open_settings_button"),
        ) {
            Icon(
                imageVector = Icons.Outlined.Settings,
                contentDescription = stringResource(R.string.action_settings),
                tint = InkSecondary,
            )
        }
    }
}

@Composable
private fun StatusAndCaptionBlock(
    state: AlexUiState,
    onQuickPrompt: (String) -> Unit,
    onReplayLast: () -> Unit,
    onOpenTranscript: () -> Unit,
) {
    val accent = emotionAccentColor(state.avatarState, state.emotion)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 520.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        // Dynamic Status Pill
        Surface(
            color = accent.copy(alpha = 0.14f),
            shape = RoundedCornerShape(50),
            border = BorderStroke(1.dp, accent.copy(alpha = 0.50f)),
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .background(accent, CircleShape),
                )
                Spacer(modifier = Modifier.width(8.dp))
                AnimatedContent(
                    targetState = state.avatarState.statusText,
                    transitionSpec = { fadeIn(tween(180)) togetherWith fadeOut(tween(180)) },
                    label = "status_text",
                ) { text ->
                    Text(
                        text = text,
                        style = MaterialTheme.typography.labelLarge,
                        color = accent,
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "· ${state.emotion.label}",
                    style = MaterialTheme.typography.labelMedium,
                    color = InkSecondary,
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Live listening transcript OR latest ALEX caption OR starter prompt chips
        when {
            state.liveTranscript.isNotBlank() -> {
                Surface(
                    color = CosmicSurfaceHigh.copy(alpha = 0.85f),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.45f)),
                ) {
                    Text(
                        text = "“${state.liveTranscript}”",
                        style = MaterialTheme.typography.bodyLarge,
                        color = InkPrimary,
                        textAlign = TextAlign.Center,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                    )
                }
            }

            state.lastAlexMessage != null -> {
                Surface(
                    color = CosmicSurface.copy(alpha = 0.88f),
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.dp, CosmicOutline),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onOpenTranscript() },
                ) {
                    Row(
                        modifier = Modifier.padding(start = 14.dp, end = 4.dp, top = 8.dp, bottom = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            if (state.lastAlexMessage.isSampleResponse) {
                                Text(
                                    text = "SAMPLE REPLY",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = HologramViolet,
                                )
                            }
                            Text(
                                text = state.lastAlexMessage.text,
                                style = MaterialTheme.typography.bodyMedium,
                                color = InkPrimary,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        IconButton(
                            onClick = onReplayLast,
                            modifier = Modifier.testTag("caption_replay_button"),
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                                contentDescription = stringResource(R.string.action_replay_message),
                                tint = ElectricCyan,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }
                }
            }

            else -> {
                val quickPrompts = listOf(
                    stringResource(R.string.quick_prompt_hello) to "Hello ALEX!",
                    stringResource(R.string.quick_prompt_joke) to "Tell me a joke!",
                    stringResource(R.string.quick_prompt_hindi) to "Speak in Hindi नमस्ते",
                    stringResource(R.string.quick_prompt_gujarati) to "Speak in Gujarati નમસ્તે",
                )
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(horizontal = 4.dp),
                ) {
                    items(quickPrompts, key = { it.first }) { (label, prompt) ->
                        Surface(
                            onClick = { onQuickPrompt(prompt) },
                            color = CosmicSurfaceHigh,
                            shape = RoundedCornerShape(50),
                            border = BorderStroke(1.dp, CosmicOutline),
                            modifier = Modifier.testTag("quick_prompt_${label.lowercase().replace(' ', '_')}"),
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelMedium,
                                color = InkPrimary,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BottomCompanionDock(
    state: AlexUiState,
    onMicClick: () -> Unit,
    onSend: () -> Unit,
    onDraftChange: (String) -> Unit,
    onToggleMute: () -> Unit,
    onStopSpeaking: () -> Unit,
    onRepeat: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val isListening = state.avatarState == AvatarState.LISTENING
    val isSpeaking = state.avatarState == AvatarState.SPEAKING

    val pulseTransition = rememberInfiniteTransition(label = "mic_pulse")
    val pulseScale by pulseTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.24f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = if (isListening) 900 else 2_000,
                easing = LinearEasing,
            ),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "mic_pulse_scale",
    )

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        // Primary Mic Button flanked by Repeat & Mute/Stop
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(22.dp),
        ) {
            // Repeat Last Response
            Surface(
                onClick = onRepeat,
                enabled = state.lastAlexMessage != null,
                shape = CircleShape,
                color = CosmicSurfaceHigh,
                border = BorderStroke(1.dp, CosmicOutline),
                modifier = Modifier
                    .size(50.dp)
                    .testTag("repeat_button"),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Default.Replay,
                        contentDescription = stringResource(R.string.action_repeat),
                        tint = if (state.lastAlexMessage != null) InkPrimary else InkMuted,
                        modifier = Modifier.size(22.dp),
                    )
                }
            }

            // Glowing Center Microphone Button
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.size(92.dp),
            ) {
                if (!state.effectiveReducedMotion) {
                    Box(
                        modifier = Modifier
                            .size(78.dp)
                            .scale(if (isListening) pulseScale + state.audioRms * 0.14f else pulseScale * 0.92f)
                            .background(
                                Brush.radialGradient(
                                    colors = listOf(
                                        (if (isListening) StatusErrorCoral else ElectricCyan).copy(alpha = 0.42f),
                                        HologramViolet.copy(alpha = 0.16f),
                                        Color.Transparent,
                                    ),
                                ),
                                CircleShape,
                            ),
                    )
                }
                Surface(
                    onClick = onMicClick,
                    shape = CircleShape,
                    color = Color.Transparent,
                    modifier = Modifier
                        .size(74.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.linearGradient(
                                colors = if (isListening) {
                                    listOf(StatusErrorCoral, HologramViolet)
                                } else {
                                    listOf(ElectricCyan, HologramIndigo)
                                },
                            ),
                        )
                        .border(2.dp, InkPrimary.copy(alpha = 0.35f), CircleShape)
                        .testTag("mic_button"),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = if (isListening) Icons.Default.Stop else Icons.Default.Mic,
                            contentDescription = stringResource(
                                if (isListening) R.string.action_mic_stop else R.string.action_mic_start,
                            ),
                            tint = if (isListening) InkPrimary else OnCyanDark,
                            modifier = Modifier.size(34.dp),
                        )
                    }
                }
            }

            // Stop Speaking (when active) OR Mute Toggle
            Surface(
                onClick = if (isSpeaking) onStopSpeaking else onToggleMute,
                shape = CircleShape,
                color = CosmicSurfaceHigh,
                border = BorderStroke(
                    1.dp,
                    when {
                        isSpeaking -> StatusErrorCoral.copy(alpha = 0.7f)
                        state.voiceSettings.isMuted -> StatusErrorCoral.copy(alpha = 0.7f)
                        else -> CosmicOutline
                    },
                ),
                modifier = Modifier
                    .size(50.dp)
                    .testTag(if (isSpeaking) "stop_speaking_button" else "mute_button"),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = when {
                            isSpeaking -> Icons.Default.Stop
                            state.voiceSettings.isMuted -> Icons.AutoMirrored.Filled.VolumeOff
                            else -> Icons.AutoMirrored.Filled.VolumeUp
                        },
                        contentDescription = stringResource(
                            when {
                                isSpeaking -> R.string.action_stop_speaking
                                state.voiceSettings.isMuted -> R.string.action_unmute
                                else -> R.string.action_mute
                            },
                        ),
                        tint = when {
                            isSpeaking || state.voiceSettings.isMuted -> StatusErrorCoral
                            else -> InkPrimary
                        },
                        modifier = Modifier.size(22.dp),
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Pill Text Input Row
        Surface(
            color = CosmicSurface,
            shape = RoundedCornerShape(28.dp),
            border = BorderStroke(1.dp, CosmicOutline),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(start = 6.dp, end = 4.dp),
            ) {
                TextField(
                    value = state.draftInput,
                    onValueChange = onDraftChange,
                    placeholder = {
                        Text(
                            text = stringResource(R.string.input_placeholder),
                            color = InkMuted,
                            style = MaterialTheme.typography.bodyLarge,
                        )
                    },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                    keyboardActions = KeyboardActions(onSend = { onSend() }),
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = Color.Transparent,
                        unfocusedContainerColor = Color.Transparent,
                        disabledContainerColor = Color.Transparent,
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent,
                        focusedTextColor = InkPrimary,
                        unfocusedTextColor = InkPrimary,
                        cursorColor = ElectricCyan,
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("message_input"),
                )
                IconButton(
                    onClick = onSend,
                    enabled = state.draftInput.isNotBlank(),
                    modifier = Modifier.testTag("send_button"),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Send,
                        contentDescription = stringResource(R.string.action_send),
                        tint = if (state.draftInput.isNotBlank()) ElectricCyan else InkMuted,
                    )
                }
            }
        }
    }
}

@Composable
private fun ErrorBanner(
    message: String,
    showRetry: Boolean,
    onRetry: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        color = StatusErrorCoral.copy(alpha = 0.14f),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, StatusErrorCoral.copy(alpha = 0.5f)),
        modifier = modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(start = 12.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = message,
                style = MaterialTheme.typography.bodySmall,
                color = InkPrimary,
                modifier = Modifier.weight(1f),
            )
            if (showRetry) {
                TextButton(onClick = onRetry) {
                    Text(stringResource(R.string.action_retry), color = ElectricCyan)
                }
            }
            IconButton(onClick = onDismiss) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = stringResource(R.string.action_close),
                    tint = InkSecondary,
                    modifier = Modifier.size(18.dp),
                )
            }
        }
    }
}

@Composable
private fun PermissionBanner(
    onRequestMic: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        color = CosmicSurfaceHigh,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.45f)),
        modifier = modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(R.string.mic_permission_denied),
                style = MaterialTheme.typography.bodySmall,
                color = InkSecondary,
                modifier = Modifier.weight(1f),
            )
            TextButton(onClick = onRequestMic) {
                Text(stringResource(R.string.action_grant_mic), color = ElectricCyan)
            }
        }
    }
}
