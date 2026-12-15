package com.koledev.aircob.ui.experience

import com.koledev.aircob.ui.components.AircobBrandMark
import com.koledev.aircob.ui.theme.AircobFonts

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ManageAccounts
import androidx.compose.material.icons.outlined.NewReleases
import androidx.compose.material.icons.outlined.Security
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.ArrowForwardIos
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.MusicNote
import androidx.compose.material.icons.outlined.BusinessCenter
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.LocalFireDepartment
import androidx.compose.material.icons.outlined.GraphicEq
import androidx.compose.material.icons.outlined.Mic
import androidx.compose.material.icons.outlined.Insights
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.Psychology
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.koledev.aircob.data.AircobAppearanceMode
import com.koledev.aircob.data.AircobAppearanceSettings
import com.koledev.aircob.data.AircobRelease
import com.koledev.aircob.data.AircobReleaseCatalog
import com.koledev.aircob.data.AircobPersonalisationStore
import com.koledev.aircob.data.OnboardingProfile
import com.koledev.aircob.data.PreferenceOrigin
import com.koledev.aircob.ui.theme.Ink
import com.koledev.aircob.ui.theme.AircobCardOutline
import com.koledev.aircob.ui.theme.AircobCardSurface
import com.koledev.aircob.ui.theme.MutedInk
import com.koledev.aircob.ui.theme.Paper
import com.koledev.aircob.ui.theme.PurpleAccent
import com.koledev.aircob.ui.theme.aircobHeroBrush
import com.koledev.aircob.ui.theme.aircobSurfaceModifier
import com.koledev.aircob.ui.theme.aircobSurfaceColor
import com.koledev.aircob.ui.theme.aircobSurfaceElevation
import androidx.compose.ui.graphics.Brush

enum class ExperienceSection {
    MENU, PERSONALISATION, AI_CONNECTION, WHATS_NEW, PERMISSIONS, APPEARANCE, ABOUT
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExperienceCentreSheet(
    profile: OnboardingProfile,
    initialSection: ExperienceSection = ExperienceSection.MENU,
    currentVersion: String,
    appearance: AircobAppearanceSettings,
    showWelcomeBack: Boolean,
    onWelcomeBackChange: (Boolean) -> Unit,
    onAppearanceChange: (AircobAppearanceSettings) -> Unit,
    onReleaseViewed: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var section by remember(initialSection) { mutableStateOf(initialSection) }
    var showResetConfirmation by remember { mutableStateOf(false) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        contentColor = MaterialTheme.colorScheme.onSurface,
        scrimColor = Color.Black.copy(alpha = 0.32f),
        tonalElevation = 10.dp,
        dragHandle = {
            Box(
                Modifier.padding(top = 12.dp, bottom = 4.dp)
                    .size(width = 42.dp, height = 4.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f))
            )
        }
    ) {
        Column(
            Modifier.fillMaxWidth()
                .heightIn(max = 780.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 22.dp),
            verticalArrangement = Arrangement.spacedBy(15.dp)
        ) {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                    AircobBrandMark(size = 25.dp)
                    Text(
                        if (section == ExperienceSection.MENU) "AIRCOB / YOUR SPACE" else "EXPERIENCE CENTRE",
                        color = MutedInk,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.2.sp,
                        fontFamily = AircobFonts.manrope
                    )
                }
                Surface(
                    modifier = Modifier.size(40.dp).clip(CircleShape)
                        .clickable(role = Role.Button, onClick = onDismiss)
                        .semantics { contentDescription = "Close Experience Centre" },
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surfaceVariant
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text("×", color = Ink, fontSize = 25.sp, lineHeight = 25.sp,
                            fontFamily = AircobFonts.manrope)
                    }
                }
            }
            when (section) {
                ExperienceSection.MENU -> ExperienceMenu(
                    onSelect = { section = it },
                    currentVersion = currentVersion
                )
                ExperienceSection.PERSONALISATION -> PersonalisationContent(profile, showWelcomeBack, onWelcomeBackChange)
                ExperienceSection.AI_CONNECTION -> AiConnectionContent()
                ExperienceSection.WHATS_NEW -> WhatsNewContent(currentVersion, onReleaseViewed)
                ExperienceSection.PERMISSIONS -> PermissionsContent()
                ExperienceSection.APPEARANCE -> AppearanceContent(
                    settings = appearance,
                    onChange = onAppearanceChange,
                    onReset = { showResetConfirmation = true }
                )
                ExperienceSection.ABOUT -> AboutContent(currentVersion)
            }
            if (section != ExperienceSection.MENU) {
                TextButton(
                    onClick = { section = ExperienceSection.MENU },
                    modifier = Modifier.align(Alignment.Start)
                ) { Text("← Profile & Settings",
                    fontFamily = AircobFonts.dmSans) }
            }
        }
    }

    // Compose gives the most recently composed enabled BackHandler priority.
    // Keep this after ModalBottomSheet so Back returns from a subsection to the
    // Experience Centre menu before the sheet itself is dismissed.
    BackHandler(enabled = section != ExperienceSection.MENU) {
        section = ExperienceSection.MENU
    }

    if (showResetConfirmation) {
        AlertDialog(
            onDismissRequest = { showResetConfirmation = false },
            title = { Text("Reset appearance?",
                fontFamily = AircobFonts.dmSans) },
            text = { Text("This restores Aircob's default appearance only. Your onboarding profile and other app data will stay untouched.",
                fontFamily = AircobFonts.dmSans) },
            confirmButton = {
                TextButton(onClick = {
                    onAppearanceChange(AircobAppearanceSettings.DEFAULT)
                    showResetConfirmation = false
                }) { Text("Reset appearance",
                    fontFamily = AircobFonts.manrope) }
            },
            dismissButton = {
                TextButton(onClick = { showResetConfirmation = false }) { Text("Cancel",
                    fontFamily = AircobFonts.manrope) }
            }
        )
    }
}

