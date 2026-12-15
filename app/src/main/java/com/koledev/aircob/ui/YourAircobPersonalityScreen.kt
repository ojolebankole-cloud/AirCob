package com.koledev.aircob.ui

import com.koledev.aircob.ui.theme.AircobFonts

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.selectableGroup
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.koledev.aircob.ui.components.OnboardingProgress
import com.koledev.aircob.ui.components.OnboardingBackControl
import com.koledev.aircob.ui.theme.aircobAnimateColorAsState
import com.koledev.aircob.ui.theme.aircobAnimateDpAsState
import com.koledev.aircob.ui.theme.Ink
import com.koledev.aircob.ui.theme.AircobCardOutline
import com.koledev.aircob.ui.theme.MutedInk
import com.koledev.aircob.ui.theme.Paper
import com.koledev.aircob.ui.theme.OnboardingStyle

/** Stable identifiers for the three distinct Aircob conversation styles. */
enum class AircobPersonalityStyle(val id: String) {
    DAY_ONE("day_one"),
    BALANCED("balanced"),
    STRAIGHT_UP("straight_up")
}

/** Stable identifiers for how Aircob should address the user. */
enum class AircobAddressStyle(val id: String) {
    YOU("you"),
    BRO("bro"),
    BESTIE("bestie"),
    USE_MY_NAME("use_my_name"),
    NATURALLY("naturally")
}

/** Immutable, screen-level snapshot. Phase 6 will own final onboarding persistence. */
data class AircobPersonalityPreferences(
    val personalityStyle: AircobPersonalityStyle,
    val preferredName: String?,
    val addressStyle: AircobAddressStyle?
)

private data class PersonalityCardContent(
    val style: AircobPersonalityStyle,
    val title: String,
    val description: String,
    val traits: List<String>,
    val marker: String
)

private val personalityCards = listOf(
    PersonalityCardContent(
        style = AircobPersonalityStyle.DAY_ONE,
        title = "DAY-ONE",
        description = "Playful, familiar, funny and relaxed. A close-friend vibe, with room for serious conversations.",
        traits = listOf(
            "Casual and conversational",
            "Comfortable with jokes and playful teasing",
            "Feels familiar rather than formal",
            "Can switch to serious conversations when needed",
            "Encouraging without sounding like a motivational robot"
        ),
        marker = "✦"
    ),
    PersonalityCardContent(
        style = AircobPersonalityStyle.BALANCED,
        title = "BALANCED",
        description = "Friendly and natural, but more measured. Knows when to joke and when to focus.",
        traits = listOf(
            "Friendly and approachable",
            "Natural conversation",
            "Moderate humour",
            "Clear and thoughtful explanations",
            "Serious when the situation requires it"
        ),
        marker = "◉"
    ),
    PersonalityCardContent(
        style = AircobPersonalityStyle.STRAIGHT_UP,
        title = "STRAIGHT-UP",
        description = "Direct, focused and practical. Less banter, more action.",
        traits = listOf(
            "Direct communication",
            "Minimal unnecessary jokes",
            "Practical advice",
            "Focus on solutions and progress",
            "Honest and clear feedback"
        ),
        marker = "↗"
    )
)

/**
 * Screen 5 of Aircob onboarding. It only collects personality preferences and
 * emits an immutable snapshot; it does not complete onboarding or persist a profile.
 */
