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
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.trencheck.app.data.local.BeepCardEntity
import com.trencheck.app.data.local.StationEntity
import com.trencheck.app.data.local.TripLogEntity
import com.trencheck.app.data.model.CommuterType
import com.trencheck.app.data.model.TicketMode
import com.trencheck.app.data.update.ApkDownloadState
import com.trencheck.app.data.update.ApkUpdateDownloader
import com.trencheck.app.data.update.ReleaseInfo
import com.trencheck.app.ui.components.MonochromePrimaryButton
import com.trencheck.app.ui.components.MonochromeTag
import com.trencheck.app.ui.components.SegmentedPillOption
import com.trencheck.app.ui.components.SegmentedPillToggle
import com.trencheck.app.ui.components.StationPickerModalSheet
import com.trencheck.app.ui.components.TrainLineIcon
import com.trencheck.app.ui.components.TrenCheckBottomSheetShape
import com.trencheck.app.ui.ride.SyncBalanceSheet
import com.trencheck.app.ui.theme.RailGlassColors
import com.trencheck.app.ui.theme.TrenCheckColors
import com.trencheck.app.ui.theme.TrenCheckMotion
import com.trencheck.app.ui.theme.UrbanistFontFamily
import com.trencheck.app.ui.theme.smokedDarkGlass
import com.trencheck.app.ui.theme.smokedDarkGlassSheet
import com.trencheck.app.ui.theme.tactileClickable
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val CardsPrimaryCardShape = RoundedCornerShape(20.dp)
private val CardsTripLogCardShape = RoundedCornerShape(16.dp)
private val CardsTripBadgeBacking = Color(0xFF121419)
private val CardsSheetDragHandle = Color(0x4DFFFFFF)
private val FlatCardsControlFill = Color(0xFF1A1A1A)
private val FlatCardsControlBorder = Color(0xFF2E2E2E)

