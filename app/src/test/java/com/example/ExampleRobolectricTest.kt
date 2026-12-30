package com.example

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w411dp-h891dp-xxhdpi")
class ExampleRobolectricTest {

  @get:Rule
  val composeTestRule = createAndroidComposeRule<MainActivity>()

  @Test
  fun `read string from context`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertTrue("Expected non-blank app_name", appName.isNotBlank())
  }

  @Test
  fun `main screen renders key retro radio controls`() {
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("power_button").assertIsDisplayed()
    composeTestRule.onNodeWithTag("language_dropdown").assertIsDisplayed()
    composeTestRule.onNodeWithTag("tuning_slider").assertIsDisplayed()
    composeTestRule.onNodeWithTag("volume_slider").assertIsDisplayed()
    composeTestRule.onNodeWithTag("search_open_button").assertIsDisplayed()
    composeTestRule.onNodeWithTag("sleep_timer_button").assertIsDisplayed()
    composeTestRule.onNodeWithTag("noise_toggle_button").assertIsDisplayed()
    composeTestRule.onNodeWithTag("privacy_button").assertIsDisplayed()
  }

  @Test
  fun `formatSleepTimer formats minutes and hours properly`() {
    org.junit.Assert.assertEquals("15:00", com.example.ui.formatSleepTimer(15 * 60_000L))
    org.junit.Assert.assertEquals("00:45", com.example.ui.formatSleepTimer(45_000L))
    org.junit.Assert.assertEquals("1:05:10", com.example.ui.formatSleepTimer((3600 + 5 * 60 + 10) * 1000L))
  }
}
