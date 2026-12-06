package com.trencheck.app.ui.ride

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.trencheck.app.data.local.BeepCardEntity
import com.trencheck.app.data.local.TripLogEntity
import com.trencheck.app.data.model.CommuterType
import com.trencheck.app.data.model.TicketMode
import com.trencheck.app.ui.components.MonochromeSheetCloseButton
import com.trencheck.app.ui.components.MonochromeSheetDragHandle
import com.trencheck.app.ui.components.TrainLineIcon
import com.trencheck.app.ui.components.TrenCheckBottomSheetShape
import com.trencheck.app.ui.theme.TrenCheckColors
import com.trencheck.app.ui.theme.UrbanistFontFamily
import com.trencheck.app.ui.theme.tactileClickable
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TripHistorySheet(
    trips: List<TripLogEntity>,
    onSelectTrip: (TripLogEntity) -> Unit,
    onDeleteTrip: (Long) -> Unit,
    onClearAll: () -> Unit,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val countLabel = "${trips.size} ${if (trips.size == 1) "trip" else "trips"} logged"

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
                .fillMaxHeight(0.80f),
        ) {
            // Header: Trip History + count on left; Clear All pill + circular × close button on right
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Trip History",
                        fontFamily = UrbanistFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        lineHeight = 22.sp,
                        color = TrenCheckColors.PureWhite,
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = countLabel,
                        fontFamily = UrbanistFontFamily,
                        fontWeight = FontWeight.Normal,
                        fontSize = 13.sp,
                        color = TrenCheckColors.SecondaryText,
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    if (trips.isNotEmpty()) {
                        Box(
                            modifier = Modifier
                                .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                                .tactileClickable(role = Role.Button, onClick = onClearAll),
                            contentAlignment = Alignment.Center,
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = TrenCheckColors.SelectedCardSurface,
                                border = BorderStroke(1.dp, TrenCheckColors.HairlineBorder),
                            ) {
                                Text(
                                    text = "Clear All",
                                    fontFamily = UrbanistFontFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 11.sp,
                                    letterSpacing = 0.2.sp,
                                    color = TrenCheckColors.SecondaryText,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                )
                            }
                        }
                    }

                    MonochromeSheetCloseButton(onClick = onDismiss)
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            HorizontalDivider(thickness = 1.dp, color = TrenCheckColors.SubtleDivider)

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
                        color = TrenCheckColors.SecondaryText,
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentPadding = PaddingValues(
                        start = 20.dp,
                        end = 12.dp,
                        top = 4.dp,
                        bottom = 48.dp,
                    ),
                ) {
                    itemsIndexed(
                        items = trips,
                        key = { _, trip -> trip.id },
                    ) { index, trip ->
                        TripHistoryItemRow(
                            trip = trip,
                            onSelect = {
                                onSelectTrip(trip)
                                onDismiss()
                            },
                            onDelete = { onDeleteTrip(trip.id) },
                        )
                        if (index < trips.lastIndex) {
                            HorizontalDivider(
                                thickness = 1.dp,
                                color = TrenCheckColors.SubtleDivider,
                                modifier = Modifier.padding(end = 8.dp),
                            )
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
    val modeLabel = if (isBeepCard) "Beep" else "SJT"
    val commuterLabel = if (trip.commuterType == CommuterType.DISCOUNTED.name) "50% Disc" else "Regular"
    val formattedFare = BeepCardEntity.formatPesoFromCentavos(trip.fareCentavos)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .tactileClickable(role = Role.Button, pressedScale = 0.985f, onClick = onSelect)
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // Origin emblem or overlapping origin + destination emblems for cross-line trips
        if (destinationLine != null) {
            Box(
                modifier = Modifier.size(width = 30.dp, height = 28.dp),
            ) {
                TrainLineIcon(
                    lineCode = originLine,
                    size = 20.dp,
                    modifier = Modifier.align(Alignment.TopStart),
                )
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .clip(CircleShape)
                        .background(TrenCheckColors.CardSurface)
                        .border(1.dp, TrenCheckColors.CardSurface, CircleShape),
                ) {
                    TrainLineIcon(
                        lineCode = destinationLine,
                        size = 20.dp,
                    )
                }
            }
        } else {
            Box(
                modifier = Modifier.width(30.dp),
                contentAlignment = Alignment.CenterStart,
            ) {
                TrainLineIcon(
                    lineCode = originLine,
                    size = 24.dp,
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
                .defaultMinSize(minWidth = 38.dp, minHeight = 38.dp)
                .tactileClickable(role = Role.Button, onClick = onDelete),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Rounded.DeleteOutline,
                contentDescription = "Remove trip",
                tint = TrenCheckColors.InactiveNavContent,
                modifier = Modifier.size(18.dp),
            )
        }
    }
}
