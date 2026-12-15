package com.koledev.aircob.ui

import android.content.Intent
import android.graphics.BitmapFactory
import android.net.Uri
import android.speech.RecognizerIntent
import android.speech.tts.TextToSpeech
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.koledev.aircob.data.AircobAiGateway
import com.koledev.aircob.data.AircobHomeLayout
import com.koledev.aircob.data.AircobPersonalisationStore
import com.koledev.aircob.data.DiscoveryArticle
import com.koledev.aircob.data.DiscoveryRepository
import com.koledev.aircob.data.MusicDiscoveryRepository
import com.koledev.aircob.data.MusicDiscoveryTrack
import com.koledev.aircob.data.OnboardingProfile
import com.koledev.aircob.ui.components.AircobOrb
import com.koledev.aircob.ui.components.AircobOrbState
import com.koledev.aircob.ui.theme.AircobFonts
import com.koledev.aircob.ui.theme.Ink
import com.koledev.aircob.ui.theme.MutedInk
import com.koledev.aircob.ui.theme.Paper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Locale
import java.net.URL

private enum class CommandSection(val label: String, val icon: androidx.compose.ui.graphics.vector.ImageVector) {
    DASHBOARD("Dashboard", Icons.Outlined.Dashboard),
    VOICE("Voice assistant", Icons.Outlined.Mic),
    MUSIC("Music discovery", Icons.Outlined.MusicNote),
    HAPPENING("What's happening", Icons.Outlined.Public),
    SEARCH("Quick search", Icons.Outlined.Search),
    RANDOM("Random discovery", Icons.Outlined.Shuffle),
    PERSONALISE("Personalisation studio", Icons.Outlined.Tune),
    AI("Advanced AI", Icons.Outlined.AutoAwesome)
}

