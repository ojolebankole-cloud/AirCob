package com.koledev.aircob

import com.koledev.aircob.ui.theme.AircobFonts

import android.os.Bundle
import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.core.view.WindowInsetsControllerCompat
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.isSystemInDarkTheme
import com.koledev.aircob.data.OnboardingProfile
import com.koledev.aircob.data.OnboardingNavigation
import com.koledev.aircob.data.OnboardingProfileStore
import com.koledev.aircob.data.PreferenceOrigin
import com.koledev.aircob.data.AircobExperienceSettings
import com.koledev.aircob.data.AircobExperienceSettingsStore
import com.koledev.aircob.data.AircobReleaseCatalog
import com.koledev.aircob.ui.experience.ExperienceCentreSheet
import com.koledev.aircob.ui.experience.ExperienceSection
import com.koledev.aircob.ui.DailyRhythmPreferences
import com.koledev.aircob.ui.DailyRhythmTime
import com.koledev.aircob.ui.LaterCheckInOption
import com.koledev.aircob.ui.AircobAddressStyle
import com.koledev.aircob.ui.AircobPersonalityPreferences
import com.koledev.aircob.ui.AircobPersonalityStyle
import com.koledev.aircob.ui.MorningGreetingOption
import com.koledev.aircob.ui.PressurePushFrequency
import com.koledev.aircob.ui.MeetAircobScreen
import com.koledev.aircob.ui.AircobProfileScreen
import com.koledev.aircob.ui.AircobActivityStatisticsScreen
import com.koledev.aircob.ui.AircobHomeScreen
import com.koledev.aircob.ui.AircobCommandCentre
import com.koledev.aircob.ui.GlobalNewsCentre
import com.koledev.aircob.ui.ProductivityHub
import com.koledev.aircob.ui.PlanCentre
import com.koledev.aircob.ui.SketchRunnerGame
import com.koledev.aircob.ui.AircobChatScreen
import com.koledev.aircob.ui.WelcomeBackScreen
import com.koledev.aircob.ui.HomeActionNotice
import com.koledev.aircob.ui.YourDailyRhythmScreen
import com.koledev.aircob.ui.YourGoalsScreen
import com.koledev.aircob.ui.YourInterestsScreen
import com.koledev.aircob.ui.YourHobbiesScreen
import com.koledev.aircob.ui.YourAircobPersonalityScreen
import com.koledev.aircob.ui.theme.Ink
import com.koledev.aircob.ui.theme.AircobTheme
import com.koledev.aircob.ui.theme.MutedInk
import com.koledev.aircob.ui.theme.Paper
import kotlinx.coroutines.launch
import kotlinx.coroutines.delay

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AircobApplicationRoot(preferRestoredActivityState = savedInstanceState != null)
        }
    }
}

