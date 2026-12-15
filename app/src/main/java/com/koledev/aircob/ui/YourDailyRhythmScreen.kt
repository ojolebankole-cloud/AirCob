package com.koledev.aircob.ui

import com.koledev.aircob.data.OnboardingProfileStore

import com.koledev.aircob.ui.theme.AircobFonts

import android.text.format.DateFormat
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.window.Dialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalContext
import com.koledev.aircob.ui.components.OnboardingProgress
import com.koledev.aircob.ui.components.OnboardingBackControl
import com.koledev.aircob.ui.theme.aircobAnimateColorAsState
import com.koledev.aircob.ui.theme.aircobAnimateDpAsState
import com.koledev.aircob.ui.theme.Ink
import com.koledev.aircob.ui.theme.AircobCardOutline
import com.koledev.aircob.ui.theme.MutedInk
import com.koledev.aircob.ui.theme.Paper
import com.koledev.aircob.ui.theme.OnboardingStyle
import java.util.Calendar

/** Stable identifiers for the morning-greeting choices. */
enum class MorningGreetingOption(val id: String) {
    SIX_AM("six_am"),
    SEVEN_AM("seven_am"),
    EIGHT_AM("eight_am"),
    CUSTOM("custom")
}

/** Stable identifiers for the later-check-in choices. */
enum class LaterCheckInOption(val id: String) {
    LUNCHTIME("lunchtime"),
    EVENING("evening"),
    WHEN_I_OPEN_AIRCOB(OnboardingProfileStore.LATER_CHECK_IN_ID),
    CUSTOM("custom")
}

/** Stable identifiers for Pressure Push frequency choices. */
enum class PressurePushFrequency(val id: String) {
    EVERY_DAY("every_day"),
    FEW_TIMES_A_WEEK("few_times_a_week"),
    ONLY_WHEN_I_ASK("only_when_i_ask")
}

/** A local wall-clock time. It deliberately contains no time-zone or formatted-text data. */
data class DailyRhythmTime(val hour: Int, val minute: Int) {
    init {
        require(hour in 0..23) { "Hour must be between 0 and 23." }
        require(minute in 0..59) { "Minute must be between 0 and 59." }
    }
}

/** Immutable preference snapshot emitted by Screen 4 for later Phase 6 integration. */
data class DailyRhythmPreferences(
    val morningGreeting: MorningGreetingOption?,
    val morningCustomTime: DailyRhythmTime?,
    val laterCheckIn: LaterCheckInOption?,
    val laterCheckInCustomTime: DailyRhythmTime?,
    val pressurePushFrequency: PressurePushFrequency?
)

private enum class TimePickerTarget {
    MORNING,
    LATER_CHECK_IN
}

/**
 * Screen 4 of Aircob onboarding. This screen only collects local-time preferences;
 * it does not request notification permission or schedule any background work.
 */
