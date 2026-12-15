package com.koledev.aircob.ui

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.ui.platform.LocalContext
import androidx.compose.runtime.*
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.PhotoCamera
import com.koledev.aircob.ui.components.AircobProfilePhoto
import com.koledev.aircob.ui.components.AIRCOB_PROFILE_PREFERENCES
import com.koledev.aircob.ui.components.AIRCOB_PROFILE_PHOTO_URI
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Icon
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Insights
import androidx.compose.material.icons.outlined.ArrowForwardIos
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.ArrowBack
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.koledev.aircob.data.OnboardingProfile
import com.koledev.aircob.data.PreferenceOrigin
import com.koledev.aircob.ui.theme.AircobFonts
import com.koledev.aircob.ui.theme.Ink
import com.koledev.aircob.ui.theme.MutedInk
import com.koledev.aircob.ui.theme.Paper
import com.koledev.aircob.ui.theme.AircobCardOutline
import com.koledev.aircob.ui.theme.AircobCardSurface

@Composable
fun AircobProfileScreen(
    profile: OnboardingProfile,
    onBack: () -> Unit,
    onOpenStatistics: () -> Unit,
    onOpenSettings: () -> Unit
) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current
    val accent = MaterialTheme.colorScheme.primary
    val name = profile.preferredName?.trim()?.takeIf { it.isNotBlank() } ?: "Aircob user"
    var photoUri by remember {
        mutableStateOf(context.getSharedPreferences(AIRCOB_PROFILE_PREFERENCES, android.content.Context.MODE_PRIVATE)
            .getString(AIRCOB_PROFILE_PHOTO_URI, null))
    }
    val photoPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            try { context.contentResolver.takePersistableUriPermission(uri, android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION) } catch (_: Exception) { }
            context.getSharedPreferences(AIRCOB_PROFILE_PREFERENCES, android.content.Context.MODE_PRIVATE)
                .edit().putString(AIRCOB_PROFILE_PHOTO_URI, uri.toString()).apply()
            photoUri = uri.toString()
        }
    }
    val username = name.lowercase().trim().replace(Regex("[^a-z0-9]+"), "_").trim('_').ifBlank { "aircob_user" }
    val hobbyCount = profile.hobbiesByCategory.values.sumOf { it.size }
    val interestCount = profile.interests.size
    val goalCount = profile.goals.size
    val completion = listOf(
        !profile.preferredName.isNullOrBlank(),
        !profile.personalityId.isNullOrBlank(),
        profile.interestsOrigin != PreferenceOrigin.UNSET,
        profile.hobbiesOrigin != PreferenceOrigin.UNSET,
        profile.goalsOrigin != PreferenceOrigin.UNSET,
        profile.dailyRhythmOrigin != PreferenceOrigin.UNSET
    ).count { it } * 100 / 6

    Column(
        Modifier.fillMaxSize().background(Paper)
            .verticalScroll(rememberScrollState())
            .padding(
                top = WindowInsets.statusBars.asPaddingValues().calculateTopPadding() + 8.dp,
                bottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding() + 28.dp
            ),
        verticalArrangement = Arrangement.spacedBy(15.dp)
    ) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 20.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            RoundActionIcon(Icons.Outlined.ArrowBack, "Back", onBack)
            Text("Profile", Modifier.semantics { heading() }, color = Ink, fontSize = 19.sp,
                fontWeight = FontWeight.Bold, fontFamily = AircobFonts.manrope)
            RoundActionIcon(Icons.Outlined.Settings, "Profile settings", onOpenSettings)
        }

        Surface(
            Modifier.fillMaxWidth().padding(horizontal = 18.dp),
            shape = RoundedCornerShape(26.dp), color = AircobCardSurface,
            border = androidx.compose.foundation.BorderStroke(1.dp, AircobCardOutline),
            shadowElevation = 2.dp
        ) {
            Column(Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 22.dp),
                horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(Modifier.size(126.dp), contentAlignment = Alignment.Center) {
                    Canvas(Modifier.matchParentSize()) {
                        drawArc(accent.copy(alpha = .16f), -90f, 360f, false, style = Stroke(5.dp.toPx()))
                        drawArc(accent, -90f, completion / 100f * 360f, false,
                            style = Stroke(5.dp.toPx(), cap = StrokeCap.Round))
                    }
                    AircobProfilePhoto(photoUri, 104.dp, fallbackTint = accent)
                    Surface(Modifier.align(Alignment.BottomEnd).size(34.dp)
                        .clickable { photoPicker.launch(arrayOf("image/*")) },
                        shape = CircleShape, color = accent,
                        border = androidx.compose.foundation.BorderStroke(2.dp, AircobCardSurface)) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Outlined.PhotoCamera, contentDescription = "Change profile picture",
                                tint = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(17.dp))
                        }
                    }
                }
                Text(name, color = Ink, fontSize = 25.sp, fontWeight = FontWeight.Bold,
                    fontFamily = AircobFonts.manrope, textAlign = TextAlign.Center)
                Text("@$username", color = accent, fontSize = 13.sp, fontWeight = FontWeight.SemiBold,
                    fontFamily = AircobFonts.manrope)
                Text("Your personal Aircob space", color = MutedInk, fontSize = 12.sp,
                    fontFamily = AircobFonts.dmSans)
                Surface(Modifier.clickable { photoPicker.launch(arrayOf("image/*")) },
                    shape = RoundedCornerShape(14.dp), color = accent.copy(alpha = .10f)) {
                    Row(Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                        Icon(Icons.Outlined.Edit, contentDescription = null, tint = accent, modifier = Modifier.size(15.dp))
                        Text(if (photoUri == null) "Add profile photo" else "Change profile photo",
                            color = accent, fontSize = 11.sp, fontWeight = FontWeight.Bold, fontFamily = AircobFonts.manrope)
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                    listOfNotNull(
                        profile.personalityId?.replace('_', ' ')?.replaceFirstChar { it.uppercase() },
                        "$interestCount interests"
                    ).forEach { TagPill(it, accent) }
                }
            }
        }

        Column(Modifier.padding(horizontal = 18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text("Profile completeness", color = Ink, fontSize = 15.sp, fontWeight = FontWeight.Bold,
                    fontFamily = AircobFonts.manrope, modifier = Modifier.weight(1f))
                Text("$completion%", color = accent, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold,
                    fontFamily = AircobFonts.manrope)
            }
            Surface(shape = RoundedCornerShape(30.dp), color = accent.copy(alpha = .12f)) {
                Box(Modifier.fillMaxWidth().height(9.dp)) {
                    Box(Modifier.fillMaxWidth(completion / 100f).fillMaxHeight()
                        .clip(CircleShape).background(accent))
                }
            }
            Text("Based on the personalisation details you've completed.", color = MutedInk, fontSize = 10.sp,
                fontFamily = AircobFonts.dmSans)
        }

        Row(Modifier.fillMaxWidth().padding(horizontal = 18.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            MetricCard("Interests", interestCount.toString(), "Things you enjoy", accent, Modifier.weight(1f))
            MetricCard("Hobbies", hobbyCount.toString(), "Ways you spend time", accent, Modifier.weight(1f))
        }
        Row(Modifier.fillMaxWidth().padding(horizontal = 18.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            MetricCard("Goals", goalCount.toString(), "Things you're working toward", accent, Modifier.weight(1f))
            MetricCard("Daily chat time", if (profile.dailyChatMinutes != null) "${profile.dailyChatMinutes}m" else "Set",
                "Your preferred daily duration", accent, Modifier.weight(1f))
        }

        Surface(
            Modifier.fillMaxWidth().padding(horizontal = 18.dp).clickable(onClick = onOpenStatistics),
            shape = RoundedCornerShape(22.dp), color = AircobCardSurface,
            border = androidx.compose.foundation.BorderStroke(1.dp, AircobCardOutline),
            shadowElevation = 2.dp
        ) {
            Row(Modifier.padding(17.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(43.dp).clip(RoundedCornerShape(14.dp)).background(accent.copy(alpha = .13f)),
                    contentAlignment = Alignment.Center) {
                    Icon(Icons.Outlined.Insights, contentDescription = null, tint = accent, modifier = Modifier.size(25.dp))
                }
                Column(Modifier.weight(1f).padding(horizontal = 12.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text("Activity statistics", color = Ink, fontSize = 15.sp, fontWeight = FontWeight.Bold,
                        fontFamily = AircobFonts.manrope)
                    Text("Explore your personalisation overview", color = MutedInk, fontSize = 11.sp,
                        fontFamily = AircobFonts.dmSans)
                }
                Icon(Icons.Outlined.ArrowForwardIos, contentDescription = null, tint = accent, modifier = Modifier.size(17.dp))
            }
        }
        Text("Your preferences stay on this device.", Modifier.fillMaxWidth().padding(horizontal = 20.dp),
            color = MutedInk, fontSize = 10.sp, textAlign = TextAlign.Center, fontFamily = AircobFonts.dmSans)
    }
}

@Composable
fun AircobActivityStatisticsScreen(profile: OnboardingProfile, onBack: () -> Unit) {
    BackHandler(onBack = onBack)
    val accent = MaterialTheme.colorScheme.primary
    val interests = profile.interests.size
    val hobbies = profile.hobbiesByCategory.values.sumOf { it.size }
    val goals = profile.goals.size
    val total = interests + hobbies + goals
    Column(
        Modifier.fillMaxSize().background(Paper)
            .verticalScroll(rememberScrollState())
            .padding(
                top = WindowInsets.statusBars.asPaddingValues().calculateTopPadding() + 8.dp,
                bottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding() + 28.dp
            ),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 20.dp), verticalAlignment = Alignment.CenterVertically) {
            RoundActionIcon(Icons.Outlined.ArrowBack, "Back to profile", onBack)
            Text("Activity Statistics", Modifier.weight(1f).semantics { heading() },
                color = Ink, fontSize = 18.sp, fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center, fontFamily = AircobFonts.manrope)
            Spacer(Modifier.size(42.dp))
        }
        Surface(Modifier.fillMaxWidth().padding(horizontal = 18.dp), shape = RoundedCornerShape(20.dp),
            color = accent.copy(alpha = .16f)) {
            Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(42.dp).clip(RoundedCornerShape(13.dp)).background(accent.copy(alpha = .18f)),
                    contentAlignment = Alignment.Center) { Icon(Icons.Outlined.AutoAwesome, contentDescription = null, tint = accent, modifier = Modifier.size(22.dp)) }
                Column(Modifier.weight(1f).padding(start = 12.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text("Your Aircob profile is taking shape", color = Ink, fontWeight = FontWeight.Bold,
                        fontSize = 13.sp, fontFamily = AircobFonts.manrope)
                    Text("$total personalisation choices saved", color = MutedInk, fontSize = 11.sp,
                        fontFamily = AircobFonts.dmSans)
                }
                Icon(Icons.Outlined.ArrowForwardIos, contentDescription = null, tint = accent, modifier = Modifier.size(16.dp))
            }
        }
        Surface(Modifier.fillMaxWidth().padding(horizontal = 18.dp), shape = RoundedCornerShape(22.dp),
            color = AircobCardSurface, border = androidx.compose.foundation.BorderStroke(1.dp, AircobCardOutline)) {
            Column(Modifier.padding(17.dp), verticalArrangement = Arrangement.spacedBy(15.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Personalisation overview", Modifier.weight(1f), color = Ink, fontSize = 16.sp,
                        fontWeight = FontWeight.Bold, fontFamily = AircobFonts.manrope)
                    Text("SAVED", color = accent, fontSize = 9.sp, fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp, fontFamily = AircobFonts.manrope)
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(13.dp)) {
                        StatLegend("Interests", interests, accent)
                        StatLegend("Hobbies", hobbies, accent)
                        StatLegend("Goals", goals, accent)
                    }
                    Box(
                        Modifier.size(148.dp).semantics {
                            contentDescription = "Personalisation breakdown: $interests interests, $hobbies hobbies and $goals goals; $total choices saved"
                        },
                        contentAlignment = Alignment.Center
                    ) {
                        Canvas(Modifier.fillMaxSize()) {
                            val stroke = 10.dp.toPx()
                            drawArc(accent.copy(alpha = .12f), -90f, 360f, false, style = Stroke(stroke))
                            val parts = listOf(interests, hobbies, goals)
                            var start = -90f
                            val denominator = (parts.sum().coerceAtLeast(1)).toFloat()
                            parts.forEachIndexed { i, value ->
                                val sweep = 360f * value / denominator
                                drawArc(accent.copy(alpha = 1f - i * .22f), start, (sweep - 4f).coerceAtLeast(0f),
                                    false, style = Stroke(stroke, cap = StrokeCap.Round))
                                start += sweep
                            }
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("$total", color = Ink, fontSize = 27.sp, fontWeight = FontWeight.ExtraBold,
                                fontFamily = AircobFonts.manrope)
                            Text("choices saved", color = MutedInk, fontSize = 9.sp, fontFamily = AircobFonts.dmSans)
                        }
                    }
                }
            }
        }
        Text("Activity tracking", Modifier.padding(horizontal = 20.dp).semantics { heading() },
            color = Ink, fontSize = 20.sp, fontWeight = FontWeight.Bold, fontFamily = AircobFonts.manrope)
        Surface(Modifier.fillMaxWidth().padding(horizontal = 18.dp), shape = RoundedCornerShape(20.dp),
            color = AircobCardSurface, border = androidx.compose.foundation.BorderStroke(1.dp, AircobCardOutline)) {
            Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Activity tracking is not available yet", color = Ink, fontSize = 14.sp,
                    fontWeight = FontWeight.Bold, fontFamily = AircobFonts.manrope)
                Text("When task planning and activity history are introduced, this space will show your completed tasks, focus time and weekly progress. For now, the figures above reflect your saved Aircob personalisation only.",
                    color = MutedInk, fontSize = 11.sp, lineHeight = 17.sp, fontFamily = AircobFonts.dmSans)
            }
        }
    }
}