@Composable
private fun AircobApplicationRoot(preferRestoredActivityState: Boolean) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val settingsStore = remember(context) { AircobExperienceSettingsStore(context) }
    val scope = rememberCoroutineScope()
    var experienceSettings by remember { mutableStateOf(AircobExperienceSettings()) }
    var experienceSettingsLoaded by remember { mutableStateOf(false) }
    var appearanceSaveFailed by remember { mutableStateOf(false) }

    LaunchedEffect(settingsStore) {
        experienceSettings = runCatching { settingsStore.load() }.getOrDefault(AircobExperienceSettings())
        experienceSettingsLoaded = true
    }
    val systemDark = isSystemInDarkTheme()
    val darkAppearance = when (experienceSettings.appearance.mode) {
        com.koledev.aircob.data.AircobAppearanceMode.LIGHT -> false
        com.koledev.aircob.data.AircobAppearanceMode.DARK -> true
        com.koledev.aircob.data.AircobAppearanceMode.SYSTEM -> systemDark
    }
    SideEffect {
        context.findActivity()?.window?.let { window ->
            WindowInsetsControllerCompat(window, window.decorView).apply {
                isAppearanceLightStatusBars = !darkAppearance
                isAppearanceLightNavigationBars = !darkAppearance
            }
        }
    }

    AircobTheme(appearance = experienceSettings.appearance) {
        if (!experienceSettingsLoaded) {
            // Load saved appearance before exposing settings controls or the app UI.
            // This prevents a default-theme flash and avoids editing stale defaults.
            LoadingDestination()
        } else {
            OnboardingHost(
                preferRestoredActivityState = preferRestoredActivityState,
                experienceSettings = experienceSettings,
                experienceSettingsLoaded = experienceSettingsLoaded,
                appearanceSaveFailed = appearanceSaveFailed,
                onDismissAppearanceSaveError = { appearanceSaveFailed = false },
                onAppearanceChange = { updated ->
                    experienceSettings = experienceSettings.copy(appearance = updated.normalised())
                    scope.launch {
                        if (!settingsStore.saveAppearance(updated)) appearanceSaveFailed = true
                    }
                },
                onReleaseViewed = { version ->
                    experienceSettings = experienceSettings.copy(lastViewedReleaseVersion = version)
                    scope.launch { settingsStore.markReleaseViewed(version) }
                },
                onWelcomeBackChange = { enabled ->
                    experienceSettings = experienceSettings.copy(showWelcomeBack = enabled)
                    scope.launch { settingsStore.saveWelcomeBackEnabled(enabled) }
                }
            )
        }
    }
}

