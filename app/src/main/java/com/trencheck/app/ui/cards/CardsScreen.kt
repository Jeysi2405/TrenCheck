package com.trencheck.app.ui.cards

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.trencheck.app.data.local.BeepCardEntity
import com.trencheck.app.data.local.TripLogEntity
import com.trencheck.app.data.model.CommuterType
import com.trencheck.app.data.model.TicketMode
import com.trencheck.app.data.update.ApkDownloadState
import com.trencheck.app.data.update.ApkUpdateDownloader
import com.trencheck.app.data.update.ReleaseInfo
import com.trencheck.app.ui.components.BalanceSyncModalSheet
import com.trencheck.app.ui.components.MonochromeOptionCard
import com.trencheck.app.ui.components.MonochromePrimaryButton
import com.trencheck.app.ui.components.MonochromeSheetDragHandle
import com.trencheck.app.ui.components.MonochromeTag
import com.trencheck.app.ui.components.SlidingPillSegmentedControl
import com.trencheck.app.ui.components.SlidingSegmentOption
import com.trencheck.app.ui.components.StationPickerModalSheet
import com.trencheck.app.ui.components.TrainLineIcon
import com.trencheck.app.ui.components.TrenCheckBottomSheetShape
import com.trencheck.app.ui.components.TrenCheckButtonShape
import com.trencheck.app.ui.components.TrenCheckCardShape
import com.trencheck.app.ui.components.filterPesoText
import com.trencheck.app.ui.onboarding.parsePesoInputToCentavos
import com.trencheck.app.ui.theme.TrenCheckColors
import com.trencheck.app.ui.theme.TrenCheckMotion
import com.trencheck.app.ui.theme.tactileClickable
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun CardsScreen(
    viewModel: CardsViewModel,
    modifier: Modifier = Modifier,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    var showHomeStationPicker by remember { mutableStateOf(false) }
    var showAddCardSheet by remember { mutableStateOf(false) }
    var editingCard by remember { mutableStateOf<BeepCardEntity?>(null) }
    var syncingCard by remember { mutableStateOf<BeepCardEntity?>(null) }
    var autoTriggeredApkPath by remember { mutableStateOf<String?>(null) }

    val unknownSourcesLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult(),
    ) {
        val readyState = uiState.updateState.downloadState as? ApkDownloadState.Ready
        if (readyState != null &&
            uiState.updateState.pendingInstallAfterPermission &&
            viewModel.canRequestPackageInstalls()
        ) {
            viewModel.onMarkPendingInstallAfterPermission(false)
            runCatching {
                context.startActivity(viewModel.buildInstallApkIntent(readyState.apkFile))
            }
        } else {
            viewModel.onMarkPendingInstallAfterPermission(false)
        }
    }

    fun triggerApkInstall(apkFile: File) {
        if (viewModel.canRequestPackageInstalls()) {
            runCatching {
                context.startActivity(viewModel.buildInstallApkIntent(apkFile))
            }
        } else {
            viewModel.onMarkPendingInstallAfterPermission(true)
            unknownSourcesLauncher.launch(viewModel.buildUnknownSourcesSettingsIntent())
        }
    }

    // Automatically hand off to Android package installer once download reaches 100%
    val downloadState = uiState.updateState.downloadState
    LaunchedEffect(downloadState) {
        when (downloadState) {
            is ApkDownloadState.Ready -> {
                val path = downloadState.apkFile.absolutePath
                if (autoTriggeredApkPath != path) {
                    autoTriggeredApkPath = path
                    triggerApkInstall(downloadState.apkFile)
                }
            }
            is ApkDownloadState.Idle,
            is ApkDownloadState.Downloading,
            -> {
                autoTriggeredApkPath = null
            }
            else -> Unit
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(TrenCheckColors.PureBlack)
            .statusBarsPadding(),
        contentPadding = PaddingValues(
            start = 20.dp,
            end = 20.dp,
            top = 14.dp,
            bottom = 96.dp,
        ),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item {
            Column {
                Text(
                    text = "Cards & Settings",
                    style = MaterialTheme.typography.headlineSmall,
                    color = TrenCheckColors.PureWhite,
                )
                Text(
                    text = "Beep cards, commuter fare class, and trip history",
                    style = MaterialTheme.typography.bodySmall,
                    color = TrenCheckColors.SecondaryText,
                )
            }
        }

        // Section 1: Commuter Profile
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "COMMUTER PROFILE",
                    style = MaterialTheme.typography.labelMedium,
                    color = TrenCheckColors.SecondaryText,
                )

                MonochromeOptionCard(
                    title = "Regular",
                    subtitle = "Standard stored-value and SJT fare.",
                    badge = "100%",
                    selected = uiState.preferences.commuterType == CommuterType.REGULAR,
                    onClick = { viewModel.onSelectCommuterType(CommuterType.REGULAR) },
                )
                MonochromeOptionCard(
                    title = "Discounted",
                    subtitle = "Student, Senior Citizen, or PWD.",
                    badge = "50% OFF",
                    selected = uiState.preferences.commuterType == CommuterType.DISCOUNTED,
                    onClick = { viewModel.onSelectCommuterType(CommuterType.DISCOUNTED) },
                )

                Spacer(modifier = Modifier.height(2.dp))

                Text(
                    text = "DEFAULT TICKET MODE",
                    style = MaterialTheme.typography.labelMedium,
                    color = TrenCheckColors.SecondaryText,
                )

                val ticketModeOptions = remember {
                    listOf(
                        SlidingSegmentOption(label = "Beep Card"),
                        SlidingSegmentOption(label = "SJT Only"),
                    )
                }
                SlidingPillSegmentedControl(
                    options = ticketModeOptions,
                    selectedIndex = if (uiState.preferences.defaultTicketMode == TicketMode.BEEP_CARD) 0 else 1,
                    onSelect = { idx ->
                        viewModel.onSelectDefaultTicketMode(if (idx == 0) TicketMode.BEEP_CARD else TicketMode.SJT)
                    },
                    modifier = Modifier.fillMaxWidth(),
                    height = 48.dp,
                    trackColor = TrenCheckColors.CardSurface,
                    cellSpacing = 8.dp,
                )

                Spacer(modifier = Modifier.height(2.dp))

                // Home Station Selector
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(TrenCheckCardShape)
                        .background(TrenCheckColors.CardSurface)
                        .border(1.dp, TrenCheckColors.HairlineBorder, TrenCheckCardShape)
                        .tactileClickable(role = Role.Button) { showHomeStationPicker = true }
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    val home = uiState.homeStation
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        if (home != null) {
                            TrainLineIcon(lineCode = home.lineCode, size = 26.dp)
                            Spacer(modifier = Modifier.width(12.dp))
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "HOME STATION",
                                style = MaterialTheme.typography.labelSmall,
                                color = TrenCheckColors.SecondaryText,
                            )
                            Spacer(modifier = Modifier.height(3.dp))
                            Text(
                                text = if (home != null) {
                                    "${home.name} (${home.lineCode})"
                                } else {
                                    "Not set"
                                },
                                style = MaterialTheme.typography.titleSmall,
                                color = TrenCheckColors.PureWhite,
                            )
                        }
                    }
                    Text(
                        text = "Change",
                        style = MaterialTheme.typography.labelLarge,
                        color = TrenCheckColors.PureWhite,
                    )
                }
            }
        }

        // Section 2: App Update Card
        item {
            AppUpdateCard(
                updateState = uiState.updateState,
                onCheckForUpdate = viewModel::onCheckForUpdate,
                onOpenUpdatePrompt = viewModel::onOpenAvailableUpdatePrompt,
            )
        }

        // Section 3: Beep Card Manager
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "BEEP CARDS (${uiState.cards.size})",
                    style = MaterialTheme.typography.labelMedium,
                    color = TrenCheckColors.SecondaryText,
                )
                Row(
                    modifier = Modifier
                        .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                        .clip(CircleShape)
                        .background(TrenCheckColors.PureWhite)
                        .tactileClickable(role = Role.Button) { showAddCardSheet = true }
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = null,
                        tint = TrenCheckColors.PureBlack,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Add Card",
                        style = MaterialTheme.typography.labelMedium,
                        color = TrenCheckColors.PureBlack,
                    )
                }
            }
        }

        if (uiState.cards.isEmpty()) {
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(TrenCheckCardShape)
                        .background(TrenCheckColors.CardSurface)
                        .border(1.dp, TrenCheckColors.HairlineBorder, TrenCheckCardShape)
                        .padding(16.dp),
                ) {
                    Text(
                        text = "No Beep cards saved.",
                        style = MaterialTheme.typography.titleSmall,
                        color = TrenCheckColors.PureWhite,
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Add one or more Beep cards to track balances and low-balance warnings.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TrenCheckColors.SecondaryText,
                    )
                }
            }
        } else {
            items(uiState.cards, key = { "card_${it.id}" }) { card ->
                val isActive = card.id == uiState.preferences.activeBeepCardId
                BeepCardManagerRow(
                    card = card,
                    isActive = isActive,
                    onSetActive = { viewModel.onSelectActiveCard(card.id) },
                    onReloadOrSync = { syncingCard = card },
                    onEdit = { editingCard = card },
                    onDelete = { viewModel.onDeleteCard(card.id) },
                )
            }
        }

        // Section 4: Recent Trip Logs
        item {
            Text(
                text = "RECENT TRIP LOGS (${uiState.recentTrips.size})",
                style = MaterialTheme.typography.labelMedium,
                color = TrenCheckColors.SecondaryText,
            )
        }

        if (uiState.recentTrips.isEmpty()) {
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(TrenCheckCardShape)
                        .background(TrenCheckColors.CardSurface)
                        .border(1.dp, TrenCheckColors.HairlineBorder, TrenCheckCardShape)
                        .padding(16.dp),
                ) {
                    Text(
                        text = "No trips logged yet.",
                        style = MaterialTheme.typography.titleSmall,
                        color = TrenCheckColors.PureWhite,
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Trips logged from the Ride tab appear here.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TrenCheckColors.SecondaryText,
                    )
                }
            }
        } else {
            items(uiState.recentTrips, key = { "trip_${it.id}" }) { trip ->
                TripLogRow(trip = trip)
            }
        }
    }

    // Update Available Prompt Sheet
    val availableRelease = uiState.updateState.availableRelease
    if (uiState.updateState.showUpdatePrompt && availableRelease != null) {
        UpdatePromptModalSheet(
            installedVersion = uiState.updateState.installedVersion,
            release = availableRelease,
            downloadState = uiState.updateState.downloadState,
            onDownloadAndInstall = viewModel::onStartApkDownload,
            onCancelDownload = viewModel::onCancelApkDownload,
            onInstallReadyApk = ::triggerApkInstall,
            onDismiss = viewModel::onDismissUpdatePrompt,
        )
    }

    if (showHomeStationPicker) {
        StationPickerModalSheet(
            title = "Select Home Station",
            stations = uiState.stations,
            selectedStationId = uiState.preferences.homeStationId,
            onSelectStation = viewModel::onSelectHomeStation,
            onDismiss = { showHomeStationPicker = false },
        )
    }

    if (showAddCardSheet) {
        CardEditorModalSheet(
            existingCard = null,
            onSaveNew = { label, balanceCentavos, thresholdCentavos, lastFour ->
                viewModel.onAddCard(label, balanceCentavos, thresholdCentavos, lastFour)
                showAddCardSheet = false
            },
            onSaveEdit = { _, _, _, _ -> },
            onDismiss = { showAddCardSheet = false },
        )
    }

    val cardBeingEdited = editingCard
    if (cardBeingEdited != null) {
        CardEditorModalSheet(
            existingCard = cardBeingEdited,
            onSaveNew = { _, _, _, _ -> },
            onSaveEdit = { card, label, thresholdCentavos, lastFour ->
                viewModel.onUpdateCardDetails(card, label, thresholdCentavos, lastFour)
                editingCard = null
            },
            onDismiss = { editingCard = null },
        )
    }

    val cardBeingSynced = syncingCard
    if (cardBeingSynced != null) {
        BalanceSyncModalSheet(
            card = cardBeingSynced,
            onQuickReload = { delta -> viewModel.onQuickReloadCard(cardBeingSynced.id, delta) },
            onSetExactBalance = { exact -> viewModel.onSetExactCardBalance(cardBeingSynced.id, exact) },
            onDismiss = { syncingCard = null },
        )
    }
}

