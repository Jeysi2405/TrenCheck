package com.trencheck.app.ui.onboarding

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.trencheck.app.data.model.MetroManilaStations
import com.trencheck.app.data.model.RailLine
import com.trencheck.app.data.model.RailStation
import com.trencheck.app.ui.components.MonochromeCheckIndicator
import com.trencheck.app.ui.components.MonochromeChip
import com.trencheck.app.ui.components.MonochromeTag
import com.trencheck.app.ui.components.TrainLineIcon
import com.trencheck.app.ui.components.TrenCheckButtonShape
import com.trencheck.app.ui.components.TrenCheckCardShape
import com.trencheck.app.ui.theme.TrenCheckColors
import com.trencheck.app.ui.theme.TrenCheckTheme
import com.trencheck.app.ui.theme.tactileClickable

@Composable
fun OnboardingHomeStationStep(
    selectedLineFilter: RailLine?,
    searchQuery: String,
    stations: List<RailStation>,
    selectedStationId: String?,
    saveError: String?,
    onLineFilterSelected: (RailLine?) -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onStationSelected: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp),
    ) {
        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "Home Station",
            style = MaterialTheme.typography.headlineMedium,
            color = TrenCheckColors.PureWhite,
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "Pick your usual starting station, or skip.",
            style = MaterialTheme.typography.bodyMedium,
            color = TrenCheckColors.SecondaryText,
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Search input
        OutlinedTextField(
            value = searchQuery,
            onValueChange = onSearchQueryChange,
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            shape = TrenCheckButtonShape,
            textStyle = MaterialTheme.typography.bodyLarge,
            leadingIcon = {
                Icon(
                    imageVector = Icons.Rounded.Search,
                    contentDescription = null,
                    tint = TrenCheckColors.SecondaryText,
                    modifier = Modifier.size(20.dp),
                )
            },
            trailingIcon = {
                if (searchQuery.isNotEmpty()) {
                    IconButton(onClick = { onSearchQueryChange("") }) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Clear search",
                            tint = TrenCheckColors.PureWhite,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
            },
            placeholder = {
                Text(
                    text = "Search station or code",
                    style = MaterialTheme.typography.bodyLarge,
                    color = TrenCheckColors.SecondaryText,
                )
            },
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = TrenCheckColors.PureWhite,
                unfocusedTextColor = TrenCheckColors.PureWhite,
                cursorColor = TrenCheckColors.PureWhite,
                focusedContainerColor = TrenCheckColors.CardSurface,
                unfocusedContainerColor = TrenCheckColors.CardSurface,
                focusedBorderColor = TrenCheckColors.PureWhite,
                unfocusedBorderColor = TrenCheckColors.HairlineBorder,
            ),
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Line filter tabs (strictly monochrome)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            MonochromeChip(
                label = "ALL (${MetroManilaStations.all.size})",
                selected = selectedLineFilter == null,
                onClick = { onLineFilterSelected(null) },
            )
            RailLine.entries.forEach { line ->
                val count = MetroManilaStations.all.count { it.line == line }
                MonochromeChip(
                    label = "${line.code} ($count)",
                    selected = selectedLineFilter == line,
                    onClick = { onLineFilterSelected(line) },
                    leadingIcon = {
                        TrainLineIcon(line = line, size = 20.dp)
                    },
                )
            }
        }

        if (saveError != null) {
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = saveError,
                style = MaterialTheme.typography.labelMedium,
                color = TrenCheckColors.ErrorRed,
                modifier = Modifier.fillMaxWidth(),
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (stations.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .clip(TrenCheckCardShape)
                    .background(TrenCheckColors.CardSurface)
                    .border(1.dp, TrenCheckColors.HairlineBorder, TrenCheckCardShape),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "No matching stations.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TrenCheckColors.SecondaryText,
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(bottom = 12.dp),
            ) {
                items(
                    items = stations,
                    key = { it.id },
                ) { station ->
                    StationRow(
                        station = station,
                        selected = station.id == selectedStationId,
                        showLineInfo = selectedLineFilter == null,
                        onClick = { onStationSelected(station.id) },
                    )
                }
            }
        }
    }
}

@Composable
private fun StationRow(
    station: RailStation,
    selected: Boolean,
    showLineInfo: Boolean,
    onClick: () -> Unit,
) {
    val borderColor by animateColorAsState(
        targetValue = if (selected) TrenCheckColors.PureWhite else TrenCheckColors.SoftCardBorder,
        animationSpec = tween(180),
        label = "onboarding_station_border",
    )
    val borderWidth = if (selected) 1.5.dp else 1.dp

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(TrenCheckCardShape)
            .background(TrenCheckColors.CardSurface)
            .border(width = borderWidth, color = borderColor, shape = TrenCheckCardShape)
            .semantics { this.selected = selected }
            .tactileClickable(role = Role.RadioButton, pressedScale = 0.98f, onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (showLineInfo) {
            TrainLineIcon(
                line = station.line,
                size = 28.dp,
            )

            Spacer(modifier = Modifier.width(12.dp))
        }

        Column(modifier = Modifier.weight(1f)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = station.name,
                    style = MaterialTheme.typography.titleSmall,
                    color = TrenCheckColors.PureWhite,
                )
                if (showLineInfo) {
                    Text(
                        text = station.line.code,
                        style = MaterialTheme.typography.labelSmall,
                        color = TrenCheckColors.SecondaryText,
                    )
                }
            }
            val secondaryNote = station.transferNote ?: station.segmentNote
            if (secondaryNote != null) {
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = secondaryNote,
                    style = MaterialTheme.typography.bodySmall,
                    color = TrenCheckColors.SecondaryText,
                )
            }
        }

        Spacer(modifier = Modifier.width(12.dp))

        MonochromeCheckIndicator(selected = selected)
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF000000)
@Composable
private fun OnboardingHomeStationStepPreview() {
    TrenCheckTheme {
        OnboardingHomeStationStep(
            selectedLineFilter = RailLine.LRT_1,
            searchQuery = "",
            stations = MetroManilaStations.filter(RailLine.LRT_1, ""),
            selectedStationId = "LRT1-PIT",
            saveError = null,
            onLineFilterSelected = {},
            onSearchQueryChange = {},
            onStationSelected = {},
        )
    }
}
