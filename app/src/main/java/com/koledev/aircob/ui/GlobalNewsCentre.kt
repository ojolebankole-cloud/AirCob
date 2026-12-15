package com.koledev.aircob.ui

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.LruCache
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.koledev.aircob.data.DiscoveryArticle
import com.koledev.aircob.data.DiscoveryCategories
import com.koledev.aircob.data.DiscoveryRepository
import com.koledev.aircob.data.WikipediaHit
import com.koledev.aircob.ui.theme.AircobFonts
import com.koledev.aircob.ui.theme.Ink
import com.koledev.aircob.ui.theme.MutedInk
import com.koledev.aircob.ui.theme.Paper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.URL
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private enum class NewsDestination { TRENDING, SEARCH, CATEGORIES, SAVED, PROFILE }

@Composable
fun GlobalDiscoveryPreview(onOpenNews: () -> Unit, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val repository = remember(context) { DiscoveryRepository(context) }
    var articles by remember { mutableStateOf(emptyList<DiscoveryArticle>()) }
    var refreshing by remember { mutableStateOf(false) }
    LaunchedEffect(repository) {
        refreshing = true
        articles = repository.refresh()
        refreshing = false
    }
    val lead = articles.firstOrNull()
    val more = articles.drop(1).take(2)
    Column(modifier.fillMaxWidth().padding(horizontal = 18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text("Global Pulse", color = Ink, fontSize = 18.sp, fontWeight = FontWeight.Bold, fontFamily = AircobFonts.manrope)
                Text("A visual front page for the stories shaping today.", color = MutedInk, fontSize = 10.sp, fontFamily = AircobFonts.dmSans)
            }
            TextButton(onClick = onOpenNews) { Text("Open centre", color = MaterialTheme.colorScheme.primary, fontSize = 10.sp, fontWeight = FontWeight.Bold) }
        }
        if (lead != null) {
            Surface(Modifier.fillMaxWidth().height(205.dp).clickable(onClick = onOpenNews), shape = RoundedCornerShape(24.dp), color = MaterialTheme.colorScheme.surface) {
                Box {
                    NewsArticleImage(lead.imageUrl, Modifier.fillMaxSize())
                    Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color.Transparent, Color.Black.copy(alpha = .88f)))))
                    Column(Modifier.align(Alignment.BottomStart).padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(lead.category.uppercase(Locale.getDefault()), color = Color(0xFFFFC887), fontSize = 8.sp, letterSpacing = 1.1.sp, fontWeight = FontWeight.ExtraBold)
                        Text(lead.title, color = Color.White, fontSize = 16.sp, lineHeight = 21.sp, fontWeight = FontWeight.Bold, maxLines = 3, overflow = TextOverflow.Ellipsis, fontFamily = AircobFonts.manrope)
                        Text("${lead.source} · ${relativeTime(lead.publishedAt)}", color = Color.White.copy(alpha = .76f), fontSize = 8.sp)
                    }
                    Surface(Modifier.align(Alignment.TopStart).padding(12.dp), shape = CircleShape, color = Color.Black.copy(alpha = .34f)) {
                        Text(if (refreshing) "UPDATING" else "TOP STORY", Modifier.padding(horizontal = 10.dp, vertical = 6.dp), color = Color.White, fontSize = 7.sp, letterSpacing = .8.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        } else {
            Surface(Modifier.fillMaxWidth().height(150.dp).clickable(onClick = onOpenNews), shape = RoundedCornerShape(23.dp), color = MaterialTheme.colorScheme.surfaceVariant) {
                Column(Modifier.padding(17.dp), verticalArrangement = Arrangement.Center) {
                    Text("Your world, in focus.", color = Ink, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    Text(if (refreshing) "Collecting publisher headlines…" else "Open Global Pulse to refresh the latest publisher feeds.", color = MutedInk, fontSize = 10.sp)
                }
            }
        }
        more.forEach { article ->
            Row(Modifier.fillMaxWidth().clickable(onClick = onOpenNews), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                NewsArticleImage(article.imageUrl, Modifier.size(62.dp).clip(RoundedCornerShape(13.dp)))
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(article.category.uppercase(Locale.getDefault()), color = MaterialTheme.colorScheme.primary, fontSize = 7.sp, fontWeight = FontWeight.Bold)
                    Text(article.title, color = Ink, fontSize = 10.sp, lineHeight = 14.sp, maxLines = 2, overflow = TextOverflow.Ellipsis, fontWeight = FontWeight.SemiBold)
                    Text(article.source, color = MutedInk, fontSize = 8.sp)
                }
                Icon(Icons.Outlined.ArrowOutward, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(15.dp))
            }
        }
    }
}