@Composable
private fun RoundActionIcon(icon: androidx.compose.ui.graphics.vector.ImageVector, description: String, onClick: () -> Unit) {
    Surface(Modifier.size(40.dp).clickable(onClick = onClick), shape = CircleShape, color = AircobCardSurface,
        border = androidx.compose.foundation.BorderStroke(1.dp, AircobCardOutline)) {
        Box(contentAlignment = Alignment.Center) { Icon(icon, contentDescription = description, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(21.dp)) }
    }
}

@Composable
private fun RoundAction(symbol: String, description: String, onClick: () -> Unit) {
    Surface(Modifier.size(42.dp).clickable(onClick = onClick).semantics { contentDescription = description },
        shape = CircleShape, color = AircobCardSurface, border = androidx.compose.foundation.BorderStroke(1.dp, AircobCardOutline)) {
        Box(contentAlignment = Alignment.Center) {
            Text(symbol, color = Ink, fontSize = 23.sp, fontWeight = FontWeight.Medium)
        }
    }
}

@Composable
private fun TagPill(label: String, accent: Color) {
    Surface(shape = RoundedCornerShape(30.dp), color = AircobCardSurface,
        border = androidx.compose.foundation.BorderStroke(1.dp, accent.copy(alpha = .22f))) {
        Text(label, Modifier.padding(horizontal = 12.dp, vertical = 7.dp), color = Ink,
            fontSize = 10.sp, fontFamily = AircobFonts.dmSans, maxLines = 1)
    }
}