@Composable
fun CardsScreen(
    viewModel: CardsViewModel,
    onReplayTutorial: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }

    var showHomeStationPicker by remember { mutableStateOf(false) }
    var showAddCardSheet by remember { mutableStateOf(false) }
    var editingCard by remember { mutableStateOf<BeepCardEntity?>(null) }
    var syncingCard by remember { mutableStateOf<BeepCardEntity?>(null) }
    var activeLegalDocument by remember { mutableStateOf<LegalDocumentType?>(null) }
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

    // Monochrome Undo Snackbar for deleted Beep cards
    LaunchedEffect(uiState.snackbar?.id) {
        val snack = uiState.snackbar ?: return@LaunchedEffect
        snackbarHostState.currentSnackbarData?.dismiss()
        val result = snackbarHostState.showSnackbar(
            message = snack.message,
            actionLabel = snack.actionLabel,
            duration = if (snack.undoDeletedCard != null) SnackbarDuration.Long else SnackbarDuration.Short,
        )
        if (result == SnackbarResult.ActionPerformed && snack.undoDeletedCard != null) {
            viewModel.onUndoDeleteCard(snack.undoDeletedCard)
        } else {
            viewModel.onSnackbarDismissed()
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(TrenCheckColors.PureBlack),
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding(),
            contentPadding = PaddingValues(
                start = 20.dp,
                end = 20.dp,
                top = 8.dp,
                bottom = 108.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            // 1. Header Row (48.dp min height): Title + Subtitle on left, + Add Card pill on right
            item(key = "cards_header") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 48.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Cards & Settings",
                            fontFamily = UrbanistFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp,
                            lineHeight = 24.sp,
                            color = TrenCheckColors.PureWhite,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = "Manage Beep cards, fare class, and preferences",
                            fontFamily = UrbanistFontFamily,
                            fontWeight = FontWeight.Normal,
                            fontSize = 12.sp,
                            lineHeight = 16.sp,
                            color = TrenCheckColors.SecondaryText,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    Box(
                        modifier = Modifier
                            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                            .tactileClickable(role = Role.Button) { showAddCardSheet = true },
                        contentAlignment = Alignment.CenterEnd,
                    ) {
                        Row(
                            modifier = Modifier
                                .height(38.dp)
                                .clip(CircleShape)
                                .background(TrenCheckColors.PureWhite)
                                .padding(horizontal = 13.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Add,
                                contentDescription = null,
                                tint = TrenCheckColors.PureBlack,
                                modifier = Modifier.size(16.dp),
                            )
                            Text(
                                text = "Add Card",
                                fontFamily = UrbanistFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = TrenCheckColors.PureBlack,
                                maxLines = 1,
                                softWrap = false,
                            )
                        }
                    }
                }
            }

            // 2. BEEP CARDS Section (Primary Purpose of the Tab — Visible Above the Fold)
            item(key = "section_beep_cards") {
                SectionMicroHeader(text = "BEEP CARDS (${uiState.cards.size})")
            }

            if (uiState.cards.isEmpty()) {
                item(key = "empty_beep_cards") {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .smokedDarkGlass(shape = CardsPrimaryCardShape)
                            .padding(16.dp),
                    ) {
                        Text(
                            text = "No Beep cards saved",
                            fontFamily = UrbanistFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 14.sp,
                            color = TrenCheckColors.PureWhite,
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Tap + Add Card above to track stored-value balances offline.",
                            fontFamily = UrbanistFontFamily,
                            fontWeight = FontWeight.Normal,
                            fontSize = 12.sp,
                            lineHeight = 16.sp,
                            color = RailGlassColors.SecondaryText,
                        )
                    }
                }
            } else {
                items(
                    items = uiState.cards,
                    key = { "card_${it.id}" },
                    contentType = { "beep_card" },
                ) { card ->
                    val isActive = card.id == uiState.preferences.activeBeepCardId
                    BeepCardItem(
                        card = card,
                        isActive = isActive,
                        onSetActive = { viewModel.onSelectActiveCard(card.id) },
                        onReloadOrSync = { syncingCard = card },
                        onEdit = { editingCard = card },
                        onDelete = { viewModel.onDeleteCard(card.id) },
                        modifier = Modifier.animateItem(),
                    )
                }
            }

            // 3. Unified COMMUTER SETTINGS Card (Commuter Profile + Ticket Mode + Home Station)
            item(key = "section_commuter_settings") {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    SectionMicroHeader(text = "COMMUTER SETTINGS")
                    UnifiedCommuterSettingsCard(
                        commuterType = uiState.preferences.commuterType,
                        defaultTicketMode = uiState.preferences.defaultTicketMode,
                        homeStation = uiState.homeStation,
                        onSelectCommuterType = viewModel::onSelectCommuterType,
                        onSelectDefaultTicketMode = viewModel::onSelectDefaultTicketMode,
                        onPickHomeStation = { showHomeStationPicker = true },
                    )
                }
            }

            // 4. Compact APP UPDATE Row
            item(key = "section_app_update", contentType = "app_update") {
                CompactAppUpdateRow(
                    updateState = uiState.updateState,
                    onCheckForUpdate = viewModel::onCheckForUpdate,
                    onOpenUpdatePrompt = viewModel::onOpenAvailableUpdatePrompt,
                )
            }

            // 5. LEGAL & ABOUT Section
            item(key = "section_legal_about", contentType = "legal_about") {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    SectionMicroHeader(text = "LEGAL & ABOUT")
                    LegalAndAboutCard(
                        onOpenDocument = { activeLegalDocument = it },
                        onReplayTutorial = onReplayTutorial,
                    )
                }
            }

            // 6. RECENT TRIP LOGS Section (Divider-Free Translucent Glass Cards)
            item(key = "section_recent_trips", contentType = "recent_trips") {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    SectionMicroHeader(text = "RECENT TRIP LOGS (${uiState.recentTrips.size})")

                    if (uiState.recentTrips.isEmpty()) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .smokedDarkGlass(shape = CardsPrimaryCardShape)
                                .padding(14.dp),
                        ) {
                            Text(
                                text = "No trips logged yet.",
                                fontFamily = UrbanistFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 14.sp,
                                color = TrenCheckColors.PureWhite,
                            )
                            Spacer(modifier = Modifier.height(3.dp))
                            Text(
                                text = "Trips logged from the Ride tab appear here.",
                                fontFamily = UrbanistFontFamily,
                                fontWeight = FontWeight.Normal,
                                fontSize = 12.sp,
                                color = RailGlassColors.SecondaryText,
                            )
                        }
                    } else {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            uiState.recentTrips.forEach { trip ->
                                CardsTripLogRow(trip = trip)
                            }
                        }
                    }
                }
            }

            // 7. Subtle Copyright Footer
            item(key = "cards_copyright_footer", contentType = "copyright_footer") {
                Text(
                    text = "© 2026 TrenCheck · Jeysi2405. All rights reserved.",
                    fontFamily = UrbanistFontFamily,
                    fontWeight = FontWeight.Normal,
                    fontSize = 12.sp,
                    color = TrenCheckColors.InactiveNavContent,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 6.dp, bottom = 8.dp),
                )
            }
        }

        // Monochrome Undo Snackbar above floating navigation bar
        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(horizontal = 20.dp)
                .padding(bottom = 96.dp),
        ) { data ->
            val actionLabel = data.visuals.actionLabel
            Snackbar(
                containerColor = TrenCheckColors.PureWhite,
                contentColor = TrenCheckColors.PureBlack,
                actionContentColor = TrenCheckColors.PureBlack,
                shape = CircleShape,
                action = if (actionLabel != null) {
                    {
                        Box(
                            modifier = Modifier
                                .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                                .tactileClickable(role = Role.Button) { data.performAction() },
                            contentAlignment = Alignment.Center,
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = TrenCheckColors.PureBlack,
                            ) {
                                Text(
                                    text = actionLabel,
                                    fontFamily = UrbanistFontFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 12.sp,
                                    color = TrenCheckColors.PureWhite,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                )
                            }
                        }
                    }
                } else {
                    null
                },
            ) {
                Text(
                    text = data.visuals.message,
                    fontFamily = UrbanistFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.sp,
                    color = TrenCheckColors.PureBlack,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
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

    // Searchable Select Home Station Sheet with Clear Home Station option
    if (showHomeStationPicker) {
        StationPickerModalSheet(
            title = "Select Home Station",
            stations = uiState.stations,
            selectedStationId = uiState.preferences.homeStationId,
            onSelectStation = viewModel::onSelectHomeStation,
            onClearSelection = { viewModel.onSelectHomeStation(null) },
            clearActionLabel = "Clear Home Station",
            onDismiss = { showHomeStationPicker = false },
        )
    }

    // Standardized Add Beep Card Sheet
    if (showAddCardSheet) {
        AddEditCardSheet(
            existingCard = null,
            onSave = { label, balanceCentavos, thresholdCentavos ->
                viewModel.onAddCard(label, balanceCentavos, thresholdCentavos)
            },
            onDismiss = { showAddCardSheet = false },
        )
    }

    // Standardized Edit Beep Card Sheet
    val cardBeingEdited = editingCard
    if (cardBeingEdited != null) {
        AddEditCardSheet(
            existingCard = cardBeingEdited,
            onSave = { label, balanceCentavos, thresholdCentavos ->
                viewModel.onUpdateCardDetails(
                    card = cardBeingEdited,
                    newLabel = label,
                    newThresholdCentavos = thresholdCentavos,
                    newBalanceCentavos = balanceCentavos,
                )
            },
            onDismiss = { editingCard = null },
        )
    }

    // Shared Sync / Reload Balance Sheet
    val cardBeingSynced = syncingCard
    if (cardBeingSynced != null) {
        SyncBalanceSheet(
            card = cardBeingSynced,
            onSaveBalance = { exactCentavos ->
                viewModel.onSetExactCardBalance(cardBeingSynced.id, exactCentavos)
            },
            onDismiss = { syncingCard = null },
        )
    }

    // Legal & About Glassmorphic Bottom Sheet
    val legalDoc = activeLegalDocument
    if (legalDoc != null) {
        LegalInfoSheet(
            documentType = legalDoc,
            onDismiss = { activeLegalDocument = null },
        )
    }
}

@Composable
private fun LegalAndAboutCard(
    onOpenDocument: (LegalDocumentType) -> Unit,
    onReplayTutorial: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .smokedDarkGlass(shape = CardsPrimaryCardShape)
            .padding(horizontal = 14.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        LegalAndAboutRow(
            label = "Terms & Conditions",
            onClick = { onOpenDocument(LegalDocumentType.TERMS) },
        )
        LegalAndAboutRow(
            label = "Offline Privacy Policy",
            onClick = { onOpenDocument(LegalDocumentType.PRIVACY) },
        )
        LegalAndAboutRow(
            label = "Copyright & Transit Disclaimer",
            onClick = { onOpenDocument(LegalDocumentType.COPYRIGHT) },
        )
        LegalAndAboutRow(
            label = "Replay App Tutorial",
            onClick = onReplayTutorial,
        )
    }
}

@Composable
private fun LegalAndAboutRow(
    label: String,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 48.dp)
            .tactileClickable(role = Role.Button, pressedScale = 0.985f, onClick = onClick)
            .padding(vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            fontFamily = UrbanistFontFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 14.sp,
            lineHeight = 19.sp,
            color = TrenCheckColors.PureWhite,
            modifier = Modifier.weight(1f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Spacer(modifier = Modifier.width(8.dp))
        Icon(
            imageVector = Icons.Rounded.ChevronRight,
            contentDescription = null,
            tint = RailGlassColors.MicroLabelText,
            modifier = Modifier.size(18.dp),
        )
    }
}

@Composable
private fun SectionMicroHeader(
    text: String,
    modifier: Modifier = Modifier,
) {
    Text(
        text = text,
        fontFamily = UrbanistFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 11.sp,
        letterSpacing = 0.8.sp,
        color = TrenCheckColors.InactiveNavContent,
        modifier = modifier,
    )
}

@Composable
private fun BeepCardItem(
    card: BeepCardEntity,
    isActive: Boolean,
    onSetActive: () -> Unit,
    onReloadOrSync: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val isLowBalance = card.isLowBalance
    val lowBalancePulseAlpha = if (isLowBalance) {
        val infiniteTransition = rememberInfiniteTransition(label = "low_balance_pulse_${card.id}")
        infiniteTransition.animateFloat(
            initialValue = 0.4f,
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

    val borderWidth = if (isActive || isLowBalance) 1.5.dp else 1.25.dp
    val borderStart = when {
        isLowBalance -> TrenCheckColors.PureWhite.copy(alpha = lowBalancePulseAlpha)
        isActive -> Color(0xB3FFFFFF)
        else -> Color(0x59FFFFFF)
    }
    val borderEnd = when {
        isLowBalance -> TrenCheckColors.PureWhite.copy(alpha = lowBalancePulseAlpha * 0.55f)
        isActive -> Color(0x40FFFFFF)
        else -> Color(0x1AFFFFFF)
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .smokedDarkGlass(
                shape = CardsPrimaryCardShape,
                borderStart = borderStart,
                borderEnd = borderEnd,
                borderWidth = borderWidth,
            )
            .tactileClickable(role = Role.Button, pressedScale = 0.985f, onClick = onSetActive)
            .padding(16.dp),
    ) {
        // Top Card Row: Label + glass status pill on left; Edit + Delete glass circular buttons on right
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f),
            ) {
                Text(
                    text = card.label,
                    fontFamily = UrbanistFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 17.sp,
                    lineHeight = 21.sp,
                    color = TrenCheckColors.PureWhite,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false),
                )

                if (isActive) {
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(TrenCheckColors.PureWhite)
                            .padding(horizontal = 9.dp, vertical = 3.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = "ACTIVE",
                            fontFamily = UrbanistFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.sp,
                            letterSpacing = 0.5.sp,
                            color = TrenCheckColors.PureBlack,
                            maxLines = 1,
                            softWrap = false,
                        )
                    }
                } else {
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(FlatCardsControlFill)
                            .border(1.dp, FlatCardsControlBorder, CircleShape)
                            .padding(horizontal = 9.dp, vertical = 3.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = "Set Active",
                            fontFamily = UrbanistFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 10.sp,
                            color = RailGlassColors.SecondaryText,
                            maxLines = 1,
                            softWrap = false,
                        )
                    }
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Box(
                    modifier = Modifier
                        .defaultMinSize(minWidth = 44.dp, minHeight = 44.dp)
                        .tactileClickable(role = Role.Button, onClick = onEdit),
                    contentAlignment = Alignment.Center,
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(FlatCardsControlFill)
                            .border(1.dp, FlatCardsControlBorder, CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Edit,
                            contentDescription = "Edit card",
                            tint = TrenCheckColors.PureWhite,
                            modifier = Modifier.size(16.dp),
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .defaultMinSize(minWidth = 44.dp, minHeight = 44.dp)
                        .tactileClickable(role = Role.Button, onClick = onDelete),
                    contentAlignment = Alignment.Center,
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(FlatCardsControlFill)
                            .border(1.dp, FlatCardsControlBorder, CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = "Delete card",
                            tint = RailGlassColors.SecondaryText,
                            modifier = Modifier.size(16.dp),
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Bottom Card Row: Rolling 30.sp balance + alert line on left; glass Reload / Sync pill on right
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                AnimatedContent(
                    targetState = card.balanceCentavos,
                    transitionSpec = {
                        TrenCheckMotion.rollingAmountTransitionSpec(targetState, initialState)
                    },
                    label = "card_balance_roll_${card.id}",
                ) { centavos ->
                    Text(
                        text = BeepCardEntity.formatPesoFromCentavos(centavos),
                        fontFamily = UrbanistFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 30.sp,
                        lineHeight = 34.sp,
                        letterSpacing = (-0.6).sp,
                        color = TrenCheckColors.PureWhite,
                        maxLines = 1,
                        softWrap = false,
                    )
                }
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = "Low-balance alert ≤ ${BeepCardEntity.formatPesoFromCentavos(card.lowBalanceThresholdCentavos)}",
                    fontFamily = UrbanistFontFamily,
                    fontWeight = if (isLowBalance) FontWeight.Medium else FontWeight.Normal,
                    fontSize = 12.sp,
                    lineHeight = 16.sp,
                    color = if (isLowBalance) TrenCheckColors.PureWhite else RailGlassColors.SecondaryText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            Box(
                modifier = Modifier
                    .defaultMinSize(minHeight = 48.dp)
                    .tactileClickable(role = Role.Button, onClick = onReloadOrSync),
                contentAlignment = Alignment.BottomEnd,
            ) {
                Row(
                    modifier = Modifier
                        .height(40.dp)
                        .clip(CircleShape)
                        .background(FlatCardsControlFill)
                        .border(1.dp, FlatCardsControlBorder, CircleShape)
                        .padding(horizontal = 13.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Sync,
                        contentDescription = null,
                        tint = TrenCheckColors.PureWhite,
                        modifier = Modifier.size(16.dp),
                    )
                    Text(
                        text = "Reload / Sync",
                        fontFamily = UrbanistFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.sp,
                        color = TrenCheckColors.PureWhite,
                        maxLines = 1,
                        softWrap = false,
                    )
                }
            }
        }
    }
}

@Composable
private fun UnifiedCommuterSettingsCard(
    commuterType: CommuterType,
    defaultTicketMode: TicketMode,
    homeStation: StationEntity?,
    onSelectCommuterType: (CommuterType) -> Unit,
    onSelectDefaultTicketMode: (TicketMode) -> Unit,
    onPickHomeStation: () -> Unit,
) {
    val profileOptions = remember {
        listOf(
            SegmentedPillOption(label = "Regular"),
            SegmentedPillOption(label = "Discounted (50%)"),
        )
    }
    val ticketModeOptions = remember {
        listOf(
            SegmentedPillOption(label = "Beep Card"),
            SegmentedPillOption(label = "SJT (No Card)"),
        )
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .smokedDarkGlass(shape = CardsPrimaryCardShape)
            .padding(14.dp),
    ) {
        // Row 1: Commuter Profile
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "COMMUTER PROFILE",
                fontFamily = UrbanistFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 10.sp,
                letterSpacing = 0.6.sp,
                color = RailGlassColors.MicroLabelText,
            )
            Text(
                text = if (commuterType == CommuterType.DISCOUNTED) "50% OFF" else "100% RATE",
                fontFamily = UrbanistFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 10.sp,
                letterSpacing = 0.5.sp,
                color = TrenCheckColors.PureWhite,
            )
        }

        Spacer(modifier = Modifier.height(6.dp))

        SegmentedPillToggle(
            options = profileOptions,
            selectedIndex = if (commuterType == CommuterType.REGULAR) 0 else 1,
            onSelect = { idx ->
                onSelectCommuterType(if (idx == 0) CommuterType.REGULAR else CommuterType.DISCOUNTED)
            },
            modifier = Modifier.fillMaxWidth(),
            onGlassSurface = true,
            height = 44.dp,
        )

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = if (commuterType == CommuterType.REGULAR) {
                "Standard stored-value and SJT fare."
            } else {
                "Student, Senior Citizen, or PWD with valid ID."
            },
            fontFamily = UrbanistFontFamily,
            fontWeight = FontWeight.Normal,
            fontSize = 12.sp,
            lineHeight = 16.sp,
            color = RailGlassColors.SecondaryText,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )

        Spacer(modifier = Modifier.height(14.dp))

        // Row 2: Default Ticket Mode
        Text(
            text = "DEFAULT TICKET MODE",
            fontFamily = UrbanistFontFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 10.sp,
            letterSpacing = 0.6.sp,
            color = RailGlassColors.MicroLabelText,
        )

        Spacer(modifier = Modifier.height(6.dp))

        SegmentedPillToggle(
            options = ticketModeOptions,
            selectedIndex = if (defaultTicketMode == TicketMode.BEEP_CARD) 0 else 1,
            onSelect = { idx ->
                onSelectDefaultTicketMode(if (idx == 0) TicketMode.BEEP_CARD else TicketMode.SJT)
            },
            modifier = Modifier.fillMaxWidth(),
            onGlassSurface = true,
            height = 44.dp,
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Row 3: Home Station Selector Flat Pill
        Text(
            text = "HOME STATION",
            fontFamily = UrbanistFontFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 10.sp,
            letterSpacing = 0.6.sp,
            color = RailGlassColors.MicroLabelText,
        )

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(CircleShape)
                .background(FlatCardsControlFill)
                .border(1.dp, FlatCardsControlBorder, CircleShape)
                .tactileClickable(role = Role.Button, pressedScale = 0.985f, onClick = onPickHomeStation)
                .padding(horizontal = 14.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (homeStation != null) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    TrainLineIcon(lineCode = homeStation.lineCode, size = 22.dp)
                    Text(
                        text = homeStation.name,
                        fontFamily = UrbanistFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 15.sp,
                        lineHeight = 19.sp,
                        color = TrenCheckColors.PureWhite,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            } else {
                Text(
                    text = "Not set",
                    fontFamily = UrbanistFontFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 15.sp,
                    lineHeight = 19.sp,
                    color = RailGlassColors.SecondaryText,
                    modifier = Modifier.weight(1f),
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    text = "Change",
                    fontFamily = UrbanistFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 12.sp,
                    color = TrenCheckColors.PureWhite,
                    maxLines = 1,
                    softWrap = false,
                )
                Icon(
                    imageVector = Icons.Rounded.KeyboardArrowDown,
                    contentDescription = null,
                    tint = TrenCheckColors.PureWhite,
                    modifier = Modifier.size(18.dp),
                )
            }
        }
    }
}