@Composable
private fun ExperienceMenu(onSelect: (ExperienceSection) -> Unit, currentVersion: String) {
    Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
        Text("Profile & Settings", fontSize = 25.sp, fontWeight = FontWeight.Bold, color = Ink,
            fontFamily = AircobFonts.manrope)
        Text("Your space, your preferences, your control.", color = MutedInk, fontSize = 14.sp,
            fontFamily = AircobFonts.dmSans)
        ExperienceMenuRow("Personalisation", "Review the preferences you shared with Aircob", Icons.Outlined.ManageAccounts) {
            onSelect(ExperienceSection.PERSONALISATION)
        }
        ExperienceMenuRow("AI Connection", "Connect or disconnect your private HTTPS AI service", Icons.Outlined.AutoAwesome) {
            onSelect(ExperienceSection.AI_CONNECTION)
        }
        ExperienceMenuRow("What's New & Features", "Release notes and the Aircob feature directory", Icons.Outlined.NewReleases, "v$currentVersion") {
            onSelect(ExperienceSection.WHATS_NEW)
        }
        ExperienceMenuRow("Permissions & Privacy", "See what Android access Aircob currently uses", Icons.Outlined.Security) {
            onSelect(ExperienceSection.PERMISSIONS)
        }
        ExperienceMenuRow("Appearance & Themes", "Colours, surfaces and visual effects", Icons.Outlined.Palette) {
            onSelect(ExperienceSection.APPEARANCE)
        }
        ExperienceMenuRow("About Aircob", "App version and product information", Icons.Outlined.Info) {
            onSelect(ExperienceSection.ABOUT)
        }
    }
}

@Composable
private fun AiConnectionContent() {
    val context = LocalContext.current
    val store = remember(context) { AircobPersonalisationStore(context) }
    var endpoint by remember(context) { mutableStateOf(store.loadAiEndpoint()) }
    var saved by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf("") }
    Column(verticalArrangement = Arrangement.spacedBy(11.dp)) {
        Text("AI Connection", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Ink, fontFamily = AircobFonts.manrope)
        Text("Connect a private HTTPS endpoint to enable Aircob's AI-powered assistant, note help and personalised daily discovery. Aircob does not bundle a provider API key in the app.", color = MutedInk, fontSize = 12.sp, lineHeight = 17.sp)
        OutlinedTextField(
            value = endpoint,
            onValueChange = { endpoint = it; saved = false; message = "" },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("HTTPS AI endpoint") },
            placeholder = { Text("https://your-domain.example/aircob/chat") },
            singleLine = true
        )
        Button(
            onClick = {
                val ok = store.saveAiEndpoint(endpoint)
                saved = ok && endpoint.isNotBlank()
                if (ok) {
                    message = if (endpoint.isBlank()) "AI connection removed from this device." else "Endpoint saved. Aircob will use it when you request an AI feature."
                } else {
                    message = "Enter a valid HTTPS URL with a host, or leave the field blank to disconnect."
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) { Text("Save connection") }
        if (message.isNotBlank()) {
            Text(message, color = if (saved || endpoint.isBlank()) Color(0xFF23835E) else MaterialTheme.colorScheme.error, fontSize = 10.sp, lineHeight = 14.sp)
        }
        Surface(shape = RoundedCornerShape(17.dp), color = MaterialTheme.colorScheme.surfaceVariant) {
            Column(Modifier.fillMaxWidth().padding(13.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Text(if (endpoint.isBlank()) "STATUS · NOT CONNECTED" else "STATUS · CONFIGURED (NOT VERIFIED)", color = MaterialTheme.colorScheme.primary, fontSize = 9.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = .7.sp)
                Text("Only the text and profile context needed by a feature are sent when you explicitly use that AI feature. Do not connect an endpoint you do not trust. Saving the URL does not test its availability or verify its privacy practices.", color = MutedInk, fontSize = 9.sp, lineHeight = 14.sp)
            }
        }
    }
}

@Composable
private fun ExperienceMenuRow(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    trailing: String? = null,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth().clickable(role = Role.Button, onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        color = aircobSurfaceColor(MaterialTheme.colorScheme.surfaceVariant),
        shadowElevation = aircobSurfaceElevation(2.dp)
    ) {
        Row(
            Modifier.padding(15.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(13.dp)
        ) {
            Box(
                Modifier.size(42.dp).clip(RoundedCornerShape(14.dp))
                    .background(PurpleAccent.copy(alpha = 0.13f)),
                contentAlignment = Alignment.Center
            ) { Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(22.dp)) }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(title, color = Ink, fontWeight = FontWeight.SemiBold, fontSize = 15.sp,
                    fontFamily = AircobFonts.manrope)
                Text(subtitle, color = MutedInk, fontSize = 12.sp, lineHeight = 17.sp,
                    fontFamily = AircobFonts.dmSans)
            }
            if (trailing != null) Text(trailing, color = MutedInk, fontSize = 10.sp,
                fontFamily = AircobFonts.dmSans)
            Icon(Icons.Outlined.ArrowForwardIos, contentDescription = null, tint = MutedInk, modifier = Modifier.size(15.dp))
        }
    }
}