@Composable
fun AircobCommandCentre(
    profile: OnboardingProfile,
    onBack: () -> Unit,
    onOpenChat: () -> Unit,
    onOpenNews: () -> Unit,
    onOpenProductivity: () -> Unit,
    onOpenProfile: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val personalisation = remember(context) { AircobPersonalisationStore(context) }
    val discovery = remember(context) { DiscoveryRepository(context) }
    var section by remember { mutableStateOf<CommandSection?>(null) }
    var query by remember { mutableStateOf("") }
    var resultText by remember { mutableStateOf("") }
    var aiReply by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var articles by remember { mutableStateOf<List<DiscoveryArticle>>(emptyList()) }
    var tracks by remember { mutableStateOf<List<MusicDiscoveryTrack>>(emptyList()) }
    var randomArticle by remember { mutableStateOf<DiscoveryArticle?>(null) }
    var randomTrack by remember { mutableStateOf<MusicDiscoveryTrack?>(null) }
    var wikiTitles by remember { mutableStateOf<List<Pair<String, String>>>(emptyList()) }
    var layout by remember { mutableStateOf(personalisation.loadHomeLayout()) }
    var aiEndpoint by remember { mutableStateOf(personalisation.loadAiEndpoint()) }
    var aiEndpointSaved by remember { mutableStateOf(false) }
    var speaking by remember { mutableStateOf(false) }
    val tts = remember(context) { TextToSpeech(context) { status -> if (status == TextToSpeech.SUCCESS) { speaking = true } } }
    LaunchedEffect(tts, speaking) { if (speaking) tts.setLanguage(Locale.getDefault()) }
    DisposableEffect(tts) { onDispose { tts.stop(); tts.shutdown() } }

    fun speak(text: String) {
        if (speaking) tts.speak(text.take(1200), TextToSpeech.QUEUE_FLUSH, android.os.Bundle(), "aircob-voice-reply")
    }

    fun runQuickSearch(term: String) {
        val clean = term.trim()
        if (clean.length < 2) { error = "Enter at least two characters to search."; return }
        query = clean
        busy = true; error = null; resultText = "Searching Aircob's discovery sources…"; wikiTitles = emptyList()
        scope.launch {
            try {
                val fresh = withContext(Dispatchers.IO) { discovery.refresh() }
                articles = fresh
                val local = fresh.filter { (it.title + " " + it.summary + " " + it.source).contains(clean, true) }.take(6)
                val wiki = runCatching { discovery.searchWikipedia(clean) }.getOrDefault(emptyList())
                wikiTitles = wiki.map { it.title to it.url }
                resultText = if (local.isEmpty() && wiki.isEmpty()) "No matches found in the available news and Wikipedia sources. Try a broader phrase." else "Found ${local.size} news matches and ${wiki.size} reference matches."
                if (local.isEmpty() && wiki.isEmpty()) error = "No results for ‘$clean’."
            } catch (t: Throwable) { error = t.message ?: "Search could not be completed." }
            finally { busy = false }
        }
    }

    fun loadMusic(term: String) {
        busy = true; error = null; section = CommandSection.MUSIC
        scope.launch {
            try { tracks = MusicDiscoveryRepository.search(term) }
            catch (t: Throwable) { error = t.message ?: "Music discovery is unavailable right now." }
            finally { busy = false }
        }
    }

    fun loadHappening() {
        section = CommandSection.HAPPENING; busy = true; error = null
        scope.launch {
            try { articles = withContext(Dispatchers.IO) { discovery.refresh(force = true) } }
            catch (t: Throwable) { error = t.message ?: "The news feed could not be refreshed." }
            finally { busy = false }
        }
    }

    fun askAircob(prompt: String) {
        if (prompt.isBlank()) return
        busy = true; error = null; aiReply = "Aircob is thinking…"
        val contextSummary = buildString {
            append("Preferred name: ").append(profile.preferredName ?: "not supplied").append(". ")
            append("Interests: ").append(profile.interests.joinToString()).append(". ")
            append("Goals: ").append(profile.goals.joinToString()).append(". ")
            append("Personality preference: ").append(profile.personalityId ?: "default").append('.')
        }
        scope.launch {
            try {
                val reply = AircobAiGateway.ask(personalisation.loadAiEndpoint(), prompt, contextSummary)
                aiReply = reply
                speak(reply)
            } catch (t: Throwable) {
                aiReply = ""
                error = t.message ?: "Aircob could not reach the AI service."
            } finally { busy = false }
        }
    }

    val voiceLauncher = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        val spoken = result.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)?.firstOrNull().orEmpty()
        if (spoken.isNotBlank()) {
            query = spoken
            val command = spoken.lowercase(Locale.ROOT)
            when {
                "productivity" in command || "tools" in command -> onOpenProductivity()
                "news" in command || "happening" in command -> loadHappening()
                "profile" in command -> onOpenProfile()
                "dashboard" in command || "command centre" in command -> { section = CommandSection.DASHBOARD }
                "music" in command || "song" in command -> loadMusic(spoken)
                "search" in command || "find" in command -> runQuickSearch(spoken.replace(Regex("(?i)^(search|find)\\s+"), ""))
                else -> { section = CommandSection.VOICE; askAircob(spoken) }
            }
        } else error = "I didn't catch that. Try speaking again."
    }

    BackHandler { if (section != null) section = null else onBack() }

    Column(Modifier.fillMaxSize().background(Paper).statusBarsPadding()) {
        Row(Modifier.fillMaxWidth().padding(start = 10.dp, end = 18.dp, top = 9.dp, bottom = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = { if (section != null) section = null else onBack() }) { Icon(Icons.Outlined.ArrowBack, "Back", tint = Ink) }
            Column(Modifier.weight(1f)) {
                Text("Aircob Command Centre", color = Ink, fontSize = 19.sp, fontWeight = FontWeight.ExtraBold, fontFamily = AircobFonts.manrope)
                Text("Your personal digital control room", color = MutedInk, fontSize = 10.sp)
            }
            Surface(shape = CircleShape, color = MaterialTheme.colorScheme.primary.copy(alpha = .12f), modifier = Modifier.size(38.dp).clickable { section = CommandSection.PERSONALISE }) {
                Box(contentAlignment = Alignment.Center) { Icon(Icons.Outlined.Tune, null, tint = MaterialTheme.colorScheme.primary) }
            }
        }
        if (section == null || section == CommandSection.DASHBOARD) {
            DashboardContent(
                profile = profile,
                query = query,
                onQuery = { query = it },
                onSearch = { runQuickSearch(query) },
                onVoice = {
                    val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                        putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                        putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault().toLanguageTag())
                        putExtra(RecognizerIntent.EXTRA_PROMPT, "Speak to Aircob")
                    }
                    runCatching { voiceLauncher.launch(intent) }.onFailure { error = "Speech recognition is not available on this device." }
                },
                onSection = { section = it },
                onMusic = { loadMusic(recommendedMusicQuery(profile)) },
                onHappening = { loadHappening() },
                onOpenChat = onOpenChat,
                onOpenNews = onOpenNews,
                onOpenProductivity = onOpenProductivity,
                onOpenProfile = onOpenProfile
            )
        } else {
            Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 18.dp, vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                    Icon(section!!.icon, null, tint = MaterialTheme.colorScheme.primary)
                    Text(section!!.label, color = Ink, fontSize = 18.sp, fontWeight = FontWeight.Bold, fontFamily = AircobFonts.manrope)
                }
                when (section) {
                    CommandSection.VOICE -> {
                        Box(Modifier.fillMaxWidth().padding(vertical = 10.dp), contentAlignment = Alignment.Center) {
                            AircobOrb(
                                size = 164.dp,
                                state = if (busy) AircobOrbState.THINKING else AircobOrbState.IDLE
                            )
                        }
                        Text(
                            if (busy) "Aircob is thinking…" else "Your voice-first AI companion",
                            modifier = Modifier.fillMaxWidth(),
                            color = Ink,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                        )
                        Text("Speak naturally. Aircob can route common commands to its tools, or send your request to your connected AI service.", color = MutedInk, fontSize = 12.sp, lineHeight = 18.sp)
                        Button(onClick = {
                            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                                putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault().toLanguageTag())
                                putExtra(RecognizerIntent.EXTRA_PROMPT, "What would you like Aircob to do?")
                            }
                            runCatching { voiceLauncher.launch(intent) }.onFailure { error = "Speech recognition is not available on this device." }
                        }, modifier = Modifier.fillMaxWidth()) { Icon(Icons.Outlined.Mic, null); Spacer(Modifier.width(8.dp)); Text("Start listening") }
                        OutlinedTextField(query, { query = it }, modifier = Modifier.fillMaxWidth(), label = { Text("Or type a request") })
                        Button(onClick = { askAircob(query) }, enabled = query.isNotBlank() && !busy, modifier = Modifier.fillMaxWidth()) { Icon(Icons.Outlined.Send, null); Spacer(Modifier.width(7.dp)); Text("Ask Aircob") }
                        if (aiReply.isNotBlank()) ResultCard("Aircob replied", aiReply)
                    }
                    CommandSection.MUSIC -> {
                        OutlinedTextField(query.ifBlank { recommendedMusicQuery(profile) }, { query = it }, modifier = Modifier.fillMaxWidth(), label = { Text("Artist, mood or genre") }, singleLine = true)
                        Button(onClick = { loadMusic(query.ifBlank { recommendedMusicQuery(profile) }) }, enabled = !busy, modifier = Modifier.fillMaxWidth()) { Icon(Icons.Outlined.Search, null); Spacer(Modifier.width(7.dp)); Text("Discover music") }
                        Text("Recommendations start from your selected interests. Results are supplied by Apple's public iTunes Search API.", color = MutedInk, fontSize = 10.sp, lineHeight = 15.sp)
                        tracks.forEach { MusicTrackCard(it) }
                    }
                    CommandSection.HAPPENING -> {
                        Text("A live view of the latest publisher headlines already available to Aircob's Global News Centre.", color = MutedInk, fontSize = 11.sp)
                        OutlinedButton(onClick = { loadHappening() }, enabled = !busy) { Icon(Icons.Outlined.Refresh, null); Spacer(Modifier.width(6.dp)); Text("Refresh headlines") }
                        articles.take(30).forEach { NewsItemCard(it) }
                        TextButton(onClick = onOpenNews) { Text("Open full Global News Centre") }
                    }
                    CommandSection.SEARCH -> {
                        OutlinedTextField(query, { query = it }, modifier = Modifier.fillMaxWidth(), label = { Text("Search news and reference topics") }, singleLine = true)
                        Button(onClick = { runQuickSearch(query) }, enabled = query.length >= 2 && !busy, modifier = Modifier.fillMaxWidth()) { Icon(Icons.Outlined.Search, null); Spacer(Modifier.width(7.dp)); Text("Search everywhere") }
                        if (resultText.isNotBlank()) Text(resultText, color = MutedInk, fontSize = 11.sp)
                        if (wikiTitles.isNotEmpty()) {
                            Text("REFERENCE MATCHES", color = MaterialTheme.colorScheme.primary, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                            wikiTitles.forEach { (title, url) -> ExternalResultCard(title, "Wikipedia reference", url) }
                        }
                        articles.filter { (it.title + it.summary).contains(query, true) }.take(12).forEach { NewsItemCard(it) }
                    }
                    CommandSection.RANDOM -> {
                        Text("A little surprise, selected from the current discovery feed or your music interests.", color = MutedInk, fontSize = 11.sp)
                        Button(onClick = {
                            busy = true; error = null
                            scope.launch {
                                try {
                                    val feed = withContext(Dispatchers.IO) { discovery.refresh() }
                                    articles = feed
                                    if (feed.isNotEmpty()) randomArticle = feed.random()
                                    else randomArticle = null
                                    val music = runCatching { MusicDiscoveryRepository.search(recommendedMusicQuery(profile)) }.getOrDefault(emptyList())
                                    randomTrack = music.randomOrNull()
                                } catch (t: Throwable) { error = t.message ?: "No discovery could be loaded." }
                                finally { busy = false }
                            }
                        }, enabled = !busy, modifier = Modifier.fillMaxWidth()) { Icon(Icons.Outlined.Shuffle, null); Spacer(Modifier.width(7.dp)); Text("Surprise me") }
                        randomArticle?.let { NewsItemCard(it) }
                        randomTrack?.let { MusicTrackCard(it) }
                    }
                    CommandSection.PERSONALISE -> PersonalisationStudio(
                        layout = layout,
                        onLayoutChange = { layout = it; personalisation.saveHomeLayout(it) },
                        endpoint = aiEndpoint,
                        onEndpointChange = { aiEndpoint = it; aiEndpointSaved = false },
                        onSaveEndpoint = { aiEndpointSaved = personalisation.saveAiEndpoint(aiEndpoint); if (!aiEndpointSaved) error = "Use a valid HTTPS endpoint, or leave the field blank to disconnect." }
                    )
                    CommandSection.AI -> {
                        Text("Connect a private HTTPS AI proxy to power the assistant and note workflows. Aircob does not embed a provider secret in the APK.", color = MutedInk, fontSize = 11.sp, lineHeight = 16.sp)
                        OutlinedTextField(aiEndpoint, { aiEndpoint = it; aiEndpointSaved = false }, modifier = Modifier.fillMaxWidth(), label = { Text("HTTPS AI endpoint") }, placeholder = { Text("https://your-domain.example/aircob/chat") }, singleLine = true)
                        Button(onClick = { aiEndpointSaved = personalisation.saveAiEndpoint(aiEndpoint); if (!aiEndpointSaved) error = "Enter a valid HTTPS URL or leave blank to disconnect." }, modifier = Modifier.fillMaxWidth()) { Text("Save connection") }
                        Text(if (aiEndpoint.isBlank()) "STATUS · NOT CONNECTED" else "STATUS · ${if (aiEndpointSaved) "SAVED" else "UNVERIFIED"}", color = if (aiEndpointSaved) Color(0xFF23835E) else MaterialTheme.colorScheme.primary, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                        OutlinedTextField(query, { query = it }, modifier = Modifier.fillMaxWidth(), label = { Text("Ask your connected AI") })
                        Button(onClick = { askAircob(query) }, enabled = query.isNotBlank() && !busy, modifier = Modifier.fillMaxWidth()) { Text("Send to AI") }
                        if (aiReply.isNotBlank()) ResultCard("AI response", aiReply)
                    }
                    else -> Unit
                }
                if (busy) LinearProgressIndicator(Modifier.fillMaxWidth())
                error?.let { ErrorCard(it) }
                Spacer(Modifier.height(22.dp))
            }
        }
    }
}

