package com.koledev.aircob.ui.components

import android.Manifest
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Air
import androidx.compose.material.icons.outlined.ExpandLess
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material.icons.outlined.MyLocation
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Thermostat
import androidx.compose.material.icons.outlined.WaterDrop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.koledev.aircob.data.AircobDailyForecast
import com.koledev.aircob.data.AircobHourlyForecast
import com.koledev.aircob.data.AircobWeatherSnapshot
import com.koledev.aircob.data.LiveWeatherRepository
import com.koledev.aircob.ui.theme.AircobFonts
import com.koledev.aircob.ui.theme.Ink
import com.koledev.aircob.ui.theme.MutedInk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale
import java.util.TimeZone

/** Inline location/date/time strip. It intentionally has no card background or border. */
@Composable
fun SmartHomeLocationInfo(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    var cachedWeather by remember { mutableStateOf<AircobWeatherSnapshot?>(null) }
    LaunchedEffect(context) {
        while (true) {
            cachedWeather = withContext(Dispatchers.IO) { LiveWeatherRepository.readCached(context) }
            delay(60_000L)
        }
    }
    val clock by produceState(initialValue = ZonedDateTime.now(), cachedWeather?.weatherTimeZone) {
        val zone = runCatching { java.time.ZoneId.of(cachedWeather?.weatherTimeZone ?: java.time.ZoneId.systemDefault().id) }
            .getOrDefault(java.time.ZoneId.systemDefault())
        while (true) {
            value = ZonedDateTime.now(zone)
            delay(30_000L)
        }
    }
    val zone = clock.zone
    val zoneLabel = TimeZone.getTimeZone(zone).getDisplayName(false, TimeZone.SHORT, Locale.getDefault())
    Row(
        modifier.fillMaxWidth().padding(horizontal = 22.dp, vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Icon(Icons.Outlined.Schedule, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(22.dp))
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                cachedWeather?.let { listOf(it.locationName, it.countryName).filter(String::isNotBlank).joinToString(", ") }
                    ?.takeIf(String::isNotBlank) ?: "Your local view",
                color = Ink, fontSize = 12.sp, fontWeight = FontWeight.Bold,
                fontFamily = AircobFonts.manrope, maxLines = 1, overflow = TextOverflow.Ellipsis
            )
            Text(clock.format(DateTimeFormatter.ofPattern("EEEE, d MMMM", Locale.getDefault())),
                color = MutedInk, fontSize = 9.sp, fontFamily = AircobFonts.dmSans)
            Text("${zone.id} · $zoneLabel", color = MutedInk, fontSize = 8.sp, fontFamily = AircobFonts.dmSans)
        }
        Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(1.dp)) {
            Text(clock.format(DateTimeFormatter.ofPattern("h:mm", Locale.getDefault())), color = Ink,
                fontSize = 21.sp, fontWeight = FontWeight.ExtraBold, fontFamily = AircobFonts.manrope)
            Text(clock.format(DateTimeFormatter.ofPattern("a", Locale.getDefault())).uppercase(Locale.getDefault()),
                color = MaterialTheme.colorScheme.primary, fontSize = 8.sp, fontWeight = FontWeight.Bold,
                fontFamily = AircobFonts.manrope)
        }
    }
}

