package com.koledev.aircob.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import com.koledev.aircob.R
import com.koledev.aircob.ui.components.AircobOrb
import com.koledev.aircob.ui.components.AircobBrandMark
import com.koledev.aircob.ui.components.AircobHeroArtwork
import com.koledev.aircob.ui.theme.Ink
import com.koledev.aircob.ui.theme.AircobFonts
import com.koledev.aircob.ui.theme.MutedInk
import com.koledev.aircob.ui.theme.OnboardingStyle

/**
 * First-time welcome composition.
 * The existing Aircob artwork becomes a soft, full-screen atmospheric backdrop;
 * Aircob sits in front of it and overlaps the anchored white content sheet.
 */
@Composable
fun MeetAircobScreen(
    hasExistingProfile: Boolean,
    onStartSetup: () -> Unit,
    onResumeSetup: () -> Unit,
    modifier: Modifier = Modifier,
    startButtonLabel: String = "Let's set it up",
    resumeButtonLabel: String = "Resume where I left off"
) {
    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFFEAF1F6),
                        Color(0xFFF3F6F8),
                        Color(0xFFFAFBFC)
                    )
                )
            )
    ) {
        var showEyebrow by remember { mutableStateOf(false) }
        var showTitle by remember { mutableStateOf(false) }
        var showDescription by remember { mutableStateOf(false) }
        var showOrb by remember { mutableStateOf(false) }
        var showActions by remember { mutableStateOf(false) }
        LaunchedEffect(Unit) {
            showEyebrow = true
            delay(110)
            showTitle = true
            delay(130)
            showDescription = true
            delay(160)
            showOrb = true
            delay(190)
            showActions = true
        }
        val compact = maxHeight < 720.dp
        val panelHeight = when {
            maxHeight < 680.dp -> maxHeight * 0.52f
            maxHeight < 790.dp -> maxHeight * 0.49f
            else -> maxHeight * 0.46f
        }.coerceIn(310.dp, 410.dp)
        val characterHeight = if (compact) {
            (maxHeight * 0.43f).coerceAtMost(330.dp)
        } else {
            (maxHeight * 0.51f).coerceAtMost(430.dp)
        }
        val characterWidth = (characterHeight / 1.304f).coerceAtMost(maxWidth * 0.86f)
        val topInset = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
        val navInset = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

        // Layer 1: the original four-domain Aircob illustration, enlarged and softened.
        AircobHeroArtwork(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    alpha = 0.13f
                    scaleX = 1.24f
                    scaleY = 1.24f
                    translationY = 20.dp.toPx()
                }
        )
        Box(
            Modifier
                .fillMaxSize()
                .background(Color(0x66F5F8FA))
        )

        // Layer 2 base: a softly elevated white sheet is anchored to the bottom.
        val panelShape = RoundedCornerShape(topStart = 38.dp, topEnd = 38.dp)
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(panelHeight + navInset)
                .shadow(20.dp, panelShape)
                .clip(panelShape)
                .background(Color(0xFFFEFDFE))
        )

        // Layer 3: Aircob stays sharp and sits in front of the sheet edge.
        Image(
            painter = painterResource(R.drawable.aircob_welcome),
            contentDescription = "Aircob, Aircob's friendly AI companion",
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = topInset + if (compact) 3.dp else 8.dp)
                .width(characterWidth)
                .height(characterHeight)
        )

        // Layer 4: copy and action sit above the artwork for reliable readability.
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(panelHeight + navInset)
                .navigationBarsPadding()
                .padding(horizontal = 30.dp)
                .padding(top = if (compact) 28.dp else 34.dp, bottom = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            AnimatedVisibility(
                visible = showEyebrow,
                enter = fadeIn(tween(420)) + slideInVertically(tween(420)) { it / 3 }
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(6.dp)) {
                    AircobBrandMark(size = 14.dp)
                    Text(
                        text = "YOUR PERSONAL AI COMPANION",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontFamily = AircobFonts.manrope,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 1.65.sp
                    )
                }
            }
            Spacer(Modifier.height(if (compact) 9.dp else 12.dp))
            AnimatedVisibility(
                visible = showTitle,
                enter = fadeIn(tween(480)) + slideInVertically(tween(480)) { it / 2 }
            ) {
                Text(
                text = "Meet Aircob.",
                modifier = Modifier.semantics { heading() },
                color = Ink,
                fontFamily = AircobFonts.manrope,
                fontSize = if (compact) 29.sp else 32.sp,
                lineHeight = if (compact) 35.sp else 39.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = (-1.15).sp,
                textAlign = TextAlign.Center
                )
            }
            Spacer(Modifier.height(9.dp))
            AnimatedVisibility(
                visible = showDescription,
                enter = fadeIn(tween(520)) + slideInVertically(tween(520)) { it / 3 }
            ) {
                Text(
                text = "Your day-one AI for music, ideas, work and everyday life. Set it up to understand you, support your goals and talk the way you like.",
                color = MutedInk,
                fontFamily = AircobFonts.dmSans,
                fontSize = if (compact) 13.sp else 14.sp,
                lineHeight = if (compact) 19.sp else 21.sp,
                fontWeight = FontWeight.Normal,
                textAlign = TextAlign.Center
                )
            }
            // Responsive Aircob identity orb, positioned between the welcome copy and CTA.
            Spacer(Modifier.height(if (compact) 7.dp else 10.dp))
            AnimatedVisibility(
                visible = showOrb,
                enter = fadeIn(tween(700)) + slideInVertically(tween(700)) { it / 2 }
            ) {
                AircobOrb(
                    size = if (compact) 88.dp else 108.dp,
                    modifier = Modifier.semantics { contentDescription = "Aircob animated AI orb" }
                )
            }
            Spacer(Modifier.weight(1f))
            AnimatedVisibility(
                visible = showActions,
                enter = fadeIn(tween(520)) + slideInVertically(tween(520)) { it / 3 }
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Button(
                onClick = onStartSetup,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(58.dp),
                shape = RoundedCornerShape(19.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = OnboardingStyle.Action,
                    contentColor = OnboardingStyle.ActionContent
                ),
                elevation = ButtonDefaults.buttonElevation(
                    defaultElevation = 3.dp,
                    pressedElevation = 0.dp
                )
            ) {
                Text(
                    text = startButtonLabel,
                    fontFamily = AircobFonts.manrope,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.05.sp
                )
                Spacer(Modifier.width(10.dp))
                Text(
                    text = "↗",
                    fontFamily = AircobFonts.manrope,
                    fontSize = 19.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
            if (hasExistingProfile) {
                Spacer(Modifier.height(8.dp))
                androidx.compose.material3.TextButton(onClick = onResumeSetup) {
                    Text(
                        text = resumeButtonLabel,
                        color = MutedInk,
                        fontFamily = AircobFonts.dmSans,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            } else {
                Spacer(Modifier.height(10.dp))
            }
                }
            }
        }
    }
}