@Composable
private fun DashboardContent(
    profile: OnboardingProfile,
    query: String,
    onQuery: (String) -> Unit,
    onSearch: () -> Unit,
    onVoice: () -> Unit,
    onSection: (CommandSection) -> Unit,
    onMusic: () -> Unit,
    onHappening: () -> Unit,
    onOpenChat: () -> Unit,
    onOpenNews: () -> Unit,
    onOpenProductivity: () -> Unit,
    onOpenProfile: () -> Unit
) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Surface(Modifier.fillMaxWidth(), shape = RoundedCornerShape(25.dp), color = MaterialTheme.colorScheme.primary) {
            Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("YOUR DAY, CONNECTED", color = Color.White.copy(alpha = .75f), fontSize = 8.sp, letterSpacing = 1.4.sp, fontWeight = FontWeight.Bold)
                Text("One place to think, discover and get things moving.", color = Color.White, fontSize = 19.sp, lineHeight = 25.sp, fontWeight = FontWeight.ExtraBold, fontFamily = AircobFonts.manrope)
                Text("${profile.goals.size} goals · ${profile.interests.size} interests · ${profile.hobbiesByCategory.values.sumOf { it.size }} hobbies", color = Color.White.copy(alpha = .83f), fontSize = 10.sp)
            }
        }
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(query, onQuery, modifier = Modifier.weight(1f), singleLine = true, placeholder = { Text("Search Aircob") }, leadingIcon = { Icon(Icons.Outlined.Search, null) })
            FilledIconButton(onClick = onSearch, enabled = query.length >= 2) { Icon(Icons.Outlined.ArrowForward, "Search") }
            FilledIconButton(onClick = onVoice) { Icon(Icons.Outlined.Mic, "Voice search") }
        }
        Text("YOUR COMMANDS", color = MaterialTheme.colorScheme.primary, fontSize = 9.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.1.sp)
        val shortcuts = listOf(
            Triple("Voice assistant", Icons.Outlined.Mic, CommandSection.VOICE),
            Triple("Music discovery", Icons.Outlined.MusicNote, CommandSection.MUSIC),
            Triple("What's happening", Icons.Outlined.Public, CommandSection.HAPPENING),
            Triple("Quick search", Icons.Outlined.Search, CommandSection.SEARCH),
            Triple("Random discovery", Icons.Outlined.Shuffle, CommandSection.RANDOM),
            Triple("Personalisation", Icons.Outlined.Tune, CommandSection.PERSONALISE),
            Triple("Advanced AI", Icons.Outlined.AutoAwesome, CommandSection.AI),
            Triple("Personal dashboard", Icons.Outlined.Person, CommandSection.DASHBOARD)
        )
        shortcuts.chunked(2).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                row.forEach { (label, icon, target) ->
                    Surface(Modifier.weight(1f).height(86.dp).clickable {
                        if (target == CommandSection.MUSIC) onMusic() else if (target == CommandSection.HAPPENING) onHappening() else onSection(target)
                    }, shape = RoundedCornerShape(18.dp), color = MaterialTheme.colorScheme.surface, border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)) {
                        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.SpaceBetween) {
                            Icon(icon, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(21.dp))
                            Text(label, color = Ink, fontSize = 10.sp, fontWeight = FontWeight.Bold, fontFamily = AircobFonts.manrope)
                        }
                    }
                }
                if (row.size == 1) Spacer(Modifier.weight(1f))
            }
        }
        Text("YOUR PERSONAL DASHBOARD", color = MaterialTheme.colorScheme.primary, fontSize = 9.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.1.sp)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            DashboardStat(profile.goals.size.toString(), "Goals", Modifier.weight(1f))
            DashboardStat(profile.interests.size.toString(), "Interests", Modifier.weight(1f))
            DashboardStat(profile.hobbiesByCategory.values.sumOf { it.size }.toString(), "Hobbies", Modifier.weight(1f))
        }
        Surface(Modifier.fillMaxWidth().clickable(onClick = onOpenProfile), shape = RoundedCornerShape(18.dp), color = MaterialTheme.colorScheme.surface, border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)) {
            Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(profile.preferredName?.let { "Your profile, $it" } ?: "Your Aircob profile", color = Ink, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    Text("Review your interests, goals and preferences", color = MutedInk, fontSize = 10.sp)
                }
                Icon(Icons.Outlined.ArrowForward, null, tint = MaterialTheme.colorScheme.primary)
            }
        }
        Text("CONNECTED SPACES", color = MaterialTheme.colorScheme.primary, fontSize = 9.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.1.sp)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = onOpenChat, modifier = Modifier.weight(1f)) { Icon(Icons.Outlined.Chat, null); Spacer(Modifier.width(5.dp)); Text("Conversations", fontSize = 10.sp) }
            OutlinedButton(onClick = onOpenNews, modifier = Modifier.weight(1f)) { Icon(Icons.Outlined.Newspaper, null); Spacer(Modifier.width(5.dp)); Text("News centre", fontSize = 10.sp) }
        }
        Button(onClick = onOpenProductivity, modifier = Modifier.fillMaxWidth()) { Icon(Icons.Outlined.Widgets, null); Spacer(Modifier.width(7.dp)); Text("Open productivity & entertainment") }
        Text("Personal recommendations use the interests and goals you selected during setup. You can edit your home cards and connect an AI service in Personalisation Studio.", color = MutedInk, fontSize = 10.sp, lineHeight = 15.sp)
        Spacer(Modifier.height(20.dp))
    }
}