@Composable
fun GlobalNewsCentre(onBack: () -> Unit, onOpenProfile: () -> Unit = {}) {
    val context = LocalContext.current
    val repository = remember(context) { DiscoveryRepository(context) }
    val scope = rememberCoroutineScope()
    val accent = MaterialTheme.colorScheme.primary
    var articles by remember { mutableStateOf(emptyList<DiscoveryArticle>()) }
    var selectedArticle by remember { mutableStateOf<DiscoveryArticle?>(null) }
    var selectedCategory by remember { mutableStateOf("For You") }
    var destination by remember { mutableStateOf(NewsDestination.TRENDING) }
    var query by remember { mutableStateOf("") }
    var refreshing by remember { mutableStateOf(false) }
    var loading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }
    var showWikipedia by remember { mutableStateOf(false) }
    var wikiResults by remember { mutableStateOf(emptyList<WikipediaHit>()) }
    var savedVersion by remember { mutableIntStateOf(0) }

    fun refresh(force: Boolean = false) {
        scope.launch {
            refreshing = true
            error = null
            val result = runCatching { repository.refresh(force) }
            result.onSuccess { articles = it }
                .onFailure { error = "News feeds could not be refreshed. Check your connection and try again." }
            if (result.getOrNull().isNullOrEmpty() && articles.isEmpty()) error = "No publisher stories are available right now. Try again when you're online."
            refreshing = false
            loading = false
        }
    }
    fun searchWikipedia() {
        if (query.trim().length < 2) return
        scope.launch {
            refreshing = true
            wikiResults = runCatching { repository.searchWikipedia(query) }.getOrElse { emptyList() }
            refreshing = false
        }
    }
    LaunchedEffect(repository) { refresh(); }

    val savedArticles = remember(savedVersion) { repository.saved() }
    val visibleArticles = remember(articles, selectedCategory, query, destination, savedArticles, showWikipedia) {
        val source = if (destination == NewsDestination.SAVED) savedArticles else articles
        source.filter { (selectedCategory == "For You" || it.category == selectedCategory) &&
            (query.isBlank() || it.title.contains(query, true) || it.summary.contains(query, true) || it.source.contains(query, true)) }
    }
    val featured = visibleArticles.firstOrNull() ?: articles.firstOrNull()
    val latest = if (visibleArticles.isNotEmpty()) visibleArticles.drop(1) else emptyList()

    BackHandler(enabled = selectedArticle != null || destination != NewsDestination.TRENDING || showWikipedia) {
        when {
            selectedArticle != null -> selectedArticle = null
            showWikipedia -> showWikipedia = false
            destination != NewsDestination.TRENDING -> destination = NewsDestination.TRENDING
            else -> onBack()
        }
    }

    if (selectedArticle != null) {
        NewsArticleDetail(
            article = selectedArticle!!,
            related = articles.filter { it.id != selectedArticle!!.id && it.category == selectedArticle!!.category }.take(3),
            saved = repository.isSaved(selectedArticle!!.id),
            onBack = { selectedArticle = null },
            onToggleSaved = { repository.toggleSaved(selectedArticle!!); savedVersion++ },
            onOpenArticle = { selectedArticle = it }
        )
        return
    }

    Column(Modifier.fillMaxSize().background(Paper)) {
        // Editorial masthead
        Row(
            Modifier.fillMaxWidth().padding(start = 17.dp, end = 16.dp, top = WindowInsets.statusBars.asPaddingValues().calculateTopPadding() + 7.dp, bottom = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) { Icon(Icons.Outlined.ArrowBack, "Back", tint = Ink) }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(1.dp)) {
                Text("GLOBAL PULSE", color = Ink, fontSize = 17.sp, letterSpacing = 1.05.sp, fontWeight = FontWeight.ExtraBold, fontFamily = AircobFonts.manrope)
                Text("The world, thoughtfully covered.", color = MutedInk, fontSize = 9.sp, fontFamily = AircobFonts.dmSans)
            }
            Surface(shape = CircleShape, color = accent.copy(alpha = .11f), modifier = Modifier.size(36.dp).clickable(enabled = !refreshing) { refresh(true) }) {
                Box(contentAlignment = Alignment.Center) {
                    if (refreshing) CircularProgressIndicator(Modifier.size(16.dp), strokeWidth = 1.7.dp)
                    else Icon(Icons.Outlined.Refresh, "Refresh stories", tint = accent, modifier = Modifier.size(17.dp))
                }
            }
        }

        if (destination == NewsDestination.SEARCH || showWikipedia) {
            Row(Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                Surface(Modifier.weight(1f), shape = RoundedCornerShape(16.dp), color = MaterialTheme.colorScheme.surface,
                    border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)) {
                    Row(Modifier.padding(horizontal = 12.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Outlined.Search, null, tint = MutedInk, modifier = Modifier.size(17.dp))
                        BasicTextField(query, { query = it; if (showWikipedia) wikiResults = emptyList() }, Modifier.weight(1f), singleLine = true,
                            textStyle = androidx.compose.ui.text.TextStyle(color = Ink, fontSize = 12.sp, fontFamily = AircobFonts.dmSans),
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search), keyboardActions = KeyboardActions(onSearch = { if (showWikipedia) searchWikipedia() }),
                            decorationBox = { inner -> Box { if (query.isEmpty()) Text("Search headlines, publishers or topics", color = MutedInk, fontSize = 10.sp); inner() } })
                    }
                }
                if (showWikipedia) TextButton(onClick = ::searchWikipedia, enabled = query.trim().length >= 2 && !refreshing) { Text("Search") }
            }
            Row(Modifier.padding(horizontal = 18.dp, vertical = 5.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                NewsFilter("News", !showWikipedia) { showWikipedia = false }
                NewsFilter("Knowledge search", showWikipedia) { showWikipedia = true; wikiResults = emptyList() }
            }
        }

        if (destination == NewsDestination.CATEGORIES) {
            Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 18.dp, vertical = 10.dp), verticalArrangement = Arrangement.spacedBy(15.dp)) {
                Text("Explore by section", color = Ink, fontSize = 22.sp, fontWeight = FontWeight.Bold, fontFamily = AircobFonts.manrope)
                Text("Choose the areas you want to follow.", color = MutedInk, fontSize = 11.sp)
                DiscoveryCategories.all.filterNot { it == "For You" }.chunked(2).forEach { row ->
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        row.forEach { category ->
                            Surface(Modifier.weight(1f).height(94.dp).clickable { selectedCategory = category; destination = NewsDestination.TRENDING },
                                shape = RoundedCornerShape(19.dp), color = MaterialTheme.colorScheme.surface,
                                border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)) {
                                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.SpaceBetween) {
                                    Icon(newsCategoryIcon(category), null, tint = accent, modifier = Modifier.size(21.dp))
                                    Text(category, color = Ink, fontSize = 12.sp, fontWeight = FontWeight.Bold, fontFamily = AircobFonts.manrope)
                                }
                            }
                        }
                        if (row.size == 1) Spacer(Modifier.weight(1f))
                    }
                }
            }
        } else if (showWikipedia) {
            LazyColumn(Modifier.weight(1f), contentPadding = PaddingValues(horizontal = 18.dp, vertical = 10.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(wikiResults, key = { it.url }) { hit ->
                    Surface(Modifier.fillMaxWidth().clickable { openExternal(context, hit.url) }, shape = RoundedCornerShape(18.dp), color = MaterialTheme.colorScheme.surface) {
                        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                            Text("WIKIPEDIA · KNOWLEDGE", color = accent, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                            Text(hit.title, color = Ink, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                            Text(hit.snippet, color = MutedInk, fontSize = 10.sp, lineHeight = 15.sp)
                        }
                    }
                }
            }
        } else {
            Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(start = 17.dp, end = 17.dp, bottom = 10.dp), horizontalArrangement = Arrangement.spacedBy(13.dp)) {
                DiscoveryCategories.all.forEach { category ->
                    Column(Modifier.width(62.dp).clickable {
                        selectedCategory = category
                        if (destination == NewsDestination.SAVED) destination = NewsDestination.TRENDING
                    }, horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        Surface(Modifier.size(49.dp), shape = CircleShape,
                            color = if (selectedCategory == category) accent.copy(alpha = .13f) else MaterialTheme.colorScheme.surface,
                            border = androidx.compose.foundation.BorderStroke(if (selectedCategory == category) 1.5.dp else 1.dp,
                                if (selectedCategory == category) accent.copy(alpha = .65f) else MaterialTheme.colorScheme.outlineVariant)) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(newsCategoryIcon(category), null, tint = if (selectedCategory == category) accent else Ink, modifier = Modifier.size(20.dp))
                            }
                        }
                        Text(category, color = if (selectedCategory == category) accent else MutedInk, fontSize = 7.sp,
                            fontWeight = if (selectedCategory == category) FontWeight.Bold else FontWeight.Medium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
            }
            LazyColumn(
                Modifier.weight(1f).fillMaxWidth(),
                contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 3.dp, bottom = 18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (destination == NewsDestination.TRENDING && selectedCategory == "For You" && featured != null) {
                    item {
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Text("TOP STORY", color = accent, fontSize = 8.sp, letterSpacing = 1.25.sp, fontWeight = FontWeight.ExtraBold)
                            Spacer(Modifier.weight(1f))
                            Text("LIVE FROM PUBLISHERS", color = MutedInk, fontSize = 7.sp, letterSpacing = .7.sp, fontWeight = FontWeight.Bold)
                        }
                        FeaturedNewsCard(featured, onClick = { selectedArticle = featured })
                    }
                }
                if (destination == NewsDestination.TRENDING && !showWikipedia && articles.isNotEmpty()) {
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                            Text("YOUR DAILY EDITION", color = Ink, fontSize = 14.sp, fontWeight = FontWeight.Bold, fontFamily = AircobFonts.manrope)
                            Text("A concise front page assembled from current publisher feeds. Open any story to see its available summary and source.", color = MutedInk, fontSize = 9.sp, lineHeight = 14.sp)
                        }
                    }
                }
                val itemsToShow = if (destination == NewsDestination.TRENDING && selectedCategory == "For You") latest else visibleArticles
                if (loading && articles.isEmpty()) {
                    item { Box(Modifier.fillMaxWidth().padding(36.dp), contentAlignment = Alignment.Center) { CircularProgressIndicator() } }
                } else if (itemsToShow.isEmpty()) {
                    item {
                        Column(Modifier.fillMaxWidth().padding(vertical = 34.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Outlined.Newspaper, null, tint = MutedInk, modifier = Modifier.size(31.dp))
                            Text(error ?: if (destination == NewsDestination.SAVED) "Your saved stories will appear here." else "No stories match this section yet.", color = MutedInk, fontSize = 11.sp)
                            TextButton(onClick = { refresh(true) }) { Text("Refresh news", color = accent) }
                        }
                    }
                } else {
                    items(itemsToShow, key = { it.id }) { article ->
                        LatestNewsRow(article, repository.isSaved(article.id),
                            onClick = { selectedArticle = article },
                            onSave = { repository.toggleSaved(article); savedVersion++ })
                    }
                }
                item {
                    Text("Stories remain the property of their publishers. Aircob displays publisher-provided metadata and links to the original reporting. Images are shown only when an article feed supplies a usable image URL.",
                        Modifier.fillMaxWidth().padding(vertical = 8.dp), color = MutedInk, fontSize = 8.sp, lineHeight = 12.sp)
                }
            }
        }
        NewsBottomNavigation(destination, savedArticles.size, onSelect = { selectedDestination ->
            if (selectedDestination == NewsDestination.PROFILE) {
                onOpenProfile()
            } else {
                destination = selectedDestination
                if (selectedDestination == NewsDestination.SEARCH) showWikipedia = false
                if (selectedDestination == NewsDestination.SAVED) { selectedCategory = "For You"; showWikipedia = false }
                if (selectedDestination == NewsDestination.TRENDING) { showWikipedia = false; selectedCategory = "For You" }
            }
        })
    }
}

