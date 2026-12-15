package com.koledev.aircob.ui

import com.koledev.aircob.ui.theme.AircobFonts

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.gestures.snapping.SnapPosition
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.selectableGroup
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.roundToInt
import androidx.compose.runtime.snapshotFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.collectLatest
import com.koledev.aircob.ui.components.OnboardingProgress
import com.koledev.aircob.ui.components.OnboardingBackControl
import com.koledev.aircob.ui.theme.Ink
import com.koledev.aircob.ui.theme.AircobCardOutline
import com.koledev.aircob.ui.theme.MutedInk
import com.koledev.aircob.ui.theme.Paper
import com.koledev.aircob.ui.theme.OnboardingStyle

/** Screen 3 of onboarding. The time sheet is deliberately confirmed before navigation. */
@Composable
fun YourGoalsScreen(
    onContinue: (Set<String>, Int) -> Unit,
    onSkipForNow: (Set<String>) -> Unit,
    modifier: Modifier = Modifier,
    onBack: () -> Unit = {},
    initialSelectedIds: Set<String> = emptySet(),
    initialDailyChatMinutes: Int? = null,
    onSelectionChanged: (Set<String>) -> Unit = {}
) {
    val selectedIds = rememberSaveable(
        saver = listSaver<SnapshotStateList<String>, String>(
            save = { it.toList() },
            restore = { restored -> mutableStateListOf<String>().apply { addAll(restored) } }
        )
    ) { mutableStateListOf<String>().apply { addAll(initialSelectedIds) } }
    val selectedSnapshot by remember { derivedStateOf { selectedIds.toSet() } }
    var showLearningSheet by rememberSaveable { mutableStateOf(false) }
    var dailyChatMinutes by rememberSaveable { mutableIntStateOf(initialDailyChatMinutes?.coerceIn(15, 1200) ?: 15) }

    Column(
        modifier = modifier.fillMaxSize().background(Paper).padding(
            top = WindowInsets.statusBars.asPaddingValues().calculateTopPadding() + 10.dp,
            bottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding() + 10.dp
        )
    ) {
        LazyColumn(
            modifier = Modifier.weight(1f).fillMaxWidth().semantics { selectableGroup() },
            contentPadding = PaddingValues(start = 22.dp, end = 22.dp, top = 4.dp, bottom = 18.dp),
            verticalArrangement = Arrangement.spacedBy(11.dp)
        ) {
            item(key = "goal_header") {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween) {
                        OnboardingBackControl(onBack)
                        Text("AIRCOB  /  PERSONAL", color = MutedInk, fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold, letterSpacing = 1.35.sp,
                            fontFamily = AircobFonts.manrope)
                        Text("03 — 05", color = MutedInk, fontSize = 10.sp, letterSpacing = 1.1.sp,
                            fontFamily = AircobFonts.manrope)
                    }
                    Spacer(Modifier.height(26.dp))
                    OnboardingProgress(currentStep = 3, totalSteps = 5,
                        modifier = Modifier.fillMaxWidth(0.84f))
                    Spacer(Modifier.height(31.dp))
                    Surface(color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.72f),
                        shape = RoundedCornerShape(50), border = androidx.compose.foundation.BorderStroke(1.dp, AircobCardOutline)) {
                        Text("YOUR GOALS", modifier = Modifier.padding(horizontal = 15.dp, vertical = 7.dp),
                            color = Ink, fontSize = 10.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 1.0.sp,
                            fontFamily = AircobFonts.manrope)
                    }
                    Spacer(Modifier.height(20.dp))
                    Text("What should we work on together?", modifier = Modifier.fillMaxWidth().semantics { heading() },
                        color = Ink, fontSize = 30.sp, lineHeight = 34.sp, fontWeight = FontWeight.Bold,
                        letterSpacing = (-0.8).sp, textAlign = TextAlign.Center,
                        fontFamily = AircobFonts.manrope)
                    Spacer(Modifier.height(10.dp))
                    Text("Choose the things you want to make progress on. I'll shape our conversations around what matters to you.",
                        modifier = Modifier.fillMaxWidth(0.92f), color = MutedInk, fontSize = 14.sp,
                        lineHeight = 21.sp, textAlign = TextAlign.Center,
                        fontFamily = AircobFonts.dmSans)
                    Spacer(Modifier.height(24.dp))
                }
            }
            items(goalOptions, key = { it.id }) { goal ->
                GoalChoiceRow(goal, goal.id in selectedSnapshot) {
                    if (goal.id in selectedIds) selectedIds.remove(goal.id) else selectedIds.add(goal.id)
                    onSelectionChanged(selectedIds.toSet())
                }
            }
        }

        Row(Modifier.fillMaxWidth().padding(start = 25.dp, end = 20.dp, top = 4.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
            Text(if (selectedIds.isEmpty()) "Choose what matters to you" else "${selectedIds.size} selected",
                color = MutedInk, fontSize = 12.sp, fontWeight = FontWeight.Medium,
                fontFamily = AircobFonts.spaceGrotesk)
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (selectedIds.isNotEmpty()) {
                    TextButton(onClick = { selectedIds.clear() }) {
                        Text("Clear", color = OnboardingStyle.Action, fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold, fontFamily = AircobFonts.manrope)
                    }
                }
                TextButton(onClick = { selectedIds.clear(); onSkipForNow(emptySet()) }) {
                    Text("Skip", color = MutedInk, fontSize = 12.sp, fontWeight = FontWeight.Medium,
                        fontFamily = AircobFonts.manrope)
                }
            }
        }
        Surface(onClick = { showLearningSheet = true }, modifier = Modifier.fillMaxWidth()
            .padding(horizontal = 22.dp).height(60.dp), shape = RoundedCornerShape(18.dp),
            color = OnboardingStyle.Action, contentColor = Color.White, shadowElevation = 5.dp) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("Continue", fontSize = 15.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 0.1.sp,
                    fontFamily = AircobFonts.manrope)
            }
        }
        Spacer(Modifier.height(5.dp))
    }

    if (showLearningSheet) {
        LearningTimeSheet(
            initialMinutes = dailyChatMinutes,
            onDismiss = { showLearningSheet = false },
            onConfirm = { minutes ->
                dailyChatMinutes = minutes
                showLearningSheet = false
                onContinue(selectedIds.toSet(), minutes)
            }
        )
    }
}