@Composable
private fun PersonalisationStudio(
    layout: AircobHomeLayout,
    onLayoutChange: (AircobHomeLayout) -> Unit,
    endpoint: String,
    onEndpointChange: (String) -> Unit,
    onSaveEndpoint: () -> Unit
) {
    val labels = mapOf(
        "live" to ("Live information" to "Weather, location and local time"),
        "news" to ("Global discovery" to "News, trends and daily discoveries"),
        "productivity" to ("Productivity toolkit" to "Sketch Run and everyday utilities"),
        "week" to ("Weekly calendar" to "Your week selector and date overview"),
        "stats" to ("Personal stats" to "Goals, interests and hobbies counts"),
        "brief" to ("Daily brief" to "Your profile-based daily nudge and focus"),
        "conversation" to ("Conversation carousel" to "Aircob's rotating conversation introduction"),
        "focus" to ("Today's focus" to "Your selected goals and focus list")
    )
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Choose which cards appear on your home screen, then move them into the order that works for you. Changes are saved on this device.", color = MutedInk, fontSize = 11.sp, lineHeight = 16.sp)
        layout.order.forEachIndexed { index, id ->
            val info = labels[id] ?: return@forEachIndexed
            Surface(shape = RoundedCornerShape(17.dp), color = MaterialTheme.colorScheme.surface, border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)) {
                Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) { Text(info.first, color = Ink, fontSize = 12.sp, fontWeight = FontWeight.Bold); Text(info.second, color = MutedInk, fontSize = 9.sp) }
                        Switch(checked = id !in layout.hidden, onCheckedChange = { visible -> onLayoutChange(layout.copy(hidden = if (visible) layout.hidden - id else layout.hidden + id)) })
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = { if (index > 0) { val next = layout.order.toMutableList(); val item = next.removeAt(index); next.add(index - 1, item); onLayoutChange(layout.copy(order = next)) } }, enabled = index > 0, modifier = Modifier.weight(1f)) { Icon(Icons.Outlined.ArrowUpward, null); Spacer(Modifier.width(4.dp)); Text("Move up") }
                        OutlinedButton(onClick = { if (index < layout.order.lastIndex) { val next = layout.order.toMutableList(); val item = next.removeAt(index); next.add(index + 1, item); onLayoutChange(layout.copy(order = next)) } }, enabled = index < layout.order.lastIndex, modifier = Modifier.weight(1f)) { Icon(Icons.Outlined.ArrowDownward, null); Spacer(Modifier.width(4.dp)); Text("Move down") }
                    }
                }
            }
        }
        Text("ADVANCED AI CONNECTION", color = MaterialTheme.colorScheme.primary, fontSize = 9.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.sp)
        Text("Add your own HTTPS AI proxy endpoint. The endpoint must accept JSON containing input, context and app, and return reply/output/text or an OpenAI-compatible choices message. Do not paste a provider API key here.", color = MutedInk, fontSize = 10.sp, lineHeight = 15.sp)
        OutlinedTextField(endpoint, onEndpointChange, modifier = Modifier.fillMaxWidth(), label = { Text("Private HTTPS endpoint") }, placeholder = { Text("https://your-domain.example/aircob/chat") }, singleLine = true)
        Button(onClick = onSaveEndpoint, modifier = Modifier.fillMaxWidth()) { Icon(Icons.Outlined.Security, null); Spacer(Modifier.width(7.dp)); Text("Save AI connection") }
        Text("Aircob will not send profile context until you explicitly submit a request. Your endpoint operator receives the request and context.", color = MutedInk, fontSize = 9.sp, lineHeight = 14.sp)
    }
}