@Composable
private fun FeaturedNewsCard(article: DiscoveryArticle, onClick: () -> Unit) {
    Surface(Modifier.fillMaxWidth().height(315.dp).clickable(onClick = onClick), shape = RoundedCornerShape(24.dp), color = MaterialTheme.colorScheme.surface) {
        Box {
            NewsArticleImage(article.imageUrl, Modifier.fillMaxSize())
            Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color.Black.copy(alpha = .02f), Color.Black.copy(alpha = .18f), Color.Black.copy(alpha = .88f)))))
            Column(Modifier.align(Alignment.BottomStart).padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(article.category.uppercase(Locale.getDefault()), color = Color(0xFFFFC887), fontSize = 8.sp, letterSpacing = 1.3.sp, fontWeight = FontWeight.ExtraBold)
                Text(article.title, color = Color.White, fontSize = 22.sp, lineHeight = 28.sp, fontWeight = FontWeight.Bold, fontFamily = AircobFonts.manrope, maxLines = 4, overflow = TextOverflow.Ellipsis)
                Text("${article.source}  ·  ${relativeTime(article.publishedAt)}", color = Color.White.copy(alpha = .77f), fontSize = 9.sp, fontFamily = AircobFonts.dmSans)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("READ STORY", color = Color.White, fontSize = 8.sp, letterSpacing = 1.sp, fontWeight = FontWeight.Bold)
                    Icon(Icons.Outlined.ArrowOutward, null, tint = Color.White, modifier = Modifier.padding(start = 5.dp).size(13.dp))
                }
            }
            Surface(Modifier.align(Alignment.TopEnd).padding(13.dp), shape = CircleShape, color = Color.Black.copy(alpha = .35f)) {
                Text("01", Modifier.padding(horizontal = 10.dp, vertical = 6.dp), color = Color.White, fontSize = 8.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun LatestNewsRow(article: DiscoveryArticle, saved: Boolean, onClick: () -> Unit, onSave: () -> Unit) {
    Surface(Modifier.fillMaxWidth().clickable(onClick = onClick), shape = RoundedCornerShape(18.dp), color = MaterialTheme.colorScheme.surface,
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)) {
        Row(Modifier.padding(10.dp), horizontalArrangement = Arrangement.spacedBy(11.dp), verticalAlignment = Alignment.CenterVertically) {
            NewsArticleImage(article.imageUrl, Modifier.size(91.dp, 83.dp).clip(RoundedCornerShape(13.dp)))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(article.category.uppercase(Locale.getDefault()), color = MaterialTheme.colorScheme.primary, fontSize = 7.sp, letterSpacing = .6.sp, fontWeight = FontWeight.ExtraBold)
                Text(article.title, color = Ink, fontSize = 11.sp, lineHeight = 15.sp, fontWeight = FontWeight.Bold, maxLines = 3, overflow = TextOverflow.Ellipsis, fontFamily = AircobFonts.manrope)
                Text("${article.source} · ${relativeTime(article.publishedAt)}", color = MutedInk, fontSize = 8.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            IconButton(onClick = onSave, modifier = Modifier.size(32.dp)) {
                Icon(if (saved) Icons.Outlined.BookmarkAdded else Icons.Outlined.BookmarkBorder,
                    if (saved) "Remove bookmark" else "Save story", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(17.dp))
            }
        }
    }
}

@Composable
private fun NewsArticleDetail(
    article: DiscoveryArticle,
    related: List<DiscoveryArticle>,
    saved: Boolean,
    onBack: () -> Unit,
    onToggleSaved: () -> Unit,
    onOpenArticle: (DiscoveryArticle) -> Unit
) {
    val context = LocalContext.current
    Column(Modifier.fillMaxSize().background(Paper)) {
        Box(Modifier.fillMaxWidth().height(330.dp)) {
            NewsArticleImage(article.imageUrl, Modifier.fillMaxSize())
            Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color.Black.copy(alpha = .18f), Color.Black.copy(alpha = .02f), Color.Black.copy(alpha = .38f)))))
            Row(Modifier.fillMaxWidth().padding(top = WindowInsets.statusBars.asPaddingValues().calculateTopPadding() + 7.dp, start = 13.dp, end = 13.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                Surface(shape = CircleShape, color = Color.Black.copy(alpha = .35f), modifier = Modifier.size(38.dp).clickable(onClick = onBack)) {
                    Box(contentAlignment = Alignment.Center) { Icon(Icons.Outlined.ArrowBack, "Back", tint = Color.White) }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                    Surface(shape = CircleShape, color = Color.Black.copy(alpha = .35f), modifier = Modifier.size(38.dp).clickable(onClick = onToggleSaved)) {
                        Box(contentAlignment = Alignment.Center) { Icon(if (saved) Icons.Outlined.BookmarkAdded else Icons.Outlined.BookmarkBorder, "Bookmark story", tint = Color.White) }
                    }
                    Surface(shape = CircleShape, color = Color.Black.copy(alpha = .35f), modifier = Modifier.size(38.dp).clickable {
                        runCatching { context.startActivity(Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, "${article.title}\n${article.url}").let { Intent.createChooser(it, "Share story") }) }
                    }) { Box(contentAlignment = Alignment.Center) { Icon(Icons.Outlined.Share, "Share story", tint = Color.White) } }
                }
            }
        }
        Column(Modifier.fillMaxSize().offset(y = (-37).dp).clip(RoundedCornerShape(topStart = 29.dp, topEnd = 29.dp))
            .background(MaterialTheme.colorScheme.surface).verticalScroll(rememberScrollState()).padding(horizontal = 19.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(11.dp)) {
            Text(article.category.uppercase(Locale.getDefault()), color = MaterialTheme.colorScheme.primary, fontSize = 8.sp, letterSpacing = 1.15.sp, fontWeight = FontWeight.ExtraBold)
            Text(article.title, Modifier.semantics { heading() }, color = Ink, fontSize = 22.sp, lineHeight = 28.sp, fontWeight = FontWeight.Bold, fontFamily = AircobFonts.manrope)
            Text("${article.source}  ·  ${formatPublished(article.publishedAt)}", color = MutedInk, fontSize = 9.sp, fontFamily = AircobFonts.dmSans)
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                Icon(Icons.Outlined.Schedule, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(15.dp))
                Text("${readingMinutes(article.summary)} min read · Publisher summary", color = MutedInk, fontSize = 8.sp)
                Spacer(Modifier.weight(1f))
                TextButton(onClick = { runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(article.url))) } }) { Text("Original source ↗", fontSize = 9.sp) }
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Text("THE STORY", color = MaterialTheme.colorScheme.primary, fontSize = 8.sp, letterSpacing = 1.15.sp, fontWeight = FontWeight.ExtraBold)
            Text(article.summary.ifBlank { "The publisher did not provide a readable article summary in its feed. Open the original source to read the complete report." },
                color = Ink, fontSize = 13.sp, lineHeight = 21.sp, fontFamily = AircobFonts.dmSans)
            Surface(shape = RoundedCornerShape(15.dp), color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = .7f)) {
                Column(Modifier.padding(13.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("Publisher attribution", color = Ink, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    Text("This is a publisher-feed preview. The complete article, corrections, and context remain on ${article.source}.", color = MutedInk, fontSize = 9.sp, lineHeight = 14.sp)
                }
            }
            if (related.isNotEmpty()) {
                Text("MORE FROM ${article.category.uppercase(Locale.getDefault())}", color = Ink, fontSize = 10.sp, letterSpacing = .8.sp, fontWeight = FontWeight.Bold)
                related.forEach { item ->
                    Row(Modifier.fillMaxWidth().clickable { onOpenArticle(item) }, verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                        NewsArticleImage(item.imageUrl, Modifier.size(61.dp).clip(RoundedCornerShape(10.dp)))
                        Text(item.title, Modifier.weight(1f), color = Ink, fontSize = 10.sp, lineHeight = 14.sp, fontWeight = FontWeight.SemiBold, maxLines = 3)
                        Icon(Icons.Outlined.ChevronRight, null, tint = MutedInk)
                    }
                }
            }
            Spacer(Modifier.height(26.dp))
        }
    }
}

