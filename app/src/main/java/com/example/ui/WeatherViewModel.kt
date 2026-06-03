package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.api.CurrentWeather
import com.example.data.api.GeocodingResult
import com.example.data.api.WeatherApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface WeatherUiState {
    object Loading : WeatherUiState
    data class Success(
        val city: GeocodingResult,
        val weather: CurrentWeather,
        val searchHistory: List<String>
    ) : WeatherUiState
    data class Error(val message: String) : WeatherUiState
}

data class WeatherConditionInfo(
    val description: String,
    val emoji: String,
    val styleKey: String
)

fun getWeatherCondition(code: Int): WeatherConditionInfo {
    return when (code) {
        0 -> WeatherConditionInfo("Clear Sky", "☀️", "clear")
        1 -> WeatherConditionInfo("Mainly Clear", "🌤️", "mainly_clear")
        2 -> WeatherConditionInfo("Partly Cloudy", "⛅", "partly_cloudy")
        3 -> WeatherConditionInfo("Overcast", "☁️", "overcast")
        45 -> WeatherConditionInfo("Foggy", "🌫️", "fog")
        48 -> WeatherConditionInfo("Depositing Rime Fog", "🌫️", "fog")
        51 -> WeatherConditionInfo("Light Drizzle", "🌧️", "drizzle")
        53 -> WeatherConditionInfo("Moderate Drizzle", "🌧️", "drizzle")
        55 -> WeatherConditionInfo("Dense Drizzle", "🌧️", "drizzle")
        56, 57 -> WeatherConditionInfo("Freezing Drizzle", "🌧️❄️", "freezing")
        61 -> WeatherConditionInfo("Slight Rain", "🌦️", "rain_slight")
        63 -> WeatherConditionInfo("Moderate Rain", "🌧️", "rain")
        65 -> WeatherConditionInfo("Heavy Rain", "🌧️", "rain_heavy")
        66, 67 -> WeatherConditionInfo("Freezing Rain", "🌧️❄️", "freezing")
        71 -> WeatherConditionInfo("Slight Snowfall", "❄️", "snow")
        73 -> WeatherConditionInfo("Moderate Snowfall", "❄️", "snow")
        75 -> WeatherConditionInfo("Heavy Snowfall", "❄️", "snow_heavy")
        77 -> WeatherConditionInfo("Snow Grains", "❄️", "snow")
        80 -> WeatherConditionInfo("Slight Rain Showers", "🌦️", "showers")
        81 -> WeatherConditionInfo("Moderate Rain Showers", "🌦️", "showers")
        82 -> WeatherConditionInfo("Violent Rain Showers", "🌧️", "showers_heavy")
        85, 86 -> WeatherConditionInfo("Snow Showers", "🌨️", "snow")
        95 -> WeatherConditionInfo("Thunderstorm", "⛈️", "thunderstorm")
        96, 99 -> WeatherConditionInfo("Thunderstorm with Hail", "⛈️", "thunderstorm")
        else -> WeatherConditionInfo("Unknown", "✨", "unknown")
    }
}

class WeatherViewModel : ViewModel() {

    private val _uiState = MutableStateFlow<WeatherUiState>(WeatherUiState.Loading)
    val uiState = _uiState.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery = _searchQuery.asStateFlow()

    private val _isSearching = MutableStateFlow(false)
    val isSearching = _isSearching.asStateFlow()

    // Default quick-access or initial recent history of cities
    private val _searchHistory = MutableStateFlow(
        listOf("Thrissur", "Mumbai", "London", "Tokyo", "New York", "Paris")
    )
    val searchHistory = _searchHistory.asStateFlow()

    init {
        fetchWeather("Thrissur")
    }

    fun onSearchQueryChanged(query: String) {
        _searchQuery.value = query
    }

    fun search() {
        val query = _searchQuery.value.trim()
        if (query.isNotEmpty()) {
            fetchWeather(query)
        }
    }

    fun fetchWeather(cityName: String) {
        viewModelScope.launch {
            _uiState.value = WeatherUiState.Loading
            _isSearching.value = true
            try {
                // 1. Resolve coordinates using Open-Meteo Geocoding
                val geocodingResponse = WeatherApi.geocodingService.searchCity(cityName)
                val results = geocodingResponse.results
                if (results.isNullOrEmpty()) {
                    _uiState.value = WeatherUiState.Error(
                        "No city found named \"$cityName\". Let's try searching for another location!"
                    )
                    return@launch
                }

                val matchedCity = results.first()

                // 2. Fetch local weather forecasts for that coordinate
                val weatherResponse = WeatherApi.weatherService.getForecast(
                    latitude = matchedCity.latitude,
                    longitude = matchedCity.longitude
                )

                val currentWeather = weatherResponse.current
                if (currentWeather == null) {
                    _uiState.value = WeatherUiState.Error(
                        "We found \"${matchedCity.name}\", but real-time weather information is currently unavailable."
                    )
                    return@launch
                }

                // Append matched city to standard query-pill list history (max 8)
                val currentHistory = _searchHistory.value.toMutableList()
                val normalizedName = matchedCity.name
                if (currentHistory.contains(normalizedName)) {
                    currentHistory.remove(normalizedName)
                }
                currentHistory.add(0, normalizedName)
                if (currentHistory.size > 8) {
                    currentHistory.removeAt(currentHistory.lastIndex)
                }
                _searchHistory.value = currentHistory

                _uiState.value = WeatherUiState.Success(
                    city = matchedCity,
                    weather = currentWeather,
                    searchHistory = _searchHistory.value
                )
                _searchQuery.value = ""
            } catch (e: Exception) {
                _uiState.value = WeatherUiState.Error(
                    "Network error. Please check your internet connection and try again."
                )
            } finally {
                _isSearching.value = false
            }
        }
    }
}
