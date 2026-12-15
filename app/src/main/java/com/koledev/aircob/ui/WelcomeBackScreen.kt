package com.koledev.aircob.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.koledev.aircob.R
import com.koledev.aircob.ui.theme.AircobFonts
import com.koledev.aircob.ui.theme.PurpleAccent
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance


/**
 * Returning-user welcome screen inspired by the supplied Aircob reference.
 * The existing Aircob character artwork is used as the hero instead of a generic robot.
 * Both actions continue to the same home destination; Skip is an accessible shortcut.
 */
@Composable
fun WelcomeBackScreen(name: String?, onContinue: () -> Unit) {
    var visible by remember { mutableStateOf(false) }
    var pageIndex by remember { mutableIntStateOf(0) }
    LaunchedEffect(Unit) { visible = true }
    LaunchedEffect(pageIndex) {
        kotlinx.coroutines.delay(4_000L)
        pageIndex = (pageIndex + 1) % 3
    }

    val displayName = name?.trim()?.takeIf { it.isNotEmpty() } ?: "friend"
    val welcomeMessages = listOf(
        "Good to have you back, $displayName." to "Your ideas, plans and personal space are right where you left them. Let's pick up where you left off.",
        "A fresh moment. A new possibility." to "Explore a thought, discover a new perspective or make a little progress at your own pace.",
        "Ready when you are." to "Think clearly, create freely and move forward. Your Aircob space is ready."
    )
    val compact = androidx.compose.ui.platform.LocalConfiguration.current.screenHeightDp < 700
    val accent = PurpleAccent
    val onAccent = MaterialTheme.colorScheme.onPrimary
    val welcomeNight = lerp(accent, Color.Black, 0.76f)
    val welcomeNightGlow = lerp(accent, Color.Black, 0.56f)
    val welcomeMuted = onAccent.copy(alpha = 0.78f)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                if (MaterialTheme.colorScheme.background.luminance() < 0.3f) {
                    Brush.verticalGradient(
                        colors = listOf(welcomeNightGlow, welcomeNight, lerp(welcomeNight, Color.Black, 0.28f))
                    )
                } else {
                    Brush.verticalGradient(
                        colors = listOf(Color(0xFFFCFDFF), Color(0xFFEAF0F6), Color(0xFFD7E1EB))
                    )
                }
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = if (compact) 8.dp else 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            AnimatedVisibility(
                visible = visible,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(if (compact) 1.02f else 1.12f),
                enter = fadeIn(tween(650)) +
                    slideInVertically(tween(650, easing = FastOutSlowInEasing)) { it / 9 }
            ) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.aircob_welcome),
                        contentDescription = "Aircob character",
                        modifier = Modifier
                            .fillMaxWidth(0.88f)
                            .fillMaxSize(),
                        contentScale = ContentScale.Fit
                    )
                }
            }

            AnimatedVisibility(
                visible = visible,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(if (compact) 0.98f else 0.88f),
                enter = fadeIn(tween(650, delayMillis = 140)) +
                    slideInVertically(tween(650, delayMillis = 140, easing = FastOutSlowInEasing)) { it / 7 }
            ) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    shape = RoundedCornerShape(30.dp),
                    color = accent,
                    shadowElevation = 8.dp
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 22.dp, vertical = if (compact) 16.dp else 20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = "WELCOME BACK TO",
                                color = welcomeMuted,
                                fontSize = 10.sp,
                                letterSpacing = 1.8.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = AircobFonts.manrope
                            )
                            Spacer(Modifier.height(if (compact) 6.dp else 8.dp))
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Image(
                                    painter = painterResource(R.drawable.aircob_brand_mark),
                                    contentDescription = "Aircob brand mark",
                                    modifier = Modifier.size(if (compact) 25.dp else 29.dp),
                                    colorFilter = ColorFilter.tint(onAccent)
                                )
                                Text(
                                    text = "Aircob",
                                    color = onAccent,
                                    fontSize = if (compact) 27.sp else 30.sp,
                                    letterSpacing = (-0.5).sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontFamily = AircobFonts.manrope
                                )
                            }
                            Spacer(Modifier.height(8.dp))
                            AnimatedContent(
                                targetState = pageIndex,
                                transitionSpec = {
                                    (slideInVertically(tween(320)) { it / 4 } + androidx.compose.animation.fadeIn(tween(260))) togetherWith
                                        (slideOutVertically(tween(220)) { -it / 5 } + fadeOut(tween(180)))
                                },
                                label = "welcome-message"
                            ) { index ->
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(
                                        text = welcomeMessages[index].first,
                                        color = onAccent,
                                        fontSize = if (compact) 18.sp else 21.sp,
                                        lineHeight = if (compact) 24.sp else 28.sp,
                                        fontWeight = FontWeight.Bold,
                                        textAlign = TextAlign.Center,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis,
                                        fontFamily = AircobFonts.manrope
                                    )
                                    Spacer(Modifier.height(if (compact) 7.dp else 10.dp))
                                    Text(
                                        text = welcomeMessages[index].second,
                                        color = welcomeMuted,
                                        fontSize = if (compact) 12.sp else 13.sp,
                                        lineHeight = if (compact) 17.sp else 20.sp,
                                        textAlign = TextAlign.Center,
                                        fontFamily = AircobFonts.dmSans
                                    )
                                }
                            }
                        }

                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            // Brand progress motif echoes the reference's three-page indicator.
                            Row(
                                modifier = Modifier.semantics {
                                    contentDescription = "Aircob welcome screen"
                                },
                                horizontalArrangement = Arrangement.spacedBy(5.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                repeat(3) { index ->
                                    Box(
                                        Modifier
                                            .width(if (index == pageIndex) 19.dp else 5.dp)
                                            .height(5.dp)
                                            .clip(CircleShape)
                                            .background(if (index == pageIndex) onAccent else onAccent.copy(alpha = 0.30f))
                                            .clickable { pageIndex = index }
                                    )
                                }
                            }

                            Spacer(Modifier.height(if (compact) 15.dp else 20.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(50))
                                        .clickable(onClick = onContinue)
                                        .semantics { contentDescription = "Skip welcome and continue to Aircob" },
                                    shape = RoundedCornerShape(50),
                                    color = onAccent
                                ) {
                                    Box(
                                        modifier = Modifier.padding(horizontal = 23.dp, vertical = 13.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "Skip",
                                            color = accent,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            fontFamily = AircobFonts.manrope
                                        )
                                    }
                                }

                                Box(
                                    modifier = Modifier
                                        .size(if (compact) 54.dp else 60.dp)
                                        .clip(CircleShape)
                                        .background(onAccent.copy(alpha = 0.12f))
                                        .padding(3.dp)
                                        .clip(CircleShape)
                                        .background(onAccent)
                                        .clickable {
                                            if (pageIndex == 2) onContinue() else pageIndex += 1
                                        }
                                        .semantics {
                                            contentDescription = if (pageIndex == 2) "Continue to Aircob" else "Next welcome message"
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = if (pageIndex == 2) "✓" else "›",
                                        color = accent,
                                        fontSize = 32.sp,
                                        lineHeight = 32.sp,
                                        fontWeight = FontWeight.Light,
                                        fontFamily = AircobFonts.manrope
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
