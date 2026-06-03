package com.example

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import com.example.data.api.CurrentWeather
import com.example.data.api.GeocodingResult
import com.example.ui.SuccessWeatherLayout
import com.example.ui.getWeatherCondition
import com.example.ui.theme.MyApplicationTheme
import com.github.takahirom.roborazzi.RobolectricDeviceQualifiers
import com.github.takahirom.roborazzi.captureRoboImage
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = RobolectricDeviceQualifiers.Pixel8, sdk = [36])
class GreetingScreenshotTest {

  @get:Rule val composeTestRule = createComposeRule()

  @Test
  fun greeting_screenshot() {
    composeTestRule.setContent {
      MyApplicationTheme {
        val city = GeocodingResult(
          id = 1254163,
          name = "Thrissur",
          latitude = 10.5167,
          longitude = 76.2167,
          country = "India",
          admin1 = "Kerala"
        )
        val weather = CurrentWeather(
          time = "2026-06-03T05:50",
          temperature = 28.5,
          humidity = 78,
          weatherCode = 3,
          windSpeed = 12.4
        )
        SuccessWeatherLayout(
          city = city,
          weather = weather,
          condition = getWeatherCondition(3),
          isDark = false
        )
      }
    }

    composeTestRule.waitForIdle()
    composeTestRule.onRoot().captureRoboImage(filePath = "src/test/screenshots/greeting.png")
  }
}