@Composable
fun YourAircobPersonalityScreen(
    onCreateMyAircob: (AircobPersonalityPreferences) -> Unit,
    onSkipForNow: (AircobPersonalityPreferences) -> Unit,
    modifier: Modifier = Modifier,
    onBack: () -> Unit = {},
    initialPreferences: AircobPersonalityPreferences = AircobPersonalityPreferences(
        AircobPersonalityStyle.DAY_ONE, null, null
    ),
    onPreferencesChanged: (AircobPersonalityPreferences) -> Unit = {}
) {
    var personalityId by rememberSaveable(initialPreferences.personalityStyle.id) {
        mutableStateOf(initialPreferences.personalityStyle.id)
    }
    var preferredName by rememberSaveable(initialPreferences.preferredName.orEmpty()) {
        mutableStateOf(initialPreferences.preferredName.orEmpty())
    }
    var addressStyleId by rememberSaveable(initialPreferences.addressStyle?.id) {
        mutableStateOf(initialPreferences.addressStyle?.id)
    }

    val focusManager = LocalFocusManager.current
    val selectedPersonality = AircobPersonalityStyle.entries
        .firstOrNull { it.id == personalityId } ?: AircobPersonalityStyle.DAY_ONE
    val selectedAddressStyle = AircobAddressStyle.entries.firstOrNull { it.id == addressStyleId }
    val snapshot = AircobPersonalityPreferences(
        personalityStyle = selectedPersonality,
        preferredName = preferredName.trim().takeIf { it.isNotEmpty() },
        addressStyle = selectedAddressStyle
    )
    androidx.compose.runtime.SideEffect {
        onPreferencesChanged(snapshot.copy())
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Paper)
            .padding(
                top = WindowInsets.statusBars.asPaddingValues().calculateTopPadding() + 10.dp,
                bottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding() + 8.dp
            )
            .imePadding()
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
                    text = "05 — 05",
                    style = MaterialTheme.typography.labelSmall,
                    color = MutedInk,
                    letterSpacing = 1.1.sp
                ,
                    fontFamily = AircobFonts.manrope)
            }

            Spacer(Modifier.height(20.dp))
            OnboardingProgress(
                currentStep = 5,
                totalSteps = 5,
                modifier = Modifier.fillMaxWidth(0.84f).align(Alignment.CenterHorizontally)
            )
            Spacer(Modifier.height(27.dp))

            Text(
                text = "THE FINAL TOUCH",
                modifier = Modifier.padding(horizontal = 5.dp),
                color = OnboardingStyle.Muted,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.8.sp
            ,
                fontFamily = AircobFonts.manrope)
            Spacer(Modifier.height(10.dp))
            Text(
                text = "Let’s make this\nsound like you.",
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 5.dp)
                    .semantics { heading() },
                color = Ink,
                fontSize = 34.sp,
                lineHeight = 39.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = (-1.35).sp
            ,
                fontFamily = AircobFonts.manrope)
            Spacer(Modifier.height(9.dp))
            Text(
                text = "Choose the personality, name and tone that make every conversation feel natural.",
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 5.dp),
                color = MutedInk,
                fontSize = 14.sp,
                lineHeight = 21.sp
            ,
                fontFamily = AircobFonts.dmSans)

            Spacer(Modifier.height(25.dp))
            SectionHeading("01  /  PERSONALITY", "Pick the conversation style that feels right.")
            Spacer(Modifier.height(12.dp))

            Column(modifier = Modifier.semantics { selectableGroup() }) {
                personalityCards.forEachIndexed { index, card ->
                    PersonalityChoiceCard(
                        content = card,
                        selected = selectedPersonality == card.style,
                        suggested = card.style == AircobPersonalityStyle.DAY_ONE,
                        onClick = { personalityId = card.style.id }
                    )
                    if (index != personalityCards.lastIndex) Spacer(Modifier.height(11.dp))
                }
            }

            Spacer(Modifier.height(26.dp))
            SectionHeading("02  /  YOUR NAME", "A name or nickname you feel comfortable with.")
            Spacer(Modifier.height(11.dp))
            OutlinedTextField(
                value = preferredName,
                onValueChange = { preferredName = it },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                textStyle = androidx.compose.ui.text.TextStyle(
                fontFamily = AircobFonts.dmSans,
                    fontSize = 15.sp,
                    lineHeight = 21.sp
                ),
                label = { Text("Your name or nickname (optional)",
                    fontFamily = AircobFonts.dmSans) },
                placeholder = { Text("Type a name or nickname",
                    fontFamily = AircobFonts.dmSans) },
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Words,
                    imeAction = ImeAction.Done
                ),
                keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() }),
                shape = RoundedCornerShape(18.dp),
                supportingText = {
                    Text("You can leave this blank or change it anytime.",
                        fontFamily = AircobFonts.dmSans)
                }
            )

            Spacer(Modifier.height(24.dp))
            SectionHeading("03  /  HOW I ADDRESS YOU", "Choose a style, or let the conversation find its own flow.")
            Spacer(Modifier.height(11.dp))

            Column(modifier = Modifier.semantics { selectableGroup() }) {
                AircobAddressStyle.entries.forEachIndexed { index, option ->
                    AddressStyleOption(
                        style = option,
                        selected = selectedAddressStyle == option,
                        onClick = { addressStyleId = option.id }
                    )
                    if (index != AircobAddressStyle.entries.lastIndex) Spacer(Modifier.height(8.dp))
                }
            }

            if (selectedAddressStyle == AircobAddressStyle.USE_MY_NAME && snapshot.preferredName == null) {
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "Add a name above if you'd like me to use one, or choose a different way to be addressed.",
                    modifier = Modifier.padding(horizontal = 5.dp),
                    color = OnboardingStyle.Muted,
                    fontSize = 12.sp,
                    lineHeight = 18.sp
                ,
                    fontFamily = AircobFonts.dmSans)
            }

            Spacer(Modifier.height(18.dp))
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 25.dp)
        ) {
            Button(
                onClick = { onCreateMyAircob(snapshot.copy()) },
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 56.dp),
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = OnboardingStyle.Action,
                    contentColor = OnboardingStyle.ActionContent
                )
            ) {
                Text(
                    text = "Create my Aircob",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold
                ,
                    fontFamily = AircobFonts.manrope)
                Spacer(Modifier.width(9.dp))
                Text("↗", fontSize = 19.sp,
                    fontFamily = AircobFonts.manrope)
            }
            TextButton(
                onClick = {
                    personalityId = AircobPersonalityStyle.DAY_ONE.id
                    preferredName = ""
                    addressStyleId = null
                    onSkipForNow(
                        AircobPersonalityPreferences(AircobPersonalityStyle.DAY_ONE, null, null)
                    )
                },
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .heightIn(min = 48.dp)
            ) {
                Text(
                    text = "Skip for now",
                    color = MutedInk,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium
                ,
                    fontFamily = AircobFonts.manrope)
            }
        }
    }
}

