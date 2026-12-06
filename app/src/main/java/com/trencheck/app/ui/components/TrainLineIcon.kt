package com.trencheck.app.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.trencheck.app.R
import com.trencheck.app.data.model.RailLine

/**
 * Renders the authentic official rail emblem for LRT-1, LRT-2, or MRT-3 (DOTr)
 * from local offline drawables with zero tint so emblem colors stay crisp.
 */
@Composable
fun TrainLineIcon(
    line: RailLine,
    size: Dp = 22.dp,
    modifier: Modifier = Modifier,
) {
    TrainLineIcon(
        lineCode = line.code,
        size = size,
        modifier = modifier,
    )
}

@Composable
fun TrainLineIcon(
    lineCode: String,
    size: Dp = 22.dp,
    modifier: Modifier = Modifier,
) {
    val drawableRes = resolveLineDrawableRes(lineCode)
    Image(
        painter = painterResource(id = drawableRes),
        contentDescription = "$lineCode logo",
        contentScale = ContentScale.Fit,
        colorFilter = null,
        modifier = modifier.size(size),
    )
}

@DrawableRes
private fun resolveLineDrawableRes(lineCode: String): Int {
    return when (lineCode.trim().uppercase()) {
        "LRT-1", "LRT1" -> R.drawable.ic_logo_lrt1
        "LRT-2", "LRT2" -> R.drawable.ic_logo_lrt2
        "MRT-3", "MRT3" -> R.drawable.ic_logo_mrt3
        else -> R.drawable.ic_logo_lrt1
    }
}