@Composable
private fun NewsArticleImage(imageUrl: String?, modifier: Modifier = Modifier) {
    val bitmap by produceState<Bitmap?>(initialValue = imageUrl?.let(NewsImageCache::get), imageUrl) {
        value = imageUrl?.let(NewsImageCache::get)
        if (!imageUrl.isNullOrBlank() && value == null) {
            value = withContext(Dispatchers.IO) { NewsImageCache.load(imageUrl) }
        }
    }
    if (bitmap != null) {
        Image(bitmap!!.asImageBitmap(), contentDescription = "Article photograph", modifier = modifier, contentScale = ContentScale.Crop)
    } else {
        Box(modifier.background(Brush.linearGradient(listOf(Color(0xFF344D63), Color(0xFF758A92), Color(0xFFB2A28A))))) {
            Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color.Transparent, Color.Black.copy(alpha = .20f)))))
            Icon(Icons.Outlined.Public, null, tint = Color.White.copy(alpha = .58f), modifier = Modifier.align(Alignment.Center).size(31.dp))
        }
    }
}

private object NewsImageCache {
    private val cache = object : LruCache<String, Bitmap>(12 * 1024 * 1024) {
        override fun sizeOf(key: String, value: Bitmap): Int = value.byteCount
    }
    fun get(url: String): Bitmap? = cache.get(url)
    fun load(rawUrl: String): Bitmap? {
        cache.get(rawUrl)?.let { return it }
        val uri = runCatching { java.net.URI(rawUrl) }.getOrNull() ?: return null
        if (!uri.scheme.equals("https", true) && !uri.scheme.equals("http", true)) return null
        val connection = (URL(rawUrl).openConnection() as HttpURLConnection).apply {
            connectTimeout = 7000
            readTimeout = 9000
            instanceFollowRedirects = true
            setRequestProperty("User-Agent", "Aircob/1.0 (Android News Reader)")
            setRequestProperty("Accept", "image/avif,image/webp,image/*;q=0.9,*/*;q=0.5")
        }
        return try {
            if (connection.responseCode !in 200..299) return null
            val declaredLength = connection.contentLengthLong
            if (declaredLength > MAX_IMAGE_BYTES) return null
            val buffer = java.io.ByteArrayOutputStream()
            connection.inputStream.use { input ->
                val chunk = ByteArray(16 * 1024)
                var total = 0
                while (true) {
                    val read = input.read(chunk)
                    if (read < 0) break
                    total += read
                    if (total > MAX_IMAGE_BYTES) return null
                    buffer.write(chunk, 0, read)
                }
            }
            val bytes = buffer.toByteArray()
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeByteArray(bytes, 0, bytes.size, bounds)
            if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null
            var sample = 1
            while (bounds.outWidth / sample > 1200 || bounds.outHeight / sample > 1200) sample *= 2
            val bitmap = BitmapFactory.decodeByteArray(bytes, 0, bytes.size,
                BitmapFactory.Options().apply { inSampleSize = sample.coerceAtLeast(1) })
            if (bitmap != null && bitmap.byteCount <= MAX_IMAGE_BYTES) cache.put(rawUrl, bitmap)
            bitmap
        } catch (_: Exception) { null } finally { connection.disconnect() }
    }