@Composable
private fun SectionHeading(title: String, description: String) {
    Column(modifier = Modifier.padding(horizontal = 5.dp)) {
        Text(
            text = title,
            color = Ink,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.0.sp
        ,
            fontFamily = AircobFonts.manrope)
        Spacer(Modifier.height(4.dp))
        Text(
            text = description,
            color = MutedInk,
            fontSize = 12.sp,
            lineHeight = 18.sp
        ,
            fontFamily = AircobFonts.dmSans)
    }
}

@Composable
private fun PersonalityChoiceCard(
    content: PersonalityCardContent,
    selected: Boolean,
    suggested: Boolean,
    onClick: () -> Unit
) {
    val containerColor by aircobAnimateColorAsState(
        targetValue = MaterialTheme.colorScheme.surface,
        label = "personality-card-color"
    )
    val borderColor by aircobAnimateColorAsState(
        targetValue = if (selected) OnboardingStyle.Action else Color(0xFFE8E8EC),
        label = "personality-card-border"
    )
    val elevation by aircobAnimateDpAsState(
        targetValue = if (selected) 2.dp else 0.dp,
        label = "personality-card-elevation"
    )

    Surface(
        modifier = Modifier.fillMaxWidth().selectable(
            selected = selected,
            onClick = onClick,
            role = Role.RadioButton,
            interactionSource = remember { MutableInteractionSource() },
            indication = null
        ),
        shape = RoundedCornerShape(22.dp),
        color = containerColor,
        contentColor = Ink,
        border = BorderStroke(if (selected) 1.6.dp else 1.dp, borderColor),
        shadowElevation = elevation
    ) {
        Column(modifier = Modifier.padding(horizontal = 17.dp, vertical = 16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier.size(42.dp).clip(CircleShape)
                        .background(if (selected) OnboardingStyle.Action else MaterialTheme.colorScheme.surfaceVariant),
                    contentAlignment = Alignment.Center
                ) {
                    Text(content.marker, color = if (selected) Color.White else Ink,
                        fontSize = 19.sp, fontWeight = FontWeight.Bold,
                        fontFamily = AircobFonts.manrope)
                }
                Spacer(Modifier.width(13.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(content.title, color = Ink, fontSize = 15.sp,
                        fontWeight = FontWeight.Bold, letterSpacing = 0.55.sp,
                        fontFamily = AircobFonts.manrope)
                    if (suggested) {
                        Spacer(Modifier.height(4.dp))
                        Text("A GOOD PLACE TO START", color = MutedInk, fontSize = 9.sp,
                            fontWeight = FontWeight.Bold, letterSpacing = 1.0.sp,
                            fontFamily = AircobFonts.manrope)
                    }
                }
                SelectionMark(selected = selected)
            }
            Spacer(Modifier.height(12.dp))
            Text(content.description, color = if (selected) Ink else MutedInk,
                fontSize = 13.sp, lineHeight = 19.sp,
                fontWeight = if (selected) FontWeight.Medium else FontWeight.Normal,
                fontFamily = AircobFonts.dmSans)
            // Keep the unselected choices compact; reveal their full personality traits
            // when selected so the screen is easier to scan on a phone.
            if (selected) {
                Spacer(Modifier.height(13.dp))
                content.traits.forEach { trait ->
                    Row(modifier = Modifier.padding(vertical = 2.dp), verticalAlignment = Alignment.Top) {
                        Text("•", color = Ink, fontSize = 13.sp,
                            fontFamily = AircobFonts.dmSans)
                        Spacer(Modifier.width(8.dp))
                        Text(trait, color = MutedInk, fontSize = 11.sp, lineHeight = 16.sp,
            fontFamily = AircobFonts.manrope)
                    }
                }
            }
        }
    }
}