@Composable
private fun CompactAppUpdateRow(
    updateState: AppUpdateUiState,
    onCheckForUpdate: () -> Unit,
    onOpenUpdatePrompt: () -> Unit,
) {
    val subtitle = when {
        updateState.isChecking -> "Checking GitHub..."
        !updateState.statusMessage.isNullOrBlank() -> updateState.statusMessage
        else -> "Installed: v${updateState.installedVersion}"
    }
    val hasAvailableRelease = updateState.availableRelease != null && !updateState.isChecking

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .smokedDarkGlass(shape = CardsPrimaryCardShape)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "App Update",
                fontFamily = UrbanistFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 15.sp,
                lineHeight = 19.sp,
                color = TrenCheckColors.PureWhite,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle,
                fontFamily = UrbanistFontFamily,
                fontWeight = FontWeight.Normal,
                fontSize = 12.sp,
                lineHeight = 16.sp,
                color = RailGlassColors.SecondaryText,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }

        Spacer(modifier = Modifier.width(10.dp))

        Box(
            modifier = Modifier
                .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                .tactileClickable(
                    enabled = !updateState.isChecking,
                    role = Role.Button,
                ) {
                    if (hasAvailableRelease) {
                        onOpenUpdatePrompt()
                    } else {
                        onCheckForUpdate()
                    }
                },
            contentAlignment = Alignment.CenterEnd,
        ) {
            Box(
                modifier = Modifier
                    .height(38.dp)
                    .clip(CircleShape)
                    .background(TrenCheckColors.PureWhite)
                    .padding(horizontal = 14.dp),
                contentAlignment = Alignment.Center,
            ) {
                if (updateState.isChecking) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(16.dp),
                        color = TrenCheckColors.PureBlack,
                        trackColor = TrenCheckColors.HairlineBorder,
                        strokeWidth = 2.dp,
                    )
                } else {
                    Text(
                        text = if (hasAvailableRelease) "View Update" else "Check for Update",
                        fontFamily = UrbanistFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = TrenCheckColors.PureBlack,
                        maxLines = 1,
                        softWrap = false,
                    )
                }
            }
        }
    }
}