@Composable
private fun WhatsNewContent(currentVersion: String, onReleaseViewed: (String) -> Unit) {
    val releases = AircobReleaseCatalog.releases
    val latest = releases.firstOrNull()
    var expandedVersion by remember { mutableStateOf(latest?.version) }
    LaunchedEffect(latest?.version) {
        latest?.let { onReleaseViewed(it.version) }
    }

    Column(verticalArrangement = Arrangement.spacedBy(13.dp)) {
        Text("What's New in Aircob ✨", fontSize = 25.sp, fontWeight = FontWeight.Bold, color = Ink,
            fontFamily = AircobFonts.manrope)
        Text("Aircob keeps getting better. Here's what's new.", color = MutedInk, fontSize = 14.sp,
            fontFamily = AircobFonts.dmSans)
        Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
            VersionPill("INSTALLED", currentVersion)
            VersionPill("LATEST RELEASE", latest?.version ?: "Not published")
        }
        if (latest == null) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(23.dp),
                color = aircobSurfaceColor(MaterialTheme.colorScheme.surfaceVariant),
                shadowElevation = aircobSurfaceElevation(2.dp)
            ) {
                Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                    Text("Release notes are on the way.", color = Ink, fontWeight = FontWeight.SemiBold, fontSize = 17.sp,
                        fontFamily = AircobFonts.manrope)
                    Text(
                        "This build reports version $currentVersion. Verified release notes and historical versions have not been supplied yet, so Aircob won't invent update details or show a misleading update announcement.",
                        color = MutedInk, fontSize = 13.sp, lineHeight = 19.sp
                    ,
                        fontFamily = AircobFonts.dmSans)
                    Text("Release date · Not published", color = MutedInk, fontSize = 11.sp,
                        fontFamily = AircobFonts.dmSans)
                }
            }
        } else {
            latest.let { release ->
                ReleaseCard(release, expanded = expandedVersion == release.version, onToggle = {
                    expandedVersion = if (expandedVersion == release.version) null else release.version
                })
            }
        }

        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
        Text("Explore Aircob", fontSize = 20.sp, color = Ink, fontWeight = FontWeight.Bold,
            fontFamily = AircobFonts.manrope)
        Text("A clear look at what's here and what's still being built.", color = MutedInk, fontSize = 13.sp,
            fontFamily = AircobFonts.dmSans)
        FeatureDirectory()
        if (releases.size > 1) {
            Text("Previous versions", fontSize = 18.sp, color = Ink, fontWeight = FontWeight.Bold,
                fontFamily = AircobFonts.manrope)
            releases.drop(1).forEach { release ->
                ReleaseCard(
                    release,
                    expanded = expandedVersion == release.version,
                    onToggle = {
                        expandedVersion = if (expandedVersion == release.version) null else release.version
                    }
                )
            }
        }
    }
}

