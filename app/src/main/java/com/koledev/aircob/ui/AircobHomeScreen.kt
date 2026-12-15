package com.koledev.aircob.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.animateColorAsState
import com.koledev.aircob.ui.components.SmartHomeLocationInfo
import com.koledev.aircob.ui.components.SmartHomeLiveInfo

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import android.graphics.BitmapFactory
import android.content.Intent
import android.app.Activity
import android.app.Application
import android.os.Bundle
import com.koledev.aircob.game.AircobGameActivity
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.koledev.aircob.data.OnboardingProfile
import com.koledev.aircob.data.AircobAiGateway
import com.koledev.aircob.data.AircobPersonalisationStore
import com.koledev.aircob.ui.components.AIRCOB_PROFILE_PHOTO_URI
import com.koledev.aircob.ui.components.AIRCOB_PROFILE_PREFERENCES
import com.koledev.aircob.ui.components.AircobOrb
import com.koledev.aircob.ui.components.AircobProfilePhoto
import com.koledev.aircob.ui.theme.AircobFonts
import com.koledev.aircob.ui.theme.Ink
import com.koledev.aircob.ui.theme.LocalAircobAppearance
import com.koledev.aircob.ui.theme.MutedInk
import com.koledev.aircob.ui.theme.Paper
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale

