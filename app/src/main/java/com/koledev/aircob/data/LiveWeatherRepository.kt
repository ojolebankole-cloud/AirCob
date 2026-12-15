package com.koledev.aircob.data

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.location.Address
import android.location.Geocoder
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.core.content.ContextCompat
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.util.Locale
import kotlin.coroutines.resume
import kotlin.math.roundToInt

data class AircobHourlyForecast(
    val time: String,
    val temperature: Int,
    val precipitationProbability: Int,
    val weatherCode: Int
)

data class AircobDailyForecast(
    val date: String,
    val high: Int,
    val low: Int,
    val weatherCode: Int,
    val precipitationProbability: Int,
    val sunrise: String,
    val sunset: String
)

data class AircobWeatherSnapshot(
    val latitude: Double,
    val longitude: Double,
    val locationName: String,
    val countryName: String,
    val weatherTimeZone: String,
    val temperature: Int,
    val feelsLike: Int,
    val humidity: Int,
    val windSpeed: Int,
    val weatherCode: Int,
    val isDay: Boolean,
    val hourly: List<AircobHourlyForecast>,
    val daily: List<AircobDailyForecast>,
    val fetchedAtMillis: Long
)

object LiveWeatherRepository {
    private const val PREFS = "aircob_live_weather"
    private const val CACHE_KEY = "snapshot"
    private const val CONNECT_TIMEOUT_MS = 12_000
    private const val READ_TIMEOUT_MS = 12_000

    fun hasLocationPermission(context: Context): Boolean =
        ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED

    suspend fun getDeviceLocation(context: Context): Location? {
        val manager = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
        val fine = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
        val coarse = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
        if (!fine && !coarse) return null

        val providers = buildList {
            if (fine && manager.isProviderEnabled(LocationManager.GPS_PROVIDER)) add(LocationManager.GPS_PROVIDER)
            if (manager.isProviderEnabled(LocationManager.NETWORK_PROVIDER)) add(LocationManager.NETWORK_PROVIDER)
            if (isEmpty() && manager.isProviderEnabled(LocationManager.PASSIVE_PROVIDER)) add(LocationManager.PASSIVE_PROVIDER)
        }
        val lastKnown = providers.mapNotNull { provider ->
            runCatching { manager.getLastKnownLocation(provider) }.getOrNull()
        }.maxByOrNull { it.time }

        // A recent fix is more efficient and avoids keeping the GPS radio active unnecessarily.
        if (lastKnown != null && System.currentTimeMillis() - lastKnown.time < 10 * 60 * 1000L) {
            return lastKnown
        }
        if (providers.isEmpty()) return lastKnown

        return withTimeoutOrNull(15_000L) {
            suspendCancellableCoroutine { continuation ->
                val mainHandler = Handler(Looper.getMainLooper())
                lateinit var listener: LocationListener
                fun finish(location: Location?) {
                    if (continuation.isActive) continuation.resume(location)
                    runCatching { manager.removeUpdates(listener) }
                    mainHandler.removeCallbacksAndMessages(null)
                }
                listener = object : LocationListener {
                    override fun onLocationChanged(location: Location) {
                        finish(location)
                    }
                    @Deprecated("Deprecated by Android")
                    override fun onStatusChanged(provider: String?, status: Int, extras: Bundle?) = Unit
                    override fun onProviderEnabled(provider: String) = Unit
                    override fun onProviderDisabled(provider: String) = Unit
                }
                continuation.invokeOnCancellation {
                    runCatching { manager.removeUpdates(listener) }
                    mainHandler.removeCallbacksAndMessages(null)
                }
                providers.forEach { provider ->
                    runCatching {
                        manager.requestLocationUpdates(provider, 0L, 0f, listener, Looper.getMainLooper())
                    }
                }
                mainHandler.postDelayed({ finish(lastKnown) }, 14_000L)
            }
        } ?: lastKnown
    }

    suspend fun reverseGeocode(context: Context, latitude: Double, longitude: Double): Pair<String, String> =
        withContext(Dispatchers.IO) {
            runCatching {
                @Suppress("DEPRECATION")
                val address: Address? = Geocoder(context, Locale.getDefault())
                    .getFromLocation(latitude, longitude, 1)?.firstOrNull()
                val locality = address?.locality
                    ?: address?.subAdminArea
                    ?: address?.adminArea
                    ?: "Your area"
                val country = address?.countryName.orEmpty()
                locality to country
            }.getOrDefault("Your area" to "")
        }