    private const val MAX_IMAGE_BYTES = 12 * 1024 * 1024
}

@Composable
private fun NewsFilter(label: String, selected: Boolean, onClick: () -> Unit) {
    val accent = MaterialTheme.colorScheme.primary
    Surface(Modifier.clip(CircleShape).clickable(onClick = onClick), shape = CircleShape,
        color = if (selected) accent else MaterialTheme.colorScheme.surface,
        border = androidx.compose.foundation.BorderStroke(1.dp, if (selected) accent else MaterialTheme.colorScheme.outlineVariant)) {
        Text(label, Modifier.padding(horizontal = 12.dp, vertical = 8.dp), color = if (selected) Color.White else Ink, fontSize = 8.sp, fontWeight = FontWeight.Bold, fontFamily = AircobFonts.manrope)
    }
}

@Composable
private fun NewsBottomNavigation(destination: NewsDestination, savedCount: Int, onSelect: (NewsDestination) -> Unit) {
    Surface(color = MaterialTheme.colorScheme.surface, tonalElevation = 4.dp) {
        Row(Modifier.fillMaxWidth().navigationBarsPadding().padding(horizontal = 8.dp, vertical = 7.dp), horizontalArrangement = Arrangement.SpaceEvenly) {
            NewsNavItem("Trending", Icons.Outlined.Whatshot, destination == NewsDestination.TRENDING) { onSelect(NewsDestination.TRENDING) }
            NewsNavItem("Search", Icons.Outlined.Search, destination == NewsDestination.SEARCH) { onSelect(NewsDestination.SEARCH) }
            NewsNavItem("Categories", Icons.Outlined.GridView, destination == NewsDestination.CATEGORIES) { onSelect(NewsDestination.CATEGORIES) }
            NewsNavItem("Saved${if (savedCount > 0) " · $savedCount" else ""}", Icons.Outlined.BookmarkBorder, destination == NewsDestination.SAVED) { onSelect(NewsDestination.SAVED) }
            NewsNavItem("Profile", Icons.Outlined.PersonOutline, destination == NewsDestination.PROFILE) { onSelect(NewsDestination.PROFILE) }
        }
    }
}

