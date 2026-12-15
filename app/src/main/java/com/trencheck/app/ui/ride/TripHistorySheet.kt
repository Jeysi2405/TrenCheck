package com.trencheck.app.ui.ride

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.trencheck.app.data.local.BeepCardEntity
import com.trencheck.app.data.local.TripLogEntity
import com.trencheck.app.data.model.CommuterType
import com.trencheck.app.data.model.TicketMode
import com.trencheck.app.ui.components.TrainLineIcon
import com.trencheck.app.ui.theme.TrenCheckColors
import com.trencheck.app.ui.theme.UrbanistFontFamily
import com.trencheck.app.ui.theme.tactileClickable
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val HistoryEmptyTextColor = Color(0xFF94A3B8)
private val HistoryCardFillColor = Color(0xFF141414)
private val HistoryDividerColor = Color(0xFF242424)
private val HistoryRowBadgeBacking = Color(0xFF141414)
private val HistoryCardShape = RoundedCornerShape(18.dp)
private val FlatHistoryControlFill = Color(0xFF1A1A1A)

@Composable
fun TripHistoryScreen(
    trips: List<TripLogEntity>,
    onSelectTrip: (TripLogEntity) -> Unit,
    onDeleteTrip: (Long) -> Unit,
    onClearAll: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val countLabel = "${trips.size} ${if (trips.size == 1) "trip" else "trips"} logged"

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(TrenCheckColors.PureBlack)
            .statusBarsPadding()
            .navigationBarsPadding(),
    ) {
        // Top Bar: Back button + Title on left; Clear All button on right
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 12.dp, end = 20.dp, top = 6.dp, bottom = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f),
            ) {
                Box(
                    modifier = Modifier
                        .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                        .tactileClickable(role = Role.Button, onClick = onBack),
                    contentAlignment = Alignment.Center,
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(FlatHistoryControlFill),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back",
                            tint = TrenCheckColors.PureWhite,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Trip History",
                        fontFamily = UrbanistFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp,
                        lineHeight = 24.sp,
                        color = TrenCheckColors.PureWhite,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = countLabel,
                        fontFamily = UrbanistFontFamily,
                        fontWeight = FontWeight.Normal,
                        fontSize = 12.sp,
                        lineHeight = 16.sp,
                        color = TrenCheckColors.SecondaryText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            if (trips.isNotEmpty()) {
                Spacer(modifier = Modifier.width(8.dp))
                Box(
                    modifier = Modifier
                        .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                        .tactileClickable(role = Role.Button, onClick = onClearAll),
                    contentAlignment = Alignment.CenterEnd,
                ) {
                    Box(
                        modifier = Modifier
                            .height(34.dp)
                            .clip(CircleShape)
                            .background(FlatHistoryControlFill)
                            .padding(horizontal = 14.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = "Clear All",
                            fontFamily = UrbanistFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 12.sp,
                            letterSpacing = 0.2.sp,
                            color = TrenCheckColors.PureWhite,
                            maxLines = 1,
                            softWrap = false,
                        )
                    }
                }
            }
        }

        if (trips.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(horizontal = 24.dp, vertical = 36.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "No trips logged yet. Tap Log Trip after choosing your route.",
                    fontFamily = UrbanistFontFamily,
                    fontWeight = FontWeight.Normal,
                    fontSize = 14.sp,
                    lineHeight = 20.sp,
                    color = HistoryEmptyTextColor,
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentPadding = PaddingValues(
                    start = 20.dp,
                    end = 20.dp,
                    top = 6.dp,
                    bottom = 28.dp,
                ),
            ) {
                item(key = "trip_history_card") {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(HistoryCardShape)
                            .background(HistoryCardFillColor)
                            .border(1.dp, TrenCheckColors.SoftCardBorder, HistoryCardShape),
                    ) {
                        trips.forEachIndexed { index, trip ->
                            TripHistoryItemRow(
                                trip = trip,
                                onSelect = { onSelectTrip(trip) },
                                onDelete = { onDeleteTrip(trip.id) },
                            )
                            if (index < trips.lastIndex) {
                                HorizontalDivider(
                                    thickness = 1.dp,
                                    color = HistoryDividerColor,
                                    modifier = Modifier.padding(horizontal = 14.dp),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TripHistoryItemRow(
    trip: TripLogEntity,
    onSelect: () -> Unit,
    onDelete: () -> Unit,
) {
    val lineParts = remember(trip.lineSummary) {
        trip.lineSummary.split("→").map { it.trim() }.filter { it.isNotEmpty() }
    }
    val originLine = lineParts.firstOrNull() ?: "LRT-1"
    val destinationLine = lineParts.getOrNull(1)?.takeIf { it != originLine }

    val formattedTimestamp = remember(trip.loggedAtEpochMillis) {
        SimpleDateFormat("MMM d, h:mm a", Locale.US).format(Date(trip.loggedAtEpochMillis))
    }
    val isBeepCard = trip.ticketMode == TicketMode.BEEP_CARD.name
    val modeLabel = if (isBeepCard) "Beep Card" else "SJT"
    val commuterLabel = if (trip.commuterType == CommuterType.DISCOUNTED.name) "50% Disc" else "Regular"
    val formattedFare = BeepCardEntity.formatPesoFromCentavos(trip.fareCentavos)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .tactileClickable(role = Role.Button, pressedScale = 0.985f, onClick = onSelect)
            .padding(start = 14.dp, end = 6.dp, top = 12.dp, bottom = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (destinationLine != null) {
            Box(
                modifier = Modifier.size(width = 32.dp, height = 30.dp),
            ) {
                TrainLineIcon(
                    lineCode = originLine,
                    size = 22.dp,
                    modifier = Modifier.align(Alignment.TopStart),
                )
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .clip(CircleShape)
                        .background(HistoryRowBadgeBacking)
                        .border(1.dp, HistoryRowBadgeBacking, CircleShape),
                ) {
                    TrainLineIcon(
                        lineCode = destinationLine,
                        size = 22.dp,
                    )
                }
            }
        } else {
            Box(
                modifier = Modifier.width(32.dp),
                contentAlignment = Alignment.CenterStart,
            ) {
                TrainLineIcon(
                    lineCode = originLine,
                    size = 26.dp,
                )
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

        Spacer(modifier = Modifier.width(8.dp))

        Text(
            text = formattedFare,
            fontFamily = UrbanistFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 15.sp,
            color = TrenCheckColors.PureWhite,
            maxLines = 1,
        )

        Spacer(modifier = Modifier.width(2.dp))

        Box(
            modifier = Modifier
                .defaultMinSize(minWidth = 36.dp, minHeight = 36.dp)
                .tactileClickable(role = Role.Button, onClick = onDelete),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Rounded.DeleteOutline,
                contentDescription = "Remove trip",
                tint = TrenCheckColors.InactiveNavContent,
                modifier = Modifier.size(16.dp),
            )
        }
    }
}