/** Compact forecast preview which expands in place to the complete available forecast. */
@Composable
fun SmartHomeLiveInfo(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var weather by remember { mutableStateOf<AircobWeatherSnapshot?>(null) }
    var loading by remember { mutableStateOf(false) }
    var expanded by rememberSaveable { mutableStateOf(false) }
    var message by remember { mutableStateOf<String?>(null) }
    var permissionDenied by remember { mutableStateOf(false) }

    suspend fun refreshWeather() {
        loading = true
        message = null
        try {
            val location = LiveWeatherRepository.getDeviceLocation(context)
            if (location == null) {
                message = "A fresh location wasn't available. Turn on device location and try again."
            } else {
                val place = LiveWeatherRepository.reverseGeocode(context, location.latitude, location.longitude)
                val result = LiveWeatherRepository.fetchWeather(location.latitude, location.longitude, place.first, place.second)
                weather = result
                withContext(Dispatchers.IO) { LiveWeatherRepository.cache(context, result) }
                permissionDenied = false
            }
        } catch (_: Exception) {
            message = if (weather != null) "Couldn't refresh just now. Showing your last saved forecast."
            else "Weather couldn't load. Check your internet connection and try again."
        } finally { loading = false }
    }

    LaunchedEffect(Unit) {
        weather = withContext(Dispatchers.IO) { LiveWeatherRepository.readCached(context) }
        if (LiveWeatherRepository.hasLocationPermission(context) &&
            (weather == null || System.currentTimeMillis() - (weather?.fetchedAtMillis ?: 0L) > 30 * 60 * 1000L)) {
            refreshWeather()
        }
    }
    LaunchedEffect(weather?.fetchedAtMillis) {
        if (weather != null && LiveWeatherRepository.hasLocationPermission(context)) {
            delay(30 * 60 * 1000L)
            refreshWeather()
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { result ->
        val granted = result[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            result[Manifest.permission.ACCESS_COARSE_LOCATION] == true || LiveWeatherRepository.hasLocationPermission(context)
        if (granted) { permissionDenied = false; scope.launch { refreshWeather() } }
        else { permissionDenied = true; message = "Location access is off. You can still use Aircob; enable it when you want local weather." }
    }
    fun requestOrRefresh() {
        if (LiveWeatherRepository.hasLocationPermission(context)) scope.launch { refreshWeather() }
        else permissionLauncher.launch(arrayOf(Manifest.permission.ACCESS_COARSE_LOCATION, Manifest.permission.ACCESS_FINE_LOCATION))
    }

    val accent = MaterialTheme.colorScheme.primary
    val night = weather?.isDay == false
    val gradient = if (night) listOf(Color(0xFF25345D), Color(0xFF514B83)) else listOf(Color(0xFF347F9F), Color(0xFF6CB6AE))
    Surface(
        modifier.fillMaxWidth().animateContentSize(tween(360, easing = FastOutSlowInEasing)),
        shape = RoundedCornerShape(23.dp),
        color = MaterialTheme.colorScheme.surface,
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        shadowElevation = 1.dp
    ) {
        Column {
            Row(
                Modifier.fillMaxWidth().background(Brush.linearGradient(gradient))
                    .clip(RoundedCornerShape(23.dp)).clickable { if (weather != null) expanded = !expanded }
                    .padding(horizontal = 15.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(11.dp)
            ) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text("WEATHER · YOUR AREA", color = Color.White.copy(alpha = .72f), fontSize = 7.sp,
                        letterSpacing = 1.15.sp, fontWeight = FontWeight.Bold, fontFamily = AircobFonts.manrope)
                    Text(weather?.let { it.locationName.ifBlank { "Local weather" } } ?: "A forecast for your day",
                        color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold,
                        fontFamily = AircobFonts.manrope, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    if (weather != null) Text(LiveWeatherRepository.conditionFor(weather!!.weatherCode),
                        color = Color.White.copy(alpha = .84f), fontSize = 9.sp, fontFamily = AircobFonts.dmSans)
                    else Text(if (loading) "Finding your forecast…" else "Tap locate to see your weather",
                        color = Color.White.copy(alpha = .84f), fontSize = 9.sp, fontFamily = AircobFonts.dmSans)
                }
                if (weather != null) {
                    Text(weatherGlyph(weather!!.weatherCode, weather!!.isDay), fontSize = 30.sp)
                    Text("${weather!!.temperature}°", color = Color.White, fontSize = 31.sp,
                        fontWeight = FontWeight.Light, fontFamily = AircobFonts.manrope)
                    Icon(if (expanded) Icons.Outlined.ExpandLess else Icons.Outlined.ExpandMore,
                        contentDescription = if (expanded) "Collapse forecast" else "Expand forecast",
                        tint = Color.White, modifier = Modifier.size(18.dp))
                } else {
                    Surface(shape = CircleShape, color = Color.White.copy(alpha = .16f),
                        modifier = Modifier.size(38.dp).clickable(enabled = !loading, onClick = ::requestOrRefresh)) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Outlined.MyLocation, "Use my location", tint = Color.White, modifier = Modifier.size(19.dp))
                        }
                    }
                }
            }

            AnimatedVisibility(visible = expanded && weather != null, enter = expandVertically(tween(300)), exit = shrinkVertically(tween(230))) {
                Column(Modifier.padding(horizontal = 14.dp, vertical = 13.dp), verticalArrangement = Arrangement.spacedBy(11.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                        WeatherMetric(Icons.Outlined.Thermostat, "${weather!!.feelsLike}°", "Feels like")
                        WeatherMetric(Icons.Outlined.WaterDrop, "${weather!!.humidity}%", "Humidity")
                        WeatherMetric(Icons.Outlined.Air, "${weather!!.windSpeed} km/h", "Wind")
                    }
                    Text("Next hours", color = Ink, fontSize = 12.sp, fontWeight = FontWeight.Bold, fontFamily = AircobFonts.manrope)
                    Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        weather!!.hourly.take(8).forEach { HourlyWeatherPill(it) }
                    }
                    Surface(shape = RoundedCornerShape(15.dp), color = accent.copy(alpha = .075f)) {
                        Row(Modifier.padding(11.dp), verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("✦", color = accent, fontSize = 16.sp)
                            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text("Aircob weather insight", color = Ink, fontSize = 10.sp, fontWeight = FontWeight.Bold, fontFamily = AircobFonts.manrope)
                                Text(LiveWeatherRepository.insightFor(weather!!), color = MutedInk, fontSize = 9.sp, lineHeight = 14.sp, fontFamily = AircobFonts.dmSans)
                            }
                        }
                    }
                    Text("THE NEXT FIVE DAYS", color = MutedInk, fontSize = 8.sp, letterSpacing = 1.1.sp,
                        fontWeight = FontWeight.Bold, fontFamily = AircobFonts.manrope)
                    weather!!.daily.forEach { DailyWeatherRow(it) }
                    val sunrise = weather!!.daily.firstOrNull()?.sunrise?.substringAfter('T')
                    val sunset = weather!!.daily.firstOrNull()?.sunset?.substringAfter('T')
                    if (!sunrise.isNullOrBlank() && !sunset.isNullOrBlank()) {
                        Text("Sunrise $sunrise · Sunset $sunset", color = MutedInk, fontSize = 8.sp, fontFamily = AircobFonts.dmSans)
                    }
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Text("Weather data by Open-Meteo", Modifier.weight(1f).clickable { context.openExternal("https://open-meteo.com/") },
                            color = MutedInk, fontSize = 8.sp)
                        Text("Updated ${DateTimeFormatter.ofPattern("h:mm a", Locale.getDefault()).format(
                            java.time.Instant.ofEpochMilli(weather!!.fetchedAtMillis).atZone(zoneIdCompat(weather!!.weatherTimeZone)))}",
                            color = MutedInk, fontSize = 8.sp, fontFamily = AircobFonts.dmSans)
                    }
                }
            }
            if (message != null) {
                Text(message!!, Modifier.padding(horizontal = 14.dp, vertical = 9.dp), color = MutedInk,
                    fontSize = 9.sp, lineHeight = 13.sp, fontFamily = AircobFonts.dmSans)
            }
            if (permissionDenied) {
                TextButton(onClick = {
                    context.startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                        data = Uri.fromParts("package", context.packageName, null)
                    })
                }, modifier = Modifier.align(Alignment.End)) { Text("Open location settings", fontSize = 9.sp) }
            }
            if (weather != null) {
                TextButton(onClick = ::requestOrRefresh, enabled = !loading, modifier = Modifier.align(Alignment.End)) {
                    Icon(Icons.Outlined.Refresh, null, modifier = Modifier.size(13.dp)); Spacer(Modifier.width(4.dp))
                    Text(if (loading) "Updating…" else "Refresh", fontSize = 9.sp)
                }
            }
        }
    }
}