@Composable
private fun VersionPill(label: String, value: String) {
    Surface(shape = RoundedCornerShape(14.dp), color = PurpleAccent.copy(alpha = 0.10f)) {
        Column(Modifier.padding(horizontal = 12.dp, vertical = 9.dp)) {
            Text(label, color = MutedInk, fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.8.sp,
                fontFamily = AircobFonts.manrope)
            Text(value, color = Ink, fontSize = 13.sp, fontWeight = FontWeight.SemiBold,
                fontFamily = AircobFonts.manrope)
        }
    }
}

@Composable
private fun ReleaseCard(release: AircobRelease, expanded: Boolean, onToggle: () -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth().clickable(role = Role.Button, onClick = onToggle),
        shape = RoundedCornerShape(22.dp),
        color = aircobSurfaceColor(MaterialTheme.colorScheme.surfaceVariant),
        shadowElevation = aircobSurfaceElevation(2.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("VERSION ${release.version.uppercase()} · ${release.name.uppercase()}", color = PurpleAccent, fontSize = 10.sp, fontWeight = FontWeight.Bold,
                fontFamily = AircobFonts.spaceGrotesk)
            Text(release.introduction, color = Ink, fontSize = 14.sp,
                fontFamily = AircobFonts.dmSans)
            Text(release.releaseDate, color = MutedInk, fontSize = 11.sp,
                fontFamily = AircobFonts.spaceGrotesk)
            if (expanded) {
                ReleaseGroup("NEW", release.newFeatures)
                ReleaseGroup("IMPROVED", release.improvements)
                ReleaseGroup("BUG FIXES", release.bugFixes)
            } else {
                Text("Tap to read release notes  ↓", color = PurpleAccent, fontSize = 12.sp,
                    fontFamily = AircobFonts.dmSans)
            }
        }
    }
}

@Composable
private fun ReleaseGroup(title: String, items: List<String>) {
    if (items.isNotEmpty()) {
        Text(title, color = PurpleAccent, fontSize = 10.sp, fontWeight = FontWeight.Bold,
            fontFamily = AircobFonts.manrope)
        items.forEach { Text("•  $it", color = Ink, fontSize = 13.sp, lineHeight = 19.sp,
            fontFamily = AircobFonts.dmSans) }
    }
}

private data class FeatureItem(val title: String, val detail: String, val status: String)
private data class FeatureGroup(val title: String, val icon: androidx.compose.ui.graphics.vector.ImageVector, val items: List<FeatureItem>)

private val featureGroups = listOf(
    FeatureGroup("AI Companion", Icons.Outlined.AutoAwesome, listOf(
        FeatureItem("Personalised companion home", "A home greeting shaped by your saved setup.", "Available"),
        FeatureItem("AI conversations and responses", "Live AI chat is not connected in this build.", "Coming Soon")
    )),
    FeatureGroup("Music & Songwriting", Icons.Outlined.MusicNote, listOf(
        FeatureItem("Songwriting workspace", "A dedicated space for lyrics and drafts.", "Coming Soon"),
        FeatureItem("Music idea development", "Turn rough ideas into structured creative work.", "Coming Soon")
    )),
    FeatureGroup("Music Career & Artist Growth", Icons.Outlined.Insights, listOf(
        FeatureItem("Artist growth planning", "Organise releases, goals and career moves.", "Coming Soon")
    )),
    FeatureGroup("Business & Work", Icons.Outlined.BusinessCenter, listOf(
        FeatureItem("Project workspace", "Keep business and coding work organised.", "Coming Soon")
    )),
    FeatureGroup("Daily Planning", Icons.Outlined.CalendarMonth, listOf(
        FeatureItem("Saved daily rhythm preferences", "Your onboarding preferences are stored locally.", "Available"),
        FeatureItem("Tasks and reminders", "A working schedule and reminder engine is not included yet.", "Coming Soon")
    )),
    FeatureGroup("Daily Grinding & Pressure Push", Icons.Outlined.LocalFireDepartment, listOf(
        FeatureItem("Pressure Push on Home", "An in-app encouragement card is available.", "Available"),
        FeatureItem("Daily Grinding Streak tracker", "No activity records or streak count are stored yet.", "In Development"),
        FeatureItem("Automatic Pressure Push delivery", "No notification schedule is active.", "Coming Soon")
    )),
    FeatureGroup("Voice & Conversations", Icons.Outlined.Mic, listOf(
        FeatureItem("Voice conversations", "Microphone access is not requested in this build.", "Coming Soon")
    )),
    FeatureGroup("Learning & Discovery", Icons.Outlined.School, listOf(
        FeatureItem("Learning and discovery tools", "A guided learning experience is planned.", "Coming Soon")
    )),
    FeatureGroup("Personalisation & Memory", Icons.Outlined.Psychology, listOf(
        FeatureItem("Onboarding personalisation", "Your selected personality, interests, goals and rhythm are used on Home.", "Available"),
        FeatureItem("Edit saved preferences", "Profile editing is not connected yet.", "Coming Soon")
    )),
    FeatureGroup("Privacy & Security", Icons.Outlined.Lock, listOf(
        FeatureItem("Permissions overview", "This centre explains current Android access.", "Available"),
        FeatureItem("Local onboarding profile", "Your onboarding profile is stored in app-private local preferences.", "Available")
    ))
)

