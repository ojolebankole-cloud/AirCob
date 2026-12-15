package com.koledev.aircob.ui

import androidx.compose.ui.draw.clip

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.selectableGroup
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.koledev.aircob.R
import com.koledev.aircob.data.InterestCatalog
import com.koledev.aircob.data.InterestHobby
import com.koledev.aircob.ui.components.OnboardingProgress
import com.koledev.aircob.ui.theme.AircobFonts

private val BubbleBlue = Color(0xFF2F6387)
private val BubbleInk = Color(0xFF244B68)
private val BubbleMuted = Color(0xFF718099)
private val BubbleLine = Color(0xFFDCE8FA)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun YourHobbiesScreen(
    selectedCategoryIds: Set<String>,
    initialSelections: Map<String, Set<String>>,
    onSelectionChanged: (Map<String, Set<String>>) -> Unit,
    onBack: () -> Unit,
    onContinue: (Map<String, Set<String>>) -> Unit,
    modifier: Modifier = Modifier
) {
    val categories = remember(selectedCategoryIds) {
        InterestCatalog.categories.filter { it.id in InterestCatalog.normaliseLegacyInterests(selectedCategoryIds) }
    }
    val selections = remember(selectedCategoryIds.sorted().joinToString("|"), initialSelections.toSortedMap().toString()) {
        mutableStateMapOf<String, Set<String>>().apply {
            categories.forEach { category -> put(category.id, initialSelections[category.id].orEmpty()) }
        }
    }
    val selectedCount = selections.values.sumOf { it.size }

    Box(modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color(0xFFF5F9FF), Color.White, Color(0xFFF0F6FF))))) {
        Image(
            painter = painterResource(R.drawable.aircob_hobbies_overlay), contentDescription = null,
            modifier = Modifier.fillMaxSize(), contentScale = ContentScale.FillBounds, alpha = 0.92f
        )
        Column(Modifier.fillMaxSize().padding(
            top = WindowInsets.statusBars.asPaddingValues().calculateTopPadding() + 10.dp,
            bottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding() + 4.dp
        )) {
            Row(
                Modifier.fillMaxWidth().padding(start = 18.dp, end = 18.dp, top = 4.dp),
                verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Surface(onClick = onBack, modifier = Modifier.size(40.dp), shape = CircleShape,
                    color = Color.White.copy(alpha = 0.9f), border = BorderStroke(1.dp, BubbleLine), shadowElevation = 2.dp) {
                    Box(contentAlignment = Alignment.Center) {
                        Text("‹", color = BubbleInk, fontSize = 28.sp, lineHeight = 30.sp, fontFamily = AircobFonts.dmSans)
                    }
                }
                Text("AIRCOB  /  PERSONAL", color = BubbleMuted, fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold, letterSpacing = 1.15.sp, fontFamily = AircobFonts.manrope)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("02 — 05", color = BubbleMuted, fontSize = 10.sp,
                        letterSpacing = 1.sp, fontFamily = AircobFonts.manrope)
                    TextButton(onClick = { onContinue(emptyMap()) }) {
                        Text("Skip", color = BubbleBlue, fontSize = 12.sp, fontWeight = FontWeight.Bold, fontFamily = AircobFonts.manrope)
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
            OnboardingProgress(currentStep = 2, totalSteps = 5, modifier = Modifier.fillMaxWidth().padding(horizontal = 25.dp))
            Spacer(Modifier.height(12.dp))
            Text(
                "What do you love\ndoing?",
                modifier = Modifier.fillMaxWidth().padding(horizontal = 23.dp).semantics { heading() },
                color = BubbleInk, fontSize = 31.sp, lineHeight = 36.sp, letterSpacing = (-0.75).sp,
                fontWeight = FontWeight.ExtraBold, fontFamily = AircobFonts.manrope
            )
            Spacer(Modifier.height(7.dp))
            Text(
                "Choose the hobbies that make you smile. Pick as many as you like — you can change them anytime.",
                modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp),
                color = BubbleMuted, fontSize = 13.sp, lineHeight = 19.sp, fontFamily = AircobFonts.dmSans
            )
            Spacer(Modifier.height(12.dp))

            if (categories.isEmpty()) {
                Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                    Text("Go back and choose a topic first.", color = BubbleMuted, fontFamily = AircobFonts.dmSans)
                }
            } else {
                Column(
                    modifier = Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState())
                        .semantics { selectableGroup() }.padding(horizontal = 7.dp)
                ) {
                    categories.forEach { category ->
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(start = 13.dp, end = 13.dp, top = 10.dp, bottom = 5.dp),
                            verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(7.dp)
                        ) {
                            Text(category.emoji, fontSize = 15.sp)
                            Text(category.title.uppercase(), color = Color(0xFF74839A), fontSize = 10.sp,
                                letterSpacing = 1.15.sp, fontWeight = FontWeight.ExtraBold, fontFamily = AircobFonts.manrope)
                            Box(Modifier.weight(1f).height(1.dp).background(Color(0xFFDCE8F7)))
                        }
                        FlowRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(1.dp, Alignment.CenterHorizontally),
                            verticalArrangement = Arrangement.spacedBy(0.dp)
                        ) {
                            category.hobbies.forEach { hobby ->
                                HobbyBubble(hobby, hobby.id in selections[category.id].orEmpty()) {
                                    val updated = selections[category.id].orEmpty().toMutableSet().apply {
                                        if (hobby.id in this) remove(hobby.id) else add(hobby.id)
                                    }
                                    selections[category.id] = updated
                                    onSelectionChanged(selections.filterValues { it.isNotEmpty() }.toMap())
                                }
                            }
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                }
            }

            Surface(
                modifier = Modifier.fillMaxWidth(), color = Color.White.copy(alpha = 0.94f),
                shape = androidx.compose.foundation.shape.RoundedCornerShape(topStart = 23.dp, topEnd = 23.dp),
                shadowElevation = 10.dp, border = BorderStroke(1.dp, Color(0xFFEAF1FC))
            ) {
                Column(Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 8.dp)) {
                    Text(
                        "$selectedCount hobbies selected  ·  tap any bubble to add or remove",
                        modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                        color = BubbleMuted, fontSize = 11.sp, textAlign = TextAlign.Center, fontFamily = AircobFonts.dmSans
                    )
                    Surface(
                        onClick = { onContinue(selections.filterValues { it.isNotEmpty() }.toMap()) },
                        modifier = Modifier.fillMaxWidth().height(52.dp),
                        shape = CircleShape, color = BubbleBlue, contentColor = Color.White, shadowElevation = 4.dp
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text("Continue  →", color = Color.White, fontSize = 14.sp,
                                fontWeight = FontWeight.Bold, fontFamily = AircobFonts.manrope)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HobbyBubble(hobby: InterestHobby, selected: Boolean, onClick: () -> Unit) {
    val background by animateColorAsState(if (selected) BubbleBlue else Color.White.copy(alpha = 0.95f), label = "hobby-bubble-bg")
    val foreground by animateColorAsState(if (selected) Color.White else BubbleInk, label = "hobby-bubble-fg")
    val diameter = hobby.sizeDp.coerceIn(91, 112).dp
    Box(Modifier.size(diameter + 7.dp), contentAlignment = Alignment.Center) {
        Surface(
            modifier = Modifier.size(diameter).toggleable(value = selected, role = Role.Checkbox, onValueChange = { onClick() })
                .semantics { contentDescription = "${hobby.title}, ${if (selected) "selected" else "not selected"}" },
            shape = CircleShape, color = background, contentColor = foreground,
            border = BorderStroke(1.dp, if (selected) Color(0xFF244F70) else BubbleLine),
            shadowElevation = if (selected) 5.dp else 3.dp
        ) {
            Column(
                Modifier.fillMaxSize().padding(horizontal = 7.dp, vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center
            ) {
                Text(hobby.icon, fontSize = 24.sp, lineHeight = 28.sp)
                Spacer(Modifier.height(4.dp))
                Text(hobby.title, color = foreground, fontSize = 11.sp, lineHeight = 13.sp,
                    fontWeight = FontWeight.Bold, textAlign = TextAlign.Center, maxLines = 2,
                    overflow = TextOverflow.Ellipsis, fontFamily = AircobFonts.manrope)
                if (selected) Text("✓", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.ExtraBold)
            }
        }
    }
}