@Composable
private fun WeatherMetric(icon: ImageVector, value: String, label: String) {
    Surface(shape = RoundedCornerShape(12.dp), color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = .75f)) {
        Row(Modifier.padding(horizontal = 9.dp, vertical = 7.dp), verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)) {
            Icon(icon, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(13.dp))
            Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                Text(value, color = Ink, fontSize = 9.sp, fontWeight = FontWeight.Bold, fontFamily = AircobFonts.manrope)
                Text(label, color = MutedInk, fontSize = 7.sp, fontFamily = AircobFonts.dmSans)
            }
        }
    }
}

@Composable
private fun HourlyWeatherPill(item: AircobHourlyForecast) {
    val label = runCatching { LocalDateTime.parse(item.time).format(DateTimeFormatter.ofPattern("ha", Locale.getDefault())) }
        .getOrDefault(item.time.substringAfter('T').take(5))
    Surface(shape = RoundedCornerShape(13.dp), color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = .72f)) {
        Column(Modifier.width(55.dp).padding(vertical = 8.dp), horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(label, color = MutedInk, fontSize = 8.sp, fontFamily = AircobFonts.dmSans)
            Text(weatherGlyph(item.weatherCode, true), fontSize = 15.sp)
            Text("${item.temperature}°", color = Ink, fontSize = 10.sp, fontWeight = FontWeight.Bold, fontFamily = AircobFonts.manrope)
            if (item.precipitationProbability > 0) Text("${item.precipitationProbability}% rain", color = MaterialTheme.colorScheme.primary,
                fontSize = 6.sp, fontFamily = AircobFonts.dmSans)
        }
    }
}