@Composable
private fun FeatureDirectory() {
    Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
        featureGroups.forEach { group ->
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = aircobSurfaceColor(MaterialTheme.colorScheme.surfaceVariant),
                shadowElevation = aircobSurfaceElevation(1.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                        Icon(group.icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(21.dp))
                        Text(group.title, color = Ink, fontWeight = FontWeight.Bold, fontSize = 14.sp,
                            fontFamily = AircobFonts.manrope)
                    }
                    group.items.forEach { item ->
                        Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(item.title, color = Ink, fontSize = 13.sp, fontWeight = FontWeight.SemiBold,
                                    fontFamily = AircobFonts.manrope)
                                Text(item.detail, color = MutedInk, fontSize = 11.sp, lineHeight = 16.sp,
                                    fontFamily = AircobFonts.dmSans)
                            }
                            StatusBadge(item.status)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StatusBadge(status: String) {
    val tint = when (status) {
        "Available", "Allowed" -> Color(0xFF23865B)
        "In Development", "Not allowed" -> Color(0xFFB47724)
        "Not Available", "Denied", "Restricted by Android" -> MaterialTheme.colorScheme.error
        else -> PurpleAccent
    }
    Surface(shape = RoundedCornerShape(20.dp), color = tint.copy(alpha = 0.12f)) {
        Text(status, Modifier.padding(horizontal = 8.dp, vertical = 5.dp), color = tint, fontSize = 10.sp, fontWeight = FontWeight.Bold,
            fontFamily = AircobFonts.manrope)
    }
}

private data class PermissionInfo(
    val title: String,
    val icon: String,
    val permission: String?,
    val explanation: String,
    val neededNow: Boolean,
    val sessionConsent: Boolean = false
)

private val permissionItems = listOf(
    PermissionInfo("Microphone", "🎙", android.Manifest.permission.RECORD_AUDIO, "Used for voice conversations or speech input when those features are introduced.", false),
    PermissionInfo("Camera", "▣", android.Manifest.permission.CAMERA, "Used for camera-based interactions or taking a picture when those features are introduced.", false),
    PermissionInfo("Photos & Videos", "▧", null, "Aircob will use Android Photo Picker for user-selected media where supported. Broad media access is not requested.", false),
    PermissionInfo("Notifications", "♧", android.Manifest.permission.POST_NOTIFICATIONS, "Could be used for user-approved check-ins and reminders when notification features are implemented.", false),
    PermissionInfo("Screen Sharing", "▤", null, "Android shows a separate MediaProjection consent prompt each time a screen-sharing session is started.", false, true)
)

@Composable
private fun PermissionsContent() {
    val context = LocalContext.current
    var refreshKey by remember { mutableStateOf(0) }
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Aircob Permissions & Privacy", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Ink,
            fontFamily = AircobFonts.manrope)
        Text("You're in control of what Aircob can access.", color = MutedInk, fontSize = 14.sp,
            fontFamily = AircobFonts.dmSans)
        permissionItems.forEach { item ->
            val status = remember(item.permission, refreshKey) {
                permissionStatus(context, item)
            }
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = aircobSurfaceColor(MaterialTheme.colorScheme.surfaceVariant),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)),
                shadowElevation = aircobSurfaceElevation(1.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(Modifier.padding(15.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Box(Modifier.size(39.dp).clip(RoundedCornerShape(13.dp)).background(PurpleAccent.copy(alpha = .12f)), contentAlignment = Alignment.Center) {
                            Text(item.icon, color = PurpleAccent, fontSize = 19.sp,
                                fontFamily = AircobFonts.manrope)
                        }
                        Column(Modifier.weight(1f)) {
                            Text(item.title, color = Ink, fontWeight = FontWeight.SemiBold, fontSize = 15.sp,
                                fontFamily = AircobFonts.manrope)
                            Text(status, color = MutedInk, fontSize = 11.sp,
                                fontFamily = AircobFonts.dmSans)
                        }
                        StatusBadge(status)
                    }
                    Text(item.explanation, color = MutedInk, fontSize = 12.sp, lineHeight = 18.sp,
                        fontFamily = AircobFonts.dmSans)
                    if (item.sessionConsent) {
                        Text("No permanent permission is stored here.", color = PurpleAccent, fontSize = 11.sp, fontWeight = FontWeight.Medium,
                            fontFamily = AircobFonts.dmSans)
                    } else if (!item.neededNow) {
                        Text("Not needed yet · Aircob does not request this access during onboarding or in the current feature set.", color = MutedInk, fontSize = 11.sp,
                            fontFamily = AircobFonts.dmSans)
                    }
                }
            }
        }

        Text("A little about privacy", color = Ink, fontWeight = FontWeight.Bold, fontSize = 17.sp,
            fontFamily = AircobFonts.manrope)
        Text(
            "Permissions allow Android to provide the specific device capability described above. If access is denied, the related feature may be unavailable. You can review or revoke granted access in Android app settings. Granting a device permission does not, by itself, send a conversation or file to an AI provider; any future feature that processes data externally must explain that behaviour separately.",
            color = MutedInk, fontSize = 12.sp, lineHeight = 19.sp
        ,
            fontFamily = AircobFonts.dmSans)
        TextButton(onClick = { refreshKey += 1 }, modifier = Modifier.fillMaxWidth()) {
            Text("Refresh permission status",
                fontFamily = AircobFonts.manrope)
        }
        OutlinedButton(
            onClick = { openAppSettings(context) },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(15.dp)
        ) { Text("Open Android app settings",
            fontFamily = AircobFonts.manrope) }
    }
}