@Composable
private fun NewsNavItem(label: String, icon: androidx.compose.ui.graphics.vector.ImageVector, selected: Boolean, onClick: () -> Unit) {
    val accent = MaterialTheme.colorScheme.primary
    Column(Modifier.clickable(onClick = onClick).padding(horizontal = 4.dp, vertical = 2.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Icon(icon, null, tint = if (selected) accent else MutedInk, modifier = Modifier.size(18.dp))
        Text(label, color = if (selected) accent else MutedInk, fontSize = 7.sp, fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium)
    }
}

@Composable
private fun NewsArticlePlaceholder() { }

private fun newsCategoryIcon(category: String) = when (category) {
    "Nigeria" -> Icons.Outlined.Flag
    "World" -> Icons.Outlined.Public
    "Politics" -> Icons.Outlined.AccountBalance
    "Culture" -> Icons.Outlined.Palette
    "Lifestyle" -> Icons.Outlined.SelfImprovement
    "Business", "Retail", "Shopping" -> Icons.Outlined.BusinessCenter
    "Marketing" -> Icons.Outlined.Campaign
    "Entertainment" -> Icons.Outlined.Movie
    "Technology", "Gaming" -> Icons.Outlined.Memory
    "Science" -> Icons.Outlined.Science
    "Sports" -> Icons.Outlined.SportsSoccer
    else -> Icons.Outlined.AutoAwesome
}

private fun openExternal(context: Context, url: String) {
    runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))) }
}

private fun relativeTime(time: Long): String {
    if (time <= 0L) return "Latest"
    val diff = (System.currentTimeMillis() - time).coerceAtLeast(0L)
    val minutes = diff / 60_000L
    return when { minutes < 1 -> "Just now"; minutes < 60 -> "${minutes}m ago"; minutes < 1440 -> "${minutes / 60}h ago"; else -> SimpleDateFormat("d MMM", Locale.getDefault()).format(Date(time)) }
}

private fun formatPublished(time: Long): String = if (time <= 0L) "Publication date unavailable" else SimpleDateFormat("EEE, d MMM yyyy · h:mm a", Locale.getDefault()).format(Date(time))
private fun readingMinutes(summary: String): Int = ((summary.trim().split(Regex("\\s+")).size / 200.0).toInt() + 1).coerceAtLeast(1)
