package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.AvailableVoiceOption
import com.example.model.ChatMessage
import com.example.model.MessageRole
import com.example.model.SupportedLanguage
import com.example.model.VoicePreset
import com.example.model.VoiceSettings
import com.example.ui.theme.CosmicOutline
import com.example.ui.theme.CosmicSurface
import com.example.ui.theme.CosmicSurfaceHigh
import com.example.ui.theme.CosmicVoid
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.HologramIndigo
import com.example.ui.theme.HologramViolet
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.OnCyanDark
import com.example.ui.theme.StatusErrorCoral
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TranscriptBottomSheet(
    messages: List<ChatMessage>,
    aiNoticeMessage: String?,
    onReplayMessage: (ChatMessage) -> Unit,
    onClearConversation: () -> Unit,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var showClearDialog by remember { mutableStateOf(false) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = CosmicSurface,
        contentColor = InkPrimary,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 320.dp, max = 560.dp)
                .padding(horizontal = 20.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Conversation",
                        style = MaterialTheme.typography.headlineSmall,
                        color = InkPrimary,
                    )
                    Text(
                        text = "${messages.size} saved locally on this device",
                        style = MaterialTheme.typography.bodySmall,
                        color = InkSecondary,
                    )
                }
                if (messages.isNotEmpty()) {
                    IconButton(
                        onClick = { showClearDialog = true },
                        modifier = Modifier.testTag("clear_transcript_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Default.DeleteOutline,
                            contentDescription = stringResource(R.string.action_clear_chat),
                            tint = StatusErrorCoral,
                        )
                    }
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("close_transcript_button"),
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = stringResource(R.string.action_close),
                        tint = InkSecondary,
                    )
                }
            }

            if (aiNoticeMessage != null) {
                Spacer(modifier = Modifier.height(8.dp))
                NoticeBanner(text = aiNoticeMessage)
            }

            Spacer(modifier = Modifier.height(12.dp))

            if (messages.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .padding(vertical = 32.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Surface(
                            shape = CircleShape,
                            color = CosmicSurfaceHigh,
                            modifier = Modifier.size(64.dp),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.AutoAwesome,
                                    contentDescription = null,
                                    tint = ElectricCyan,
                                    modifier = Modifier.size(28.dp),
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(14.dp))
                        Text(
                            text = stringResource(R.string.empty_transcript_title),
                            style = MaterialTheme.typography.titleMedium,
                            color = InkPrimary,
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = stringResource(R.string.empty_transcript_hint),
                            style = MaterialTheme.typography.bodyMedium,
                            color = InkSecondary,
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(bottom = 28.dp),
                ) {
                    items(messages, key = { it.id.takeIf { id -> id != 0L } ?: it.timestamp }) { msg ->
                        TranscriptBubble(
                            message = msg,
                            onReplay = { onReplayMessage(msg) },
                        )
                    }
                }
            }
        }
    }

    if (showClearDialog) {
        AlertDialog(
            onDismissRequest = { showClearDialog = false },
            containerColor = CosmicSurfaceHigh,
            title = { Text(stringResource(R.string.confirm_clear_title)) },
            text = { Text(stringResource(R.string.confirm_clear_body)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        showClearDialog = false
                        onClearConversation()
                    },
                ) {
                    Text(stringResource(R.string.confirm), color = StatusErrorCoral)
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearDialog = false }) {
                    Text(stringResource(R.string.cancel), color = InkSecondary)
                }
            },
        )
    }
}