private fun permissionStatus(context: Context, item: PermissionInfo): String {
    if (item.sessionConsent) return "Consent each session"
    val permission = item.permission ?: return "Not needed yet"
    val requested = try {
        context.packageManager.getPackageInfo(context.packageName, PackageManager.GET_PERMISSIONS)
            .requestedPermissions?.contains(permission) == true
    } catch (_: Exception) {
        false
    }
    if (!requested) return "Not needed yet"
    return if (context.checkSelfPermission(permission) == PackageManager.PERMISSION_GRANTED) {
        "Allowed"
    } else {
        "Not allowed"
    }
}

private fun openAppSettings(context: Context) {
    val intent = Intent(
        Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
        Uri.fromParts("package", context.packageName, null)
    ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    context.startActivity(intent)
}

@Composable
private fun AppearanceContent(
    settings: AircobAppearanceSettings,
    onChange: (AircobAppearanceSettings) -> Unit,
    onReset: () -> Unit
) {
    val dynamicAvailable = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
    val darkAppearanceActive = settings.mode == AircobAppearanceMode.DARK || (settings.mode == AircobAppearanceMode.SYSTEM && isSystemInDarkTheme())
    Column(verticalArrangement = Arrangement.spacedBy(13.dp)) {
        Text("Make Aircob Yours.", fontSize = 25.sp, fontWeight = FontWeight.Bold, color = Ink,
            fontFamily = AircobFonts.manrope)
        Text("Set the mood. Choose how Aircob looks and feels.", color = MutedInk, fontSize = 14.sp,
            fontFamily = AircobFonts.dmSans)
        AppearancePreview(settings)
        Text("Appearance mode", color = Ink, fontSize = 16.sp, fontWeight = FontWeight.Bold,
            fontFamily = AircobFonts.manrope)
        Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
            AircobAppearanceMode.entries.forEach { mode ->
                FilterChip(
                    selected = settings.mode == mode,
                    onClick = { onChange(settings.copy(mode = mode, amoledBlack = if (mode == AircobAppearanceMode.LIGHT) false else settings.amoledBlack)) },
                    label = { Text(mode.label, fontSize = 11.sp,
                        fontFamily = AircobFonts.dmSans) }
                )
            }
        }
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = .5f))
        AppearanceToggle(
            "Material You Dynamic Colours",
            if (dynamicAvailable) "Let Aircob adapt its colours to your device wallpaper." else "Dynamic colour is unavailable on this Android version. Aircob's selected accent is active.",
            settings.dynamicColours && dynamicAvailable,
            enabled = dynamicAvailable
        ) { onChange(settings.copy(dynamicColours = it)) }
        Text(
            if (settings.dynamicColours && dynamicAvailable) "Colour source: Material You, based on your device wallpaper."
            else "Colour source: Aircob Jack Denim.",
            color = MutedInk, fontSize = 11.sp, lineHeight = 16.sp
        ,
            fontFamily = AircobFonts.dmSans)

        Text("Display", color = Ink, fontSize = 16.sp, fontWeight = FontWeight.Bold,
            fontFamily = AircobFonts.manrope)
        AppearanceToggle(
            "AMOLED Black",
            "Use deeper black surfaces for OLED displays and a darker viewing experience.",
            settings.amoledBlack && darkAppearanceActive,
            enabled = darkAppearanceActive
        ) { onChange(settings.copy(amoledBlack = it)) }
        if (!darkAppearanceActive) {
            Text("AMOLED Black is available when Aircob is using a dark appearance.", color = MutedInk, fontSize = 11.sp,
                fontFamily = AircobFonts.dmSans)
            TextButton(onClick = { onChange(settings.copy(mode = AircobAppearanceMode.DARK)) }) {
                Text("Switch to Dark mode to use AMOLED Black",
                    fontFamily = AircobFonts.dmSans)
            }
        }

        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = .5f))
        Text("Theme Effects", color = Ink, fontSize = 18.sp, fontWeight = FontWeight.Bold,
            fontFamily = AircobFonts.manrope)
        AppearanceToggle("Ambient Glow", "A subtle accent glow around selected visual elements.", settings.ambientGlow) {
            onChange(settings.copy(ambientGlow = it))
        }
        AppearanceToggle("Smooth Animations", "Use gentle card-selection and elevation feedback.", settings.smoothAnimations) {
            onChange(settings.copy(smoothAnimations = it))
        }
        AppearanceToggle("Dynamic Gradients", "Add restrained gradients to selected hero surfaces.", settings.dynamicGradients) {
            onChange(settings.copy(dynamicGradients = it))
        }
        AppearanceToggle("Depth & Shadows", "Use soft elevation to separate layered surfaces.", settings.depthShadows) {
            onChange(settings.copy(depthShadows = it))
        }
        OutlinedButton(onClick = onReset, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(15.dp)) {
            Text("Reset to Aircob Default",
                fontFamily = AircobFonts.dmSans)
        }
        Text("Default: Light · Jack Denim · Material You optional · AMOLED off · Smooth Animations on · Depth & Shadows on.", color = MutedInk, fontSize = 10.sp, lineHeight = 15.sp,
            fontFamily = AircobFonts.dmSans)
    }
}

