package com.koledev.aircob.ui

import androidx.compose.foundation.layout.size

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
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.selection.toggleable
import androidx.compose.ui.semantics.Role
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.selectableGroup
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.koledev.aircob.R
import com.koledev.aircob.data.InterestCatalog
import com.koledev.aircob.data.InterestCategory
import com.koledev.aircob.ui.components.OnboardingProgress
import com.koledev.aircob.ui.theme.AircobFonts

private val AirBlue = Color(0xFF2F6387)
private val AirInk = Color(0xFF244B68)
private val AirLine = Color(0xFFDCE8FA)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun YourInterestsScreen(
    onContinue: (Set<String>) -> Unit,
    onSkipForNow: (Set<String>) -> Unit,
    modifier: Modifier = Modifier,
    onBack: () -> Unit = {},
    initialSelectedIds: Set<String> = InterestCatalog.categories.take(4).mapTo(mutableSetOf()) { it.id },
    onSelectionChanged: (Set<String>) -> Unit = {}
) {
    val initial = remember(initialSelectedIds) { InterestCatalog.normaliseLegacyInterests(initialSelectedIds) }
    val selectedIds = rememberSaveable(
        initial.sorted(),
        saver = listSaver<SnapshotStateList<String>, String>(
            save = { it.toList() }, restore = { restored -> mutableStateListOf<String>().apply { addAll(restored) } }
        )
    ) { mutableStateListOf<String>().apply { addAll(initial) } }

    fun toggle(id: String) {
        if (id in selectedIds) selectedIds.remove(id) else selectedIds.add(id)
        onSelectionChanged(selectedIds.toSet())
    }

    Box(modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color(0xFFF9FCFF), Color.White, Color(0xFFF3F8FF))))) {
        Image(
            painter = painterResource(R.drawable.aircob_interests_overlay),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.FillBounds,
            alpha = 0.92f
        )
        Column(
            Modifier.fillMaxSize().padding(
                top = WindowInsets.statusBars.asPaddingValues().calculateTopPadding() + 10.dp,
                bottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding() + 7.dp
            )
        ) {
            Row(Modifier.fillMaxWidth().padding(horizontal = 22.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween) {
                Surface(onClick = onBack, modifier = Modifier.size(40.dp), shape = CircleShape,
                    color = Color.White.copy(alpha = 0.9f), border = BorderStroke(1.dp, AirLine), shadowElevation = 2.dp) {
                    Box(contentAlignment = Alignment.Center) {
                        Text("‹", color = AirInk, fontSize = 28.sp, lineHeight = 30.sp, fontFamily = AircobFonts.dmSans)
                    }
                }
                Text("AIRCOB  /  PERSONAL", color = Color(0xFF718099), fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold, letterSpacing = 1.15.sp, fontFamily = AircobFonts.manrope)
                Text("01 — 05", color = Color(0xFF718099), fontSize = 10.sp,
                    letterSpacing = 1.sp, fontFamily = AircobFonts.manrope)
            }
            Spacer(Modifier.height(14.dp))
            OnboardingProgress(currentStep = 1, totalSteps = 5, modifier = Modifier.fillMaxWidth().padding(horizontal = 25.dp))
            Spacer(Modifier.height(20.dp))
            Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                Surface(shape = CircleShape, color = Color.White.copy(alpha = 0.88f), border = BorderStroke(1.dp, AirLine), shadowElevation = 3.dp) {
                    Text("Your profile", Modifier.padding(horizontal = 20.dp, vertical = 8.dp), color = AirBlue,
                        fontSize = 12.sp, fontWeight = FontWeight.Bold, fontFamily = AircobFonts.manrope)
                }
            }
            Spacer(Modifier.height(22.dp))
            Text(
                "What topics interest\nyou most?",
                Modifier.fillMaxWidth().padding(horizontal = 24.dp).semantics { heading() },
                textAlign = TextAlign.Center, color = AirInk, fontSize = 28.sp, lineHeight = 34.sp,
                fontWeight = FontWeight.ExtraBold, letterSpacing = (-0.65).sp, fontFamily = AircobFonts.manrope
            )
            Spacer(Modifier.height(8.dp))
            Text(
                "Pick the things you love exploring. Aircob will use them to make your experience feel more like you.",
                Modifier.fillMaxWidth().padding(horizontal = 27.dp), textAlign = TextAlign.Center,
                color = Color(0xFF68758C), fontSize = 13.sp, lineHeight = 19.sp, fontFamily = AircobFonts.dmSans
            )
            Spacer(Modifier.height(18.dp))
            FlowRow(
                modifier = Modifier.weight(1f).fillMaxWidth().semantics { selectableGroup() }
                    .padding(horizontal = 15.dp, vertical = 2.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                InterestCatalog.categories.forEach { category ->
                    InterestPill(category, category.id in selectedIds) { toggle(category.id) }
                }
            }
            Surface(
                modifier = Modifier.fillMaxWidth(), color = Color.White.copy(alpha = 0.94f),
                shadowElevation = 12.dp, shape = RoundedCornerShape(topStart = 25.dp, topEnd = 25.dp),
                border = BorderStroke(1.dp, Color(0xFFEAF1FC))
            ) {
                Column(Modifier.fillMaxWidth().padding(start = 21.dp, end = 21.dp, top = 9.dp, bottom = 8.dp)) {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(if (selectedIds.isEmpty()) "Choose what makes you, you" else "${selectedIds.size} interests picked",
                            color = Color(0xFF6D7B91), fontSize = 12.sp, fontFamily = AircobFonts.dmSans)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (selectedIds.isNotEmpty()) TextButton(onClick = {
                                selectedIds.clear(); onSelectionChanged(emptySet())
                            }) { Text("Clear", color = AirBlue, fontSize = 12.sp, fontFamily = AircobFonts.manrope) }
                            TextButton(onClick = { onSkipForNow(emptySet()) }) {
                                Text("Skip", color = Color(0xFF758198), fontSize = 12.sp, fontFamily = AircobFonts.manrope)
                            }
                        }
                    }
                    Surface(
                        onClick = { onContinue(selectedIds.toSet()) },
                        modifier = Modifier.fillMaxWidth().height(56.dp), enabled = selectedIds.isNotEmpty(),
                        shape = CircleShape, color = AirBlue, contentColor = Color.White,
                        shadowElevation = 5.dp
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text("Continue  →", color = Color.White, fontSize = 15.sp,
                                fontWeight = FontWeight.Bold, fontFamily = AircobFonts.manrope)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun InterestPill(category: InterestCategory, selected: Boolean, onClick: () -> Unit) {
    val bg by animateColorAsState(if (selected) AirBlue else Color.White.copy(alpha = 0.94f), label = "interest-pill-bg")
    val fg by animateColorAsState(if (selected) Color.White else AirInk, label = "interest-pill-fg")
    Surface(
        modifier = Modifier.height(47.dp).toggleable(value = selected, role = Role.Checkbox, onValueChange = { onClick() }), shape = CircleShape,
        color = bg, contentColor = fg,
        border = BorderStroke(1.dp, if (selected) Color(0xFF244F70) else AirLine),
        shadowElevation = if (selected) 4.dp else 2.dp
    ) {
        Row(Modifier.padding(horizontal = 13.dp), verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(7.dp)) {
            Text(category.emoji, fontSize = 17.sp, lineHeight = 20.sp)
            Text(category.title, color = fg, fontSize = 12.sp, fontWeight = FontWeight.SemiBold,
                fontFamily = AircobFonts.manrope, maxLines = 1)
            if (selected) Text("✓", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.ExtraBold)
        }
    }
}
