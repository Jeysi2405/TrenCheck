package com.trencheck.app.ui.gates

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.trencheck.app.data.local.GateGuideEntity
import com.trencheck.app.data.local.InterchangeGuide
import com.trencheck.app.ui.components.MonochromeChip
import com.trencheck.app.ui.components.MonochromeTag
import com.trencheck.app.ui.components.TrainLineIcon
import com.trencheck.app.ui.components.TrenCheckButtonShape
import com.trencheck.app.ui.components.TrenCheckCardShape
import com.trencheck.app.ui.theme.TrenCheckColors

@Composable
fun GatesScreen(
    viewModel: GatesViewModel,
    modifier: Modifier = Modifier,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(TrenCheckColors.PureBlack)
            .statusBarsPadding()
            .padding(horizontal = 20.dp),
    ) {
        Spacer(modifier = Modifier.height(14.dp))

        Text(
            text = "Gates & Transfers",
            style = MaterialTheme.typography.headlineSmall,
            color = TrenCheckColors.PureWhite,
        )
        Text(
            text = "Street-side entrances and line interchange walks",
            style = MaterialTheme.typography.bodySmall,
            color = TrenCheckColors.SecondaryText,
        )

        Spacer(modifier = Modifier.height(14.dp))

        OutlinedTextField(
            value = uiState.searchQuery,
            onValueChange = viewModel::onSearchQueryChange,
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            shape = TrenCheckButtonShape,
            textStyle = MaterialTheme.typography.bodyMedium,
            leadingIcon = {
                Icon(
                    imageVector = Icons.Rounded.Search,
                    contentDescription = null,
                    tint = TrenCheckColors.SecondaryText,
                    modifier = Modifier.size(18.dp),
                )
            },
            trailingIcon = {
                if (uiState.searchQuery.isNotEmpty()) {
                    IconButton(onClick = { viewModel.onSearchQueryChange("") }) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Clear search",
                            tint = TrenCheckColors.PureWhite,
                            modifier = Modifier.size(16.dp),
                        )
                    }
                }
            },
            placeholder = {
                Text(
                    text = "Search station or landmark (SM North, TriNoma, Gateway)",
                    style = MaterialTheme.typography.bodySmall,
                    color = TrenCheckColors.SecondaryText,
                    maxLines = 1,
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

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            GateFilter.entries.forEach { filter ->
                val lineLogoCode = when (filter) {
                    GateFilter.LRT_1 -> "LRT-1"
                    GateFilter.LRT_2 -> "LRT-2"
                    GateFilter.MRT_3 -> "MRT-3"
                    else -> null
                }
                MonochromeChip(
                    label = filter.label,
                    selected = uiState.selectedFilter == filter,
                    onClick = { viewModel.onSelectFilter(filter) },
                    leadingIcon = lineLogoCode?.let { code ->
                        { TrainLineIcon(lineCode = code, size = 20.dp) }
                    },
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(bottom = 96.dp),
        ) {
            // Show Transfer Guide Section prominently on Transfers or All (when matching)
            val showTransfers = uiState.selectedFilter == GateFilter.TRANSFERS ||
                (uiState.selectedFilter == GateFilter.ALL && uiState.interchangeGuides.isNotEmpty())

            if (showTransfers) {
                item(key = "section_transfers") {
                    Text(
                        text = "CROSS-LINE TRANSFER GUIDES",
                        style = MaterialTheme.typography.labelMedium,
                        color = TrenCheckColors.SecondaryText,
                    )
                }
                items(
                    items = uiState.interchangeGuides,
                    key = { it.id },
                ) { transfer ->
                    InterchangeGuideCard(guide = transfer)
                }
            }

            if (uiState.gateGuides.isNotEmpty()) {
                item(key = "section_station_gates") {
                    Text(
                        text = "STATION ENTRANCES (${uiState.gateGuides.size})",
                        style = MaterialTheme.typography.labelMedium,
                        color = TrenCheckColors.SecondaryText,
                    )
                }
                items(
                    items = uiState.gateGuides,
                    key = { it.stationId },
                ) { gate ->
                    StationGateCard(gate = gate)
                }
            } else if (!showTransfers || uiState.interchangeGuides.isEmpty()) {
                item(key = "empty_gates") {
                    Text(
                        text = "No matching station or landmark.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TrenCheckColors.SecondaryText,
                        modifier = Modifier.padding(vertical = 24.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun StationGateCard(gate: GateGuideEntity) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(TrenCheckCardShape)
            .background(TrenCheckColors.CardSurface)
            .border(1.dp, TrenCheckColors.HairlineBorder, TrenCheckCardShape)
            .padding(14.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f),
            ) {
                TrainLineIcon(lineCode = gate.lineCode, size = 24.dp)
                Text(
                    text = gate.stationName,
                    style = MaterialTheme.typography.titleSmall,
                    color = TrenCheckColors.PureWhite,
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                if (gate.isTransferHub) {
                    MonochromeTag(text = "TRANSFER", inverted = true)
                }
                MonochromeTag(text = gate.lineCode)
            }
        }

        Spacer(modifier = Modifier.height(10.dp))
        HorizontalDivider(thickness = 1.dp, color = TrenCheckColors.HairlineBorder)
        Spacer(modifier = Modifier.height(10.dp))

        BoundDirectionBlock(
            boundLabel = gate.boundALabel,
            entrance = gate.boundAEntrance,
        )

        Spacer(modifier = Modifier.height(8.dp))

        BoundDirectionBlock(
            boundLabel = gate.boundBLabel,
            entrance = gate.boundBEntrance,
        )

        Spacer(modifier = Modifier.height(10.dp))
        HorizontalDivider(thickness = 1.dp, color = TrenCheckColors.HairlineBorder)
        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = gate.concourseNote,
            style = MaterialTheme.typography.bodySmall,
            color = TrenCheckColors.SecondaryText,
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "Landmarks: ${gate.landmarks}",
            style = MaterialTheme.typography.labelSmall,
            color = TrenCheckColors.SecondaryText,
        )
    }
}

@Composable
private fun BoundDirectionBlock(
    boundLabel: String,
    entrance: String,
) {
    Column {
        Text(
            text = boundLabel.uppercase(),
            style = MaterialTheme.typography.labelSmall,
            color = TrenCheckColors.SecondaryText,
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = entrance,
            style = MaterialTheme.typography.bodyMedium,
            color = TrenCheckColors.PureWhite,
        )
    }
}

@Composable
private fun InterchangeGuideCard(guide: InterchangeGuide) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(TrenCheckCardShape)
            .background(TrenCheckColors.CardSurface)
            .border(1.dp, TrenCheckColors.PureWhite, TrenCheckCardShape)
            .padding(14.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            MonochromeTag(text = guide.linesLabel, inverted = true)
            Text(
                text = guide.walkingTime,
                style = MaterialTheme.typography.labelSmall,
                color = TrenCheckColors.SecondaryText,
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = guide.title,
            style = MaterialTheme.typography.titleMedium,
            color = TrenCheckColors.PureWhite,
        )

        Spacer(modifier = Modifier.height(10.dp))

        guide.steps.forEachIndexed { index, step ->
            Row(
                modifier = Modifier.padding(bottom = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = "${index + 1}.",
                    style = MaterialTheme.typography.labelMedium,
                    color = TrenCheckColors.PureWhite,
                )
                Text(
                    text = step,
                    style = MaterialTheme.typography.bodySmall,
                    color = TrenCheckColors.PureWhite,
                )
            }
        }

        Spacer(modifier = Modifier.height(4.dp))
        HorizontalDivider(thickness = 1.dp, color = TrenCheckColors.HairlineBorder)
        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = guide.note,
            style = MaterialTheme.typography.bodySmall,
            color = TrenCheckColors.SecondaryText,
        )
    }
}