@Composable
private fun MetricCard(title: String, value: String, caption: String, accent: Color, modifier: Modifier = Modifier) {
    Surface(modifier, shape = RoundedCornerShape(21.dp), color = AircobCardSurface,
        border = androidx.compose.foundation.BorderStroke(1.dp, AircobCardOutline), shadowElevation = 2.dp) {
        Column(Modifier.padding(15.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(title, color = MutedInk, fontSize = 11.sp, fontWeight = FontWeight.SemiBold,
                fontFamily = AircobFonts.dmSans)
            Text(value, color = Ink, fontSize = 29.sp, fontWeight = FontWeight.ExtraBold,
                fontFamily = AircobFonts.manrope)
            Text(caption, color = accent, fontSize = 9.sp, lineHeight = 12.sp,
                fontFamily = AircobFonts.dmSans, maxLines = 2, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
private fun StatLegend(label: String, value: Int, accent: Color) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Box(Modifier.width(4.dp).height(25.dp).clip(CircleShape).background(accent.copy(alpha = .65f)))
        Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
            Text(label, color = MutedInk, fontSize = 10.sp, fontFamily = AircobFonts.dmSans)
            Text("$value saved", color = Ink, fontSize = 12.sp, fontWeight = FontWeight.Bold,
                fontFamily = AircobFonts.manrope)
        }
    }
}