@Composable
private fun DailyWeatherRow(item: AircobDailyForecast) {
    val dateLabel = runCatching { LocalDate.parse(item.date).format(DateTimeFormatter.ofPattern("EEE, d", Locale.getDefault())) }
        .getOrDefault(item.date)
    Row(Modifier.fillMaxWidth().padding(vertical = 3.dp), verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(dateLabel, Modifier.weight(1f), color = Ink, fontSize = 9.sp, fontWeight = FontWeight.SemiBold, fontFamily = AircobFonts.manrope)
        Text(weatherGlyph(item.weatherCode, true), fontSize = 14.sp)
        Text("${item.low}° / ${item.high}°", color = Ink, fontSize = 9.sp, fontFamily = AircobFonts.dmSans)
        Text("${item.precipitationProbability}% rain", color = MutedInk, fontSize = 7.sp, fontFamily = AircobFonts.dmSans)
    }
}

private fun weatherGlyph(code: Int, isDay: Boolean): String = when (code) {
    0 -> if (isDay) "☀️" else "🌙"
    1, 2 -> if (isDay) "🌤️" else "☁️"
    3 -> "☁️"
    45, 48 -> "🌫️"
    in 51..67 -> "🌧️"
    in 71..77 -> "❄️"
    in 80..82 -> "🌦️"
    in 85..86 -> "🌨️"
    in 95..99 -> "⛈️"
    else -> "🌤️"
}

private fun Context.openExternal(url: String) {
    runCatching { startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))) }
}

private fun zoneIdCompat(timeZoneId: String): java.time.ZoneId =
    runCatching { java.time.ZoneId.of(timeZoneId) }.getOrDefault(java.time.ZoneId.systemDefault())
