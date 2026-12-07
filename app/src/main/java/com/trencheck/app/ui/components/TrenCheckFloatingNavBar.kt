package com.trencheck.app.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.trencheck.app.ui.theme.TrenCheckColors
import com.trencheck.app.ui.theme.TrenCheckMotion
import com.trencheck.app.ui.theme.TrenCheckTheme
import com.trencheck.app.ui.theme.UrbanistFontFamily
import com.trencheck.app.ui.theme.smokedDarkGlass
import com.trencheck.app.ui.theme.tactileClickable

private val NavGlassTopColor = Color(0xD916181D)
private val NavGlassBottomColor = Color(0xE60A0B0E)
private val NavGlassBorderStart = Color(0x61FFFFFF)
private val NavGlassBorderEnd = Color(0x1AFFFFFF)
private val NavGlassTopEdgeSheen = Color(0x18FFFFFF)
private val NavInactiveGlassContent = Color(0xFF8A909C)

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
 * Floating 4-tab smoked dark glass capsule bottom navigation bar suspended above system navigation bars.
 * - Outer bar: 66.dp height, CircleShape, translucent smoked dark glass (85%-90% opacity) with
 *   subtle top-edge light sheen, 1.25.dp beveled specular rim, and 12.dp shadow elevation.
 * - Sliding frosted-white crystal glass capsule: glides across all 4 slots via TrenCheckMotion.PillSlideSpring
 *   with 5.dp inset padding for concentric CircleShape curvature (28.dp = 33.dp - 5.dp).
 * - Active tab icon pops (1.0f -> 1.12f -> 1.0f via TactileBounceSpring) and smoothly
 *   crossfades icon/label colors between #8A909C (inactive) and #000000 (active).
 */
@Composable
fun TrenCheckFloatingNavBar(
    currentTab: TrenCheckTab,
    onSelectTab: (TrenCheckTab) -> Unit,
    modifier: Modifier = Modifier,
) {
    val tabs = TrenCheckTab.entries
    val selectedIndex = tabs.indexOf(currentTab).coerceAtLeast(0)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(horizontal = 20.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(66.dp)
                .shadow(
                    elevation = 12.dp,
                    shape = CircleShape,
                    clip = false,
                )
                .smokedDarkGlass(
                    shape = CircleShape,
                    topColor = NavGlassTopColor,
                    bottomColor = NavGlassBottomColor,
                    borderStart = NavGlassBorderStart,
                    borderEnd = NavGlassBorderEnd,
                    borderWidth = 1.25.dp,
                )
                .drawBehind {
                    drawRect(
                        brush = Brush.verticalGradient(
                            0.0f to NavGlassTopEdgeSheen,
                            0.45f to Color.Transparent,
                        ),
                    )
                },
        ) {
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val tabWidth = maxWidth / tabs.size
                val indicatorOffsetX by animateDpAsState(
                    targetValue = tabWidth * selectedIndex,
                    animationSpec = TrenCheckMotion.PillSlideSpring,
                    label = "floating_nav_pill_slide",
                )

                // Sliding flat solid #FFFFFF capsule indicator inside glass nav container
                Box(
                    modifier = Modifier
                        .offset(x = indicatorOffsetX)
                        .width(tabWidth)
                        .fillMaxHeight()
                        .padding(5.dp)
                        .clip(CircleShape)
                        .background(TrenCheckColors.PureWhite),
                )

                // Interactive 4-tab overlay
                Row(
                    modifier = Modifier.fillMaxSize(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    tabs.forEach { tab ->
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
}

@Composable
private fun FloatingNavItem(
    tab: TrenCheckTab,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val contentColor by animateColorAsState(
        targetValue = if (selected) TrenCheckColors.PureBlack else NavInactiveGlassContent,
        animationSpec = tween(180),
        label = "nav_pill_content",
    )
    val iconScale = remember { Animatable(1.0f) }

    LaunchedEffect(selected) {
        if (selected) {
            iconScale.snapTo(1.0f)
            iconScale.animateTo(
                targetValue = 1.12f,
                animationSpec = tween(90),
            )
            iconScale.animateTo(
                targetValue = 1.0f,
                animationSpec = TrenCheckMotion.TactileBounceSpring,
            )
        } else {
            iconScale.snapTo(1.0f)
        }
    }

    Box(
        modifier = modifier
            .semantics { this.selected = selected }
            .tactileClickable(role = Role.Tab, pressedScale = 0.96f, onClick = onClick)
            .padding(5.dp),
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
                modifier = Modifier
                    .size(20.dp)
                    .graphicsLayer {
                        scaleX = iconScale.value
                        scaleY = iconScale.value
                    },
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = tab.label,
                fontFamily = UrbanistFontFamily,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                fontSize = 11.sp,
                lineHeight = 13.sp,
                letterSpacing = 0.5.sp,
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
