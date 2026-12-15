package com.koledev.aircob.ui

import androidx.compose.material.icons.filled.KeyboardArrowDown

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.ArrowBack
import androidx.compose.material.icons.outlined.AttachFile
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Book
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material.icons.outlined.Cloud
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.FolderOpen
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.LibraryBooks
import androidx.compose.material.icons.outlined.Menu
import androidx.compose.material.icons.outlined.MicNone
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Send
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import com.koledev.aircob.data.AircobPersonalisationStore
import com.koledev.aircob.data.AircobAiGateway
import com.koledev.aircob.data.OnboardingProfile
import com.koledev.aircob.ui.components.AircobOrb
import com.koledev.aircob.ui.components.AircobOrbState
import com.koledev.aircob.ui.theme.AircobFonts
import com.koledev.aircob.ui.theme.Ink
import com.koledev.aircob.ui.theme.MutedInk
import com.koledev.aircob.ui.theme.Paper
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private data class ChatLine(val id: Long, val text: String, val fromUser: Boolean, val time: String)
private data class SavedConversation(
    val id: String,
    val title: String,
    val updated: Long,
    val lines: List<ChatLine>
)

private object AircobChatHistory {
    private const val PREFS = "aircob_chat_history_v2"
    private const val KEY = "conversations"

    fun load(context: Context): List<SavedConversation> = runCatching {
        val raw = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(KEY, "[]").orEmpty()
        val array = JSONArray(raw)
        (0 until array.length()).mapNotNull conversationLoop@{ i ->
            val item = array.optJSONObject(i) ?: return@conversationLoop null
            val messages = item.optJSONArray("messages") ?: JSONArray()
            val lines = (0 until messages.length()).mapNotNull messageLoop@{ j ->
                val m = messages.optJSONObject(j) ?: return@messageLoop null
                ChatLine(m.optLong("id"), m.optString("text"), m.optBoolean("user"), m.optString("time"))
            }
            SavedConversation(item.optString("id"), item.optString("title", "New chat"), item.optLong("updated"), lines)
        }.sortedByDescending { it.updated }
    }.getOrDefault(emptyList())

    fun save(context: Context, conversations: List<SavedConversation>) {
        val array = JSONArray()
        conversations.take(100).forEach { chat ->
            val messages = JSONArray()
            chat.lines.forEach { line ->
                messages.put(JSONObject().put("id", line.id).put("text", line.text)
                    .put("user", line.fromUser).put("time", line.time))
            }
            array.put(JSONObject().put("id", chat.id).put("title", chat.title)
                .put("updated", chat.updated).put("messages", messages))
        }
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putString(KEY, array.toString()).apply()
    }
}

