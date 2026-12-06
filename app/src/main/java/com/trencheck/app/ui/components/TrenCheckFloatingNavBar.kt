package com.trencheck.app.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.DirectionsTransit
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.TransferWithinAStation
import androidx.compose.material.icons.outlined.CreditCard
import androidx.compose.material.icons.outlined.DirectionsTransit
import androidx.compose.material.icons.outlined.Map
import androidx.compose.material.icons.outlined.TransferWithinAStation
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.trencheck.app.ui.theme.QuestrialFontFamily
import com.trencheck.app.ui.theme.TrenCheckColors
import com.trencheck.app.ui.theme.TrenCheckTheme

enum class TrenCheckTab(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
) {
    RIDE(
        route = "ride",
        label = "Ride",
        selectedIcon = Icons.Filled.DirectionsTransit,
        unselectedIcon = Icons.Outlined.DirectionsTransit,
    ),
    FARES(
        route = "fares",
        label = "Fares",
        selectedIcon = Icons.Filled.Map,
        unselectedIcon = Icons.Outlined.Map,
    ),
    GATES(
        route = "gates",
        label = "Gates",
        selectedIcon = Icons.Filled.TransferWithinAStation,
        unselectedIcon = Icons.Outlined.TransferWithinAStation,
    ),
    CARDS(
        route = "cards",
        label = "Cards",
        selectedIcon = Icons.Filled.CreditCard,
        unselectedIcon = Icons.Outlined.CreditCard,
    ),
}

/**
 * Floating 4-tab capsule bottom navigation bar suspended above system navigation bars.
 * - Outer bar: 66.dp height, #111111 fill, 1.dp #2E2E2E hairline border, RoundedCornerShape(33.dp).
 * - Each tab uses an equal Modifier.weight(1f).fillMaxHeight() hitbox (≥ 48.dp × 48.dp)
 *   with 8.dp spacing between adjacent tabs: 20.dp icon on top, 2.dp spacing, 10.sp Questrial label below.
 * - Active tab: inner #FFFFFF RoundedCornerShape(24.dp) capsule with #000000 content;
 *   inactive tabs use #737373 content on #111111 surface.
 */
@Composable
fun TrenCheckFloatingNavBar(
    currentTab: TrenCheckTab,
    onSelectTab: (TrenCheckTab) -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(horizontal = 20.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center,
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .height(66.dp),
            shape = RoundedCornerShape(33.dp),
            color = TrenCheckColors.CardSurface,
            border = BorderStroke(1.dp, TrenCheckColors.HairlineBorder),
            shadowElevation = 8.dp,
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 6.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                TrenCheckTab.entries.forEach { tab ->
                    val isSelected = tab == currentTab
                    FloatingNavItem(
                        tab = tab,
                        selected = isSelected,
                        onClick = { onSelectTab(tab) },
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun FloatingNavItem(
    tab: TrenCheckTab,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val pillColor by animateColorAsState(
        targetValue = if (selected) TrenCheckColors.PureWhite else Color.Transparent,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "nav_pill_bg",
    )
    val contentColor by animateColorAsState(
        targetValue = if (selected) TrenCheckColors.PureBlack else TrenCheckColors.InactiveNavContent,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "nav_pill_content",
    )
    val interactionSource = remember { MutableInteractionSource() }

    Box(
        modifier = modifier
            .semantics { this.selected = selected }
            .clip(RoundedCornerShape(24.dp))
            .background(pillColor)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                role = Role.Tab,
                onClick = onClick,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Icon(
                imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                contentDescription = tab.label,
                tint = contentColor,
                modifier = Modifier.size(20.dp),
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = tab.label,
                fontFamily = QuestrialFontFamily,
                fontWeight = FontWeight.Normal,
                fontSize = 10.sp,
                lineHeight = 12.sp,
                letterSpacing = 0.6.sp,
                color = contentColor,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Clip,
            )
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF000000)
@Composable
private fun TrenCheckFloatingNavBarPreview() {
    TrenCheckTheme {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(TrenCheckColors.PureBlack),
        ) {
            TrenCheckFloatingNavBar(
                currentTab = TrenCheckTab.RIDE,
                onSelectTab = {},
            )
        }
    }
}
