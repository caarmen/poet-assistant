/*
 * Copyright (c) 2017 Carmen Alvarez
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

package ca.rmen.android.poetassistant.main


import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isSelectable
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ActivityScenario
import androidx.test.espresso.IdlingRegistry
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.filters.LargeTest
import androidx.test.platform.app.InstrumentationRegistry.getInstrumentation
import androidx.test.runner.lifecycle.Stage
import ca.rmen.android.poetassistant.R
import ca.rmen.android.poetassistant.main.rules.ActivityStageIdlingResource
import ca.rmen.android.poetassistant.main.rules.RetryTestRule
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import org.junit.FixMethodOrder
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.junit.runners.MethodSorters

import ca.rmen.android.poetassistant.main.CustomChecks.checkFirstDefinition
import ca.rmen.android.poetassistant.main.TestUiUtils.checkTitleStripOrTab
import ca.rmen.android.poetassistant.main.TestUiUtils.clickPreference
import ca.rmen.android.poetassistant.main.TestUiUtils.openMenuItem
import ca.rmen.android.poetassistant.main.rules.CleanupTestRule

/**
 * Test for these issues:
 * https://github.com/caarmen/poet-assistant/issues/19
 * https://github.com/caarmen/poet-assistant/issues/81
 */
@LargeTest
@HiltAndroidTest
@FixMethodOrder(MethodSorters.NAME_ASCENDING)
@RunWith(AndroidJUnit4::class)
class TaskStackTest {

    @JvmField
    @Rule(order = 0)
    val hiltTestRule = HiltAndroidRule(this)

    @JvmField
    @Rule(order = 1)
    val retry = RetryTestRule()

    @get:Rule(order = 2)
    val cleanupTestRule = CleanupTestRule()

    @get:Rule(order = 3)
    val composeTestRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun dictionaryDeepLinkAfterThemeChangeTest() {
        deepLinkAfterThemeChangeTest("poetassistant://dictionary/muffin")
    }

    @Test
    fun queryDeepLinkAfterThemeChangeTest() {
        deepLinkAfterThemeChangeTest("poetassistant://query/muffin")
    }

    private fun deepLinkAfterThemeChangeTest(deepLinkUrl: String) {
        // Change the theme: launch MainActivity, navigate to Settings via UI
        ActivityScenario.launch(MainActivity::class.java).use {
            val context = getInstrumentation().targetContext
            openMenuItem(composeTestRule, R.string.action_settings)
            clickPreference(composeTestRule, context, R.string.pref_theme_title)
            composeTestRule.onNode(hasText(context.getString(R.string.pref_theme_value_auto)) and isSelectable()).assertIsSelected()
            composeTestRule.onNode(hasText(context.getString(R.string.pref_theme_value_dark)) and isSelectable()).performClick()

            // Open a deep link
            getInstrumentation().uiAutomation.executeShellCommand("am start -a android.intent.action.VIEW -d " + deepLinkUrl)

            // Wait for the MainActivity to appear
            val waitForMainActivity = ActivityStageIdlingResource(
                    MainActivity::class.java.name,
                    Stage.RESUMED)
            IdlingRegistry.getInstance().register(waitForMainActivity)

            // Check the results
            checkTitleStripOrTab(composeTestRule, R.string.tab_dictionary)
            checkFirstDefinition(composeTestRule, "a sweet quick bread baked in a cup-shaped pan")
            IdlingRegistry.getInstance().unregister(waitForMainActivity)
        }
    }
}