    suspend fun fetchWeather(
        latitude: Double,
        longitude: Double,
        locationName: String,
        countryName: String
    ): AircobWeatherSnapshot = withContext(Dispatchers.IO) {
        val query = buildString {
            append("latitude=").append(latitude)
            append("&longitude=").append(longitude)
            append("&current=temperature_2m,relative_humidity_2m,apparent_temperature,is_day,weather_code,wind_speed_10m")
            append("&hourly=temperature_2m,precipitation_probability,weather_code")
            append("&daily=weather_code,temperature_2m_max,temperature_2m_min,sunrise,sunset,precipitation_probability_max")
            append("&forecast_days=5&timezone=auto&temperature_unit=celsius&wind_speed_unit=kmh")
        }
        val connection = (URL("https://api.open-meteo.com/v1/forecast?$query").openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = CONNECT_TIMEOUT_MS
            readTimeout = READ_TIMEOUT_MS
            setRequestProperty("Accept", "application/json")
            setRequestProperty("User-Agent", "Aircob-Android/1.0")
        }
        try {
            val response = connection.inputStream.bufferedReader().use { it.readText() }
            parseWeatherResponse(
                JSONObject(response), latitude, longitude, locationName, countryName,
                System.currentTimeMillis()
            )
        } finally {
            connection.disconnect()
        }
    }

    fun parseWeatherResponse(
        json: JSONObject,
        latitude: Double,
        longitude: Double,
        locationName: String,
        countryName: String,
        fetchedAtMillis: Long
    ): AircobWeatherSnapshot {
        val current = json.getJSONObject("current")
        val hourlyJson = json.getJSONObject("hourly")
        val dailyJson = json.getJSONObject("daily")
        val hourlyTimes = hourlyJson.getJSONArray("time")
        val currentTime = current.optString("time")
        val hourlyTemps = hourlyJson.getJSONArray("temperature_2m")
        val hourlyRain = hourlyJson.getJSONArray("precipitation_probability")
        val hourlyCodes = hourlyJson.getJSONArray("weather_code")
        val hourly = (0 until hourlyTimes.length()).mapNotNull { index ->
            runCatching {
                AircobHourlyForecast(
                    time = hourlyTimes.getString(index),
                    temperature = hourlyTemps.getDouble(index).roundToInt(),
                    precipitationProbability = hourlyRain.optInt(index, 0),
                    weatherCode = hourlyCodes.optInt(index, 0)
                )
            }.getOrNull()
        }.filter { it.time >= currentTime }.take(24)

        val dailyTimes = dailyJson.getJSONArray("time")
        val dailyHigh = dailyJson.getJSONArray("temperature_2m_max")
        val dailyLow = dailyJson.getJSONArray("temperature_2m_min")
        val dailyCodes = dailyJson.getJSONArray("weather_code")
        val dailyRain = dailyJson.getJSONArray("precipitation_probability_max")
        val sunrises = dailyJson.getJSONArray("sunrise")
        val sunsets = dailyJson.getJSONArray("sunset")
        val daily = (0 until dailyTimes.length()).mapNotNull { index ->
            runCatching {
                AircobDailyForecast(
                    date = dailyTimes.getString(index),
                    high = dailyHigh.getDouble(index).roundToInt(),
                    low = dailyLow.getDouble(index).roundToInt(),
                    weatherCode = dailyCodes.optInt(index, 0),
                    precipitationProbability = dailyRain.optInt(index, 0),
                    sunrise = sunrises.optString(index),
                    sunset = sunsets.optString(index)
                )
            }.getOrNull()
        }

        return AircobWeatherSnapshot(
            latitude = latitude,
            longitude = longitude,
            locationName = locationName,
            countryName = countryName,
            weatherTimeZone = json.optString("timezone", "UTC"),
            temperature = current.getDouble("temperature_2m").roundToInt(),
            feelsLike = current.getDouble("apparent_temperature").roundToInt(),
            humidity = current.getInt("relative_humidity_2m"),
            windSpeed = current.getDouble("wind_speed_10m").roundToInt(),
            weatherCode = current.getInt("weather_code"),
            isDay = current.optInt("is_day", 1) == 1,
            hourly = hourly,
            daily = daily,
            fetchedAtMillis = fetchedAtMillis
        )
    }

