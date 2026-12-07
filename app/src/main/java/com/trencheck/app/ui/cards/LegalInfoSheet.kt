package com.trencheck.app.ui.cards

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.trencheck.app.ui.components.TrenCheckBottomSheetShape
import com.trencheck.app.ui.theme.RailGlassColors
import com.trencheck.app.ui.theme.TrenCheckColors
import com.trencheck.app.ui.theme.UrbanistFontFamily
import com.trencheck.app.ui.theme.smokedDarkGlassSheet
import com.trencheck.app.ui.theme.tactileClickable

enum class LegalDocumentType(val sheetTitle: String) {
    TERMS("Terms & Conditions"),
    PRIVACY("Offline Privacy Policy"),
    COPYRIGHT("Copyright & Transit Disclaimer"),
}

private data class LegalSection(
    val heading: String,
    val body: String,
)

private val LegalDragHandleColor = Color(0x4DFFFFFF)
private val LegalSectionShape = RoundedCornerShape(16.dp)
private val LegalSectionFill = Color(0x80121419)
private val FlatLegalCloseFill = Color(0xFF1A1A1A)
private val FlatLegalCloseBorder = Color(0xFF2E2E2E)

private fun sectionsFor(type: LegalDocumentType): List<LegalSection> = when (type) {
    LegalDocumentType.TERMS -> listOf(
        LegalSection(
            heading = "Commuter Reference Tool",
            body = "TrenCheck provides offline fare calculations, gate entrances, and transfer guides for LRT-1, LRT-2, and MRT-3 in Metro Manila.",
        ),
        LegalSection(
            heading = "Fare & Gate Accuracy",
            body = "Fare matrices and station entrance details are compiled from official public transit schedules and fare tables. Rates and gate access may change following official rail operator advisories; always verify final fares at official station ticket booths or turnstiles.",
        ),
        LegalSection(
            heading = "Commuter Responsibility",
            body = "Users remain responsible for carrying valid fare media and IDs (for 50% Student, Senior Citizen, or PWD discounts) and observing platform safety rules.",
        ),
    )

    LegalDocumentType.PRIVACY -> listOf(
        LegalSection(
            heading = "100% Local Data Storage",
            body = "Beep card labels, balances, trip logs, and home station preferences are stored strictly on-device via Room and Jetpack DataStore. TrenCheck operates no backend user accounts and uploads zero personal or trip data.",
        ),
        LegalSection(
            heading = "On-Device Location Usage",
            body = "Location permission (ACCESS_FINE_LOCATION) is used exclusively on-device to trigger vibration stop alerts one station before your destination and is never shared or transmitted.",
        ),
        LegalSection(
            heading = "Manual Update Checks",
            body = "Network access (INTERNET) is used only when you check GitHub Releases for app updates.",
        ),
    )

    LegalDocumentType.COPYRIGHT -> listOf(
        LegalSection(
            heading = "Copyright Notice",
            body = "© 2026 TrenCheck · Jeysi2405. All rights reserved.",
        ),
        LegalSection(
            heading = "Non-Affiliation Notice",
            body = "TrenCheck is an independent commuter utility and is not affiliated with, endorsed by, or officially connected to Light Rail Manila Corporation (LRMC), Light Rail Transit Authority (LRTA), Department of Transportation (DOTr), Metro Rail Transit Corporation (MRTC), or AF Payments Inc. (beep™). All transit agency logos and names belong to their respective owners and are used solely for commuter identification.",
        ),
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LegalInfoSheet(
    documentType: LegalDocumentType,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val sections = sectionsFor(documentType)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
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
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(start = 20.dp, end = 20.dp, bottom = 28.dp),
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
                        .background(LegalDragHandleColor),
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = documentType.sheetTitle,
                    fontFamily = UrbanistFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    lineHeight = 22.sp,
                    color = TrenCheckColors.PureWhite,
                    modifier = Modifier.weight(1f),
                )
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
                            .background(FlatLegalCloseFill)
                            .border(1.dp, FlatLegalCloseBorder, CircleShape),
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

            Spacer(modifier = Modifier.height(12.dp))

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                sections.forEach { section ->
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(LegalSectionShape)
                            .background(LegalSectionFill)
                            .padding(14.dp),
                    ) {
                        Text(
                            text = section.heading,
                            fontFamily = UrbanistFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            lineHeight = 19.sp,
                            color = TrenCheckColors.PureWhite,
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = section.body,
                            fontFamily = UrbanistFontFamily,
                            fontWeight = FontWeight.Normal,
                            fontSize = 13.sp,
                            lineHeight = 20.sp,
                            color = RailGlassColors.SecondaryText,
                        )
                    }
                }
            }
        }
    }
}