@Composable
fun YourDailyRhythmScreen(
    onContinue: (DailyRhythmPreferences) -> Unit,
    onSkipForNow: (DailyRhythmPreferences) -> Unit,
    modifier: Modifier = Modifier,
    onBack: () -> Unit = {},
    initialPreferences: DailyRhythmPreferences = DailyRhythmPreferences(null, null, null, null, null),
    onPreferencesChanged: (DailyRhythmPreferences) -> Unit = {}
) {
    val context = LocalContext.current
    var morningChoiceId by rememberSaveable(initialPreferences.morningGreeting?.id) {
        mutableStateOf(initialPreferences.morningGreeting?.id)
    }
    var morningCustomHour by rememberSaveable(initialPreferences.morningCustomTime?.hour ?: 7) {
        mutableIntStateOf(initialPreferences.morningCustomTime?.hour ?: 7)
    }
    var morningCustomMinute by rememberSaveable(initialPreferences.morningCustomTime?.minute ?: 0) {
        mutableIntStateOf(initialPreferences.morningCustomTime?.minute ?: 0)
    }

    var laterChoiceId by rememberSaveable(initialPreferences.laterCheckIn?.id) {
        mutableStateOf(initialPreferences.laterCheckIn?.id)
    }
    var laterCustomHour by rememberSaveable(initialPreferences.laterCheckInCustomTime?.hour ?: 12) {
        mutableIntStateOf(initialPreferences.laterCheckInCustomTime?.hour ?: 12)
    }
    var laterCustomMinute by rememberSaveable(initialPreferences.laterCheckInCustomTime?.minute ?: 0) {
        mutableIntStateOf(initialPreferences.laterCheckInCustomTime?.minute ?: 0)
    }

    var pressureChoiceId by rememberSaveable(initialPreferences.pressurePushFrequency?.id) {
        mutableStateOf(initialPreferences.pressurePushFrequency?.id)
    }
    var activeTimePicker by rememberSaveable { mutableStateOf<String?>(null) }

    val morningChoice = MorningGreetingOption.entries.firstOrNull { it.id == morningChoiceId }
    val laterChoice = LaterCheckInOption.entries.firstOrNull { it.id == laterChoiceId }
    val pressureChoice = PressurePushFrequency.entries.firstOrNull { it.id == pressureChoiceId }

    val preferences = DailyRhythmPreferences(
        morningGreeting = morningChoice,
        morningCustomTime = if (morningChoice == MorningGreetingOption.CUSTOM) {
            DailyRhythmTime(morningCustomHour, morningCustomMinute)
        } else null,
        laterCheckIn = laterChoice,
        laterCheckInCustomTime = if (laterChoice == LaterCheckInOption.CUSTOM) {
            DailyRhythmTime(laterCustomHour, laterCustomMinute)
        } else null,
        pressurePushFrequency = pressureChoice
    )
    androidx.compose.runtime.SideEffect {
        onPreferencesChanged(preferences.copy())
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Paper)
            .padding(
                top = WindowInsets.statusBars.asPaddingValues().calculateTopPadding() + 10.dp,
                bottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding() + 8.dp
            )
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 5.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                OnboardingBackControl(onBack)
                Text(
                    text = "AIRCOB / PERSONAL",
                    style = MaterialTheme.typography.labelSmall,
                    color = MutedInk,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 1.35.sp
                ,
                    fontFamily = AircobFonts.manrope)
                Text(
                    text = "04 — 05",
                    style = MaterialTheme.typography.labelSmall,
                    color = MutedInk,
                    letterSpacing = 1.1.sp
                ,
                    fontFamily = AircobFonts.manrope)
            }

            Spacer(Modifier.height(20.dp))
            OnboardingProgress(
                currentStep = 4,
                totalSteps = 5,
                modifier = Modifier.fillMaxWidth(0.84f).align(Alignment.CenterHorizontally)
            )
            Spacer(Modifier.height(27.dp))

            Text(
                text = "MAKE SPACE FOR AIRCOB",
                modifier = Modifier.padding(horizontal = 5.dp),
                color = OnboardingStyle.Muted,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.65.sp
            ,
                fontFamily = AircobFonts.manrope)
            Spacer(Modifier.height(10.dp))
            Text(
                text = "A rhythm that\nworks for you.",
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 5.dp)
                    .semantics { heading() },
                color = Ink,
                fontSize = 34.sp,
                lineHeight = 39.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = (-1.3).sp
            ,
                fontFamily = AircobFonts.manrope)
            Spacer(Modifier.height(9.dp))
            Text(
                text = "Set the moments you would like me to check in, and how often you want a gentle nudge.",
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 5.dp),
                color = MutedInk,
                fontSize = 14.sp,
                lineHeight = 21.sp
            ,
                fontFamily = AircobFonts.dmSans)
            Spacer(Modifier.height(19.dp))

            PreferenceSection(
                title = "Morning greeting",
                description = "When should I come around to say good morning?",
                marker = "01"
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(
                        MorningGreetingOption.SIX_AM to "6:00 AM",
                        MorningGreetingOption.SEVEN_AM to "7:00 AM",
                        MorningGreetingOption.EIGHT_AM to "8:00 AM"
                    ).forEach { (option, label) ->
                        RhythmTimeChip(
                            modifier = Modifier.weight(1f),
                            label = label,
                            selected = morningChoice == option,
                            onClick = { morningChoiceId = option.id }
                        )
                    }
                }
                Spacer(Modifier.height(9.dp))
                RhythmChoiceRow(
                    title = "Choose a time",
                    supportingText = if (morningChoice == MorningGreetingOption.CUSTOM) {
                        formatLocalTime(context, morningCustomHour, morningCustomMinute)
                    } else {
                        "Set your own morning time"
                    },
                    selected = morningChoice == MorningGreetingOption.CUSTOM,
                    onClick = { activeTimePicker = TimePickerTarget.MORNING.name }
                )
            }

            Spacer(Modifier.height(13.dp))

            PreferenceSection(
                title = "Later check-ins",
                description = "What works best for a little catch-up?",
                marker = "02"
            ) {
                RhythmChoiceRow(
                    title = "Lunchtime",
                    supportingText = "A midday catch-up",
                    selected = laterChoice == LaterCheckInOption.LUNCHTIME,
                    onClick = { laterChoiceId = LaterCheckInOption.LUNCHTIME.id }
                )
                Spacer(Modifier.height(8.dp))
                RhythmChoiceRow(
                    title = "Evening",
                    supportingText = "A later-day catch-up",
                    selected = laterChoice == LaterCheckInOption.EVENING,
                    onClick = { laterChoiceId = LaterCheckInOption.EVENING.id }
                )
                Spacer(Modifier.height(8.dp))
                RhythmChoiceRow(
                    title = "Only when I open Aircob",
                    supportingText = "No preferred check-in period",
                    selected = laterChoice == LaterCheckInOption.WHEN_I_OPEN_AIRCOB,
                    onClick = { laterChoiceId = LaterCheckInOption.WHEN_I_OPEN_AIRCOB.id }
                )
                Spacer(Modifier.height(8.dp))
                RhythmChoiceRow(
                    title = "Let me choose",
                    supportingText = if (laterChoice == LaterCheckInOption.CUSTOM) {
                        formatLocalTime(context, laterCustomHour, laterCustomMinute)
                    } else {
                        "Pick a time that suits you"
                    },
                    selected = laterChoice == LaterCheckInOption.CUSTOM,
                    onClick = { activeTimePicker = TimePickerTarget.LATER_CHECK_IN.name }
                )
            }

            Spacer(Modifier.height(13.dp))

            PreferenceSection(
                title = "Pressure Push",
                description = "How often should I give you a little nudge to keep moving?",
                marker = "03"
            ) {
                RhythmChoiceRow(
                    title = "Every day",
                    supportingText = "A little encouragement each day",
                    selected = pressureChoice == PressurePushFrequency.EVERY_DAY,
                    onClick = { pressureChoiceId = PressurePushFrequency.EVERY_DAY.id }
                )
                Spacer(Modifier.height(8.dp))
                RhythmChoiceRow(
                    title = "A few times a week",
                    supportingText = "A gentle nudge now and then",
                    selected = pressureChoice == PressurePushFrequency.FEW_TIMES_A_WEEK,
                    onClick = { pressureChoiceId = PressurePushFrequency.FEW_TIMES_A_WEEK.id }
                )
                Spacer(Modifier.height(8.dp))
                RhythmChoiceRow(
                    title = "Only when I ask",
                    supportingText = "I'll reach out when I want a push",
                    selected = pressureChoice == PressurePushFrequency.ONLY_WHEN_I_ASK,
                    onClick = { pressureChoiceId = PressurePushFrequency.ONLY_WHEN_I_ASK.id }
                )
                Spacer(Modifier.height(10.dp))
                Text(
                    text = "Pressure Push is here to encourage you, never to nag or shame you.",
                    modifier = Modifier.padding(start = 3.dp, end = 3.dp, top = 2.dp),
                    color = MutedInk,
                    fontSize = 12.sp,
                    lineHeight = 18.sp
                ,
                    fontFamily = AircobFonts.dmSans)
            }

            Spacer(Modifier.height(13.dp))
            Text(
                text = "These are preferences only. Nothing will be scheduled yet.",
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 5.dp, vertical = 2.dp),
                color = MutedInk,
                fontSize = 11.sp,
                lineHeight = 16.sp
            ,
                fontFamily = AircobFonts.dmSans)
            Spacer(Modifier.height(10.dp))
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 25.dp, end = 25.dp, top = 3.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = rhythmSelectionSummary(preferences),
                color = MutedInk,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium
            ,
                fontFamily = AircobFonts.dmSans)
            TextButton(
                onClick = {
                    morningChoiceId = null
                    morningCustomHour = 7
                    morningCustomMinute = 0
                    laterChoiceId = null
                    laterCustomHour = 12
                    laterCustomMinute = 0
                    pressureChoiceId = null
                    activeTimePicker = null
                    onSkipForNow(DailyRhythmPreferences(null, null, null, null, null))
                }
            ) {
                Text(
                    text = "Skip for now",
                    color = MutedInk,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold
                ,
                    fontFamily = AircobFonts.manrope)
            }
        }

        Surface(
            onClick = { onContinue(preferences.copy()) },
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 25.dp)
                .height(57.dp),
            shape = RoundedCornerShape(18.dp),
            color = OnboardingStyle.Action,
            contentColor = OnboardingStyle.ActionContent,
            shadowElevation = 3.dp
        ) {
            Row(
                modifier = Modifier.fillMaxSize(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "Continue",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 0.15.sp
                ,
                    fontFamily = AircobFonts.manrope)
                Spacer(Modifier.width(9.dp))
                Text(text = "→", fontSize = 19.sp, fontWeight = FontWeight.Medium,
                    fontFamily = AircobFonts.manrope)
            }
        }
        Spacer(Modifier.height(7.dp))
    }

    activeTimePicker?.let { targetId ->
        val target = TimePickerTarget.valueOf(targetId)
        val isMorning = target == TimePickerTarget.MORNING
        val initialHour = if (isMorning) morningCustomHour else laterCustomHour
        val initialMinute = if (isMorning) morningCustomMinute else laterCustomMinute
        val timeState = rememberTimePickerState(
            initialHour = initialHour,
            initialMinute = initialMinute,
            is24Hour = DateFormat.is24HourFormat(context)
        )

        Dialog(onDismissRequest = { activeTimePicker = null }) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(30.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, AircobCardOutline),
                shadowElevation = 18.dp
            ) {
                Column(
                    modifier = Modifier
                        .background(MaterialTheme.colorScheme.surface)
                        .padding(horizontal = 20.dp, vertical = 20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        Modifier.size(width = 40.dp, height = 4.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.outlineVariant)
                    )
                    Spacer(Modifier.height(15.dp))
                    Text(
                        if (isMorning) "Set your morning time" else "Set your check-in time",
                        color = Ink, fontSize = 20.sp, fontWeight = FontWeight.Bold,
                        fontFamily = AircobFonts.manrope
                    )
                    Spacer(Modifier.height(5.dp))
                    Text(
                        "Choose a time that feels right for your day.",
                        color = MutedInk, fontSize = 12.sp, textAlign = TextAlign.Center,
                        fontFamily = AircobFonts.dmSans
                    )
                    Spacer(Modifier.height(13.dp))
                    TimePicker(state = timeState)
                    Spacer(Modifier.height(12.dp))
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        TextButton(
                            onClick = { activeTimePicker = null },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Cancel", color = MutedInk, fontFamily = AircobFonts.manrope)
                        }
                        Surface(
                            onClick = {
                                if (isMorning) {
                                    morningCustomHour = timeState.hour
                                    morningCustomMinute = timeState.minute
                                    morningChoiceId = MorningGreetingOption.CUSTOM.id
                                } else {
                                    laterCustomHour = timeState.hour
                                    laterCustomMinute = timeState.minute
                                    laterChoiceId = LaterCheckInOption.CUSTOM.id
                                }
                                activeTimePicker = null
                            },
                            modifier = Modifier.weight(1f).height(46.dp),
                            shape = RoundedCornerShape(14.dp),
                            color = OnboardingStyle.Action,
                            contentColor = Color.White,
                            shadowElevation = 5.dp
                        ) {
                            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                Text("Save time", fontWeight = FontWeight.Bold,
                                    fontFamily = AircobFonts.manrope)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PreferenceSection(
    title: String,
    description: String,
    marker: String,
    content: @Composable () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(23.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, Color(0xFFE8E8EC)),
        shadowElevation = 1.dp
    ) {
        Column(modifier = Modifier.padding(17.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(29.dp)
                        .clip(CircleShape)
                        .background(OnboardingStyle.SoftSurface),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = marker,
                        color = OnboardingStyle.Action,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold
                    ,
                        fontFamily = AircobFonts.manrope)
                }
                Spacer(Modifier.width(10.dp))
                Text(
                    text = title,
                    color = Ink,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                ,
                    fontFamily = AircobFonts.manrope)
            }
            Spacer(Modifier.height(6.dp))
            Text(
                text = description,
                color = MutedInk,
                fontSize = 12.sp,
                lineHeight = 18.sp
            ,
                fontFamily = AircobFonts.dmSans)
            Spacer(Modifier.height(13.dp))
            content()
        }
    }
}