@Composable private fun DashboardStat(value: String, label: String, modifier: Modifier = Modifier) {
    Surface(modifier, shape = RoundedCornerShape(16.dp), color = MaterialTheme.colorScheme.surface, border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)) {
        Column(Modifier.padding(vertical = 12.dp), horizontalAlignment = Alignment.CenterHorizontally) { Text(value, color = MaterialTheme.colorScheme.primary, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold); Text(label, color = MutedInk, fontSize = 9.sp) }
    }
}

@Composable private fun MusicTrackCard(track: MusicDiscoveryTrack) {
    val context = LocalContext.current
    Surface(Modifier.fillMaxWidth().clickable { runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(track.url))) } }, shape = RoundedCornerShape(16.dp), color = MaterialTheme.colorScheme.surface, border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)) {
        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            MusicArtwork(track.artwork)
            Column(Modifier.weight(1f)) { Text(track.title, color = Ink, fontSize = 11.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis); Text(track.artist, color = MutedInk, fontSize = 10.sp); Text(track.album, color = MutedInk, fontSize = 8.sp, maxLines = 1) }
            Icon(Icons.Outlined.OpenInNew, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(17.dp))
        }
    }
}


@Composable private fun MusicArtwork(url: String) {
    var bitmap by remember(url) { mutableStateOf<ImageBitmap?>(null) }
    LaunchedEffect(url) {
        if (url.startsWith("https://")) {
            bitmap = withContext(Dispatchers.IO) {
                runCatching { URL(url).openStream().use { BitmapFactory.decodeStream(it)?.asImageBitmap() } }.getOrNull()
            }
        }
    }
    Surface(Modifier.size(48.dp), shape = RoundedCornerShape(11.dp), color = MaterialTheme.colorScheme.primary.copy(alpha = .12f)) {
        if (bitmap != null) Image(bitmap!!, contentDescription = "Album artwork", modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(11.dp)), contentScale = ContentScale.Crop)
        else Box(contentAlignment = Alignment.Center) { Icon(Icons.Outlined.MusicNote, null, tint = MaterialTheme.colorScheme.primary) }
    }
}