    fun readCached(context: Context): AircobWeatherSnapshot? = runCatching {
        val raw = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(CACHE_KEY, null) ?: return null
        val root = JSONObject(raw)
        val hourlyArray = root.getJSONArray("hourly")
        val dailyArray = root.getJSONArray("daily")
        val hourly = (0 until hourlyArray.length()).map { index ->
            val item = hourlyArray.getJSONObject(index)
            AircobHourlyForecast(item.getString("time"), item.getInt("temperature"), item.getInt("rain"), item.getInt("code"))
        }
        val daily = (0 until dailyArray.length()).map { index ->
            val item = dailyArray.getJSONObject(index)
            AircobDailyForecast(item.getString("date"), item.getInt("high"), item.getInt("low"), item.getInt("code"),
                item.getInt("rain"), item.getString("sunrise"), item.getString("sunset"))
        }
        AircobWeatherSnapshot(
            root.getDouble("lat"), root.getDouble("lon"), root.getString("location"), root.optString("country"),
            root.getString("timezone"), root.getInt("temperature"), root.getInt("feelsLike"), root.getInt("humidity"),
            root.getInt("wind"), root.getInt("code"), root.getBoolean("isDay"), hourly, daily, root.getLong("fetchedAt")
        )
    }.getOrNull()

    fun cache(context: Context, snapshot: AircobWeatherSnapshot) {
        runCatching {
            val root = JSONObject().apply {
                put("lat", snapshot.latitude); put("lon", snapshot.longitude)
                put("location", snapshot.locationName); put("country", snapshot.countryName)
                put("timezone", snapshot.weatherTimeZone); put("temperature", snapshot.temperature)
                put("feelsLike", snapshot.feelsLike); put("humidity", snapshot.humidity)
                put("wind", snapshot.windSpeed); put("code", snapshot.weatherCode)
                put("isDay", snapshot.isDay); put("fetchedAt", snapshot.fetchedAtMillis)
                put("hourly", org.json.JSONArray().apply {
                    snapshot.hourly.forEach { item ->
                        put(JSONObject().put("time", item.time).put("temperature", item.temperature)
                            .put("rain", item.precipitationProbability).put("code", item.weatherCode))
                    }
                })
                put("daily", org.json.JSONArray().apply {
                    snapshot.daily.forEach { item ->
                        put(JSONObject().put("date", item.date).put("high", item.high).put("low", item.low)
                            .put("code", item.weatherCode).put("rain", item.precipitationProbability)
                            .put("sunrise", item.sunrise).put("sunset", item.sunset))
                    }
                })
            }
            context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putString(CACHE_KEY, root.toString()).apply()
        }
    }

    fun conditionFor(code: Int): String = when (code) {
        0 -> "Clear sky"
        1 -> "Mainly clear"
        2 -> "Partly cloudy"
        3 -> "Overcast"
        45, 48 -> "Foggy"
        51, 53, 55 -> "Drizzle"
        56, 57 -> "Freezing drizzle"
        61, 63, 65 -> "Rain"
        66, 67 -> "Freezing rain"
        71, 73, 75, 77 -> "Snow"
        80, 81, 82 -> "Rain showers"
        85, 86 -> "Snow showers"
        95 -> "Thunderstorm"
        96, 99 -> "Thunderstorm with hail"
        else -> "Weather update"
    }

    fun insightFor(snapshot: AircobWeatherSnapshot): String {
        val nextRain = snapshot.hourly.firstOrNull()?.precipitationProbability ?: 0
        return when {
            nextRain >= 65 -> "Rain is likely soon. If you're heading out, consider taking an umbrella."
            snapshot.weatherCode in 95..99 -> "Thunderstorms are nearby. Stay alert and avoid exposed outdoor areas."
            snapshot.temperature >= 34 -> "It's a hot day. Take water breaks and limit long periods in direct sun."
            snapshot.windSpeed >= 30 -> "Breezy conditions are expected. Secure light outdoor items."
            snapshot.temperature <= 17 -> "A cooler spell is here. A light layer may make going out more comfortable."
            else -> "Conditions look fairly settled. A good moment to plan your next move."
        }
    }
}