@Composable
private fun RhythmTimeChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val container by aircobAnimateColorAsState(
        targetValue = if (selected) OnboardingStyle.Action else Color(0xFFFAFAFB),
        label = "rhythmTimeChipContainer"
    )
    val content by aircobAnimateColorAsState(
        targetValue = if (selected) Color.White else Ink,
        label = "rhythmTimeChipContent"
    )
    Surface(
        modifier = modifier
            .heightIn(min = 48.dp)
            .selectable(selected = selected, role = Role.RadioButton, onClick = onClick),
        shape = RoundedCornerShape(13.dp),
        color = container,
        contentColor = content,
        border = BorderStroke(1.dp, if (selected) OnboardingStyle.Action else Color(0xFFE9E9ED)
        )
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = label,
                modifier = Modifier.padding(horizontal = 3.dp, vertical = 10.dp),
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold
            ,
                fontFamily = AircobFonts.manrope)
        }
    }
}

@Composable
private fun RhythmChoiceRow(
    title: String,
    supportingText: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    val container by aircobAnimateColorAsState(
        targetValue = if (selected) OnboardingStyle.Action else Color(0xFFFAFAFB),
        label = "rhythmChoiceContainer"
    )
    val content by aircobAnimateColorAsState(
        targetValue = if (selected) Color.White else Ink,
        label = "rhythmChoiceContent"
    )
    val supporting by aircobAnimateColorAsState(
        targetValue = if (selected) Color.White.copy(alpha = 0.76f) else MutedInk,
        label = "rhythmChoiceSupporting"
    )
    val elevation by aircobAnimateDpAsState(
        targetValue = if (selected) 2.dp else 0.dp,
        label = "rhythmChoiceElevation"
    )
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 58.dp)
            .selectable(selected = selected, role = Role.RadioButton, onClick = onClick),
        shape = RoundedCornerShape(15.dp),
        color = container,
        contentColor = content,
        border = BorderStroke(1.dp, if (selected) OnboardingStyle.Action else Color(0xFFE9E9ED)),
        shadowElevation = elevation
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 13.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    color = content,
                    fontSize = 13.sp,
                    lineHeight = 18.sp,
                    fontWeight = FontWeight.SemiBold
                ,
                    fontFamily = AircobFonts.manrope)
                Text(
                    text = supportingText,
                    color = supporting,
                    fontSize = 11.sp,
                    lineHeight = 16.sp
                ,
                    fontFamily = AircobFonts.dmSans)
            }
            Spacer(Modifier.width(12.dp))
            Box(
                modifier = Modifier
                    .size(21.dp)
                    .clip(CircleShape)
                    .background(if (selected) OnboardingStyle.ActionContent.copy(alpha = 0.16f) else Color.Transparent)
                    .then(
                        if (selected) Modifier else Modifier.border(
                            width = 1.4.dp,
                            color = MaterialTheme.colorScheme.outlineVariant,
                            shape = CircleShape
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                if (selected) {
                    Text("✓", color = OnboardingStyle.ActionContent, fontSize = 12.sp, fontWeight = FontWeight.Bold,
                        fontFamily = AircobFonts.manrope)
                } else {
                    Box(
                        modifier = Modifier
                            .size(15.dp)
                            .clip(CircleShape)
                            .background(Color.Transparent)
                    )
                }
            }
        }
    }
}

private fun formatLocalTime(context: android.content.Context, hour: Int, minute: Int): String {
    val calendar = Calendar.getInstance().apply {
        set(Calendar.HOUR_OF_DAY, hour)
        set(Calendar.MINUTE, minute)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }
    return DateFormat.getTimeFormat(context).format(calendar.time)
}

private fun rhythmSelectionSummary(preferences: DailyRhythmPreferences): String {
    val count = listOf(
        preferences.morningGreeting,
        preferences.laterCheckIn,
        preferences.pressurePushFrequency
    ).count { it != null }
    return "$count of 3 set"
}
