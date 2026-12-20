/*
 * Copyright (c) 2016-present Carmen Alvarez
 *
 * This file is part of Poet Assistant.
 *
 * Poet Assistant is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * Poet Assistant is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with Poet Assistant.  If not, see <http://www.gnu.org/licenses/>.
 */

package ca.rmen.android.poetassistant.settings

import android.app.Application
import android.content.ComponentName
import android.content.Intent
import android.content.IntentFilter
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import ca.rmen.android.poetassistant.R
import ca.rmen.android.poetassistant.main.MainActivity
import ca.rmen.android.poetassistant.main.TestUiUtils.openMenuItem
import ca.rmen.android.poetassistant.main.rules.CleanupTestRule
import ca.rmen.android.poetassistant.settings.ui.composables.SETTINGS_SYSTEM_TTS_SETTINGS_ROW_TAG
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import dagger.hilt.android.testing.HiltTestApplication
import org.junit.Assert
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Shadows
import org.robolectric.annotation.Config

@HiltAndroidTest
@Config(application = HiltTestApplication::class)
@RunWith(AndroidJUnit4::class)
class SettingsScrreenTest {
    @get:Rule(order = 0) val hiltTestRule = HiltAndroidRule(this)

    @get:Rule(order = 1) val cleanupTestRule = CleanupTestRule()

    @get:Rule(order = 2) val composeTestRule = createAndroidComposeRule<MainActivity>()

    companion object {
        private const val SYSTEM_TTS_SETTINGS_INTENT = "com.android.settings.TTS_SETTINGS"
    }

    @Before
    fun setup() {
        mockSystemSettingsApp()
    }

    @Test
    fun testSystemSettings() {
        val applicationContext = ApplicationProvider.getApplicationContext<Application>()
        openMenuItem(composeTestRule, R.string.action_settings)
        composeTestRule.waitForIdle()
        composeTestRule
            .onNodeWithTag(SETTINGS_SYSTEM_TTS_SETTINGS_ROW_TAG)
            .performScrollTo()
            .assertIsDisplayed()
            .performClick()
        val nextIntent = Shadows.shadowOf(applicationContext).nextStartedActivity
        Assert.assertNotNull(nextIntent)
        Assert.assertEquals(SYSTEM_TTS_SETTINGS_INTENT, nextIntent.action)
    }

    private fun mockSystemSettingsApp() {
        val applicationContext = ApplicationProvider.getApplicationContext<Application>()
        val shadowPackageManager = Shadows.shadowOf(applicationContext.packageManager)

        val componentName = ComponentName("com.example", "com.example.Example")
        shadowPackageManager.addActivityIfNotPresent(componentName)
        shadowPackageManager.addIntentFilterForActivity(
            componentName,
            IntentFilter(SYSTEM_TTS_SETTINGS_INTENT).apply {
                addCategory(Intent.CATEGORY_DEFAULT)
            },
        )
    }
}