@Composable
fun AircobChatScreen(profile: OnboardingProfile, onBack: () -> Unit) {
    val context = LocalContext.current
    val personalisation = remember(context) { AircobPersonalisationStore(context) }
    val aiEndpoint = remember(context) { personalisation.loadAiEndpoint() }
    val accent = MaterialTheme.colorScheme.primary
    val surface = MaterialTheme.colorScheme.surface
    val name = profile.preferredName?.trim()?.takeIf { it.isNotBlank() }
    val greeting = if (name.isNullOrBlank()) "I'm here. What can I help you with today?" else "I'm here, $name. What can I help you with today?"
    val nowLabel = remember { SimpleDateFormat("h:mm a", Locale.getDefault()).format(Date()) }
    val conversations = remember { mutableStateListOf<SavedConversation>().apply { addAll(AircobChatHistory.load(context)) } }
    var currentId by remember { mutableStateOf<String?>(null) }
    val messages = remember { mutableStateListOf<ChatLine>() }
    var draft by remember { mutableStateOf("") }
    var nextId by remember { mutableLongStateOf(System.currentTimeMillis()) }
    var isSending by remember { mutableStateOf(false) }
    var drawerOpen by remember { mutableStateOf(false) }
    var searchMode by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }
    var moreExpanded by remember { mutableStateOf(false) }
    var showSettings by remember { mutableStateOf(false) }
    var showTools by remember { mutableStateOf(false) }
    var activeTool by remember { mutableStateOf("Ask anything") }
    var showMenuInfo by remember { mutableStateOf<String?>(null) }
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()
    val isNewChat = messages.isEmpty()

    fun persistCurrent() {
        val id = currentId ?: return
        val firstUser = messages.firstOrNull { it.fromUser }?.text.orEmpty()
        val title = firstUser.take(42).ifBlank { "New chat" }
        val saved = SavedConversation(id, title, System.currentTimeMillis(), messages.toList())
        val index = conversations.indexOfFirst { it.id == id }
        if (index >= 0) conversations[index] = saved else conversations.add(0, saved)
        val sorted = conversations.sortedByDescending { it.updated }
        conversations.clear()
        conversations.addAll(sorted)
        AircobChatHistory.save(context, conversations)
    }

    fun newChat() {
        persistCurrent()
        currentId = null
        messages.clear()
        draft = ""
        activeTool = "Ask anything"
        drawerOpen = false
        searchMode = false
    }

    fun openChat(chat: SavedConversation) {
        currentId = chat.id
        messages.clear()
        messages.addAll(chat.lines)
        drawerOpen = false
        searchMode = false
        scope.launch { if (messages.isNotEmpty()) listState.scrollToItem(messages.lastIndex) }
    }

    fun sendMessage() {
        val clean = draft.trim()
        if (clean.isEmpty() || isSending) return
        if (currentId == null) currentId = "chat-${System.currentTimeMillis()}"
        val stamp = SimpleDateFormat("h:mm a", Locale.getDefault()).format(Date())
        messages.add(ChatLine(nextId++, clean, true, stamp))
        val responseId = nextId++
        messages.add(ChatLine(responseId, if (aiEndpoint.isBlank()) "Your message is saved in this conversation. Connect an AI service in Chat settings to enable live AI replies." else "Aircob is thinking…", false, stamp))
        draft = ""
        persistCurrent()
        scope.launch {
            if (aiEndpoint.isNotBlank()) {
                isSending = true
                val profileContext = buildString {
                    append("Preferred name: ").append(profile.preferredName ?: "not supplied").append(". ")
                    append("Interests: ").append(profile.interests.joinToString()).append(". ")
                    append("Goals: ").append(profile.goals.joinToString()).append(". ")
                    append("Personality: ").append(profile.personalityId ?: "default")
                    append(". Selected chat mode: ").append(activeTool)
                }
                val reply = runCatching { AircobAiGateway.ask(aiEndpoint, clean, profileContext) }
                val response = reply.getOrElse { "I couldn't reach your AI service: ${it.message ?: "unknown connection error"}" }
                val responseIndex = messages.indexOfFirst { it.id == responseId }
                if (responseIndex >= 0) messages[responseIndex] = ChatLine(responseId, response, false, SimpleDateFormat("h:mm a", Locale.getDefault()).format(Date()))
                isSending = false
                persistCurrent()
            }
            if (messages.isNotEmpty()) listState.animateScrollToItem(messages.lastIndex)
        }
    }

    BackHandler {
        when {
            drawerOpen -> drawerOpen = false
            showSettings -> showSettings = false
            showTools -> showTools = false
            showMenuInfo != null -> showMenuInfo = null
            else -> onBack()
        }
    }

    Box(
        Modifier.fillMaxSize().background(Paper)
            .pointerInput(drawerOpen) {
                var drag = 0f
                detectHorizontalDragGestures(
                    onHorizontalDrag = { _, amount -> drag += amount },
                    onDragEnd = { if (drag > 65f && !drawerOpen) drawerOpen = true else if (drag < -65f && drawerOpen) drawerOpen = false; drag = 0f }
                )
            }
    ) {
        Column(Modifier.fillMaxSize()) {
            // Compact, quiet header keeps the conversation itself as the focus.
            Row(
                Modifier.fillMaxWidth().padding(
                    start = 16.dp, end = 16.dp,
                    top = WindowInsets.statusBars.asPaddingValues().calculateTopPadding() + 8.dp,
                    bottom = 10.dp
                ),
                verticalAlignment = Alignment.CenterVertically
            ) {
                ChatHeaderButton(Icons.Outlined.Menu, "Open navigation drawer") { drawerOpen = true }
                Column(Modifier.weight(1f).padding(horizontal = 12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Aircob", color = Ink, fontSize = 17.sp, fontWeight = FontWeight.Bold, fontFamily = AircobFonts.manrope)
                    Text(if (aiEndpoint.isBlank()) "YOUR AI COMPANION" else "AI SERVICE CONFIGURED",
                        color = MutedInk, fontSize = 8.sp, letterSpacing = 1.1.sp, fontWeight = FontWeight.Bold, fontFamily = AircobFonts.manrope)
                }
                ChatHeaderButton(Icons.Outlined.Settings, "Chat settings") { showSettings = true }
            }

            if (isNewChat) {
                // Start state: larger identity orb and generous whitespace, matching the supplied reference.
                Column(
                    Modifier.weight(1f).fillMaxWidth().padding(horizontal = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text("What can I do for you today?", Modifier.fillMaxWidth().semantics { heading() },
                        color = Ink, fontSize = 27.sp, lineHeight = 34.sp, fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center, fontFamily = AircobFonts.manrope)
                    Spacer(Modifier.height(28.dp))
                    AircobOrb(size = 204.dp, state = AircobOrbState.IDLE)
                    Spacer(Modifier.height(25.dp))
                    Text("Ask a question, explore an idea, or create something.", color = MutedInk,
                        fontSize = 13.sp, textAlign = TextAlign.Center, fontFamily = AircobFonts.dmSans)
                }
            } else {
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = 19.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Text("CHAT IN PROGRESS", color = MutedInk, fontSize = 9.sp, letterSpacing = 1.4.sp,
                        fontWeight = FontWeight.Bold, fontFamily = AircobFonts.manrope)
                }
                LazyColumn(
                    Modifier.weight(1f).fillMaxWidth().padding(horizontal = 17.dp),
                    state = listState,
                    contentPadding = PaddingValues(top = 14.dp, bottom = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    items(messages, key = { it.id }) { message ->
                        ChatMessageBubble(message = message, accent = accent)
                    }
                }
            }

            // Rounded, multi-action prompt composer inspired by the supplied chat reference.
            Surface(
                Modifier.fillMaxWidth().padding(start = 14.dp, end = 14.dp,
                    bottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding() + 12.dp),
                shape = RoundedCornerShape(27.dp), color = surface,
                border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                shadowElevation = 5.dp
            ) {
                Column(Modifier.padding(horizontal = 13.dp, vertical = 12.dp)) {
                    BasicTextField(
                        value = draft,
                        onValueChange = { draft = it },
                        modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 47.dp).padding(horizontal = 2.dp, vertical = 3.dp),
                        textStyle = TextStyle(color = Ink, fontSize = 14.sp, lineHeight = 20.sp, fontFamily = AircobFonts.dmSans),
                        singleLine = false, maxLines = 5,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                        keyboardActions = KeyboardActions(onSend = { sendMessage() }),
                        decorationBox = { inner ->
                            Box {
                                if (draft.isBlank()) Text("What are you looking for?", color = MutedInk, fontSize = 13.sp, fontFamily = AircobFonts.dmSans)
                                inner()
                            }
                        }
                    )
                    if (showTools) {
                        Spacer(Modifier.height(9.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(7.dp), modifier = Modifier.fillMaxWidth()) {
                            listOf("Web search", "Deep research", "Create image").forEach { tool ->
                                Surface(
                                    Modifier.weight(1f).clip(RoundedCornerShape(13.dp)).clickable {
                                        activeTool = tool; showTools = false
                                    }, color = if (activeTool == tool) accent.copy(alpha = .13f) else MaterialTheme.colorScheme.surfaceVariant,
                                    shape = RoundedCornerShape(13.dp)
                                ) {
                                    Text(tool, Modifier.padding(horizontal = 7.dp, vertical = 9.dp), color = Ink,
                                        fontSize = 9.sp, textAlign = TextAlign.Center, fontWeight = FontWeight.SemiBold)
                                }
                            }
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        ComposerIcon(Icons.Outlined.Add, "More tools") { showTools = !showTools }
                        ComposerIcon(Icons.Outlined.Image, "Add image") { activeTool = "Image attachment" }
                        ComposerIcon(Icons.Outlined.Search, "Web search") { activeTool = "Web search" }
                        Text(activeTool, Modifier.weight(1f).padding(start = 4.dp), color = MutedInk,
                            fontSize = 9.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        if (draft.isBlank()) {
                            ComposerIcon(Icons.Outlined.MicNone, "Voice input") { showMenuInfo = "Voice input is available from Aircob's separate Voice Assistant workspace." }
                        } else {
                            Surface(Modifier.size(39.dp).clip(CircleShape).clickable(enabled = !isSending) { sendMessage() },
                                shape = CircleShape, color = accent) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(Icons.Outlined.Send, "Send message", tint = Color.White, modifier = Modifier.size(17.dp))
                                }
                            }
                        }
                    }
                }
            }
        }

        // Dimmed, animated left drawer. Conversation list is backed by local persistent storage.
        AnimatedVisibility(
            visible = drawerOpen,
            enter = fadeIn(tween(150)),
            exit = fadeOut(tween(130)),
            modifier = Modifier.fillMaxSize()
        ) {
            Box(Modifier.fillMaxSize()) {
                Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = .42f)).clickable { drawerOpen = false })
                AnimatedVisibility(
                    visible = drawerOpen,
                    enter = slideInHorizontally(initialOffsetX = { -it }, animationSpec = tween(230)),
                    exit = slideOutHorizontally(targetOffsetX = { -it }, animationSpec = tween(190))
                ) {
                    Surface(
                        Modifier.fillMaxHeight().fillMaxWidth(.84f).widthIn(max = 350.dp),
                        color = MaterialTheme.colorScheme.surface,
                        shadowElevation = 18.dp,
                        shape = RoundedCornerShape(topEnd = 25.dp, bottomEnd = 25.dp)
                    ) {
                        Column(Modifier.fillMaxSize().padding(horizontal = 17.dp)) {
                            Row(
                                Modifier.fillMaxWidth().padding(top = WindowInsets.statusBars.asPaddingValues().calculateTopPadding() + 12.dp, bottom = 16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Aircob", Modifier.weight(1f), color = Ink, fontSize = 23.sp,
                                    fontWeight = FontWeight.Bold, fontFamily = AircobFonts.manrope)
                                ChatHeaderButton(Icons.Outlined.Close, "Close menu") { drawerOpen = false }
                            }
                            if (searchMode) {
                                BasicTextField(
                                    value = searchQuery, onValueChange = { searchQuery = it },
                                    modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(15.dp))
                                        .background(MaterialTheme.colorScheme.surfaceVariant).padding(13.dp),
                                    textStyle = TextStyle(color = Ink, fontSize = 13.sp),
                                    decorationBox = { inner -> Box { if (searchQuery.isBlank()) Text("Search chats", color = MutedInk); inner() } }
                                )
                                Spacer(Modifier.height(10.dp))
                            }
                            DrawerAction(Icons.Outlined.Add, "New chat") { newChat() }
                            DrawerAction(Icons.Outlined.Search, "Search chats") { searchMode = !searchMode; searchQuery = "" }
                            Spacer(Modifier.height(9.dp))
                            DrawerDividerLabel("YOUR SPACE")
                            DrawerAction(Icons.Outlined.School, "Learning") { drawerOpen = false; showMenuInfo = "Learning tools will be gathered here as Aircob's learning space." }
                            DrawerAction(Icons.Outlined.Book, "Journals") { drawerOpen = false; showMenuInfo = "Your journal space is being prepared. Your chat history remains separate." }
                            DrawerAction(Icons.Outlined.LibraryBooks, "Library") { drawerOpen = false; showMenuInfo = "Your saved discoveries and creative files will appear in the Aircob Library." }
                            Row(
                                Modifier.fillMaxWidth().clip(RoundedCornerShape(13.dp)).clickable { moreExpanded = !moreExpanded }
                                    .padding(horizontal = 11.dp, vertical = 11.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Outlined.Tune, null, tint = MutedInk, modifier = Modifier.size(20.dp))
                                Text("More", Modifier.weight(1f).padding(start = 13.dp), color = Ink, fontSize = 13.sp, fontFamily = AircobFonts.dmSans)
                                Icon(Icons.Outlined.KeyboardArrowDown, null, tint = MutedInk, modifier = Modifier.size(18.dp))
                            }
                            AnimatedVisibility(visible = moreExpanded) {
                                Column(Modifier.padding(start = 25.dp, bottom = 4.dp)) {
                                    DrawerAction(Icons.Outlined.Cloud, "Weather forecast") {
                                        drawerOpen = false
                                        showMenuInfo = "Weather forecast is available from the Live Information card on Aircob Home."
                                    }
                                }
                            }
                            DrawerAction(Icons.Outlined.FolderOpen, "Project") { drawerOpen = false; showMenuInfo = "Project workspaces will be available here." }
                            DrawerAction(Icons.Outlined.Palette, "Creative studio") { drawerOpen = false; showMenuInfo = "Creative Studio is part of Aircob's productivity experience." }
                            Spacer(Modifier.height(12.dp))
                            DrawerDividerLabel("RECENT")
                            val filtered = conversations.filter { searchQuery.isBlank() || it.title.contains(searchQuery, true) }
                            LazyColumn(Modifier.weight(1f), contentPadding = PaddingValues(bottom = 12.dp)) {
                                if (filtered.isEmpty()) {
                                    item {
                                        Text(if (searchMode) "No matching conversations" else "Your conversations will appear here.",
                                            color = MutedInk, fontSize = 12.sp, modifier = Modifier.padding(horizontal = 10.dp, vertical = 15.dp))
                                    }
                                }
                                items(filtered, key = { it.id }) { chat ->
                                    Row(
                                        Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp))
                                            .background(if (chat.id == currentId) accent.copy(alpha = .10f) else Color.Transparent)
                                            .clickable { openChat(chat) }.padding(horizontal = 10.dp, vertical = 12.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(Icons.Outlined.History, null, tint = MutedInk, modifier = Modifier.size(17.dp))
                                        Text(chat.title, Modifier.weight(1f).padding(start = 10.dp), color = Ink,
                                            fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis, fontFamily = AircobFonts.dmSans)
                                    }
                                }
                            }
                            Row(
                                Modifier.fillMaxWidth().padding(top = 9.dp, bottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding() + 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(Modifier.weight(1f).clip(RoundedCornerShape(18.dp)).clickable { newChat() },
                                    color = accent, shape = RoundedCornerShape(18.dp)) {
                                    Row(Modifier.padding(horizontal = 15.dp, vertical = 13.dp), verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Outlined.Add, null, tint = Color.White, modifier = Modifier.size(18.dp))
                                        Text("New chat", Modifier.padding(start = 8.dp), color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                                    }
                                }
                                Spacer(Modifier.width(10.dp))
                                ChatHeaderButton(Icons.Outlined.Settings, "Chat settings") { drawerOpen = false; showSettings = true }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showSettings) {
        AlertDialog(
            onDismissRequest = { showSettings = false },
            title = { Text("Chat settings", fontFamily = AircobFonts.manrope, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Aircob AI connection", fontWeight = FontWeight.SemiBold)
                    Text(if (aiEndpoint.isBlank()) "No AI endpoint is configured. Connect a private HTTPS AI proxy in Settings → AI Connection." else "An HTTPS AI endpoint is configured for this device.")
                    Text("Conversation history is stored locally on this device.", color = MutedInk, fontSize = 12.sp)
                }
            },
            confirmButton = { TextButton(onClick = { showSettings = false }) { Text("Done") } }
        )
    }
    showMenuInfo?.let { message ->
        AlertDialog(
            onDismissRequest = { showMenuInfo = null },
            title = { Text("Aircob", fontFamily = AircobFonts.manrope, fontWeight = FontWeight.Bold) },
            text = { Text(message) },
            confirmButton = { TextButton(onClick = { showMenuInfo = null }) { Text("OK") } }
        )
    }
}

@Composable
private fun DrawerDividerLabel(label: String) {
    Text(label, Modifier.fillMaxWidth().padding(start = 10.dp, top = 12.dp, bottom = 6.dp),
        color = MutedInk, fontSize = 9.sp, letterSpacing = 1.35.sp, fontWeight = FontWeight.Bold, fontFamily = AircobFonts.manrope)
}

@Composable
private fun DrawerAction(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(13.dp)).clickable(onClick = onClick)
            .padding(horizontal = 11.dp, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, null, tint = MutedInk, modifier = Modifier.size(20.dp))
        Text(label, Modifier.padding(start = 13.dp), color = Ink, fontSize = 13.sp, fontFamily = AircobFonts.dmSans)
    }
}

@Composable
private fun ChatHeaderButton(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, onClick: () -> Unit) {
    Surface(
        Modifier.size(42.dp).clip(CircleShape).clickable(onClick = onClick),
        shape = CircleShape, color = MaterialTheme.colorScheme.surfaceVariant
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(icon, label, tint = Ink, modifier = Modifier.size(19.dp))
        }
    }
}

