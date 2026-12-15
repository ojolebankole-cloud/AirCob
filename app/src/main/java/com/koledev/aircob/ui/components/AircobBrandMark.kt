package com.koledev.aircob.ui.components

import androidx.compose.foundation.Image
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.size
import com.koledev.aircob.R

/** Transparent Aircob symbol, consistently tinted with the active app primary colour. */
@Composable
fun AircobBrandMark(
    modifier: Modifier = Modifier,
    size: Dp = 30.dp,
    description: String = "Aircob logo",
    darkOnLight: Boolean = true
) {
    Image(
        painter = painterResource(R.drawable.aircob_brand_mark),
        contentDescription = description,
        contentScale = ContentScale.Fit,
        colorFilter = ColorFilter.tint(MaterialTheme.colorScheme.primary),
        modifier = modifier.size(size).semantics { contentDescription = description }
    )
}