/** The Home screen is deliberately ordered here. Individual features own their own destinations. */
@Composable
fun AircobHomeScreen(
    profile: OnboardingProfile,
    onUnavailableAction: (String) -> Unit,
    onOpenProfile: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenChat: () -> Unit,
    onOpenNews: () -> Unit,
    onOpenProductivity: (String?) -> Unit,
    onOpenPlan: () -> Unit,
    modifier: Modifier = Modifier
) {
    val now by produceState(LocalTime.now()) {
        while (true) { value = LocalTime.now(); delay(30_000L) }
    }
    val today = LocalDate.now()
    var selectedDate by rememberSaveable { mutableStateOf(today.toString()) }
    val selected = remember(selectedDate) { runCatching { LocalDate.parse(selectedDate) }.getOrDefault(today) }
    val visibleMonth = remember(selected) { selected.withDayOfMonth(1) }
    val weekStart = remember(selected) { selected.minusDays((selected.dayOfWeek.value - 1).toLong()) }
    val days = remember(weekStart) { (0..6).map { weekStart.plusDays(it.toLong()) } }
    val accent = MaterialTheme.colorScheme.primary
    val scheme = MaterialTheme.colorScheme
    val appearance = LocalAircobAppearance.current
    val context = LocalContext.current
    var photoUri by remember {
        mutableStateOf(context.getSharedPreferences(AIRCOB_PROFILE_PREFERENCES, android.content.Context.MODE_PRIVATE)
            .getString(AIRCOB_PROFILE_PHOTO_URI, null))
    }
    val name = profile.preferredName?.trim()?.takeIf(String::isNotBlank) ?: "friend"
    val greeting = when (now.hour) {
        in 5..11 -> "Good morning, $name"
        in 12..16 -> "Good afternoon, $name"
        in 17..21 -> "Good evening, $name"
        else -> "Still up, $name?"
    }
    val goalLabels = remember(profile.goals) { profile.goals.map(::goalTitle) }
    val focusLabels = goalLabels.take(3)
    val nudge = when (profile.personalityId) {
        "straight_up" -> "Choose the next useful move. Let's make it happen."
        "balanced" -> "A little progress, made consistently, goes a long way."
        else -> "No pressure to do everything today. Let's make one good move."
    }

    Box(modifier.fillMaxSize().background(Paper)) {
        Box(Modifier.fillMaxWidth().height(300.dp).background(
            Brush.verticalGradient(listOf(accent.copy(alpha = if (scheme.background.luminance() < .3f) .17f else .075f), Color.Transparent))
        ))
        Column(
            Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(
                top = WindowInsets.statusBars.asPaddingValues().calculateTopPadding() + 10.dp,
                bottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding() + 116.dp
            ),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            // Four-point header: Tools and Settings stay on the left; greeting and profile stay on the right.
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 18.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(9.dp)
            ) {
                HeaderIcon(Icons.Outlined.Widgets, "Tools Kit", accent) { onOpenProductivity(null) }
                HeaderIcon(Icons.Outlined.Settings, "Settings", accent, onOpenSettings)
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(1.dp)) {
                    Text(greeting, color = Ink, fontSize = 14.sp, lineHeight = 19.sp, fontWeight = FontWeight.Bold, fontFamily = AircobFonts.manrope,
                        maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(today.format(DateTimeFormatter.ofPattern("EEEE, d MMMM", Locale.getDefault())), color = MutedInk, fontSize = 9.sp, fontFamily = AircobFonts.dmSans)
                }
                Surface(Modifier.size(42.dp).clickable(onClick = onOpenProfile), shape = CircleShape,
                    color = accent.copy(alpha = .13f), border = androidx.compose.foundation.BorderStroke(1.dp, accent.copy(alpha = .18f))) {
                    AircobProfilePhoto(photoUri, 42.dp, fallbackTint = accent)
                }
            }

            // Live place, local date, time and time-zone; intentionally rendered directly on the page background.
            SmartHomeLocationInfo(Modifier.padding(horizontal = 0.dp))

            // Create Task now routes into the existing Plan Centre instead of an unavailable-action notice.
            Surface(
                Modifier.fillMaxWidth().padding(horizontal = 18.dp).height(58.dp)
                    .shadow(if (appearance.depthShadows) 8.dp else 0.dp, CircleShape, ambientColor = accent.copy(alpha = .15f), spotColor = accent.copy(alpha = .12f))
                    .clickable(onClick = onOpenPlan),
                shape = CircleShape, color = accent
            ) {
                Row(Modifier.fillMaxSize().padding(horizontal = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                    Surface(Modifier.size(39.dp), shape = CircleShape, color = Color.White.copy(alpha = .94f)) {
                        Box(contentAlignment = Alignment.Center) { Icon(Icons.Outlined.Add, null, tint = accent, modifier = Modifier.size(23.dp)) }
                    }
                    Text("Create a new task", Modifier.weight(1f).padding(start = 13.dp), color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold, fontFamily = AircobFonts.manrope)
                    Icon(Icons.Outlined.ArrowForward, null, tint = Color.White, modifier = Modifier.padding(end = 9.dp).size(19.dp))
                }
            }

            // Five-slide Start a Conversation experience is retained without changing its content model.
            AircobConversationCarousel(onOpenChat = onOpenChat, accent = accent)

            // Quick communication actions sit directly beneath the conversation feature.
            HomeCommunicationActions(
                onVoiceNote = onOpenChat,
                onVoiceCall = { onUnavailableAction("Voice calling is not available yet") },
                onVideoCall = { onUnavailableAction("Video calling is not available yet") }
            )

            // A real, locally persisted daily check-in tracker based on the user's chosen goals.
            HomeGoalTracker(goals = goalLabels, onOpenPlan = onOpenPlan)

            // Month/week context and profile-derived goal, interest and hobby counts form one section.
            Column(Modifier.padding(horizontal = 18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(visibleMonth.format(DateTimeFormatter.ofPattern("MMMM yyyy", Locale.getDefault())), color = Ink, fontSize = 19.sp, fontWeight = FontWeight.Bold, fontFamily = AircobFonts.manrope)
                        Text(if (selected == today) "Your week at a glance" else selected.format(DateTimeFormatter.ofPattern("EEEE, d MMMM", Locale.getDefault())), color = MutedInk, fontSize = 10.sp, fontFamily = AircobFonts.dmSans)
                    }
                    RoundMonthControl(Icons.Outlined.ChevronLeft, "Previous month") {
                        selectedDate = visibleMonth.minusMonths(1).withDayOfMonth(1).toString()
                    }
                    Spacer(Modifier.width(7.dp))
                    RoundMonthControl(Icons.Outlined.ChevronRight, "Next month") {
                        selectedDate = visibleMonth.plusMonths(1).withDayOfMonth(1).toString()
                    }
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    days.forEach { date ->
                        val isSelected = date == selected
                        val isToday = date == today
                        Surface(Modifier.weight(1f).height(70.dp).clickable { selectedDate = date.toString() },
                            shape = RoundedCornerShape(16.dp), color = if (isSelected) accent else scheme.surface,
                            border = if (!isSelected && isToday) androidx.compose.foundation.BorderStroke(1.dp, accent.copy(alpha = .48f)) else null,
                            shadowElevation = if (isSelected && appearance.depthShadows) 3.dp else 0.dp) {
                            Column(Modifier.fillMaxSize().padding(vertical = 8.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.SpaceBetween) {
                                Text(date.dayOfWeek.name.take(3).lowercase().replaceFirstChar { it.titlecase() }, color = if (isSelected) Color.White.copy(alpha = .8f) else MutedInk, fontSize = 8.sp, fontWeight = FontWeight.SemiBold, fontFamily = AircobFonts.manrope)
                                Surface(shape = CircleShape, color = if (isSelected) Color.White.copy(alpha = .18f) else accent.copy(alpha = .10f)) {
                                    Text(date.dayOfMonth.toString(), Modifier.padding(horizontal = 7.dp, vertical = 4.dp), color = if (isSelected) Color.White else Ink, fontSize = 11.sp, fontWeight = FontWeight.Bold, fontFamily = AircobFonts.manrope)
                                }
                            }
                        }
                    }
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    SummaryTile("${profile.goals.size}", "Goals chosen", Icons.Outlined.TaskAlt, accent, Modifier.weight(1f))
                    SummaryTile("${profile.interests.size}", "Interests", Icons.Outlined.Lightbulb, accent, Modifier.weight(1f))
                    SummaryTile("${profile.hobbiesByCategory.values.sumOf { it.size }}", "Hobbies", Icons.Outlined.SelfImprovement, accent, Modifier.weight(1f))
                }
            }

            // Weather is intentionally placed after the weekly overview and starts compact.
            Column(Modifier.padding(horizontal = 18.dp)) { SmartHomeLiveInfo() }

            Surface(Modifier.fillMaxWidth().padding(horizontal = 18.dp), shape = RoundedCornerShape(25.dp),
                color = scheme.surface, border = androidx.compose.foundation.BorderStroke(1.dp, scheme.outlineVariant),
                shadowElevation = if (appearance.depthShadows) 3.dp else 0.dp) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Text("Your daily brief", Modifier.weight(1f).semantics { heading() }, color = Ink, fontSize = 17.sp, fontWeight = FontWeight.Bold, fontFamily = AircobFonts.manrope)
                        Surface(shape = CircleShape, color = Color(0xFF2E9D75).copy(alpha = .12f)) {
                            Row(Modifier.padding(horizontal = 9.dp, vertical = 5.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                                Box(Modifier.size(6.dp).background(Color(0xFF2E9D75), CircleShape))
                                Text("PERSONAL", color = Color(0xFF2E9D75), fontSize = 7.sp, fontWeight = FontWeight.Bold, letterSpacing = .7.sp, fontFamily = AircobFonts.manrope)
                            }
                        }
                    }
                    Text(nudge, color = MutedInk, fontSize = 11.sp, lineHeight = 17.sp, fontFamily = AircobFonts.dmSans)
                    if (focusLabels.isNotEmpty()) {
                        Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                            Text("YOUR CURRENT GOALS", color = accent, fontSize = 8.sp, letterSpacing = 1.1.sp, fontWeight = FontWeight.Bold, fontFamily = AircobFonts.manrope)
                            focusLabels.forEachIndexed { index, title ->
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                                    Surface(Modifier.size(24.dp), shape = CircleShape, color = accent.copy(alpha = .11f)) {
                                        Box(contentAlignment = Alignment.Center) { Text("${index + 1}", color = accent, fontSize = 9.sp, fontWeight = FontWeight.Bold) }
                                    }
                                    Text(title, Modifier.weight(1f), color = Ink, fontSize = 11.sp, fontWeight = FontWeight.Medium, fontFamily = AircobFonts.dmSans)
                                }
                            }
                        }
                    } else Text("Your selected goals will appear here when you add them to your profile.", color = MutedInk, fontSize = 10.sp, lineHeight = 15.sp)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(onClick = onOpenChat, modifier = Modifier.weight(1f), shape = RoundedCornerShape(14.dp), contentPadding = PaddingValues(vertical = 10.dp)) {
                            Icon(Icons.Outlined.ChatBubbleOutline, null, modifier = Modifier.size(15.dp)); Spacer(Modifier.width(6.dp)); Text("Talk to Aircob", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }
                        OutlinedButton(onClick = { selectedDate = today.toString() }, modifier = Modifier.weight(1f), shape = RoundedCornerShape(14.dp), contentPadding = PaddingValues(vertical = 10.dp)) {
                            Icon(Icons.Outlined.Refresh, null, modifier = Modifier.size(14.dp)); Spacer(Modifier.width(5.dp)); Text("Today", fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }

            GlobalDiscoveryPreview(onOpenNews = onOpenNews)
            AircobDailyDiscoveryCard(profile = profile, onOpenSettings = onOpenSettings)
            RunnerPreviewCard()
            PaintStudioPreviewCard(onClick = { onOpenProductivity("PAINT") })
            NotepadPreviewCard(
                context = context,
                onClick = { onOpenProductivity("NOTES") }
            )
            BrainTeaserPreviewCard(onClick = { onOpenProductivity("BRAIN") })

            // Focus is kept after creative and personal tools, as requested.
            Column(Modifier.padding(horizontal = 18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(if (selected == today) "Today's focus" else "${selected.dayOfWeek.name.lowercase().replaceFirstChar { it.titlecase() }}'s focus", Modifier.semantics { heading() }, color = Ink, fontSize = 18.sp, fontWeight = FontWeight.Bold, fontFamily = AircobFonts.manrope)
                        Text("A few things that matter to you", color = MutedInk, fontSize = 10.sp, fontFamily = AircobFonts.dmSans)
                    }
                    TextButton(onClick = onOpenPlan) { Text("Open plan", color = accent, fontWeight = FontWeight.Bold, fontSize = 10.sp) }
                }
                if (focusLabels.isNotEmpty()) {
                    focusLabels.forEachIndexed { index, title ->
                        Surface(Modifier.fillMaxWidth().clickable(onClick = onOpenPlan), shape = RoundedCornerShape(17.dp), color = scheme.surface,
                            border = androidx.compose.foundation.BorderStroke(1.dp, scheme.outlineVariant)) {
                            Row(Modifier.padding(horizontal = 13.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                Surface(Modifier.size(32.dp), shape = RoundedCornerShape(11.dp), color = accent.copy(alpha = .11f)) {
                                    Box(contentAlignment = Alignment.Center) { Text("0${index + 1}", color = accent, fontSize = 9.sp, fontWeight = FontWeight.Bold, fontFamily = AircobFonts.manrope) }
                                }
                                Text(title, Modifier.weight(1f), color = Ink, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, fontFamily = AircobFonts.manrope)
                                Icon(Icons.Outlined.ArrowForward, null, tint = MutedInk, modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                } else {
                    Surface(Modifier.fillMaxWidth().clickable(onClick = onOpenPlan), shape = RoundedCornerShape(19.dp), color = scheme.surface,
                        border = androidx.compose.foundation.BorderStroke(1.dp, scheme.outlineVariant)) {
                        Row(Modifier.padding(15.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Icon(Icons.Outlined.CalendarMonth, null, tint = accent, modifier = Modifier.size(23.dp))
                            Column(Modifier.weight(1f)) {
                                Text("Nothing planned yet", color = Ink, fontSize = 13.sp, fontWeight = FontWeight.Bold, fontFamily = AircobFonts.manrope)
                                Text("Choose a goal and give it a little space today.", color = MutedInk, fontSize = 10.sp, fontFamily = AircobFonts.dmSans)
                            }
                            Icon(Icons.Outlined.ArrowForward, null, tint = accent)
                        }
                    }
                }
            }

            ToolsKitPreviewCard(onClick = { onOpenProductivity(null) })
            PlannedFeatureCard("Delta Scan", "A focused scan workspace is being prepared.", Icons.Outlined.DocumentScanner) { onUnavailableAction("Delta Scan") }
            PlannedFeatureCard("Good Memories", "A place to keep moments worth returning to.", Icons.Outlined.PhotoAlbum) { onUnavailableAction("Good Memories") }
        }

        PremiumAircobDock(
            modifier = Modifier.align(Alignment.BottomCenter).navigationBarsPadding().padding(start = 16.dp, end = 16.dp, bottom = 8.dp),
            accent = accent, onChat = onOpenChat, onPlan = onOpenPlan, onProfile = onOpenProfile
        )
    }
}

@Composable
private fun HomeCommunicationActions(
    onVoiceNote: () -> Unit,
    onVoiceCall: () -> Unit,
    onVideoCall: () -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    val actions = listOf(
        Triple("Voice note", Icons.Outlined.Mic, Color(0xFF477F9B)),
        Triple("Voice call", Icons.Outlined.Call, Color(0xFF39866F)),
        Triple("Video call", Icons.Outlined.Videocam, Color(0xFF8266A8))
    )
    val callbacks = listOf(onVoiceNote, onVoiceCall, onVideoCall)
    Column(Modifier.fillMaxWidth().padding(horizontal = 18.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text("QUICK CONNECTION", color = MutedInk, fontSize = 8.sp, letterSpacing = 1.2.sp, fontWeight = FontWeight.ExtraBold, fontFamily = AircobFonts.manrope)
            Spacer(Modifier.weight(1f))
            Text("Stay in touch", color = scheme.primary, fontSize = 9.sp, fontWeight = FontWeight.SemiBold)
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            actions.forEachIndexed { index, item ->
                val available = index == 0
                Surface(
                    Modifier.weight(1f).height(94.dp).clickable(onClick = callbacks[index]),
                    shape = RoundedCornerShape(19.dp),
                    color = item.third.copy(alpha = if (available) .105f else .065f),
                    border = androidx.compose.foundation.BorderStroke(1.dp, item.third.copy(alpha = .17f))
                ) {
                    Column(Modifier.fillMaxSize().padding(horizontal = 8.dp, vertical = 10.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.SpaceBetween) {
                        Surface(Modifier.size(35.dp), shape = RoundedCornerShape(12.dp), color = item.third.copy(alpha = .15f)) {
                            Box(contentAlignment = Alignment.Center) { Icon(item.second, null, tint = item.third, modifier = Modifier.size(19.dp)) }
                        }
                        Text(item.first, color = Ink, fontSize = 9.sp, fontWeight = FontWeight.Bold, fontFamily = AircobFonts.manrope, maxLines = 1)
                        Text(if (available) "OPEN CHAT" else "COMING SOON", color = item.third, fontSize = 6.sp, letterSpacing = .65.sp, fontWeight = FontWeight.ExtraBold)
                    }
                }
            }
        }
    }
}

@Composable
private fun HomeGoalTracker(goals: List<String>, onOpenPlan: () -> Unit) {
    val context = LocalContext.current
    val today = LocalDate.now().toString()
    val prefs = remember(context) { context.getSharedPreferences("aircob_home_goal_tracker", android.content.Context.MODE_PRIVATE) }
    val key = "checked_$today"
    var checked by remember(today, goals) {
        mutableStateOf((prefs.getStringSet(key, emptySet()) ?: emptySet()).toSet())
    }
    val accent = MaterialTheme.colorScheme.primary
    val visibleGoals = goals.distinct().take(3)
    val completed = visibleGoals.count { it in checked }
    val progress = if (visibleGoals.isEmpty()) 0f else completed.toFloat() / visibleGoals.size

    Surface(
        Modifier.fillMaxWidth().padding(horizontal = 18.dp),
        shape = RoundedCornerShape(23.dp),
        color = MaterialTheme.colorScheme.surface,
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        shadowElevation = 2.dp
    ) {
        Column(Modifier.padding(15.dp), verticalArrangement = Arrangement.spacedBy(11.dp)) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Surface(Modifier.size(38.dp), shape = RoundedCornerShape(13.dp), color = accent.copy(alpha = .12f)) {
                    Box(contentAlignment = Alignment.Center) { Icon(Icons.Outlined.Insights, null, tint = accent, modifier = Modifier.size(20.dp)) }
                }
                Column(Modifier.weight(1f).padding(start = 10.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text("Daily tracker", color = Ink, fontSize = 14.sp, fontWeight = FontWeight.Bold, fontFamily = AircobFonts.manrope)
                    Text("Small check-ins. Steady progress.", color = MutedInk, fontSize = 9.sp)
                }
                Text("$completed/${visibleGoals.size}", color = accent, fontSize = 15.sp, fontWeight = FontWeight.ExtraBold, fontFamily = AircobFonts.manrope)
            }
            Box(Modifier.fillMaxWidth().height(7.dp).clip(CircleShape).background(accent.copy(alpha = .11f))) {
                Box(Modifier.fillMaxWidth(progress).fillMaxHeight().background(accent, CircleShape))
            }
            if (visibleGoals.isEmpty()) {
                Text("Add goals to your profile to start tracking daily check-ins.", color = MutedInk, fontSize = 10.sp, lineHeight = 15.sp)
            } else {
                visibleGoals.forEach { goal ->
                    val isChecked = goal in checked
                    Row(Modifier.fillMaxWidth().clickable {
                        checked = if (isChecked) checked - goal else checked + goal
                        prefs.edit().putStringSet(key, checked).apply()
                    }, verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                        Checkbox(checked = isChecked, onCheckedChange = { value ->
                            checked = if (value) checked + goal else checked - goal
                            prefs.edit().putStringSet(key, checked).apply()
                        }, modifier = Modifier.size(26.dp))
                        Text(goal, Modifier.weight(1f), color = if (isChecked) MutedInk else Ink, fontSize = 10.sp, fontWeight = FontWeight.Medium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        if (isChecked) Icon(Icons.Outlined.CheckCircle, null, tint = accent, modifier = Modifier.size(16.dp))
                    }
                }
            }
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text("TODAY'S CHECK-INS", color = MutedInk, fontSize = 7.sp, letterSpacing = .8.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.weight(1f))
                TextButton(onClick = onOpenPlan, contentPadding = PaddingValues(horizontal = 4.dp, vertical = 0.dp)) {
                    Text("Open planner  →", color = accent, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun AircobDailyDiscoveryCard(
    profile: OnboardingProfile,
    onOpenSettings: () -> Unit
) {
    val context = LocalContext.current
    val aiStore = remember(context) { AircobPersonalisationStore(context) }
    val prefs = remember(context) { context.getSharedPreferences("aircob_daily_discovery", android.content.Context.MODE_PRIVATE) }
    val scope = rememberCoroutineScope()
    var endpoint by remember(context) { mutableStateOf(aiStore.loadAiEndpoint()) }
    val today = LocalDate.now().toString()
    var discovery by remember(today) { mutableStateOf(prefs.getString("discovery_$today", "").orEmpty()) }
    var dialogVisible by remember { mutableStateOf(false) }
    var loading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf("") }
    val accent = MaterialTheme.colorScheme.primary

    fun generateDiscovery() {
        if (endpoint.isBlank()) {
            error = "Connect a private HTTPS AI endpoint in Settings → AI Connection to create a personalised discovery."
            return
        }
        scope.launch {
            loading = true
            error = ""
            val interests = profile.interests.joinToString(", ").ifBlank { "open learning and everyday curiosity" }
            val hobbies = profile.hobbiesByCategory.values.flatten().distinct().joinToString(", ").ifBlank { "general creative and practical activities" }
            val goals = profile.goals.joinToString(", ").ifBlank { "personal growth and useful daily progress" }
            val contextText = "Date: $today\nSelected goals: $goals\nInterests: $interests\nHobbies: $hobbies\nPersonality preference: ${profile.personalityId ?: "not specified"}"
            val prompt = "Create one original Daily Discovery for an Aircob user. Pick a useful, surprising, educational idea connected to the supplied interests, hobbies or goals. Explain it clearly in 100–140 words, then finish with one small question or action the reader can try today. Prefer durable, well-established knowledge; do not invent statistics, quotations, current events, or sources. Do not claim to have researched live information. Use a warm, intelligent, concise tone."
            runCatching { AircobAiGateway.ask(endpoint, prompt, contextText) }
                .onSuccess { response ->
                    discovery = response.trim()
                    prefs.edit().putString("discovery_$today", discovery).apply()
                }
                .onFailure { error = it.message ?: "The AI service could not create today's discovery. Please try again." }
            loading = false
        }
    }

    Surface(
        Modifier.fillMaxWidth().padding(horizontal = 18.dp).clickable { endpoint = aiStore.loadAiEndpoint(); dialogVisible = true },
        shape = RoundedCornerShape(22.dp),
        color = accent.copy(alpha = .075f),
        border = androidx.compose.foundation.BorderStroke(1.dp, accent.copy(alpha = .16f))
    ) {
        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(11.dp)) {
            Surface(Modifier.size(46.dp), shape = RoundedCornerShape(15.dp), color = accent.copy(alpha = .15f)) {
                Box(contentAlignment = Alignment.Center) { Icon(Icons.Outlined.AutoAwesome, null, tint = accent, modifier = Modifier.size(23.dp)) }
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text("AI DAILY DISCOVERY", color = accent, fontSize = 8.sp, letterSpacing = .9.sp, fontWeight = FontWeight.ExtraBold, fontFamily = AircobFonts.manrope)
                Text(discovery.ifBlank { "A fresh idea, shaped around what you care about." }, color = Ink, fontSize = 11.sp, lineHeight = 15.sp, fontWeight = FontWeight.SemiBold, maxLines = 2, overflow = TextOverflow.Ellipsis)
                Text(if (endpoint.isBlank()) "Connect AI to unlock your daily discovery" else if (discovery.isBlank()) "Tap to create today's discovery" else "TODAY'S DISCOVERY · TAP TO EXPLORE",
                    color = MutedInk, fontSize = 8.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            Icon(Icons.Outlined.ArrowForward, null, tint = accent, modifier = Modifier.size(17.dp))
        }
    }

    if (dialogVisible) {
        AlertDialog(
            onDismissRequest = { if (!loading) dialogVisible = false },
            title = { Text("Today's discovery", fontFamily = AircobFonts.manrope, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("A short, personalised idea built from the goals, interests and hobbies saved in your profile.", color = MutedInk, fontSize = 11.sp, lineHeight = 16.sp)
                    if (loading) LinearProgressIndicator(Modifier.fillMaxWidth())
                    if (discovery.isNotBlank()) Text(discovery, color = Ink, fontSize = 12.sp, lineHeight = 19.sp)
                    if (error.isNotBlank()) Text(error, color = MaterialTheme.colorScheme.error, fontSize = 10.sp, lineHeight = 15.sp)
                    if (endpoint.isNotBlank()) Text("Your profile selections and date are sent to your configured HTTPS AI endpoint when you create or refresh this discovery.", color = MutedInk, fontSize = 8.sp, lineHeight = 12.sp)
                }
            },
            confirmButton = {
                if (endpoint.isBlank()) {
                    TextButton(onClick = { dialogVisible = false; onOpenSettings() }) { Text("Open AI settings") }
                } else {
                    TextButton(enabled = !loading, onClick = ::generateDiscovery) { Text(if (discovery.isBlank()) "Create discovery" else "Refresh discovery") }
                }
            },
            dismissButton = { TextButton(enabled = !loading, onClick = { dialogVisible = false }) { Text("Close") } }
        )
    }
}

@Composable
private fun RunnerPreviewCard() {
    val context = LocalContext.current
    val prefs = remember(context) { context.getSharedPreferences("aircob_mini_session", android.content.Context.MODE_PRIVATE) }
    var score by remember { mutableIntStateOf(prefs.getInt("score", 0)) }
    var distance by remember { mutableFloatStateOf(prefs.getFloat("distance", 0f)) }
    var playerLift by remember { mutableFloatStateOf(0f) }
    var liftVelocity by remember { mutableFloatStateOf(0f) }
    var slideTimer by remember { mutableFloatStateOf(0f) }
    var worldOffset by remember { mutableFloatStateOf(0f) }
    var elapsed by remember { mutableFloatStateOf(0f) }
    var obstacleX by remember { mutableFloatStateOf(520f) }
    var obstacleKind by remember { mutableIntStateOf(0) }
    var playing by remember { mutableStateOf(true) }
    var miniBest by remember { mutableIntStateOf(prefs.getInt("best", 0)) }
    val runnerFrames = remember(context) {
        listOf("aircob/characters/aircob_run_a.png", "aircob/characters/aircob_run_b.png").mapNotNull { path ->
            runCatching { context.assets.open(path).use { BitmapFactory.decodeStream(it).asImageBitmap() } }.getOrNull()
        }
    }
    var frame by remember { mutableIntStateOf(0) }
    DisposableEffect(context) {
        val app = context.applicationContext as? Application
        val host = context as? Activity
        val callbacks = object : Application.ActivityLifecycleCallbacks {
            override fun onActivityResumed(activity: Activity) {
                if (activity === host) {
                    score = prefs.getInt("score", score)
                    distance = prefs.getFloat("distance", distance)
                    miniBest = prefs.getInt("best", miniBest)
                    playing = true
                }
            }
            override fun onActivityPaused(activity: Activity) { if (activity === host) playing = false }
            override fun onActivityCreated(a: Activity, b: Bundle?) = Unit
            override fun onActivityStarted(a: Activity) = Unit
            override fun onActivityStopped(a: Activity) = Unit
            override fun onActivitySaveInstanceState(a: Activity, b: Bundle) = Unit
            override fun onActivityDestroyed(a: Activity) = Unit
        }
        app?.registerActivityLifecycleCallbacks(callbacks)
        onDispose { app?.unregisterActivityLifecycleCallbacks(callbacks) }
    }
    LaunchedEffect(Unit) {
        var last = 0L
        while (true) {
            withFrameNanos { now ->
                val dt = if (last == 0L) 0.016f else ((now - last) / 1_000_000_000f).coerceIn(0f, .04f)
                last = now
                if (playing) {
                    elapsed += dt
                    val speed = 245f + (elapsed * 2.1f).coerceAtMost(100f)
                    worldOffset = (worldOffset + speed * dt) % 120f
                    obstacleX -= speed * dt
                    liftVelocity = (liftVelocity - 1050f * dt).coerceAtLeast(-900f)
                    playerLift = (playerLift + liftVelocity * dt).coerceAtLeast(0f)
                    if (playerLift == 0f) liftVelocity = 0f
                    slideTimer = (slideTimer - dt).coerceAtLeast(0f)
                    if (obstacleX < -50f) {
                        obstacleX = 420f + (elapsed % 2f) * 90f
                        obstacleKind = ((elapsed * 10).toInt() % 3)
                    }
                    val playerRight = 120f
                    val playerBottom = 250f - playerLift
                    val obstacleTop = 250f - if (obstacleKind == 1) 38f else 48f
                    val avoided = (obstacleKind == 2 && slideTimer > 0f) || (obstacleKind != 2 && playerLift > 42f)
                    if (obstacleX in 78f..playerRight && !avoided) {
                        playing = false
                        if (score > miniBest) { miniBest = score; prefs.edit().putInt("best", miniBest).apply() }
                    } else {
                        distance += speed * dt * .075f
                        score = (distance.toInt() + elapsed.toInt() * 2)
                        frame = ((elapsed * 7f).toInt() % 2)
                        if (elapsed % 0.5f < dt) prefs.edit().putInt("score", score).putFloat("distance", distance).apply()
                    }
                }
            }
        }
    }
    fun jumpMini() { if (playing && playerLift == 0f) liftVelocity = 430f else if (!playing) { playing = true; elapsed = 0f; obstacleX = 440f; playerLift = 0f; liftVelocity = 0f } }
    Surface(Modifier.fillMaxWidth().padding(horizontal = 18.dp), shape = RoundedCornerShape(24.dp), color = Color(0xFF1E344A)) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("AIRCOB: THE BUILDER RUN", color = Color(0xFFFFD978), fontSize = 8.sp, letterSpacing = 1.1.sp, fontWeight = FontWeight.ExtraBold)
                    Text("LIVE MINI RUN", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Black, fontFamily = AircobFonts.manrope)
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text("SCORE", color = Color.White.copy(alpha = .65f), fontSize = 7.sp, fontWeight = FontWeight.Bold)
                    Text(score.toString().padStart(5, '0'), color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.ExtraBold)
                }
            }
            Box(Modifier.fillMaxWidth().height(142.dp).clip(RoundedCornerShape(16.dp)).background(Color(0xFFB7D8D5))) {
                Canvas(Modifier.fillMaxSize()) {
                    val w = size.width; val h = size.height; val ground = h * .78f
                    drawCircle(Color(0xFFFFD978), 21f, Offset(w * .82f, h * .20f))
                    val far = Path().apply { moveTo(0f, ground-38f); cubicTo(w*.2f,ground-92f,w*.34f,ground-30f,w*.55f,ground-70f); cubicTo(w*.75f,ground-105f,w*.85f,ground-35f,w,ground-66f); lineTo(w,ground); lineTo(0f,ground); close() }
                    drawPath(far, Color(0xFF83A99B))
                    repeat(5) { i ->
                        val x = ((i * 130f - worldOffset * .32f) % (w + 100f) + w + 100f) % (w + 100f)
                        drawRect(Color(0xFF6C8B83), Offset(x, ground-52f), androidx.compose.ui.geometry.Size(8f,52f))
                        drawCircle(Color(0xFF477D68), 22f, Offset(x+4f,ground-62f))
                    }
                    drawRect(Color(0xFF40515B), Offset(0f,ground), androidx.compose.ui.geometry.Size(w,h-ground))
                    drawLine(Color(0xFFFFD978), Offset(0f,ground+4f), Offset(w,ground+4f), 3f)
                    val ox = obstacleX / 520f * w
                    when (obstacleKind) {
                        0 -> drawRoundRect(Color(0xFFB87942), Offset(ox,ground-30f), androidx.compose.ui.geometry.Size(25f,30f), androidx.compose.ui.geometry.CornerRadius(4f))
                        1 -> drawRoundRect(Color(0xFFE0A94D), Offset(ox,ground-43f), androidx.compose.ui.geometry.Size(35f,43f), androidx.compose.ui.geometry.CornerRadius(4f))
                        else -> drawRoundRect(Color(0xFF77858C), Offset(ox,ground-20f), androidx.compose.ui.geometry.Size(42f,20f), androidx.compose.ui.geometry.CornerRadius(6f))
                    }
                    val sprite = runnerFrames.getOrNull(frame)
                    if (sprite != null) drawImage(sprite, dstOffset = androidx.compose.ui.unit.IntOffset((w*.18f).toInt(), (ground-62f-playerLift/250f*h).toInt()), dstSize = androidx.compose.ui.unit.IntSize((w*.15f).toInt(), (h*.48f).toInt()))
                    else {
                        drawCircle(Color(0xFFFFC69A), 12f, Offset(w*.22f,ground-51f-playerLift/250f*h))
                        drawRoundRect(Color(0xFFE9B93F), Offset(w*.185f,ground-75f-playerLift/250f*h), androidx.compose.ui.geometry.Size(28f,9f), androidx.compose.ui.geometry.CornerRadius(5f))
                        drawRoundRect(Color(0xFF2C6884), Offset(w*.185f,ground-40f-playerLift/250f*h), androidx.compose.ui.geometry.Size(22f,30f), androidx.compose.ui.geometry.CornerRadius(6f))
                    }
                }
                if (!playing) Surface(Modifier.align(Alignment.Center), color = Color(0xCC17283B), shape = RoundedCornerShape(12.dp)) {
                    Text("RUN ENDED · TAP JUMP TO RETRY", Modifier.padding(horizontal=12.dp, vertical=7.dp), color=Color.White, fontSize=8.sp, fontWeight=FontWeight.Bold)
                }
                Text("BEST ${miniBest.toString().padStart(5,'0')}", Modifier.align(Alignment.TopEnd).padding(8.dp), color=Color.White, fontSize=8.sp, fontWeight=FontWeight.Bold)
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(5.dp), verticalAlignment = Alignment.CenterVertically) {
                FilledTonalButton(onClick = { jumpMini() }, modifier = Modifier.weight(1f).height(36.dp), contentPadding = PaddingValues(0.dp)) { Text("JUMP", fontSize = 8.sp, fontWeight = FontWeight.ExtraBold) }
                FilledTonalButton(onClick = { if (playing) slideTimer = .65f }, modifier = Modifier.weight(1f).height(36.dp), contentPadding = PaddingValues(0.dp)) { Text("SLIDE", fontSize = 8.sp, fontWeight = FontWeight.ExtraBold) }
                FilledTonalButton(onClick = { if (playing && obstacleX < 240f) obstacleX = -60f }, modifier = Modifier.weight(1f).height(36.dp), contentPadding = PaddingValues(0.dp)) { Text("HAMMER", fontSize = 8.sp, fontWeight = FontWeight.ExtraBold) }
                FilledTonalButton(onClick = { if (playing && obstacleX < 220f) obstacleX += 130f }, modifier = Modifier.weight(1f).height(36.dp), contentPadding = PaddingValues(0.dp)) { Text("BUILD", fontSize = 8.sp, fontWeight = FontWeight.ExtraBold) }
                Button(onClick = {
                    val intent = Intent(context, AircobGameActivity::class.java).apply {
                        putExtra("session_score", score); putExtra("session_distance", distance)
                        putExtra("session_world_time", elapsed); putExtra("session_coins", 0); putExtra("session_materials", 0)
                    }
                    context.startActivity(intent)
                }, modifier = Modifier.weight(1.2f).height(36.dp), contentPadding = PaddingValues(0.dp), colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFFD978), contentColor = Color(0xFF263C55))) { Text("EXPAND", fontSize = 8.sp, fontWeight = FontWeight.Black) }
            }
            Text("Mini session · ${distance.toInt()} m · Tap Expand for the full builder controls", color = Color.White.copy(alpha=.72f), fontSize = 8.sp)
        }
    }
}

@Composable
private fun PaintStudioPreviewCard(onClick: () -> Unit) {
    val accent = MaterialTheme.colorScheme.primary
    Surface(Modifier.fillMaxWidth().padding(horizontal = 18.dp).clickable(onClick = onClick), shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface, border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)) {
        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Surface(Modifier.size(72.dp, 66.dp), shape = RoundedCornerShape(14.dp), color = Color(0xFFFFF4E8)) {
                Canvas(Modifier.fillMaxSize().padding(7.dp)) {
                    val path = Path().apply { moveTo(size.width*.10f,size.height*.75f); cubicTo(size.width*.25f,size.height*.05f,size.width*.55f,size.height*.95f,size.width*.88f,size.height*.18f) }
                    drawPath(path, Color(0xFFE16F58), style = androidx.compose.ui.graphics.drawscope.Stroke(width = 5f, cap = StrokeCap.Round))
                    drawCircle(Color(0xFF477E9B), 5f, Offset(size.width*.25f,size.height*.25f))
                    drawCircle(Color(0xFFE2B84B), 4f, Offset(size.width*.77f,size.height*.73f))
                }
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text("Paint Studio", color = Ink, fontSize = 14.sp, fontWeight = FontWeight.Bold, fontFamily = AircobFonts.manrope)
                Text("Draw, sketch and shape your next idea.", color = MutedInk, fontSize = 9.sp, lineHeight = 13.sp)
                Text("OPEN CANVAS →", color = accent, fontSize = 8.sp, letterSpacing = .7.sp, fontWeight = FontWeight.ExtraBold)
            }
            Icon(Icons.Outlined.Brush, null, tint = accent, modifier = Modifier.size(21.dp))
        }
    }
}

@Composable
private fun NotepadPreviewCard(context: android.content.Context, onClick: () -> Unit) {
    val prefs = remember(context) { context.getSharedPreferences("aircob_productivity", android.content.Context.MODE_PRIVATE) }
    var title by remember { mutableStateOf(prefs.getString("note_title", "")?.ifBlank { "Your notebook" } ?: "Your notebook") }
    var body by remember { mutableStateOf(prefs.getString("note_body", "") .orEmpty()) }
    val accent = MaterialTheme.colorScheme.primary
    Surface(Modifier.fillMaxWidth().padding(horizontal = 18.dp).clickable(onClick = onClick), shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface, border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)) {
        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Surface(Modifier.size(58.dp, 65.dp), shape = RoundedCornerShape(topStart = 7.dp, topEnd = 13.dp, bottomEnd = 13.dp, bottomStart = 7.dp), color = Color(0xFFFFF5E9)) {
                Column(Modifier.padding(8.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    repeat(4) { Box(Modifier.fillMaxWidth().height(2.dp).background(Color(0xFFD9C9B7), RoundedCornerShape(2.dp))) }
                    Box(Modifier.fillMaxWidth(.7f).height(2.dp).background(Color(0xFFD9C9B7), RoundedCornerShape(2.dp)))
                }
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("NOTEPAD PREVIEW", color = accent, fontSize = 7.sp, letterSpacing = .9.sp, fontWeight = FontWeight.ExtraBold)
                Text(title, color = Ink, fontSize = 13.sp, fontWeight = FontWeight.Bold, fontFamily = AircobFonts.manrope, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(body.ifBlank { "Your ideas, reminders and little thoughts live here." }, color = MutedInk, fontSize = 9.sp, lineHeight = 13.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
                Text("OPEN NOTEBOOK →", color = accent, fontSize = 8.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun BrainTeaserPreviewCard(onClick: () -> Unit) {
    val accent = MaterialTheme.colorScheme.primary
    val teasers = listOf(
        "I have keys but no locks, space but no room. What am I?",
        "The more you take, the more you leave behind. What are they?",
        "What gets wetter the more it dries?"
    )
    val index = (LocalDate.now().dayOfYear - 1) % teasers.size
    Surface(Modifier.fillMaxWidth().padding(horizontal = 18.dp).clickable(onClick = onClick), shape = RoundedCornerShape(22.dp),
        color = accent.copy(alpha = .07f), border = androidx.compose.foundation.BorderStroke(1.dp, accent.copy(alpha = .14f))) {
        Row(Modifier.padding(15.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(11.dp)) {
            Surface(Modifier.size(43.dp), shape = RoundedCornerShape(14.dp), color = accent.copy(alpha = .14f)) {
                Box(contentAlignment = Alignment.Center) { Icon(Icons.Outlined.Psychology, null, tint = accent, modifier = Modifier.size(22.dp)) }
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("BRAIN TEASER · DAILY CHALLENGE", color = accent, fontSize = 7.sp, letterSpacing = .65.sp, fontWeight = FontWeight.ExtraBold)
                Text(teasers[index], color = Ink, fontSize = 11.sp, lineHeight = 15.sp, fontWeight = FontWeight.SemiBold, maxLines = 2, overflow = TextOverflow.Ellipsis)
                Text("Can you solve it?  PLAY →", color = accent, fontSize = 8.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun ToolsKitPreviewCard(onClick: () -> Unit) {
    val accent = MaterialTheme.colorScheme.primary
    Surface(Modifier.fillMaxWidth().padding(horizontal = 18.dp).clickable(onClick = onClick), shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface, border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)) {
        Row(Modifier.padding(15.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(11.dp)) {
            Surface(Modifier.size(43.dp), shape = RoundedCornerShape(14.dp), color = accent.copy(alpha = .12f)) {
                Box(contentAlignment = Alignment.Center) { Icon(Icons.Outlined.Widgets, null, tint = accent, modifier = Modifier.size(22.dp)) }
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text("Tools Kit", color = Ink, fontSize = 14.sp, fontWeight = FontWeight.Bold, fontFamily = AircobFonts.manrope)
                Text("Calculator · Calendar · World clock · Translate · Focus and more", color = MutedInk, fontSize = 9.sp, lineHeight = 13.sp)
            }
            Icon(Icons.Outlined.ArrowForward, null, tint = accent)
        }
    }
}

@Composable
private fun PlannedFeatureCard(title: String, description: String, icon: androidx.compose.ui.graphics.vector.ImageVector, onClick: () -> Unit) {
    val accent = MaterialTheme.colorScheme.primary
    Surface(Modifier.fillMaxWidth().padding(horizontal = 18.dp).clickable(onClick = onClick), shape = RoundedCornerShape(21.dp),
        color = MaterialTheme.colorScheme.surface, border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)) {
        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(11.dp)) {
            Surface(Modifier.size(41.dp), shape = RoundedCornerShape(13.dp), color = accent.copy(alpha = .10f)) {
                Box(contentAlignment = Alignment.Center) { Icon(icon, null, tint = accent, modifier = Modifier.size(21.dp)) }
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(title, color = Ink, fontSize = 13.sp, fontWeight = FontWeight.Bold, fontFamily = AircobFonts.manrope)
                Text(description, color = MutedInk, fontSize = 9.sp, lineHeight = 13.sp)
            }
            Surface(shape = CircleShape, color = accent.copy(alpha = .10f)) {
                Text("PLANNED", Modifier.padding(horizontal = 8.dp, vertical = 5.dp), color = accent, fontSize = 7.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun AircobConversationCarousel(onOpenChat: () -> Unit, accent: Color) {
    val slides = listOf(
        ConversationSlide("MEET AIRCOB", "Your world. One intelligent assistant.",
            "Think out loud, ask anything and turn the next good idea into a real plan.",
            Color(0xFF2F668C), Color(0xFF5A72A6)),
        ConversationSlide("CREATE WITHOUT LIMITS", "Turn your imagination into reality.",
            "Shape stories, sharpen ideas, write, learn and explore what you can make.",
            Color(0xFF6B4C9A), Color(0xFFB05D91)),
        ConversationSlide("STAY AHEAD", "Knowledge moves. Keep moving.",
            "Make sense of new ideas, explore the world and get clarity on what matters.",
            Color(0xFF176F79), Color(0xFF4D9B91)),
        ConversationSlide("GET THINGS DONE", "Make room for meaningful progress.",
            "Bring your plans, questions and everyday challenges. We'll work through them together.",
            Color(0xFF9A6538), Color(0xFFD18B55)),
        ConversationSlide("INTELLIGENCE MEETS POSSIBILITY", "There's more to discover with Aircob.",
            "Start with one question. Find a new perspective, a useful answer or your next big move.",
            Color(0xFF3C568E), Color(0xFF7867B5))
    )
    var slideIndex by rememberSaveable { mutableIntStateOf(0) }
    val current = slides[slideIndex]
    val gradientStart by animateColorAsState(current.start, tween(650), label = "conversation-gradient-start")
    val gradientEnd by animateColorAsState(current.end, tween(650), label = "conversation-gradient-end")

    LaunchedEffect(slideIndex) {
        delay(6_500L)
        slideIndex = (slideIndex + 1) % slides.size
    }

    Column(Modifier.padding(horizontal = 18.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("YOUR COMPANION", color = MutedInk, fontSize = 9.sp, letterSpacing = 1.5.sp,
                fontWeight = FontWeight.Bold, fontFamily = AircobFonts.manrope)
            Text("HERE WHEN YOU NEED", color = accent, fontSize = 8.sp, letterSpacing = .8.sp,
                fontWeight = FontWeight.Bold, fontFamily = AircobFonts.manrope)
        }
        Surface(
            shape = RoundedCornerShape(26.dp), color = Color.Transparent,
            modifier = Modifier.fillMaxWidth().shadow(9.dp, RoundedCornerShape(26.dp),
                ambientColor = accent.copy(alpha = .14f), spotColor = accent.copy(alpha = .10f))
        ) {
            Box(Modifier.background(Brush.linearGradient(listOf(gradientStart, gradientEnd)))) {
                AnimatedContent(
                    targetState = slideIndex,
                    transitionSpec = {
                        (slideInHorizontally(tween(360, easing = FastOutSlowInEasing)) { it / 5 } + fadeIn(tween(280))) togetherWith
                            (slideOutHorizontally(tween(260, easing = FastOutSlowInEasing)) { -it / 6 } + fadeOut(tween(180)))
                    },
                    label = "conversation-slide"
                ) { index ->
                    val slide = slides[index]
                    Row(
                        Modifier.fillMaxWidth().padding(start = 17.dp, end = 13.dp, top = 17.dp, bottom = 21.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                            Text(slide.eyebrow, color = Color.White.copy(alpha = .78f), fontSize = 8.sp,
                                letterSpacing = 1.1.sp, fontWeight = FontWeight.Bold, fontFamily = AircobFonts.manrope)
                            Text(slide.title, color = Color.White, fontSize = 18.sp, lineHeight = 23.sp,
                                fontWeight = FontWeight.Bold, fontFamily = AircobFonts.manrope)
                            Text(slide.description, color = Color.White.copy(alpha = .88f), fontSize = 10.sp,
                                lineHeight = 15.sp, fontFamily = AircobFonts.dmSans)
                            Button(
                                onClick = onOpenChat, shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = slide.start),
                                contentPadding = PaddingValues(horizontal = 13.dp, vertical = 8.dp)
                            ) {
                                Text(if (index == slides.lastIndex) "Let's talk" else "Start a conversation",
                                    fontSize = 10.sp, fontWeight = FontWeight.Bold, fontFamily = AircobFonts.manrope)
                                Spacer(Modifier.width(6.dp))
                                Icon(Icons.Outlined.ArrowForward, null, modifier = Modifier.size(14.dp))
                            }
                        }
                        AircobOrb(Modifier.padding(start = 5.dp), size = 83.dp, onClick = onOpenChat)
                    }
                }
                Row(
                    Modifier.align(Alignment.BottomStart).padding(start = 18.dp, bottom = 7.dp),
                    horizontalArrangement = Arrangement.spacedBy(5.dp), verticalAlignment = Alignment.CenterVertically
                ) {
                    slides.indices.forEach { index ->
                        val selected = index == slideIndex
                        Box(
                            Modifier.width(if (selected) 18.dp else 5.dp).height(5.dp)
                                .clip(CircleShape)
                                .background(if (selected) Color.White else Color.White.copy(alpha = .38f))
                                .clickable { slideIndex = index }
                        )
                    }
                    Text("${slideIndex + 1}/5", Modifier.padding(start = 4.dp),
                        color = Color.White.copy(alpha = .76f), fontSize = 8.sp, fontFamily = AircobFonts.manrope)
                }
                Box(
                    Modifier.align(Alignment.BottomEnd).padding(end = 14.dp, bottom = 4.dp)
                        .size(28.dp).clip(CircleShape).background(Color.White.copy(alpha = .15f))
                        .clickable { slideIndex = (slideIndex + 1) % slides.size },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Outlined.ArrowForward, "Next introduction", tint = Color.White, modifier = Modifier.size(15.dp))
                }
            }
        }
    }
}

private data class ConversationSlide(
    val eyebrow: String,
    val title: String,
    val description: String,
    val start: Color,
    val end: Color
)

@Composable
private fun HeaderIcon(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, accent: Color, onClick: () -> Unit) {
    Surface(Modifier.size(38.dp).clickable(onClick = onClick), shape = CircleShape, color = MaterialTheme.colorScheme.surface,
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)) {
        Box(contentAlignment = Alignment.Center) { Icon(icon, label, tint = accent, modifier = Modifier.size(19.dp)) }
    }
}

@Composable
private fun RoundMonthControl(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, onClick: () -> Unit) {
    Surface(Modifier.size(34.dp).clickable(onClick = onClick), shape = CircleShape, color = MaterialTheme.colorScheme.surface,
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)) {
        Box(contentAlignment = Alignment.Center) { Icon(icon, label, tint = Ink, modifier = Modifier.size(19.dp)) }
    }
}

@Composable
private fun SummaryTile(value: String, label: String, icon: androidx.compose.ui.graphics.vector.ImageVector, accent: Color, modifier: Modifier = Modifier) {
    Surface(modifier.height(86.dp), shape = RoundedCornerShape(19.dp), color = accent.copy(alpha = if (MaterialTheme.colorScheme.background.luminance() < .3f) .17f else .10f)) {
        Column(Modifier.fillMaxSize().padding(horizontal = 10.dp, vertical = 11.dp), verticalArrangement = Arrangement.SpaceBetween) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Icon(icon, null, tint = accent, modifier = Modifier.size(15.dp))
                Text(value, color = Ink, fontSize = 19.sp, fontWeight = FontWeight.ExtraBold, fontFamily = AircobFonts.manrope)
            }
            Text(label, color = MutedInk, fontSize = 9.sp, lineHeight = 12.sp, fontWeight = FontWeight.SemiBold, maxLines = 2, overflow = TextOverflow.Ellipsis, fontFamily = AircobFonts.dmSans)
        }
    }
}

@Composable
private fun PremiumAircobDock(modifier: Modifier, accent: Color, onChat: () -> Unit, onPlan: () -> Unit, onProfile: () -> Unit) {
    Row(modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Surface(
            Modifier.weight(1f).height(68.dp).shadow(9.dp, RoundedCornerShape(25.dp), ambientColor = accent.copy(alpha = .10f), spotColor = Color.Black.copy(alpha = .08f)),
            shape = RoundedCornerShape(25.dp), color = MaterialTheme.colorScheme.surface,
            border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Row(Modifier.fillMaxSize().padding(horizontal = 7.dp), horizontalArrangement = Arrangement.SpaceEvenly, verticalAlignment = Alignment.CenterVertically) {
                DockDestination(Icons.Outlined.Home, "Home", true, accent) { }
                DockDestination(Icons.Outlined.ChatBubbleOutline, "Chat", false, accent, onChat)
                DockDestination(Icons.Outlined.CalendarMonth, "Plan", false, accent, onPlan)
                DockDestination(Icons.Outlined.PersonOutline, "Profile", false, accent, onProfile)
            }
        }
        Surface(
            Modifier.size(68.dp).shadow(9.dp, CircleShape, ambientColor = accent.copy(alpha = .15f), spotColor = Color.Black.copy(alpha = .10f)),
            shape = CircleShape, color = MaterialTheme.colorScheme.surface,
            border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Box(contentAlignment = Alignment.Center) { AircobOrb(size = 58.dp, onClick = onChat) }
        }
    }
}

@Composable
private fun DockDestination(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, selected: Boolean, accent: Color, onClick: () -> Unit) {
    val tint = if (selected) accent else MaterialTheme.colorScheme.onSurfaceVariant
    Column(
        Modifier.widthIn(min = 48.dp).clip(RoundedCornerShape(17.dp)).clickable(onClick = onClick)
            .background(if (selected) accent.copy(alpha = .10f) else Color.Transparent)
            .padding(horizontal = 9.dp, vertical = 8.dp).semantics { contentDescription = label },
        horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        Icon(icon, null, tint = tint, modifier = Modifier.size(20.dp))
        Text(label, color = tint, fontSize = 8.sp, fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium, fontFamily = AircobFonts.manrope)
    }
}

@Composable
fun HomeActionNotice(action: String, onDismiss: () -> Unit) {
    AlertDialog(onDismissRequest = onDismiss, title = { Text("$action is coming", fontFamily = AircobFonts.dmSans) },
        text = { Text("This part of Aircob isn't connected yet. Nothing has been started or saved. We'll bring it to life in a later phase.", fontFamily = AircobFonts.dmSans) },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Got it", fontFamily = AircobFonts.manrope) } })
}

private fun goalTitle(id: String): String = when (id) {
    "write_improve_songs" -> "Write and improve songs"
    "develop_sound_lyrics" -> "Develop my sound and lyrics"
    "plan_day_routines" -> "Plan my day and routines"
    "build_discipline" -> "Stay consistent and build discipline"
    "grow_music_career" -> "Grow my music career"
    "build_manage_business" -> "Build and manage my business"
    "learn_new_skills" -> "Learn new skills"
    "code_build_projects" -> "Code and build projects"
    "earn_monetise" -> "Earn and monetise my work"
    "organise_ideas_projects" -> "Organise ideas and projects"
    "research_explain_simply" -> "Research and understand things"
    "updates_things_follow" -> "Keep up with things that matter"
    else -> id.replace('_', ' ').replaceFirstChar { it.titlecase() }
}