@Composable
private fun OnboardingHost(
    preferRestoredActivityState: Boolean,
    experienceSettings: AircobExperienceSettings,
    experienceSettingsLoaded: Boolean,
    appearanceSaveFailed: Boolean,
    onDismissAppearanceSaveError: () -> Unit,
    onAppearanceChange: (com.koledev.aircob.data.AircobAppearanceSettings) -> Unit,
    onReleaseViewed: (String) -> Unit,
    onWelcomeBackChange: (Boolean) -> Unit
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val store = remember(context) { OnboardingProfileStore(context) }
    val scope = rememberCoroutineScope()
    val saveableStateHolder = rememberSaveableStateHolder()

    var profile by rememberSaveable { mutableStateOf(OnboardingProfile()) }
    var currentStep by rememberSaveable { androidx.compose.runtime.mutableIntStateOf(1) }
    var isLoading by rememberSaveable { mutableStateOf(true) }
    var isSaving by rememberSaveable { mutableStateOf(false) }
    var completedDestination by rememberSaveable { mutableStateOf(false) }
    var welcomeBackVisible by rememberSaveable { mutableStateOf(false) }
    var unsupportedSchema by rememberSaveable { mutableStateOf<Int?>(null) }
    var corruptProfile by rememberSaveable { mutableStateOf(false) }
    var hasDraft by rememberSaveable { mutableStateOf(false) }
    var resumeStep by rememberSaveable { mutableIntStateOf(2) }
    var pendingHomeAction by remember { mutableStateOf<String?>(null) }
    var showExperienceCentre by remember { mutableStateOf(false) }
    var showProfileScreen by remember { mutableStateOf(false) }
    var returnToNewsFromProfile by rememberSaveable { mutableStateOf(false) }
    var showChatScreen by rememberSaveable { mutableStateOf(false) }
    var showNewsCentre by rememberSaveable { mutableStateOf(false) }
    var showProductivityHub by rememberSaveable { mutableStateOf(false) }
    var productivityInitialTool by rememberSaveable { mutableStateOf<String?>(null) }
    var showPlanCentre by rememberSaveable { mutableStateOf(false) }
    var showSketchRunner by rememberSaveable { mutableStateOf(false) }
    var showCommandCentre by rememberSaveable { mutableStateOf(false) }
    var showActivityStatistics by remember { mutableStateOf(false) }
    var experienceSection by remember { mutableStateOf(ExperienceSection.MENU) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    val currentVersion = remember(context) {
        runCatching {
            context.packageManager.getPackageInfo(context.packageName, 0).versionName ?: "Unknown"
        }.getOrDefault("Unknown")
    }
    LaunchedEffect(store) {
        isLoading = true
        completedDestination = false
        unsupportedSchema = null
        corruptProfile = false
        hasDraft = false
        when (val result = store.load()) {
            OnboardingProfileStore.ReadResult.Empty -> {
                if (!preferRestoredActivityState) {
                    profile = OnboardingProfile()
                    currentStep = 1
                }
            }
            is OnboardingProfileStore.ReadResult.Draft -> {
                hasDraft = true
                resumeStep = OnboardingNavigation.resumeStep(result.profile)
                if (!preferRestoredActivityState) {
                    profile = result.profile
                    currentStep = 1
                }
            }
            is OnboardingProfileStore.ReadResult.Completed -> {
                profile = result.profile
                completedDestination = true
                welcomeBackVisible = experienceSettings.showWelcomeBack && !preferRestoredActivityState
            }
            OnboardingProfileStore.ReadResult.Corrupt -> {
                corruptProfile = true
                // Do not load defaults into the onboarding flow: that could overwrite
                // the unreadable record without the user explicitly choosing recovery.
            }
            is OnboardingProfileStore.ReadResult.Unsupported -> unsupportedSchema = result.schemaVersion
        }
        isLoading = false
    }

    // Only auto-open a changelog when verified release metadata exists for this build.
    // The current source has no published release entries, so it will not interrupt users.
    LaunchedEffect(completedDestination, welcomeBackVisible, currentVersion, experienceSettingsLoaded, experienceSettings.lastViewedReleaseVersion) {
        val matchingRelease = AircobReleaseCatalog.releases.firstOrNull { it.version == currentVersion }
        if (experienceSettingsLoaded && completedDestination && !welcomeBackVisible && matchingRelease != null &&
            experienceSettings.lastViewedReleaseVersion != matchingRelease.version) {
            delay(650) // Let Home finish its first composition before presenting the release sheet.
            experienceSection = ExperienceSection.WHATS_NEW
            showExperienceCentre = true
            onReleaseViewed(matchingRelease.version)
        }
    }

    // Debounced local draft saving also captures edits made immediately before Back
    // or an unexpected process stop, without writing on every keystroke/toggle.
    LaunchedEffect(profile, currentStep, isLoading, isSaving, completedDestination, unsupportedSchema) {
        if (!isLoading && !isSaving && !completedDestination && unsupportedSchema == null && !corruptProfile && currentStep in 2..6) {
            delay(450)
            val now = System.currentTimeMillis()
            val draft = profile.copy(
                isCompleted = false,
                createdAtMillis = profile.createdAtMillis.takeIf { it > 0L } ?: now,
                updatedAtMillis = now
            ).safeSnapshot()
            val saved = store.saveDraft(draft)
            if (saved) {
                hasDraft = true
                resumeStep = OnboardingNavigation.resumeStep(draft)
            }
        }
    }

    fun updateFromRhythm(value: DailyRhythmPreferences) {
        profile = profile.copy(
            morningGreetingId = value.morningGreeting?.id,
            morningCustomHour = value.morningCustomTime?.hour,
            morningCustomMinute = value.morningCustomTime?.minute,
            laterCheckInId = value.laterCheckIn?.id,
            laterCustomHour = value.laterCheckInCustomTime?.hour,
            laterCustomMinute = value.laterCheckInCustomTime?.minute,
            pressurePushFrequencyId = value.pressurePushFrequency?.id
        )
    }

    fun updateFromPersonality(value: AircobPersonalityPreferences) {
        profile = profile.copy(
            personalityId = value.personalityStyle.id,
            preferredName = value.preferredName?.trim()?.takeIf(String::isNotEmpty),
            addressStyleId = value.addressStyle?.id
        )
    }

    fun saveDraftAndNavigate(next: OnboardingProfile, destinationStep: Int) {
        if (isSaving) return
        val now = System.currentTimeMillis()
        val prepared = next.copy(
            isCompleted = false,
            createdAtMillis = next.createdAtMillis.takeIf { it > 0L } ?: now,
            updatedAtMillis = now
        ).safeSnapshot()
        profile = prepared
        isSaving = true
        scope.launch {
            val saved = store.saveDraft(prepared)
            isSaving = false
            if (saved) {
                hasDraft = true
                resumeStep = OnboardingNavigation.resumeStep(prepared)
                currentStep = destinationStep
                errorMessage = null
            } else {
                errorMessage = "Your choices are still on this screen, but Aircob couldn't save the draft. Please try Continue or Skip again."
            }
        }
    }


    fun completeOnboarding(next: OnboardingProfile) {
        if (isSaving) return
        val now = System.currentTimeMillis()
        val prepared = next.copy(
            isCompleted = true,
            createdAtMillis = next.createdAtMillis.takeIf { it > 0L } ?: now,
            updatedAtMillis = now
        ).safeSnapshot()
        if (!com.koledev.aircob.data.OnboardingProfileValidator.isValidCompleted(prepared)) {
            errorMessage = "Some setup details need attention. Your choices have been kept; please review the screen and try again."
            return
        }
        profile = prepared
        isSaving = true
        scope.launch {
            val saved = store.saveCompleted(prepared)
            isSaving = false
            if (saved) {
                completedDestination = true
                errorMessage = null
            } else {
                profile = prepared.copy(isCompleted = false)
                errorMessage = "Aircob couldn't save your setup. Nothing has been marked complete. Your choices are still here—please try again."
            }
        }
    }

    fun navigateBack() {
        if (isSaving) return
        if (currentStep > OnboardingNavigation.WELCOME_STEP) {
            currentStep = OnboardingNavigation.back(currentStep)
        }
    }

    BackHandler(
        enabled = !isLoading && !completedDestination && unsupportedSchema == null && !corruptProfile && !isSaving && OnboardingNavigation.canGoBack(currentStep)
    ) { navigateBack() }

    Box(modifier = Modifier.fillMaxSize()) {
    when {
        isLoading -> LoadingDestination()
        unsupportedSchema != null -> UnsupportedProfileDestination(unsupportedSchema!!)
        corruptProfile -> CorruptProfileDestination(
            onStartFresh = {
                profile = OnboardingProfile()
                currentStep = 1
                resumeStep = 2
                hasDraft = false
                corruptProfile = false
            }
        )
        completedDestination && welcomeBackVisible -> WelcomeBackScreen(
            name = profile.preferredName,
            onContinue = {
                welcomeBackVisible = false
            }
        )
        completedDestination && showSketchRunner -> SketchRunnerGame(
            onBack = { showSketchRunner = false }
        )
        completedDestination && showCommandCentre -> AircobCommandCentre(
            profile = profile,
            onBack = { showCommandCentre = false },
            onOpenChat = { showCommandCentre = false; showChatScreen = true },
            onOpenNews = { showCommandCentre = false; showNewsCentre = true },
            onOpenProductivity = { showCommandCentre = false; showProductivityHub = true },
            onOpenProfile = { showCommandCentre = false; showProfileScreen = true }
        )
        completedDestination && showPlanCentre -> PlanCentre(
            profile = profile,
            onBack = { showPlanCentre = false }
        )
        completedDestination && showProductivityHub -> saveableStateHolder.SaveableStateProvider("productivity") {
            ProductivityHub(
                startTool = productivityInitialTool,
                onBack = { showProductivityHub = false; productivityInitialTool = null },
                onOpenGame = { showSketchRunner = true }
            )
        }
        completedDestination && showNewsCentre -> saveableStateHolder.SaveableStateProvider("global-news") {
            GlobalNewsCentre(
                onBack = { showNewsCentre = false },
                onOpenProfile = {
                    returnToNewsFromProfile = true
                    showNewsCentre = false
                    showProfileScreen = true
                }
            )
        }
        completedDestination && showChatScreen -> AircobChatScreen(
            profile = profile,
            onBack = { showChatScreen = false }
        )
        completedDestination && showProfileScreen && showActivityStatistics -> AircobActivityStatisticsScreen(
            profile = profile,
            onBack = { showActivityStatistics = false }
        )
        completedDestination && showProfileScreen -> AircobProfileScreen(
            profile = profile,
            onBack = {
                showProfileScreen = false
                if (returnToNewsFromProfile) {
                    returnToNewsFromProfile = false
                    showNewsCentre = true
                }
            },
            onOpenStatistics = { showActivityStatistics = true },
            onOpenSettings = {
                experienceSection = ExperienceSection.MENU
                showExperienceCentre = true
            }
        )
        completedDestination -> saveableStateHolder.SaveableStateProvider("home") {
            AircobHomeScreen(
                profile = profile,
                onUnavailableAction = { pendingHomeAction = it },
                onOpenProfile = { showProfileScreen = true },
                onOpenSettings = {
                    experienceSection = ExperienceSection.MENU
                    showExperienceCentre = true
                },
                onOpenChat = { showChatScreen = true },
                onOpenNews = { showNewsCentre = true },
                onOpenProductivity = { tool ->
                    if (tool == "GAME") showSketchRunner = true
                    else {
                        productivityInitialTool = tool
                        showProductivityHub = true
                    }
                },
                onOpenPlan = { showPlanCentre = true },
                modifier = Modifier
            )
        }
        else -> AnimatedContent(
            targetState = currentStep,
            transitionSpec = {
                if (targetState > initialState) {
                    (slideInHorizontally(tween(340, easing = FastOutSlowInEasing)) { it / 9 } + fadeIn(tween(300))) togetherWith
                        (slideOutHorizontally(tween(260, easing = FastOutSlowInEasing)) { -it / 14 } + fadeOut(tween(220)))
                } else {
                    (slideInHorizontally(tween(340, easing = FastOutSlowInEasing)) { -it / 9 } + fadeIn(tween(300))) togetherWith
                        (slideOutHorizontally(tween(260, easing = FastOutSlowInEasing)) { it / 14 } + fadeOut(tween(220)))
                }
            },
            label = "onboarding-screen-transition"
        ) { route ->
            when (route) {
            1 -> MeetAircobScreen(
                hasExistingProfile = hasDraft,
                onStartSetup = { currentStep = if (hasDraft) resumeStep else 2 },
                onResumeSetup = { currentStep = resumeStep },
                startButtonLabel = if (hasDraft) "Continue setup" else "Let's set it up",
                resumeButtonLabel = "Resume where I left off"
            )
            2 -> YourInterestsScreen(
                onBack = { navigateBack() },
                onContinue = { ids ->
                    saveDraftAndNavigate(
                        profile.copy(
                            interests = ids.toSet(),
                            interestsOrigin = PreferenceOrigin.SELECTED,
                            hobbiesByCategory = profile.hobbiesByCategory.filterKeys { it in ids },
                            hobbiesOrigin = PreferenceOrigin.UNSET
                        ),
                        3
                    )
                },
                onSkipForNow = {
                    saveDraftAndNavigate(
                        profile.copy(
                            interests = emptySet(),
                            interestsOrigin = PreferenceOrigin.SKIPPED,
                            hobbiesByCategory = emptyMap(),
                            hobbiesOrigin = PreferenceOrigin.SKIPPED
                        ),
                        4
                    )
                },
                initialSelectedIds = profile.interests,
                onSelectionChanged = { ids ->
                    val selected = ids.toSet()
                    profile = profile.copy(
                        interests = selected,
                        hobbiesByCategory = profile.hobbiesByCategory.filterKeys { it in selected },
                        hobbiesOrigin = PreferenceOrigin.UNSET
                    )
                }
            )
            3 -> YourHobbiesScreen(
                selectedCategoryIds = profile.interests,
                initialSelections = profile.hobbiesByCategory,
                onSelectionChanged = { selections ->
                    profile = profile.copy(hobbiesByCategory = selections)
                },
                onBack = { navigateBack() },
                onContinue = { selections ->
                    val selectedHobbies = selections.filterValues { it.isNotEmpty() }
                    saveDraftAndNavigate(
                        profile.copy(
                            hobbiesByCategory = selectedHobbies,
                            hobbiesOrigin = if (selectedHobbies.isEmpty()) PreferenceOrigin.SKIPPED else PreferenceOrigin.SELECTED
                        ),
                        4
                    )
                }
            )
            4 -> YourGoalsScreen(
                onBack = { navigateBack() },
                onContinue = { ids, minutes ->
                    saveDraftAndNavigate(
                        profile.copy(goals = ids.toSet(), goalsOrigin = PreferenceOrigin.SELECTED,
                            dailyChatMinutes = minutes),
                        OnboardingNavigation.forward(currentStep)
                    )
                },
                onSkipForNow = {
                    saveDraftAndNavigate(profile.copy(goals = emptySet(), goalsOrigin = PreferenceOrigin.SKIPPED, dailyChatMinutes = null), OnboardingNavigation.forward(currentStep))
                },
                initialSelectedIds = profile.goals,
                initialDailyChatMinutes = profile.dailyChatMinutes,
                onSelectionChanged = { ids -> profile = profile.copy(goals = ids.toSet()) }
            )
            5 -> YourDailyRhythmScreen(
                onBack = { navigateBack() },
                onContinue = { value ->
                    saveDraftAndNavigate(
                        profile.withRhythm(value).copy(dailyRhythmOrigin = PreferenceOrigin.SELECTED),
                        OnboardingNavigation.forward(currentStep)
                    )
                },
                onSkipForNow = {
                    saveDraftAndNavigate(
                        profile.copy(
                            morningGreetingId = null, morningCustomHour = null, morningCustomMinute = null,
                            laterCheckInId = null, laterCustomHour = null, laterCustomMinute = null,
                            pressurePushFrequencyId = null, dailyRhythmOrigin = PreferenceOrigin.SKIPPED
                        ), OnboardingNavigation.forward(currentStep)
                    )
                },
                initialPreferences = profile.toDailyRhythmPreferences(),
                onPreferencesChanged = { updateFromRhythm(it) }
            )
            6 -> YourAircobPersonalityScreen(
                onBack = { navigateBack() },
                onCreateMyAircob = { value ->
                    updateFromPersonality(value)
                    completeOnboarding(
                        profile.copy(
                            personalityId = value.personalityStyle.id,
                            personalityOrigin = PreferenceOrigin.SELECTED,
                            preferredName = value.preferredName?.trim()?.takeIf(String::isNotEmpty),
                            addressStyleId = value.addressStyle?.id
                        )
                    )
                },
                onSkipForNow = {
                    // Skipping personality uses the documented DAY-ONE fallback only;
                    // no name or address style is invented.
                    completeOnboarding(
                        profile.copy(
                            personalityId = AircobPersonalityStyle.DAY_ONE.id,
                            personalityOrigin = PreferenceOrigin.DEFAULTED,
                            preferredName = null,
                            addressStyleId = null
                        )
                    )
                },
                initialPreferences = profile.toPersonalityPreferences(),
                onPreferencesChanged = { updateFromPersonality(it) }
            )
            else -> MeetAircobScreen(false, { currentStep = 2 }, { currentStep = 1 })
            }
        }
    }

    }

    if (pendingHomeAction != null) {
        HomeActionNotice(action = pendingHomeAction!!, onDismiss = { pendingHomeAction = null })
    }
    if (showExperienceCentre) {
        ExperienceCentreSheet(
            profile = profile,
            initialSection = experienceSection,
            currentVersion = currentVersion,
            appearance = experienceSettings.appearance,
            showWelcomeBack = experienceSettings.showWelcomeBack,
            onWelcomeBackChange = onWelcomeBackChange,
            onAppearanceChange = onAppearanceChange,
            onReleaseViewed = onReleaseViewed,
            onDismiss = { showExperienceCentre = false }
        )
    }

    if (appearanceSaveFailed) {
        AlertDialog(
            onDismissRequest = onDismissAppearanceSaveError,
            title = { Text("Appearance wasn't saved",
            fontFamily = AircobFonts.manrope) },
            text = { Text("Your changes are active for now, but Aircob couldn't save them on this device. Please try changing the setting again.",
                fontFamily = AircobFonts.dmSans) },
            confirmButton = {
                TextButton(onClick = onDismissAppearanceSaveError) { Text("Got it",
                    fontFamily = AircobFonts.manrope) }
            }
        )
    }

    if (errorMessage != null) {
        AlertDialog(
            onDismissRequest = { errorMessage = null },
            title = { Text("A quick heads-up",
            fontFamily = AircobFonts.manrope) },
            text = { Text(errorMessage!!,
                fontFamily = AircobFonts.dmSans) },
            confirmButton = {
                TextButton(onClick = { errorMessage = null }) { Text("Got it",
                    fontFamily = AircobFonts.manrope) }
            }
        )
    }
}

private fun OnboardingProfile.withRhythm(value: DailyRhythmPreferences): OnboardingProfile = copy(
    morningGreetingId = value.morningGreeting?.id,
    morningCustomHour = value.morningCustomTime?.hour,
    morningCustomMinute = value.morningCustomTime?.minute,
    laterCheckInId = value.laterCheckIn?.id,
    laterCustomHour = value.laterCheckInCustomTime?.hour,
    laterCustomMinute = value.laterCheckInCustomTime?.minute,
    pressurePushFrequencyId = value.pressurePushFrequency?.id
)

private fun OnboardingProfile.toDailyRhythmPreferences() = DailyRhythmPreferences(
    morningGreeting = MorningGreetingOption.entries.firstOrNull { it.id == morningGreetingId },
    morningCustomTime = if (morningCustomHour != null && morningCustomMinute != null)
        DailyRhythmTime(morningCustomHour, morningCustomMinute) else null,
    laterCheckIn = LaterCheckInOption.entries.firstOrNull { it.id == laterCheckInId },
    laterCheckInCustomTime = if (laterCustomHour != null && laterCustomMinute != null)
        DailyRhythmTime(laterCustomHour, laterCustomMinute) else null,
    pressurePushFrequency = PressurePushFrequency.entries.firstOrNull { it.id == pressurePushFrequencyId }
)

private fun OnboardingProfile.toPersonalityPreferences() = AircobPersonalityPreferences(
    personalityStyle = AircobPersonalityStyle.entries.firstOrNull { it.id == personalityId }
        ?: AircobPersonalityStyle.DAY_ONE,
    preferredName = preferredName,
    addressStyle = AircobAddressStyle.entries.firstOrNull { it.id == addressStyleId }
)

@Composable
private fun LoadingDestination() {
    Box(
        modifier = Modifier.fillMaxSize().background(Paper),
        contentAlignment = Alignment.Center
    ) { CircularProgressIndicator(color = Ink) }
}

@Composable
private fun CorruptProfileDestination(onStartFresh: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().background(Paper).padding(28.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Your saved setup needs attention", style = MaterialTheme.typography.headlineSmall, color = Ink,
            fontFamily = AircobFonts.manrope)
        Text(
            "Aircob couldn't read this saved profile. It has not been changed or deleted. You can keep this version of the app and wait for a recovery option, or explicitly start a fresh setup. Starting fresh will replace the unreadable profile when new progress is saved.",
            modifier = Modifier.padding(top = 12.dp), color = MutedInk
        ,
            fontFamily = AircobFonts.dmSans)
        TextButton(onClick = onStartFresh, modifier = Modifier.padding(top = 12.dp)) {
            Text("Start a fresh setup",
            fontFamily = AircobFonts.manrope)
        }
    }
}

@Composable
private fun UnsupportedProfileDestination(version: Int) {
    Column(
        modifier = Modifier.fillMaxSize().background(Paper).padding(28.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Saved Aircob setup needs a newer app", style = MaterialTheme.typography.headlineSmall, color = Ink,
            fontFamily = AircobFonts.manrope)
        Text(
            "This setup uses profile version $version. Your saved data has been kept unchanged. Update Aircob to open it safely.",
            modifier = Modifier.padding(top = 12.dp),
            color = MutedInk
        ,
            fontFamily = AircobFonts.dmSans)
    }
}