@Composable private fun NewsItemCard(article: DiscoveryArticle) {
    val context = LocalContext.current
    Surface(Modifier.fillMaxWidth().clickable { runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(article.url))) } }, shape = RoundedCornerShape(16.dp), color = MaterialTheme.colorScheme.surface, border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Text("${article.source.uppercase()} · ${article.category.uppercase()}", color = MaterialTheme.colorScheme.primary, fontSize = 8.sp, fontWeight = FontWeight.Bold)
            Text(article.title, color = Ink, fontSize = 12.sp, fontWeight = FontWeight.Bold, lineHeight = 17.sp)
            if (article.summary.isNotBlank()) Text(article.summary, color = MutedInk, fontSize = 9.sp, lineHeight = 14.sp, maxLines = 3, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable private fun ExternalResultCard(title: String, subtitle: String, url: String) {
    val context = LocalContext.current
    Surface(Modifier.fillMaxWidth().clickable { runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))) } }, shape = RoundedCornerShape(14.dp), color = MaterialTheme.colorScheme.surface, border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)) {
        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) { Column(Modifier.weight(1f)) { Text(title, color = Ink, fontSize = 11.sp, fontWeight = FontWeight.Bold); Text(subtitle, color = MutedInk, fontSize = 9.sp) }; Icon(Icons.Outlined.OpenInNew, null, tint = MaterialTheme.colorScheme.primary) }
    }
}

@Composable private fun ResultCard(title: String, body: String) {
    Surface(Modifier.fillMaxWidth(), shape = RoundedCornerShape(17.dp), color = MaterialTheme.colorScheme.surface, border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)) {
        Column(Modifier.padding(13.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) { Text(title, color = MaterialTheme.colorScheme.primary, fontSize = 9.sp, fontWeight = FontWeight.Bold); Text(body, color = Ink, fontSize = 11.sp, lineHeight = 17.sp) }
    }
}

@Composable private fun ErrorCard(message: String) {
    Surface(Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp), color = MaterialTheme.colorScheme.errorContainer) { Text(message, Modifier.padding(12.dp), color = MaterialTheme.colorScheme.onErrorContainer, fontSize = 10.sp, lineHeight = 15.sp) }
}

private fun recommendedMusicQuery(profile: OnboardingProfile): String {
    val ids = profile.interests
    return when {
        ids.any { it.startsWith("music") } -> "Nigerian Afrobeats new music"
        ids.any { "technology" in it || "coding" in it } -> "electronic indie music"
        ids.any { "movie" in it || "series" in it } -> "film soundtrack songs"
        else -> "Afrobeats trending songs"
    }
}
