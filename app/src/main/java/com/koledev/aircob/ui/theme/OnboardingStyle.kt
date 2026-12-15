package com.koledev.aircob.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

/** Aircob onboarding controls use the denim blue from the mascot’s jacket. */
object OnboardingStyle {
    val Action: Color
        @Composable get() = MaterialTheme.colorScheme.primary

    val ActionContent: Color
        @Composable get() = Color.White

    val Muted: Color
        @Composable get() = MaterialTheme.colorScheme.onSurfaceVariant

    val SoftSurface: Color
        @Composable get() = MaterialTheme.colorScheme.surfaceVariant

    val Outline: Color
        @Composable get() = MaterialTheme.colorScheme.outlineVariant
}