@Composable
private fun ComposerIcon(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, onClick: () -> Unit) {
    Surface(Modifier.size(34.dp).clip(CircleShape).clickable(onClick = onClick),
        shape = CircleShape, color = Color.Transparent) {
        Box(contentAlignment = Alignment.Center) {
            Icon(icon, label, tint = MutedInk, modifier = Modifier.size(19.dp))
        }
    }
}

@Composable
private fun ChatMessageBubble(message: ChatLine, accent: Color) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = if (message.fromUser) Arrangement.End else Arrangement.Start,
        verticalAlignment = Alignment.Bottom) {
        if (!message.fromUser) {
            AircobOrb(size = 29.dp, state = AircobOrbState.IDLE)
            Spacer(Modifier.width(8.dp))
        }
        Column(Modifier.widthIn(max = 300.dp), horizontalAlignment = if (message.fromUser) Alignment.End else Alignment.Start,
            verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Surface(
                shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp,
                    bottomStart = if (message.fromUser) 20.dp else 6.dp,
                    bottomEnd = if (message.fromUser) 6.dp else 20.dp),
                color = if (message.fromUser) accent else MaterialTheme.colorScheme.surface,
                border = if (message.fromUser) null else androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Text(message.text, Modifier.padding(horizontal = 15.dp, vertical = 13.dp),
                    color = if (message.fromUser) Color.White else Ink, fontSize = 13.sp, lineHeight = 20.sp, fontFamily = AircobFonts.dmSans)
            }
            Text(message.time, color = MutedInk, fontSize = 8.sp, fontFamily = AircobFonts.dmSans)
        }
    }
}