private fun readableContentColor(background: Color): Color {
    val luminance = background.luminance()
    val blackContrast = (luminance + 0.05f) / 0.05f
    val whiteContrast = 1.05f / (luminance + 0.05f)
    return if (blackContrast >= whiteContrast) Color(0xFF17151D) else Color.White
}

@Composable
private fun AppearancePreview(settings: AircobAppearanceSettings) {
    val accent = if (settings.dynamicColours && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        MaterialTheme.colorScheme.primary
    } else Color(settings.accent.hex)
    val shape = RoundedCornerShape(23.dp)
    Column(
        Modifier.fillMaxWidth()
            .then(aircobSurfaceModifier(shape, MaterialTheme.colorScheme.surface, 5.dp))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
            Column(Modifier.weight(1f)) {
                Text("LIVE PREVIEW", color = MutedInk, fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.1.sp,
                    fontFamily = AircobFonts.manrope)
                Text("Hey, good to see you.", color = Ink, fontSize = 17.sp, fontWeight = FontWeight.Bold,
                    fontFamily = AircobFonts.manrope)
            }
            Box(Modifier.size(11.dp).clip(CircleShape).background(accent))
        }
        Box(
            Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp))
                .background(
                    if (settings.dynamicGradients) aircobHeroBrush()
                    else Brush.linearGradient(listOf(accent, accent))
                )
                .padding(13.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                val previewContent = readableContentColor(accent)
                Text("Talk to Aircob", color = previewContent, fontWeight = FontWeight.Bold, fontSize = 16.sp,
                    fontFamily = AircobFonts.manrope)
                Text("Your companion space", color = previewContent.copy(alpha = .85f), fontSize = 11.sp,
                    fontFamily = AircobFonts.dmSans)
            }
        }
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(9.dp)) {
            Box(Modifier.size(30.dp).clip(CircleShape).background(accent.copy(alpha = .15f)), contentAlignment = Alignment.Center) {
                Text("✓", color = accent, fontWeight = FontWeight.Bold,
                    fontFamily = AircobFonts.manrope)
            }
            Text(
                buildString {
                    append(if (settings.mode == AircobAppearanceMode.LIGHT) "Light" else if (settings.mode == AircobAppearanceMode.DARK) "Dark" else "System")
                    val previewDark = settings.mode == AircobAppearanceMode.DARK ||
                        (settings.mode == AircobAppearanceMode.SYSTEM && isSystemInDarkTheme())
                    if (settings.amoledBlack && previewDark) append(" · AMOLED")
                },
                color = MutedInk, fontSize = 11.sp
            ,
                fontFamily = AircobFonts.dmSans)
        }
    }
}