@Composable
private fun GoalChoiceRow(goal: GoalOption, selected: Boolean, onClick: () -> Unit) {
    // Keep the card surface opaque; selection is communicated by the denim outline
    // and checkmark rather than a translucent overlay that can look like a nested panel.
    val background by animateColorAsState(MaterialTheme.colorScheme.surface,
        label = "goalSurface")
    val outline by animateColorAsState(if (selected) OnboardingStyle.Action else AircobCardOutline, label = "goalOutline")
    val shape = RoundedCornerShape(19.dp)
    Surface(
        modifier = Modifier.fillMaxWidth().heightIn(min = 68.dp).animateContentSize()
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick
            ),
        shape = shape, color = background,
        border = androidx.compose.foundation.BorderStroke(if (selected) 1.6.dp else 1.dp, outline),
        shadowElevation = 0.dp) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 13.dp),
            verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(36.dp).clip(CircleShape)
                .background(if (selected) OnboardingStyle.Action else MaterialTheme.colorScheme.surfaceVariant), contentAlignment = Alignment.Center) {
                Text(goal.number, color = if (selected) Color.White else Ink, fontSize = 10.sp, fontWeight = FontWeight.SemiBold,
                    fontFamily = AircobFonts.spaceGrotesk)
            }
            Spacer(Modifier.width(14.dp))
            Text(goal.title, modifier = Modifier.weight(1f), color = Ink, fontSize = 14.sp,
                lineHeight = 19.sp, fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                fontFamily = AircobFonts.dmSans)
            Spacer(Modifier.width(10.dp))
            Box(Modifier.size(23.dp).clip(CircleShape).border(1.4.dp, if (selected) OnboardingStyle.Action else AircobCardOutline, CircleShape)
                .background(if (selected) OnboardingStyle.Action else Color.Transparent), contentAlignment = Alignment.Center) {
                if (selected) Icon(
                    imageVector = Icons.Filled.Check,
                    contentDescription = "Selected",
                    tint = Color.White,
                    modifier = Modifier.size(15.dp)
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun LearningTimeSheet(initialMinutes: Int, onDismiss: () -> Unit, onConfirm: (Int) -> Unit) {
    val minMinutes = 15
    val maxMinutes = 20 * 60
    val stepMinutes = 5
    val values = remember { (minMinutes..maxMinutes step stepMinutes).toList() }
    var minutes by rememberSaveable { mutableIntStateOf(initialMinutes.coerceIn(minMinutes, maxMinutes)) }
    val initialIndex = ((minutes - minMinutes).toFloat() / stepMinutes).roundToInt().coerceIn(0, values.lastIndex)
    // Two spacer rows before and after the values let the first and last
    // choices reach the same centre position as every other minute.
    val listState = rememberLazyListState(initialFirstVisibleItemIndex = initialIndex)
    val snapFling = rememberSnapFlingBehavior(lazyListState = listState, snapPosition = SnapPosition.Center)
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val selectedIndex by remember {
        derivedStateOf {
            val info = listState.layoutInfo
            val center = info.viewportSize.height / 2
            ((info.visibleItemsInfo.minByOrNull { item ->
                kotlin.math.abs((item.offset + item.size / 2) - center)
            }?.index ?: (initialIndex + 2)) - 2).coerceIn(0, values.lastIndex)
        }
    }

    LaunchedEffect(listState) {
        snapshotFlow { selectedIndex }
            .distinctUntilChanged()
            .collectLatest { index -> minutes = values[index.coerceIn(0, values.lastIndex)] }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
        contentColor = Ink,
        scrimColor = Color(0x552F6387),
        tonalElevation = 0.dp,
        shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp),
        dragHandle = {
            Box(Modifier.padding(top = 11.dp).size(width = 38.dp, height = 4.dp)
                .clip(CircleShape).background(MaterialTheme.colorScheme.outlineVariant))
        }
    ) {
        Column(
            Modifier.fillMaxWidth()
                .background(MaterialTheme.colorScheme.surface)
                .padding(horizontal = 22.dp)
                .padding(bottom = 22.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(15.dp))
            Surface(
                color = MaterialTheme.colorScheme.surfaceVariant,
                shape = RoundedCornerShape(50)
            ) {
                Text("DAILY AIRCOB TIME", Modifier.padding(horizontal = 15.dp, vertical = 7.dp),
                    fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.1.sp,
                    color = OnboardingStyle.Action, fontFamily = AircobFonts.manrope)
            }
            Spacer(Modifier.height(16.dp))
            Text("How much time would\nyou like with me each day?", color = Ink,
                fontSize = 24.sp, lineHeight = 30.sp, fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center, letterSpacing = (-0.55).sp,
                fontFamily = AircobFonts.manrope)
            Spacer(Modifier.height(7.dp))
            Text("Swipe to choose your daily time. Values move in 5-minute steps.",
                color = MutedInk, fontSize = 13.sp, lineHeight = 19.sp,
                textAlign = TextAlign.Center, fontFamily = AircobFonts.dmSans)
            Spacer(Modifier.height(18.dp))

            // Center-snapping vertical wheel: nearby values fade while the chosen
            // value stays anchored in the denim-accented selection rail.
            Box(
                Modifier.fillMaxWidth().height(270.dp),
                contentAlignment = Alignment.Center
            ) {
                Surface(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp)
                        .height(62.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    shape = RoundedCornerShape(16.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, AircobCardOutline)
                ) {}
                LazyColumn(
                    state = listState,
                    flingBehavior = snapFling,
                    modifier = Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    items(values.size + 4) { wheelIndex ->
                        val valueIndex = wheelIndex - 2
                        if (valueIndex in values.indices) {
                            val value = values[valueIndex]
                            val isSelected = valueIndex == selectedIndex
                            val distance = kotlin.math.abs(valueIndex - selectedIndex)
                            val alpha = when (distance) {
                                0 -> 1f
                                1 -> 0.58f
                                2 -> 0.28f
                                else -> 0.12f
                            }
                            Box(
                                Modifier.fillMaxWidth().height(54.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = formatDailyDuration(value),
                                    color = if (isSelected) OnboardingStyle.Action else Ink.copy(alpha = alpha),
                                    fontSize = if (isSelected) 23.sp else 17.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    fontFamily = AircobFonts.spaceGrotesk
                                )
                            }
                        } else {
                            Spacer(Modifier.fillMaxWidth().height(54.dp))
                        }
                    }
                }
            }
            Spacer(Modifier.height(6.dp))
            Text("YOUR DAILY TIME", color = MutedInk, fontSize = 10.sp,
                letterSpacing = 1.4.sp, fontWeight = FontWeight.Bold,
                fontFamily = AircobFonts.manrope)
            Spacer(Modifier.height(5.dp))
            Text(formatDailyDuration(minutes), color = OnboardingStyle.Action,
                fontSize = 30.sp, fontWeight = FontWeight.Bold,
                fontFamily = AircobFonts.spaceGrotesk)
            Spacer(Modifier.height(16.dp))
            Surface(
                onClick = { onConfirm(minutes) },
                modifier = Modifier.fillMaxWidth().height(57.dp),
                shape = RoundedCornerShape(18.dp),
                color = OnboardingStyle.Action, contentColor = Color.White,
                shadowElevation = 7.dp
            ) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("Confirm daily time  →", fontSize = 15.sp, fontWeight = FontWeight.Bold,
                        fontFamily = AircobFonts.manrope)
                }
            }
            Spacer(Modifier.height(5.dp))
        }
    }
}