@Composable
private fun AddressStyleOption(
    style: AircobAddressStyle,
    selected: Boolean,
    onClick: () -> Unit
) {
    val label = when (style) {
        AircobAddressStyle.YOU -> "You"
        AircobAddressStyle.BRO -> "Bro"
        AircobAddressStyle.BESTIE -> "Bestie"
        AircobAddressStyle.USE_MY_NAME -> "Use my name"
        AircobAddressStyle.NATURALLY -> "Let it happen naturally"
    }
    val background by aircobAnimateColorAsState(
        targetValue = MaterialTheme.colorScheme.surface,
        label = "address-option-color"
    )
    val border by aircobAnimateColorAsState(
        targetValue = if (selected) OnboardingStyle.Action else Color(0xFFE8E8EC),
        label = "address-option-border"
    )
    Surface(
        modifier = Modifier.fillMaxWidth().heightIn(min = 55.dp).selectable(
            selected = selected, onClick = onClick, role = Role.RadioButton
        ),
        shape = RoundedCornerShape(16.dp), color = background,
        border = BorderStroke(if (selected) 1.4.dp else 1.dp, border)
    ) {
        Row(modifier = Modifier.padding(horizontal = 16.dp, vertical = 13.dp),
            verticalAlignment = Alignment.CenterVertically) {
            Text(label, modifier = Modifier.weight(1f), color = Ink,
                fontSize = 14.sp, fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                fontFamily = AircobFonts.dmSans)
            SelectionMark(selected = selected)
        }
    }
}

@Composable
private fun SelectionMark(selected: Boolean) {
    Box(
        modifier = Modifier
            .size(23.dp)
            .clip(CircleShape)
            .background(if (selected) OnboardingStyle.Action else Color.Transparent)
            .then(
                if (selected) Modifier else Modifier
                    .background(Color.Transparent)
            ),
        contentAlignment = Alignment.Center
    ) {
        if (selected) {
            Text("✓", color = OnboardingStyle.ActionContent, fontSize = 13.sp, fontWeight = FontWeight.Bold,
                fontFamily = AircobFonts.manrope)
        } else {
            Surface(
                modifier = Modifier.size(19.dp),
                shape = CircleShape,
                color = Color.Transparent,
                border = BorderStroke(1.4.dp, MaterialTheme.colorScheme.outline)
            ) {}
        }
    }
}
