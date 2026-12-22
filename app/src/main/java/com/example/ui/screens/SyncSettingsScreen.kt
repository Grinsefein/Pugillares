package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.CloudSync
import androidx.compose.material.icons.outlined.HealthAndSafety
import androidx.compose.material.icons.outlined.NoteAdd
import androidx.compose.material.icons.outlined.Save
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.components.ExpressiveWavyCircularIndicator
import com.example.ui.components.WavySyncBar
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.PugillaresMotion
import com.example.ui.viewmodel.SyncUiState
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun SyncSettingsScreen(
    uiState: SyncUiState,
    onBack: () -> Unit,
    onSaveSettings: (serverUrl: String, authToken: String, autoSync: Boolean) -> Unit,
    onTestHealth: (serverUrl: String, authToken: String) -> Unit,
    onSyncNow: () -> Unit,
    onInsertDemoNotes: () -> Unit,
    modifier: Modifier = Modifier
) {
    var serverUrl by remember(uiState.settings.serverUrl) { mutableStateOf(uiState.settings.serverUrl) }
    var authToken by remember(uiState.settings.authToken) { mutableStateOf(uiState.settings.authToken) }
    var autoSync by remember(uiState.settings.autoSyncEnabled) { mutableStateOf(uiState.settings.autoSyncEnabled) }

    val formattedLastSync = remember(uiState.settings.lastSyncEpochMs) {
        if (uiState.settings.lastSyncEpochMs <= 0L) null
        else SimpleDateFormat("dd.MM.yyyy • HH:mm", Locale.GERMANY)
            .format(Date(uiState.settings.lastSyncEpochMs))
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .windowInsetsPadding(WindowInsets.statusBars)
            .windowInsetsPadding(WindowInsets.navigationBars),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 760.dp)
                .padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.testTag("sync_back_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = stringResource(R.string.editor_back)
                )
            }
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = stringResource(R.string.sync_title),
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        AnimatedVisibility(
            visible = uiState.isSyncing || uiState.isTestingHealth,
            enter = fadeIn(PugillaresMotion.fastEffectsFloat) +
                expandVertically(PugillaresMotion.fastSpatialIntSize),
            exit = fadeOut(PugillaresMotion.fastEffectsFloat) +
                shrinkVertically(PugillaresMotion.fastSpatialIntSize)
        ) {
            WavySyncBar(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 720.dp)
                    .padding(horizontal = 24.dp, vertical = 2.dp)
            )
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 720.dp)
                .weight(1f),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Metrics 2x2 Grid
            item(key = "metrics_row_1") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    MetricCard(
                        label = stringResource(R.string.sync_card_cursor),
                        value = "v${uiState.settings.lastServerVersion}",
                        isMono = true,
                        modifier = Modifier.weight(1f)
                    )
                    MetricCard(
                        label = stringResource(R.string.sync_card_pending),
                        value = "${uiState.stats.totalPending}",
                        isMono = true,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
            item(key = "metrics_row_2") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    MetricCard(
                        label = stringResource(R.string.sync_card_tombstones),
                        value = "${uiState.stats.activeTombstonesCount}",
                        isMono = true,
                        modifier = Modifier.weight(1f)
                    )
                    MetricCard(
                        label = stringResource(R.string.sync_card_last_sync),
                        value = formattedLastSync ?: stringResource(R.string.sync_never),
                        isMono = false,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Queue Breakdown pill
            item(key = "queue_breakdown") {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        QueueChip("Notizen", uiState.stats.pendingNotesCount)
                        QueueChip("Listenpunkte", uiState.stats.pendingChecklistCount)
                        QueueChip("Labels", uiState.stats.pendingLabelsCount)
                        QueueChip("Links", uiState.stats.pendingCrossRefCount)
                    }
                }
            }

            // Live animated Feedback Banner
            val message = uiState.feedbackMessage ?: uiState.settings.lastSyncError
            val isErr = if (uiState.feedbackMessage != null) uiState.feedbackIsError else true
            item(key = "feedback_banner") {
                AnimatedVisibility(
                    visible = message != null,
                    enter = fadeIn(PugillaresMotion.fastEffectsFloat) +
                        expandVertically(PugillaresMotion.fastSpatialIntSize),
                    exit = fadeOut(PugillaresMotion.fastEffectsFloat) +
                        shrinkVertically(PugillaresMotion.fastSpatialIntSize)
                ) {
                    if (message != null) {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = if (isErr) MaterialTheme.colorScheme.errorContainer
                            else MaterialTheme.colorScheme.tertiaryContainer,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = message,
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (isErr) MaterialTheme.colorScheme.error
                                else MaterialTheme.colorScheme.onTertiaryContainer,
                                modifier = Modifier.padding(14.dp)
                            )
                        }
                    }
                }
            }

            // Self-Hosted Backend Configuration Card
            item(key = "server_config") {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    tonalElevation = 1.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.sync_server_section),
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        OutlinedTextField(
                            value = serverUrl,
                            onValueChange = { serverUrl = it },
                            label = { Text(stringResource(R.string.sync_server_url_label)) },
                            placeholder = { Text(stringResource(R.string.sync_server_url_hint)) },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("sync_server_url_input")
                        )

                        OutlinedTextField(
                            value = authToken,
                            onValueChange = { authToken = it },
                            label = { Text(stringResource(R.string.sync_token_label)) },
                            placeholder = { Text(stringResource(R.string.sync_token_hint)) },
                            singleLine = true,
                            visualTransformation = PasswordVisualTransformation(),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("sync_token_input")
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = stringResource(R.string.sync_auto_label),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = stringResource(R.string.sync_auto_subtitle),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Switch(
                                checked = autoSync,
                                onCheckedChange = { autoSync = it },
                                modifier = Modifier.testTag("sync_auto_switch")
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Button(
                                onClick = { onSaveSettings(serverUrl, authToken, autoSync) },
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("sync_save_button")
                            ) {
                                Icon(Icons.Outlined.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(stringResource(R.string.dialog_save))
                            }
                            OutlinedButton(
                                onClick = { onTestHealth(serverUrl, authToken) },
                                enabled = !uiState.isTestingHealth,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("sync_health_button")
                            ) {
                                if (uiState.isTestingHealth) {
                                    ExpressiveWavyCircularIndicator(
                                        size = 18.dp,
                                        strokeWidth = 2.dp,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                } else {
                                    Icon(Icons.Outlined.HealthAndSafety, contentDescription = null, modifier = Modifier.size(18.dp))
                                }
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("/health")
                            }
                        }

                        Button(
                            onClick = onSyncNow,
                            enabled = !uiState.isSyncing,
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("sync_now_button")
                        ) {
                            if (uiState.isSyncing) {
                                ExpressiveWavyCircularIndicator(
                                    size = 20.dp,
                                    strokeWidth = 2.dp,
                                    color = MaterialTheme.colorScheme.onPrimary
                                )
                            } else {
                                Icon(Icons.Outlined.CloudSync, contentDescription = null, modifier = Modifier.size(20.dp))
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(stringResource(R.string.sync_now))
                        }
                    }
                }
            }

            // Backend Architecture & API Protocol Reference Card
            item(key = "protocol_ref") {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.sync_protocol_title),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                        BackendSectionLabel("ENDPOINTS")
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerLowest,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "GET  /health  → { status, protocolVersion }\n" +
                                    "POST /sync    ← { cursor, changes }\n" +
                                    "              → { newCursor, appliedIds, changes }",
                                style = MaterialTheme.typography.bodySmall.copy(fontFamily = JetBrainsMonoFontFamily),
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(12.dp)
                            )
                        }

                        BackendSectionLabel("ARCHITECTURE (data/)")
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerLowest,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "data/\n" +
                                    "├── model/       Domain models & enums\n" +
                                    "├── local/       Room DB, DAO, FTS4, Entities\n" +
                                    "├── prefs/       DataStore sync cursor & settings\n" +
                                    "├── remote/      Retrofit API & Moshi DTOs\n" +
                                    "├── sync/        SyncEngine & WorkManager worker\n" +
                                    "└── repository/  Single source of truth",
                                style = MaterialTheme.typography.bodySmall.copy(fontFamily = JetBrainsMonoFontFamily),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(12.dp)
                            )
                        }

                        BackendSectionLabel("SYNC GUARANTEES")
                        Text(
                            text = "• UUIDv7 offline primary keys\n" +
                                "• localRevision == sentRevision race-condition guard\n" +
                                "• trashedAt (Trash) vs. deletedAt (Sync tombstone)\n" +
                                "• Double sortOrder with automatic rebalancing (< 1e-6)",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Demo Notes Action
            item(key = "demo_notes_action") {
                OutlinedButton(
                    onClick = onInsertDemoNotes,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("sync_insert_demo_button")
                ) {
                    Icon(Icons.Outlined.NoteAdd, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(stringResource(R.string.sync_demo_restore))
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun MetricCard(
    label: String,
    value: String,
    isMono: Boolean,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        tonalElevation = 1.dp
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
            AnimatedContent(
                targetState = value,
                transitionSpec = {
                    (fadeIn(PugillaresMotion.fastEffectsFloat) +
                        slideInVertically(PugillaresMotion.fastSpatialOffset) { it / 2 }) togetherWith
                        (fadeOut(PugillaresMotion.fastEffectsFloat) +
                            slideOutVertically(PugillaresMotion.fastSpatialOffset) { -it / 2 })
                },
                label = "metric_value"
            ) { animatedValue ->
                Text(
                    text = animatedValue,
                    style = if (isMono) MaterialTheme.typography.headlineSmall.copy(
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.Medium
                    ) else MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun QueueChip(label: String, count: Int) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        AnimatedContent(
            targetState = count,
            transitionSpec = {
                (fadeIn(PugillaresMotion.fastEffectsFloat) +
                    slideInVertically(PugillaresMotion.fastSpatialOffset) { it / 2 }) togetherWith
                    (fadeOut(PugillaresMotion.fastEffectsFloat) +
                        slideOutVertically(PugillaresMotion.fastSpatialOffset) { -it / 2 })
            },
            label = "queue_count"
        ) { animatedCount ->
            Text(
                text = "$animatedCount",
                style = MaterialTheme.typography.titleMedium.copy(fontFamily = JetBrainsMonoFontFamily),
                color = if (animatedCount > 0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun BackendSectionLabel(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
        color = MaterialTheme.colorScheme.primary
    )
}