@Composable
private fun AppUpdateCard(
    updateState: AppUpdateUiState,
    onCheckForUpdate: () -> Unit,
    onOpenUpdatePrompt: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(TrenCheckCardShape)
            .background(TrenCheckColors.CardSurface)
            .border(1.dp, TrenCheckColors.HairlineBorder, TrenCheckCardShape)
            .padding(16.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column {
                Text(
                    text = "App Update",
                    style = MaterialTheme.typography.titleMedium,
                    color = TrenCheckColors.PureWhite,
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "Installed: v${updateState.installedVersion}",
                    style = MaterialTheme.typography.bodySmall,
                    color = TrenCheckColors.SecondaryText,
                )
            }
            if (updateState.availableRelease != null) {
                MonochromeTag(
                    text = "v${updateState.availableRelease.versionName} READY",
                    inverted = true,
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        Button(
            onClick = {
                if (updateState.availableRelease != null && !updateState.isChecking) {
                    onOpenUpdatePrompt()
                } else {
                    onCheckForUpdate()
                }
            },
            enabled = !updateState.isChecking,
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
            shape = CircleShape,
            colors = ButtonDefaults.buttonColors(
                containerColor = TrenCheckColors.PureWhite,
                contentColor = TrenCheckColors.PureBlack,
                disabledContainerColor = TrenCheckColors.PureWhite,
                disabledContentColor = TrenCheckColors.PureBlack,
            ),
        ) {
            if (updateState.isChecking) {
                CircularProgressIndicator(
                    modifier = Modifier.size(16.dp),
                    color = TrenCheckColors.PureBlack,
                    trackColor = TrenCheckColors.HairlineBorder,
                    strokeWidth = 2.dp,
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = "Checking GitHub...",
                    style = MaterialTheme.typography.labelLarge,
                    color = TrenCheckColors.PureBlack,
                )
            } else {
                Text(
                    text = if (updateState.availableRelease != null) {
                        "View Update — v${updateState.availableRelease.versionName}"
                    } else {
                        "Check for Update"
                    },
                    style = MaterialTheme.typography.labelLarge,
                    color = TrenCheckColors.PureBlack,
                )
            }
        }

        val status = updateState.statusMessage
        if (!status.isNullOrBlank() && !updateState.isChecking) {
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = status,
                style = MaterialTheme.typography.bodySmall,
                color = TrenCheckColors.SecondaryText,
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun UpdatePromptModalSheet(
    installedVersion: String,
    release: ReleaseInfo,
    downloadState: ApkDownloadState,
    onDownloadAndInstall: () -> Unit,
    onCancelDownload: () -> Unit,
    onInstallReadyApk: (File) -> Unit,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val isDownloading = downloadState is ApkDownloadState.Downloading

    ModalBottomSheet(
        onDismissRequest = { if (!isDownloading) onDismiss() },
        sheetState = sheetState,
        shape = TrenCheckBottomSheetShape,
        containerColor = TrenCheckColors.CardSurface,
        contentColor = TrenCheckColors.PureWhite,
        dragHandle = { MonochromeSheetDragHandle() },
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 20.dp, end = 20.dp, bottom = 24.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Update Available — v${release.versionName}",
                    style = MaterialTheme.typography.titleLarge,
                    color = TrenCheckColors.PureWhite,
                    modifier = Modifier.weight(1f),
                )
                if (!isDownloading) {
                    IconButton(onClick = onDismiss) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Close",
                            tint = TrenCheckColors.PureWhite,
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                MonochromeTag(text = "v$installedVersion → v${release.versionName}", inverted = true)
                release.fileSizeBytes?.let { bytes ->
                    Text(
                        text = ApkUpdateDownloader.formatBytesToMb(bytes),
                        style = MaterialTheme.typography.labelMedium,
                        color = TrenCheckColors.SecondaryText,
                    )
                }
            }

            if (!release.releaseNotes.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(14.dp))
                HorizontalDivider(thickness = 1.dp, color = TrenCheckColors.HairlineBorder)
                Spacer(modifier = Modifier.height(10.dp))
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 180.dp)
                        .verticalScroll(rememberScrollState()),
                ) {
                    Text(
                        text = release.releaseNotes,
                        style = MaterialTheme.typography.bodySmall,
                        color = TrenCheckColors.SecondaryText,
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            HorizontalDivider(thickness = 1.dp, color = TrenCheckColors.HairlineBorder)
            Spacer(modifier = Modifier.height(16.dp))

            when (downloadState) {
                is ApkDownloadState.Downloading -> {
                    val downloadedLabel = ApkUpdateDownloader.formatBytesToMb(downloadState.bytesDownloaded)
                    val progressText = if (downloadState.totalBytes > 0L) {
                        val totalLabel = ApkUpdateDownloader.formatBytesToMb(downloadState.totalBytes)
                        "$downloadedLabel / $totalLabel — ${downloadState.percentage}%"
                    } else {
                        "$downloadedLabel downloaded"
                    }
                    val speedText = if (downloadState.speedMBps > 0.05) {
                        String.format(Locale.US, "%.1f MB/s", downloadState.speedMBps)
                    } else {
                        "Connecting..."
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = progressText,
                            style = MaterialTheme.typography.labelMedium,
                            color = TrenCheckColors.PureWhite,
                        )
                        Text(
                            text = speedText,
                            style = MaterialTheme.typography.labelSmall,
                            color = TrenCheckColors.SecondaryText,
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    if (downloadState.totalBytes > 0L) {
                        val animatedProgress by animateFloatAsState(
                            targetValue = (downloadState.percentage / 100f).coerceIn(0f, 1f),
                            animationSpec = tween(220),
                            label = "apk_download_progress",
                        )
                        LinearProgressIndicator(
                            progress = { animatedProgress },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp),
                            color = TrenCheckColors.PureWhite,
                            trackColor = TrenCheckColors.HairlineBorder,
                            strokeCap = StrokeCap.Butt,
                        )
                    } else {
                        LinearProgressIndicator(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp),
                            color = TrenCheckColors.PureWhite,
                            trackColor = TrenCheckColors.HairlineBorder,
                            strokeCap = StrokeCap.Butt,
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    UpdateSecondaryButton(
                        text = "Cancel",
                        onClick = onCancelDownload,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }

                is ApkDownloadState.Ready -> {
                    Text(
                        text = "APK downloaded (${ApkUpdateDownloader.formatBytesToMb(downloadState.totalBytes)}). Tap Install APK if the system installer was dismissed.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TrenCheckColors.SecondaryText,
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    MonochromePrimaryButton(
                        text = "Install APK",
                        onClick = { onInstallReadyApk(downloadState.apkFile) },
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    UpdateSecondaryButton(
                        text = "Later",
                        onClick = onDismiss,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }

                is ApkDownloadState.Failed -> {
                    Text(
                        text = "! ${downloadState.message}",
                        style = MaterialTheme.typography.labelMedium,
                        color = TrenCheckColors.PureWhite,
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    MonochromePrimaryButton(
                        text = "Download & Install",
                        onClick = onDownloadAndInstall,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    UpdateSecondaryButton(
                        text = "Later",
                        onClick = onDismiss,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }

                ApkDownloadState.Idle,
                ApkDownloadState.Cancelled,
                -> {
                    if (downloadState is ApkDownloadState.Cancelled) {
                        Text(
                            text = "Download cancelled.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TrenCheckColors.SecondaryText,
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                    }
                    MonochromePrimaryButton(
                        text = "Download & Install",
                        onClick = onDownloadAndInstall,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    UpdateSecondaryButton(
                        text = "Later",
                        onClick = onDismiss,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        }
    }
}

@Composable
private fun UpdateSecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier.height(50.dp),
        shape = CircleShape,
        border = BorderStroke(1.dp, TrenCheckColors.PureWhite),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = TrenCheckColors.PureBlack,
            contentColor = TrenCheckColors.PureWhite,
        ),
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
        )
    }
}

@Composable
private fun BeepCardManagerRow(
    card: BeepCardEntity,
    isActive: Boolean,
    onSetActive: () -> Unit,
    onReloadOrSync: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
) {
    // Subtle breathing #FFFFFF border pulse when balance is <= lowBalanceThreshold
    val lowBalancePulseAlpha = if (card.isLowBalance) {
        val infiniteTransition = rememberInfiniteTransition(label = "low_balance_pulse_${card.id}")
        infiniteTransition.animateFloat(
            initialValue = 0.35f,
            targetValue = 1.0f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 1600, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse,
            ),
            label = "low_balance_alpha",
        ).value
    } else {
        1.0f
    }

    val borderColor = when {
        card.isLowBalance -> TrenCheckColors.PureWhite.copy(alpha = lowBalancePulseAlpha)
        isActive -> TrenCheckColors.PureWhite
        else -> TrenCheckColors.HairlineBorder
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(TrenCheckCardShape)
            .background(TrenCheckColors.CardSurface)
            .border(
                width = if (isActive || card.isLowBalance) 1.5.dp else 1.dp,
                color = borderColor,
                shape = TrenCheckCardShape,
            )
            .tactileClickable(role = Role.Button, pressedScale = 0.985f, onClick = onSetActive)
            .padding(14.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = card.label,
                    style = MaterialTheme.typography.titleMedium,
                    color = TrenCheckColors.PureWhite,
                )
                if (isActive) {
                    MonochromeTag(text = "ACTIVE", inverted = true)
                }
                if (!card.lastFourDigits.isNullOrBlank()) {
                    MonochromeTag(text = "•••• ${card.lastFourDigits}")
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                IconButton(
                    onClick = onEdit,
                    modifier = Modifier.size(48.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Edit,
                        contentDescription = "Edit card",
                        tint = TrenCheckColors.PureWhite,
                        modifier = Modifier.size(18.dp),
                    )
                }
                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.size(48.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteOutline,
                        contentDescription = "Delete card",
                        tint = TrenCheckColors.SecondaryText,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom,
        ) {
            Column {
                AnimatedContent(
                    targetState = card.balanceCentavos,
                    transitionSpec = {
                        TrenCheckMotion.rollingAmountTransitionSpec(targetState, initialState)
                    },
                    label = "card_balance_roll_${card.id}",
                ) { centavos ->
                    Text(
                        text = BeepCardEntity.formatPesoFromCentavos(centavos),
                        style = MaterialTheme.typography.headlineMedium,
                        color = TrenCheckColors.PureWhite,
                    )
                }
                Text(
                    text = "Low-balance alert ≤ ${BeepCardEntity.formatPesoFromCentavos(card.lowBalanceThresholdCentavos)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = TrenCheckColors.SecondaryText,
                )
            }

            Row(
                modifier = Modifier
                    .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                    .clip(CircleShape)
                    .background(TrenCheckColors.PureBlack)
                    .border(1.dp, TrenCheckColors.HairlineBorder, CircleShape)
                    .tactileClickable(role = Role.Button, onClick = onReloadOrSync)
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Sync,
                    contentDescription = null,
                    tint = TrenCheckColors.PureWhite,
                    modifier = Modifier.size(15.dp),
                )
                Text(
                    text = "Reload / Sync",
                    style = MaterialTheme.typography.labelSmall,
                    color = TrenCheckColors.PureWhite,
                )
            }
        }
    }
}

@Composable
private fun TripLogRow(trip: TripLogEntity) {
    val formattedDate = remember(trip.loggedAtEpochMillis) {
        SimpleDateFormat("MMM dd, hh:mm a", Locale.US).format(Date(trip.loggedAtEpochMillis))
    }
    val modeBadge = if (trip.ticketMode == TicketMode.BEEP_CARD.name) "BEEP" else "SJT"

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(TrenCheckCardShape)
            .background(TrenCheckColors.CardSurface)
            .border(1.dp, TrenCheckColors.HairlineBorder, TrenCheckCardShape)
            .padding(horizontal = 14.dp, vertical = 12.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "${trip.originStationName} → ${trip.destinationStationName}",
                style = MaterialTheme.typography.titleSmall,
                color = TrenCheckColors.PureWhite,
                modifier = Modifier.weight(1f),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = BeepCardEntity.formatPesoFromCentavos(trip.fareCentavos),
                style = MaterialTheme.typography.titleMedium,
                color = TrenCheckColors.PureWhite,
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "$formattedDate · ${trip.lineSummary}",
                style = MaterialTheme.typography.bodySmall,
                color = TrenCheckColors.SecondaryText,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                if (trip.commuterType == CommuterType.DISCOUNTED.name) {
                    MonochromeTag(text = "50% OFF")
                }
                MonochromeTag(text = modeBadge)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CardEditorModalSheet(
    existingCard: BeepCardEntity?,
    onSaveNew: (label: String, balanceCentavos: Long, thresholdCentavos: Long, lastFour: String?) -> Unit,
    onSaveEdit: (card: BeepCardEntity, label: String, thresholdCentavos: Long, lastFour: String?) -> Unit,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var label by remember(existingCard?.id) { mutableStateOf(existingCard?.label ?: "Spare Beep") }
    var balanceText by remember(existingCard?.id) { mutableStateOf("100.00") }
    var thresholdText by remember(existingCard?.id) {
        mutableStateOf(
            String.format(
                Locale.US,
                "%.2f",
                (existingCard?.lowBalanceThresholdCentavos ?: BeepCardEntity.DEFAULT_LOW_BALANCE_THRESHOLD_CENTAVOS) / 100.0,
            ),
        )
    }
    var lastFour by remember(existingCard?.id) { mutableStateOf(existingCard?.lastFourDigits ?: "") }
    var errorText by remember { mutableStateOf<String?>(null) }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedTextColor = TrenCheckColors.PureWhite,
        unfocusedTextColor = TrenCheckColors.PureWhite,
        cursorColor = TrenCheckColors.PureWhite,
        focusedContainerColor = TrenCheckColors.CardSurface,
        unfocusedContainerColor = TrenCheckColors.CardSurface,
        focusedBorderColor = TrenCheckColors.PureWhite,
        unfocusedBorderColor = TrenCheckColors.HairlineBorder,
    )

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = TrenCheckBottomSheetShape,
        containerColor = TrenCheckColors.CardSurface,
        contentColor = TrenCheckColors.PureWhite,
        dragHandle = { MonochromeSheetDragHandle() },
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 20.dp, end = 20.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = if (existingCard == null) "Add Beep Card" else "Edit Beep Card",
                    style = MaterialTheme.typography.titleLarge,
                    color = TrenCheckColors.PureWhite,
                )
                IconButton(onClick = onDismiss) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Close",
                        tint = TrenCheckColors.PureWhite,
                    )
                }
            }

            OutlinedTextField(
                value = label,
                onValueChange = { label = it.take(24) },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                shape = TrenCheckButtonShape,
                label = { Text("Card Label", color = TrenCheckColors.SecondaryText) },
                colors = fieldColors,
            )

            if (existingCard == null) {
                OutlinedTextField(
                    value = balanceText,
                    onValueChange = {
                        balanceText = filterPesoText(it)
                        errorText = null
                    },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = TrenCheckButtonShape,
                    label = { Text("Starting Balance", color = TrenCheckColors.SecondaryText) },
                    prefix = { Text("₱ ", color = TrenCheckColors.PureWhite) },
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Decimal,
                        imeAction = ImeAction.Next,
                    ),
                    colors = fieldColors,
                )
            }

            OutlinedTextField(
                value = thresholdText,
                onValueChange = {
                    thresholdText = filterPesoText(it)
                    errorText = null
                },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                shape = TrenCheckButtonShape,
                label = { Text("Low-Balance Warning (₱)", color = TrenCheckColors.SecondaryText) },
                prefix = { Text("₱ ", color = TrenCheckColors.PureWhite) },
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Decimal,
                    imeAction = ImeAction.Next,
                ),
                colors = fieldColors,
            )

            OutlinedTextField(
                value = lastFour,
                onValueChange = {
                    lastFour = it.filter { ch -> ch.isDigit() }.take(4)
                    errorText = null
                },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                shape = TrenCheckButtonShape,
                label = { Text("Last 4 Digits (Optional)", color = TrenCheckColors.SecondaryText) },
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Number,
                    imeAction = ImeAction.Done,
                ),
                colors = fieldColors,
            )

            if (errorText != null) {
                Text(
                    text = "! $errorText",
                    style = MaterialTheme.typography.labelMedium,
                    color = TrenCheckColors.PureWhite,
                )
            }

            HorizontalDivider(thickness = 1.dp, color = TrenCheckColors.HairlineBorder)

            MonochromePrimaryButton(
                text = if (existingCard == null) "Save Card" else "Save Changes",
                onClick = {
                    val threshold = parsePesoInputToCentavos(thresholdText)
                    if (threshold == null) {
                        errorText = "Enter a valid low-balance threshold."
                        return@MonochromePrimaryButton
                    }
                    if (lastFour.isNotEmpty() && lastFour.length != 4) {
                        errorText = "Last 4 digits must be 4 numbers or blank."
                        return@MonochromePrimaryButton
                    }
                    if (existingCard == null) {
                        val bal = parsePesoInputToCentavos(balanceText)
                        if (bal == null) {
                            errorText = "Enter a valid starting balance (₱0.00 - ₱10,000.00)."
                            return@MonochromePrimaryButton
                        }
                        onSaveNew(label, bal, threshold, lastFour)
                    } else {
                        onSaveEdit(existingCard, label, threshold, lastFour)
                    }
                },
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}