@Composable
private fun TranscriptBubble(
    message: ChatMessage,
    onReplay: () -> Unit,
) {
    val isUser = message.role == MessageRole.USER
    val timeText = remember(message.timestamp) {
        SimpleDateFormat("h:mm a", Locale.getDefault()).format(Date(message.timestamp))
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = if (isUser) Alignment.End else Alignment.Start,
    ) {
        Surface(
            color = if (isUser) HologramIndigo.copy(alpha = 0.28f) else CosmicSurfaceHigh,
            shape = RoundedCornerShape(
                topStart = 18.dp,
                topEnd = 18.dp,
                bottomStart = if (isUser) 18.dp else 6.dp,
                bottomEnd = if (isUser) 6.dp else 18.dp,
            ),
            border = BorderStroke(
                width = 1.dp,
                color = if (isUser) HologramIndigo.copy(alpha = 0.55f) else CosmicOutline,
            ),
            modifier = Modifier.fillMaxWidth(0.90f),
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = if (isUser) "You" else "ALEX",
                        style = MaterialTheme.typography.labelMedium,
                        color = if (isUser) InkPrimary else ElectricCyan,
                        fontWeight = FontWeight.SemiBold,
                    )
                    if (!isUser) {
                        Surface(
                            color = ElectricCyan.copy(alpha = 0.14f),
                            shape = RoundedCornerShape(50),
                        ) {
                            Text(
                                text = message.emotion.label,
                                style = MaterialTheme.typography.labelSmall,
                                color = ElectricCyan,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                            )
                        }
                        if (message.isSampleResponse) {
                            Surface(
                                color = HologramViolet.copy(alpha = 0.20f),
                                shape = RoundedCornerShape(50),
                            ) {
                                Text(
                                    text = "Sample",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = InkPrimary,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.weight(1f))
                    Text(
                        text = timeText,
                        style = MaterialTheme.typography.labelSmall,
                        color = InkMuted,
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = message.text,
                    style = MaterialTheme.typography.bodyLarge,
                    color = InkPrimary,
                )
                if (!isUser) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End,
                    ) {
                        IconButton(
                            onClick = onReplay,
                            modifier = Modifier.testTag("replay_msg_${message.id}"),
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
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VoiceStudioBottomSheet(
    settings: VoiceSettings,
    availableVoices: List<AvailableVoiceOption>,
    engineStatus: String,
    isSpeaking: Boolean,
    hasLastMessage: Boolean,
    onLanguageSelected: (SupportedLanguage) -> Unit,
    onPresetSelected: (VoicePreset) -> Unit,
    onDeviceVoiceSelected: (String) -> Unit,
    onSpeedChanged: (Float) -> Unit,
    onPitchChanged: (Float) -> Unit,
    onVolumeChanged: (Float) -> Unit,
    onToggleMute: () -> Unit,
    onStop: () -> Unit,
    onRepeat: () -> Unit,
    onPreviewVoice: () -> Unit,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = CosmicSurface,
        contentColor = InkPrimary,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Voice Studio",
                        style = MaterialTheme.typography.headlineSmall,
                        color = InkPrimary,
                    )
                    Text(
                        text = engineStatus,
                        style = MaterialTheme.typography.bodySmall,
                        color = ElectricCyan,
                    )
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("close_voice_studio_button"),
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = stringResource(R.string.action_close),
                        tint = InkSecondary,
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            NoticeBanner(
                text = "Gemini Flash neural TTS requires Firebase. Currently using live Android Text-to-Speech with multilingual voice tuning.",
            )

            Spacer(modifier = Modifier.height(18.dp))
            Text(
                text = "Language",
                style = MaterialTheme.typography.titleSmall,
                color = InkSecondary,
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                SupportedLanguage.entries.forEach { lang ->
                    val selected = settings.language == lang
                    FilterChip(
                        selected = selected,
                        onClick = { onLanguageSelected(lang) },
                        label = {
                            Text(
                                text = "${lang.badge} · ${lang.nativeLabel}",
                                style = MaterialTheme.typography.labelLarge,
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = ElectricCyan.copy(alpha = 0.22f),
                            selectedLabelColor = ElectricCyan,
                            containerColor = CosmicSurfaceHigh,
                            labelColor = InkSecondary,
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = selected,
                            borderColor = CosmicOutline,
                            selectedBorderColor = ElectricCyan,
                        ),
                        modifier = Modifier.testTag("lang_chip_${lang.badge.lowercase()}"),
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))
            Text(
                text = "Male Voice Personality",
                style = MaterialTheme.typography.titleSmall,
                color = InkSecondary,
            )
            Spacer(modifier = Modifier.height(8.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                items(VoicePreset.entries, key = { it.id }) { preset ->
                    val selected = settings.voicePreset == preset
                    Surface(
                        onClick = { onPresetSelected(preset) },
                        shape = RoundedCornerShape(16.dp),
                        color = if (selected) ElectricCyan.copy(alpha = 0.18f) else CosmicSurfaceHigh,
                        border = BorderStroke(
                            1.dp,
                            if (selected) ElectricCyan else CosmicOutline,
                        ),
                        modifier = Modifier.testTag("preset_card_${preset.id}"),
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = preset.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = if (selected) ElectricCyan else InkPrimary,
                                )
                                if (selected) {
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Icon(
                                        imageVector = Icons.Default.Check,
                                        contentDescription = null,
                                        tint = ElectricCyan,
                                        modifier = Modifier.size(16.dp),
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = preset.subtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = InkSecondary,
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))
            LabeledSlider(
                label = "Speech Speed",
                valueText = "${"%.2f".format(settings.speechSpeed)}x",
                value = settings.speechSpeed,
                range = 0.6f..1.5f,
                onValueChange = onSpeedChanged,
                testTag = "speed_slider",
            )
            Spacer(modifier = Modifier.height(8.dp))
            LabeledSlider(
                label = "Voice Pitch",
                valueText = "${"%.2f".format(settings.speechPitch)}x",
                value = settings.speechPitch,
                range = 0.7f..1.3f,
                onValueChange = onPitchChanged,
                testTag = "pitch_slider",
            )
            Spacer(modifier = Modifier.height(8.dp))
            LabeledSlider(
                label = "Volume",
                valueText = "${(settings.volume * 100).toInt()}%",
                value = settings.volume,
                range = 0f..1f,
                onValueChange = onVolumeChanged,
                testTag = "volume_slider",
            )

            if (availableVoices.isNotEmpty()) {
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "Device Voice Selector",
                    style = MaterialTheme.typography.titleSmall,
                    color = InkSecondary,
                )
                Spacer(modifier = Modifier.height(8.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        FilterChip(
                            selected = settings.deviceVoiceName.isBlank(),
                            onClick = { onDeviceVoiceSelected("") },
                            label = { Text("Auto Male") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = HologramIndigo.copy(alpha = 0.25f),
                                selectedLabelColor = InkPrimary,
                            ),
                        )
                    }
                    items(availableVoices, key = { it.name }) { voice ->
                        val selected = settings.deviceVoiceName == voice.name
                        FilterChip(
                            selected = selected,
                            onClick = { onDeviceVoiceSelected(voice.name) },
                            label = { Text(voice.label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = ElectricCyan.copy(alpha = 0.20f),
                                selectedLabelColor = ElectricCyan,
                            ),
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Button(
                    onClick = onPreviewVoice,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ElectricCyan,
                        contentColor = OnCyanDark,
                    ),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .testTag("preview_voice_button"),
                ) {
                    Icon(
                        imageVector = Icons.Default.PlayArrow,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Preview Voice", style = MaterialTheme.typography.labelLarge)
                }
                OutlinedButton(
                    onClick = onToggleMute,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, if (settings.isMuted) StatusErrorCoral else CosmicOutline),
                    modifier = Modifier
                        .height(50.dp)
                        .testTag("studio_mute_button"),
                ) {
                    Icon(
                        imageVector = if (settings.isMuted) {
                            Icons.AutoMirrored.Filled.VolumeOff
                        } else {
                            Icons.AutoMirrored.Filled.VolumeUp
                        },
                        contentDescription = stringResource(
                            if (settings.isMuted) R.string.action_unmute else R.string.action_mute,
                        ),
                        tint = if (settings.isMuted) StatusErrorCoral else InkPrimary,
                    )
                }
                if (isSpeaking) {
                    OutlinedButton(
                        onClick = onStop,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, StatusErrorCoral),
                        modifier = Modifier
                            .height(50.dp)
                            .testTag("studio_stop_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Default.Stop,
                            contentDescription = stringResource(R.string.action_stop_speaking),
                            tint = StatusErrorCoral,
                        )
                    }
                } else if (hasLastMessage) {
                    OutlinedButton(
                        onClick = onRepeat,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, CosmicOutline),
                        modifier = Modifier
                            .height(50.dp)
                            .testTag("studio_repeat_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Default.Replay,
                            contentDescription = stringResource(R.string.action_repeat),
                            tint = InkPrimary,
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsBottomSheet(
    settings: VoiceSettings,
    systemReducedMotion: Boolean,
    messageCount: Int,
    onReducedMotionChanged: (Boolean) -> Unit,
    onParticlesChanged: (Boolean) -> Unit,
    onAutoListenChanged: (Boolean) -> Unit,
    onClearConversation: () -> Unit,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var showClearDialog by remember { mutableStateOf(false) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = CosmicSurface,
        contentColor = InkPrimary,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Settings",
                    style = MaterialTheme.typography.headlineSmall,
                    color = InkPrimary,
                    modifier = Modifier.weight(1f),
                )
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("close_settings_button"),
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = stringResource(R.string.action_close),
                        tint = InkSecondary,
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
            SettingsToggleRow(
                title = "Reduced motion",
                subtitle = if (systemReducedMotion) {
                    "System animator scale is off — motion minimized."
                } else {
                    "Minimize breathing, orbit rotation, and particle drift."
                },
                checked = settings.reducedMotion || systemReducedMotion,
                enabled = !systemReducedMotion,
                onCheckedChange = onReducedMotionChanged,
                testTag = "reduced_motion_switch",
            )
            HorizontalDivider(color = CosmicOutline.copy(alpha = 0.5f), modifier = Modifier.padding(vertical = 8.dp))
            SettingsToggleRow(
                title = "Energy particles",
                subtitle = "Display glowing ambient particles around ALEX's frame.",
                checked = settings.particlesEnabled,
                enabled = !(settings.reducedMotion || systemReducedMotion),
                onCheckedChange = onParticlesChanged,
                testTag = "particles_switch",
            )
            HorizontalDivider(color = CosmicOutline.copy(alpha = 0.5f), modifier = Modifier.padding(vertical = 8.dp))
            SettingsToggleRow(
                title = "Auto-listen after reply",
                subtitle = "Automatically reopen the microphone when ALEX finishes speaking.",
                checked = settings.autoListenAfterReply,
                enabled = true,
                onCheckedChange = onAutoListenChanged,
                testTag = "auto_listen_switch",
            )

            Spacer(modifier = Modifier.height(20.dp))
            Surface(
                color = CosmicSurfaceHigh,
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.dp, CosmicOutline),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.Top,
                ) {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = null,
                        tint = ElectricCyan,
                        modifier = Modifier.size(20.dp),
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = stringResource(R.string.emotion_transparency_note),
                        style = MaterialTheme.typography.bodySmall,
                        color = InkSecondary,
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            Surface(
                color = CosmicVoid.copy(alpha = 0.55f),
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.dp, CosmicOutline),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = Icons.Default.GraphicEq,
                        contentDescription = null,
                        tint = HologramViolet,
                        modifier = Modifier.size(22.dp),
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Local device memory",
                            style = MaterialTheme.typography.titleSmall,
                            color = InkPrimary,
                        )
                        Text(
                            text = "$messageCount messages stored privately · No login",
                            style = MaterialTheme.typography.bodySmall,
                            color = InkSecondary,
                        )
                    }
                    if (messageCount > 0) {
                        TextButton(onClick = { showClearDialog = true }) {
                            Text("Clear", color = StatusErrorCoral)
                        }
                    }
                }
            }
        }
    }

    if (showClearDialog) {
        AlertDialog(
            onDismissRequest = { showClearDialog = false },
            containerColor = CosmicSurfaceHigh,
            title = { Text(stringResource(R.string.confirm_clear_title)) },
            text = { Text(stringResource(R.string.confirm_clear_body)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        showClearDialog = false
                        onClearConversation()
                    },
                ) {
                    Text(stringResource(R.string.confirm), color = StatusErrorCoral)
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearDialog = false }) {
                    Text(stringResource(R.string.cancel), color = InkSecondary)
                }
            },
        )
    }
}

@Composable
private fun LabeledSlider(
    label: String,
    valueText: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    onValueChange: (Float) -> Unit,
    testTag: String,
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = label,
                style = MaterialTheme.typography.titleSmall,
                color = InkPrimary,
                modifier = Modifier.weight(1f),
            )
            Text(
                text = valueText,
                style = MaterialTheme.typography.labelMedium,
                color = ElectricCyan,
            )
        }
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = range,
            colors = SliderDefaults.colors(
                thumbColor = ElectricCyan,
                activeTrackColor = ElectricCyan,
                inactiveTrackColor = CosmicSurfaceHigh,
            ),
            modifier = Modifier.testTag(testTag),
        )
    }
}

@Composable
private fun SettingsToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    enabled: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = InkPrimary,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = InkSecondary,
            )
        }
        Switch(
            checked = checked,
            enabled = enabled,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = OnCyanDark,
                checkedTrackColor = ElectricCyan,
                uncheckedThumbColor = InkSecondary,
                uncheckedTrackColor = CosmicSurfaceHigh,
            ),
            modifier = Modifier.testTag(testTag),
        )
    }
}

@Composable
fun NoticeBanner(
    text: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        color = HologramViolet.copy(alpha = 0.14f),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, HologramViolet.copy(alpha = 0.42f)),
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp)),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .background(HologramViolet, CircleShape),
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = text,
                style = MaterialTheme.typography.bodySmall,
                color = InkPrimary,
            )
        }
    }
}
