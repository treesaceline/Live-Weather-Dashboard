package com.example.ui

import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.outlined.Air
import androidx.compose.material.icons.outlined.Navigation
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.WaterDrop
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.api.CurrentWeather
import com.example.data.api.GeocodingResult

@Composable
fun getWeatherGradient(styleKey: String, isDark: Boolean): Brush {
    val startColor: Color
    val endColor: Color

    if (isDark) {
        when (styleKey) {
            "clear", "mainly_clear" -> {
                startColor = Color(0xFF1E3A8A)
                endColor = Color(0xFF111827)
            }
            "partly_cloudy", "overcast", "fog" -> {
                startColor = Color(0xFF374151)
                endColor = Color(0xFF1F2937)
            }
            "drizzle", "rain_slight", "rain", "rain_heavy", "showers", "showers_heavy", "thunderstorm" -> {
                startColor = Color(0xFF0F172A)
                endColor = Color(0xFF020617)
            }
            "snow", "snow_heavy", "freezing" -> {
                startColor = Color(0xFF1E293B)
                endColor = Color(0xFF0F172A)
            }
            else -> {
                startColor = Color(0xFF18181B)
                endColor = Color(0xFF09090B)
            }
        }
    } else {
        when (styleKey) {
            "clear", "mainly_clear" -> {
                startColor = Color(0xFFFFD166)
                endColor = Color(0xFFEF476F)
            }
            "partly_cloudy", "overcast", "fog" -> {
                startColor = Color(0xFFE2E8F0)
                endColor = Color(0xFF94A3B8)
            }
            "drizzle", "rain_slight", "rain", "rain_heavy", "showers", "showers_heavy", "thunderstorm" -> {
                startColor = Color(0xFF60A5FA)
                endColor = Color(0xFF1E3A8A)
            }
            "snow", "snow_heavy", "freezing" -> {
                startColor = Color(0xFFE0F2FE)
                endColor = Color(0xFF7DD3FC)
            }
            else -> {
                startColor = Color(0xFFF4F4F5)
                endColor = Color(0xFFD4D4D8)
            }
        }
    }

    return Brush.verticalGradient(colors = listOf(startColor, endColor))
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WeatherScreen(
    viewModel: WeatherViewModel,
    modifier: Modifier = Modifier
) {
    val searchQuery by viewModel.searchQuery.collectAsState()
    val uiState by viewModel.uiState.collectAsState()
    val isSearching by viewModel.isSearching.collectAsState()
    val searchHistory by viewModel.searchHistory.collectAsState()

    val focusManager = LocalFocusManager.current
    val isDark = isSystemInDarkTheme()

    val styleKey = when (val state = uiState) {
        is WeatherUiState.Success -> getWeatherCondition(state.weather.weatherCode).styleKey
        else -> "clear"
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(getWeatherGradient(styleKey, isDark))
            .windowInsetsPadding(WindowInsets.statusBars)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Header area
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 20.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Cloud,
                    contentDescription = null,
                    tint = if (isDark) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(32.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = "AURA",
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 2.sp
                    ),
                    color = if (isDark) Color.White else MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "WEATHER",
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontWeight = FontWeight.Light,
                        letterSpacing = 2.sp
                    ),
                    color = if (isDark) Color.White.copy(alpha = 0.8f) else MaterialTheme.colorScheme.onBackground.copy(alpha = 0.8f)
                )
            }

            // Search Panel Card
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (isDark) Color(0x33FFFFFF) else Color(0x99FFFFFF)
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                border = BorderStroke(1.dp, if (isDark) Color(0x1AFFFFFF) else Color(0x1A000000))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { viewModel.onSearchQueryChanged(it) },
                            placeholder = {
                                Text(
                                    "Enter a city (e.g., Thrissur, Paris)",
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            },
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = Color.Transparent,
                                unfocusedContainerColor = Color.Transparent,
                                focusedBorderColor = if (isDark) Color.White else MaterialTheme.colorScheme.primary,
                                unfocusedBorderColor = if (isDark) Color.White.copy(alpha = 0.3f) else Color.Black.copy(alpha = 0.2f)
                            ),
                            shape = RoundedCornerShape(16.dp),
                            keyboardOptions = KeyboardOptions(
                                imeAction = ImeAction.Search
                            ),
                            keyboardActions = KeyboardActions(
                                onSearch = {
                                    viewModel.search()
                                    focusManager.clearFocus()
                                }
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("city_search_input")
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Button(
                            onClick = {
                                viewModel.search()
                                focusManager.clearFocus()
                            },
                            shape = RoundedCornerShape(16.dp),
                            enabled = !isSearching,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isDark) Color.White else MaterialTheme.colorScheme.primary,
                                contentColor = if (isDark) Color.Black else Color.White
                            ),
                            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
                            modifier = Modifier
                                .testTag("search_button")
                                .height(56.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Search,
                                contentDescription = "Search button"
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = "Quick Search",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = if (isDark) Color.White.copy(alpha = 0.6f) else Color.Black.copy(alpha = 0.5f),
                        modifier = Modifier.padding(start = 2.dp, bottom = 6.dp)
                    )

                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(searchHistory) { city ->
                            AssistChip(
                                onClick = {
                                    viewModel.fetchWeather(city)
                                    focusManager.clearFocus()
                                },
                                label = { Text(city, style = MaterialTheme.typography.bodyMedium) },
                                colors = AssistChipDefaults.assistChipColors(
                                    containerColor = if (isDark) Color(0x1FFFFFFF) else Color(0x33000000),
                                    labelColor = if (isDark) Color.White else Color.Black
                                ),
                                border = null,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.testTag("quick_city_${city.lowercase()}")
                            )
                        }
                    }
                }
            }

            // Results UI View
            AnimatedContent(
                targetState = uiState,
                transitionSpec = {
                    fadeIn() togetherWith fadeOut()
                },
                label = "weatherStateContent"
            ) { state ->
                when (state) {
                    is WeatherUiState.Loading -> {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(320.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                CircularProgressIndicator(
                                    color = if (isDark) Color.White else MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.testTag("loading_spinner")
                                )
                                Spacer(modifier = Modifier.height(16.dp))
                                Text(
                                    text = "Reading the skies...",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = if (isDark) Color.White.copy(alpha = 0.8f) else Color.Black.copy(alpha = 0.6f)
                                )
                            }
                        }
                    }

                    is WeatherUiState.Error -> {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 12.dp),
                            shape = RoundedCornerShape(24.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = if (isDark) Color(0xFF451A1A) else Color(0xFFFDE8E8)
                            ),
                            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Warning,
                                    contentDescription = "Error notification icon",
                                    tint = if (isDark) Color(0xFFF87171) else Color(0xFFE11D48),
                                    modifier = Modifier.size(48.dp)
                                )
                                Spacer(modifier = Modifier.height(16.dp))
                                Text(
                                    text = "Oops! Location Not Found",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = if (isDark) Color(0xFFFCA5A5) else Color(0xFF9B1C1C),
                                    textAlign = TextAlign.Center
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = state.message,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = if (isDark) Color(0xFFFCA5A5).copy(alpha = 0.8f) else Color(0xFF9B1C1C).copy(alpha = 0.8f),
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.testTag("error_message")
                                )
                            }
                        }
                    }

                    is WeatherUiState.Success -> {
                        val condition = getWeatherCondition(state.weather.weatherCode)
                        SuccessWeatherLayout(
                            city = state.city,
                            weather = state.weather,
                            condition = condition,
                            isDark = isDark
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
            Text(
                text = "Powered by Free Open-Meteo & Geocoding APIs",
                style = MaterialTheme.typography.labelSmall,
                color = if (isDark) Color.White.copy(alpha = 0.4f) else Color.Black.copy(alpha = 0.4f),
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun SuccessWeatherLayout(
    city: GeocodingResult,
    weather: CurrentWeather,
    condition: WeatherConditionInfo,
    isDark: Boolean
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Core Meteor card
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp)
                .testTag("weather_main_card"),
            shape = RoundedCornerShape(32.dp),
            colors = CardDefaults.cardColors(
                containerColor = if (isDark) Color(0x26FFFFFF) else Color(0xCCD0E1F9)
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(
                        imageVector = Icons.Default.LocationOn,
                        contentDescription = "Location icon",
                        tint = if (isDark) Color(0xFFFFD166) else MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = city.name,
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontWeight = FontWeight.ExtraBold
                        ),
                        color = if (isDark) Color.White else Color.Black,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                val regionInfo = listOfNotNull(city.admin1, city.country).joinToString(", ")
                if (regionInfo.isNotEmpty()) {
                    Text(
                        text = regionInfo,
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                        color = if (isDark) Color.White.copy(alpha = 0.7f) else Color.Black.copy(alpha = 0.6f),
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = condition.emoji,
                        fontSize = 80.sp,
                        modifier = Modifier.padding(end = 12.dp)
                    )
                    Column(horizontalAlignment = Alignment.Start) {
                        Text(
                            text = "${weather.temperature.toInt()}°C",
                            style = MaterialTheme.typography.displayLarge.copy(
                                fontWeight = FontWeight.Black,
                                fontSize = 64.sp
                            ),
                            color = if (isDark) Color.White else Color.Black,
                            modifier = Modifier.testTag("weather_temperature")
                        )
                        Text(
                            text = condition.description,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.5.sp
                            ),
                            color = if (isDark) Color.White else Color.Black,
                            modifier = Modifier.testTag("weather_condition")
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
                HorizontalDivider(color = if (isDark) Color(0x1DFFFFFF) else Color(0x1D000000))
                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Schedule,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                        tint = if (isDark) Color.White.copy(alpha = 0.5f) else Color.Black.copy(alpha = 0.5f)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Updated: ${formatWeatherTime(weather.time)} UTC",
                        style = MaterialTheme.typography.bodySmall,
                        color = if (isDark) Color.White.copy(alpha = 0.6f) else Color.Black.copy(alpha = 0.6f)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Card(
                modifier = Modifier
                    .weight(1f)
                    .testTag("humidity_details_card"),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (isDark) Color(0x1AFFFFFF) else Color(0x80FFFFFF)
                ),
                border = BorderStroke(1.dp, if (isDark) Color(0x1BFFFFFF) else Color(0x1B000000))
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Outlined.WaterDrop,
                        contentDescription = "Humidity details icon",
                        tint = if (isDark) Color(0xFF60A5FA) else MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(28.dp)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "Humidity",
                        style = MaterialTheme.typography.titleSmall,
                        color = if (isDark) Color.White.copy(alpha = 0.6f) else Color.Black.copy(alpha = 0.5f)
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "${weather.humidity}%",
                        style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                        color = if (isDark) Color.White else Color.Black,
                        modifier = Modifier.testTag("weather_humidity")
                    )
                }
            }

            Card(
                modifier = Modifier
                    .weight(1f)
                    .testTag("wind_details_card"),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (isDark) Color(0x1AFFFFFF) else Color(0x80FFFFFF)
                ),
                border = BorderStroke(1.dp, if (isDark) Color(0x1BFFFFFF) else Color(0x1B000000))
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Air,
                        contentDescription = "Wind speed details icon",
                        tint = if (isDark) Color(0xFF34D399) else MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(28.dp)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "Wind Speed",
                        style = MaterialTheme.typography.titleSmall,
                        color = if (isDark) Color.White.copy(alpha = 0.6f) else Color.Black.copy(alpha = 0.5f)
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "${weather.windSpeed} km/h",
                        style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                        color = if (isDark) Color.White else Color.Black,
                        modifier = Modifier.testTag("weather_wind_speed")
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = Color.Transparent
            )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp),
                horizontalArrangement = Arrangement.SpaceAround,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Outlined.Navigation,
                        contentDescription = "Location coords",
                        tint = if (isDark) Color.White.copy(alpha = 0.4f) else Color.Black.copy(alpha = 0.4f),
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Lat: ${String.format("%.4f", city.latitude)}°",
                        style = MaterialTheme.typography.labelMedium,
                        color = if (isDark) Color.White.copy(alpha = 0.6f) else Color.Black.copy(alpha = 0.6f)
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Outlined.Navigation,
                        contentDescription = "Location coords",
                        tint = if (isDark) Color.White.copy(alpha = 0.4f) else Color.Black.copy(alpha = 0.4f),
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Lon: ${String.format("%.4f", city.longitude)}°",
                        style = MaterialTheme.typography.labelMedium,
                        color = if (isDark) Color.White.copy(alpha = 0.6f) else Color.Black.copy(alpha = 0.6f)
                    )
                }
            }
        }
    }
}

fun formatWeatherTime(timeString: String): String {
    return try {
        val parts = timeString.split("T")
        if (parts.size == 2) {
            val dateParts = parts[0].split("-")
            val time = parts[1]
            if (dateParts.size == 3) {
                val month = when (dateParts[1]) {
                    "01" -> "Jan"
                    "02" -> "Feb"
                    "03" -> "Mar"
                    "04" -> "Apr"
                    "05" -> "May"
                    "06" -> "Jun"
                    "07" -> "Jul"
                    "08" -> "Aug"
                    "09" -> "Sep"
                    "10" -> "Oct"
                    "11" -> "Nov"
                    "12" -> "Dec"
                    else -> dateParts[1]
                }
                val day = dateParts[2].toIntOrNull() ?: dateParts[2]
                "$month $day, $time"
            } else {
                timeString
            }
        } else {
            timeString
        }
    } catch (e: Exception) {
        timeString
    }
}