private fun formatDailyDuration(totalMinutes: Int): String {
    val safe = totalMinutes.coerceIn(15, 1200)
    val hours = safe / 60
    val minutes = safe % 60
    return when {
        hours == 0 -> "$minutes min"
        minutes == 0 -> if (hours == 1) "1 hour" else "$hours hours"
        else -> "$hours hr $minutes min"
    }
}

private data class GoalOption(val id: String, val title: String, val number: String)
private val goalOptions = listOf(
    GoalOption("write_improve_songs", "Write and improve songs", "01"),
    GoalOption("develop_sound_lyrics", "Develop my sound and lyrics", "02"),
    GoalOption("plan_day_routines", "Plan my day and routines", "03"),
    GoalOption("build_discipline", "Stay consistent and build discipline", "04"),
    GoalOption("grow_music_career", "Grow my music career", "05"),
    GoalOption("build_manage_business", "Build and manage my business", "06"),
    GoalOption("learn_new_skills", "Learn new skills", "07"),
    GoalOption("code_build_projects", "Code and build projects", "08"),
    GoalOption("earn_monetise", "Find ways to earn and monetise", "09"),
    GoalOption("organise_ideas_projects", "Organise ideas and projects", "10"),
    GoalOption("research_explain_simply", "Research things and explain them simply", "11"),
    GoalOption("updates_things_follow", "Keep me updated on things I follow", "12")
)