@Composable
private fun AppearanceToggle(
    title: String,
    description: String,
    checked: Boolean,
    enabled: Boolean = true,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        Modifier.fillMaxWidth().padding(vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(title, color = if (enabled) Ink else MutedInk, fontSize = 14.sp, fontWeight = FontWeight.SemiBold,
                fontFamily = AircobFonts.manrope)
            Text(description, color = MutedInk, fontSize = 11.sp, lineHeight = 16.sp,
                fontFamily = AircobFonts.dmSans)
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            enabled = enabled,
            modifier = Modifier.semantics {
                contentDescription = "$title. $description"
            }
        )
    }
}

@Composable
private fun PersonalisationContent(profile: OnboardingProfile, showWelcomeBack: Boolean, onWelcomeBackChange: (Boolean) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("Your Personalisation", fontSize = 24.sp, color = Ink, fontWeight = FontWeight.Bold,
            fontFamily = AircobFonts.manrope)
        Text("Your saved preferences and how Aircob welcomes you back.", color = MutedInk, fontSize = 13.sp,
            fontFamily = AircobFonts.dmSans)
        Surface(shape = RoundedCornerShape(18.dp), color = aircobSurfaceColor(MaterialTheme.colorScheme.surfaceVariant), modifier = Modifier.fillMaxWidth()) {
            Row(Modifier.padding(15.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("Show Welcome Back", color = Ink, fontWeight = FontWeight.SemiBold, fontSize = 14.sp,
                        fontFamily = AircobFonts.manrope)
                    Text("Show your personalised greeting before Home each time you return. Turn this off to go straight to Home.", color = MutedInk, fontSize = 12.sp, lineHeight = 17.sp,
                        fontFamily = AircobFonts.dmSans)
                }
                Switch(checked = showWelcomeBack, onCheckedChange = onWelcomeBackChange)
            }
        }
        ProfileValue("Personality", when (profile.personalityId) {
            "balanced" -> "Balanced"
            "straight_up" -> "Straight-up"
            else -> "Day-one"
        })
        profile.preferredName?.takeIf(String::isNotBlank)?.let { ProfileValue("Preferred name", it) }
        profile.addressStyleId?.let { ProfileValue("Address style", it.replace('_', ' ').replaceFirstChar(Char::uppercase)) }
        ProfileValue("Interests", if (profile.interestsOrigin == PreferenceOrigin.SKIPPED) "Skipped" else "${profile.interests.size} selected")
        ProfileValue("Goals", if (profile.goalsOrigin == PreferenceOrigin.SKIPPED) "Skipped" else "${profile.goals.size} selected")
        ProfileValue(
            "Daily Aircob time",
            profile.dailyChatMinutes?.let { minutes ->
                val hours = minutes / 60
                val remainder = minutes % 60
                when {
                    hours == 0 -> "$minutes min per day"
                    remainder == 0 -> "$hours hr per day"
                    else -> "$hours hr $remainder min per day"
                }
            } ?: "Not set"
        )
        ProfileValue("Daily rhythm", if (profile.dailyRhythmOrigin == PreferenceOrigin.SKIPPED) "Skipped" else "Saved preferences")
    }
}

@Composable
private fun ProfileValue(label: String, value: String) {
    Surface(shape = RoundedCornerShape(15.dp), color = aircobSurfaceColor(MaterialTheme.colorScheme.surfaceVariant), shadowElevation = aircobSurfaceElevation(1.dp), modifier = Modifier.fillMaxWidth()) {
        Row(Modifier.padding(14.dp), horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(label, Modifier.weight(0.42f), color = MutedInk, fontSize = 12.sp,
                fontFamily = AircobFonts.dmSans)
            Text(
                value,
                Modifier.weight(0.58f),
                color = Ink,
                fontWeight = FontWeight.SemiBold,
                fontSize = 12.sp,
                textAlign = TextAlign.End
            ,
                fontFamily = AircobFonts.manrope)
        }
    }
}

@Composable
private fun AboutContent(currentVersion: String) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("About Aircob", fontSize = 24.sp, color = Ink, fontWeight = FontWeight.Bold,
            fontFamily = AircobFonts.manrope)
        Text("Your personal companion, built one phase at a time.", color = MutedInk, fontSize = 13.sp,
            fontFamily = AircobFonts.dmSans)
        ProfileValue("Installed version", currentVersion)
        ProfileValue("Application ID", "com.koledev.aircob")
        Text("Some experiences shown in the feature directory are still being developed. Aircob labels them clearly rather than presenting placeholders as working features.", color = MutedInk, fontSize = 12.sp, lineHeight = 18.sp,
            fontFamily = AircobFonts.dmSans)
    }
}