@Composable
private fun CardsTripLogRow(trip: TripLogEntity) {
    val lineParts = remember(trip.lineSummary) {
        trip.lineSummary.split("→").map { it.trim() }.filter { it.isNotEmpty() }
    }
    val originLine = lineParts.firstOrNull() ?: "LRT-1"
    val destinationLine = lineParts.getOrNull(1)?.takeIf { it != originLine }

    val formattedTimestamp = remember(trip.loggedAtEpochMillis) {
        SimpleDateFormat("MMM d, h:mm a", Locale.US).format(Date(trip.loggedAtEpochMillis))
    }
    val modeLabel = if (trip.ticketMode == TicketMode.BEEP_CARD.name) "Beep Card" else "SJT"
    val commuterLabel = if (trip.commuterType == CommuterType.DISCOUNTED.name) "50% Disc" else "Regular"
    val formattedFare = BeepCardEntity.formatPesoFromCentavos(trip.fareCentavos)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .smokedDarkGlass(shape = CardsTripLogCardShape)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (destinationLine != null) {
            Box(modifier = Modifier.size(width = 32.dp, height = 30.dp)) {
                TrainLineIcon(
                    lineCode = originLine,
                    size = 22.dp,
                    modifier = Modifier.align(Alignment.TopStart),
                )
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .clip(CircleShape)
                        .background(CardsTripBadgeBacking)
                        .border(1.dp, CardsTripBadgeBacking, CircleShape),
                ) {
                    TrainLineIcon(lineCode = destinationLine, size = 22.dp)
                }
            }
        } else {
            Box(
                modifier = Modifier.width(32.dp),
                contentAlignment = Alignment.CenterStart,
            ) {
                TrainLineIcon(lineCode = originLine, size = 26.dp)
            }
        }

        Spacer(modifier = Modifier.width(10.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "${trip.originStationName} → ${trip.destinationStationName}",
                fontFamily = UrbanistFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp,
                lineHeight = 19.sp,
                color = TrenCheckColors.PureWhite,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "$formattedTimestamp · $modeLabel · $commuterLabel",
                fontFamily = UrbanistFontFamily,
                fontWeight = FontWeight.Normal,
                fontSize = 12.sp,
                lineHeight = 16.sp,
                color = TrenCheckColors.SecondaryText,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }

        Spacer(modifier = Modifier.width(10.dp))

        Text(
            text = formattedFare,
            fontFamily = UrbanistFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 15.sp,
            color = TrenCheckColors.PureWhite,
            maxLines = 1,
            softWrap = false,
        )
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
        containerColor = Color.Transparent,
        contentColor = TrenCheckColors.PureWhite,
        dragHandle = null,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .smokedDarkGlassSheet(shape = TrenCheckBottomSheetShape)
                .padding(start = 20.dp, end = 20.dp, bottom = 24.dp),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp, bottom = 8.dp),
                contentAlignment = Alignment.Center,
            ) {
                Box(
                    modifier = Modifier
                        .width(36.dp)
                        .height(4.dp)
                        .clip(CircleShape)
                        .background(CardsSheetDragHandle),
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Update Available — v${release.versionName}",
                    fontFamily = UrbanistFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    lineHeight = 22.sp,
                    color = TrenCheckColors.PureWhite,
                    modifier = Modifier.weight(1f),
                )
                if (!isDownloading) {
                    Box(
                        modifier = Modifier
                            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                            .tactileClickable(role = Role.Button, onClick = onDismiss),
                        contentAlignment = Alignment.CenterEnd,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(FlatCardsControlFill)
                                .border(1.dp, FlatCardsControlBorder, CircleShape),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Close",
                                tint = TrenCheckColors.PureWhite,
                                modifier = Modifier.size(18.dp),
                            )
                        }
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
                        color = RailGlassColors.SecondaryText,
                    )
                }
            }

            if (!release.releaseNotes.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(14.dp))
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 180.dp)
                        .verticalScroll(rememberScrollState()),
                ) {
                    Text(
                        text = release.releaseNotes,
                        style = MaterialTheme.typography.bodySmall,
                        color = RailGlassColors.SecondaryText,
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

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
                            strokeCap = StrokeCap.Round,
                        )
                    } else {
                        LinearProgressIndicator(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp),
                            color = TrenCheckColors.PureWhite,
                            trackColor = TrenCheckColors.HairlineBorder,
                            strokeCap = StrokeCap.Round,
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
    Box(
        modifier = modifier
            .height(50.dp)
            .clip(CircleShape)
            .background(FlatCardsControlFill)
            .border(1.dp, FlatCardsControlBorder, CircleShape)
            .tactileClickable(role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            fontFamily = UrbanistFontFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 14.sp,
            color = TrenCheckColors.PureWhite,
        )
    }
}
