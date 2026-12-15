package com.koledev.aircob.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.koledev.aircob.ui.theme.OnboardingStyle
import com.koledev.aircob.ui.theme.ProgressTrack

/** Consistent, animated progress for the five preference screens (welcome is not counted). */
@Composable
fun OnboardingProgress(
    currentStep: Int,
    totalSteps: Int = 5,
    modifier: Modifier = Modifier
) {
    val safeStep = currentStep.coerceIn(1, totalSteps.coerceAtLeast(1))
    Row(
        modifier = modifier.semantics { contentDescription = "Step $safeStep of $totalSteps" },
        horizontalArrangement = Arrangement.spacedBy(7.dp)
    ) {
        repeat(totalSteps) { index ->
            val target = when {
                index + 1 < safeStep -> OnboardingStyle.Action.copy(alpha = 0.58f)
                index + 1 == safeStep -> OnboardingStyle.Action
                else -> ProgressTrack
            }
            val color = animateColorAsState(targetValue = target, label = "onboarding-progress-$index")
            androidx.compose.foundation.layout.Box(
                modifier = Modifier
                    .weight(1f)
                    .height(7.dp)
                    .clip(RoundedCornerShape(50))
                    .background(color.value)
            )
        }
    }
}
