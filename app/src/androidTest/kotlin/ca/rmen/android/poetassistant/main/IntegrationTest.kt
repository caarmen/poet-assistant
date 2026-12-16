/*
 * Copyright (c) 2017 - present Carmen Alvarez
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
import androidx.test.espresso.Espresso.pressBack
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.filters.LargeTest
import ca.rmen.android.poetassistant.R
import ca.rmen.android.poetassistant.main.TestUiUtils.clickPreference
import ca.rmen.android.poetassistant.main.TestUiUtils.openMenuItem
import ca.rmen.android.poetassistant.main.rules.CleanupTestRule
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@LargeTest
@HiltAndroidTest
@RunWith(AndroidJUnit4::class)
class IntegrationTest {

    @JvmField @Rule(order = 0) val hiltTestRule = HiltAndroidRule(this)

    @JvmField @Rule(order = 1) val cleanupTestRule = CleanupTestRule()

    @JvmField @Rule(order = 2) val composeTestRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun themeTest() {
        openMenuItem(composeTestRule, R.string.action_settings)
        clickPreference(composeTestRule, composeTestRule.activity, R.string.pref_theme_title)
        composeTestRule
            .onNode(
                hasText(composeTestRule.activity.getString(R.string.pref_theme_value_auto)) and
                    isSelectable(),
            )
            .assertIsSelected()
        composeTestRule
            .onNode(
                hasText(composeTestRule.activity.getString(R.string.pref_theme_value_dark)) and
                    isSelectable(),
            )
            .performClick()
        pressBack()

        openMenuItem(composeTestRule, R.string.action_settings)
        clickPreference(composeTestRule, composeTestRule.activity, R.string.pref_theme_title)
        composeTestRule
            .onNode(
                hasText(composeTestRule.activity.getString(R.string.pref_theme_value_dark)) and
                    isSelectable(),
            )
            .assertIsSelected()
        composeTestRule
            .onNode(
                hasText(composeTestRule.activity.getString(R.string.pref_theme_value_auto)) and
                    isSelectable(),
            )
            .performClick()
        pressBack()

        openMenuItem(composeTestRule, R.string.action_settings)
        clickPreference(composeTestRule, composeTestRule.activity, R.string.pref_theme_title)
        composeTestRule
            .onNode(
                hasText(composeTestRule.activity.getString(R.string.pref_theme_value_auto)) and
                    isSelectable(),
            )
            .assertIsSelected()
        composeTestRule
            .onNode(
                hasText(composeTestRule.activity.getString(R.string.pref_theme_value_light)) and
                    isSelectable(),
            )
            .performClick()
        pressBack()

        openMenuItem(composeTestRule, R.string.action_settings)
        clickPreference(composeTestRule, composeTestRule.activity, R.string.pref_theme_title)
    }
}
