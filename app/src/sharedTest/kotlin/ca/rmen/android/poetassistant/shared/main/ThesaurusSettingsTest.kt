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

package ca.rmen.android.poetassistant.shared.main

import android.content.Context
import android.os.Build
import androidx.compose.ui.test.junit4.v2.createEmptyComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.lifecycle.ViewModelProvider
import androidx.test.espresso.Espresso.pressBack
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.filters.LargeTest
import ca.rmen.android.poetassistant.R
import ca.rmen.android.poetassistant.main.CustomChecks.checkRhyme
import ca.rmen.android.poetassistant.main.CustomChecks.checkSynonym
import ca.rmen.android.poetassistant.main.NewMainActivity
import ca.rmen.android.poetassistant.main.Tab
import ca.rmen.android.poetassistant.main.TestAppUtils.addFilter
import ca.rmen.android.poetassistant.main.TestAppUtils.search
import ca.rmen.android.poetassistant.main.TestUiUtils.clickPreference
import ca.rmen.android.poetassistant.main.TestUiUtils.openMenuItem
import ca.rmen.android.poetassistant.main.TestUiUtils.swipeViewPagerLeft
import ca.rmen.android.poetassistant.main.dictionaries.rhymes.ui.composables.RHYMER_ITEM_ROW_TAG
import ca.rmen.android.poetassistant.main.dictionaries.thesaurus.ui.composables.THESAURUS_ITEM_ROW_TAG
import ca.rmen.android.poetassistant.main.dictionaries.thesaurus.ui.composables.THESAURUS_SCREEN_CONTENT_LIST_TAG
import ca.rmen.android.poetassistant.main.rules.PoetAssistantActivityTestRule
import ca.rmen.android.poetassistant.settings.SettingsScreenViewModel
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import dagger.hilt.android.testing.HiltTestApplication
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

@LargeTest
@HiltAndroidTest
@Config(application = HiltTestApplication::class)
@RunWith(AndroidJUnit4::class)
class ThesaurusSettingsTest {

    @get:Rule(order = 0)
    val hiltTestRule: HiltAndroidRule = HiltAndroidRule(this)

    @get:Rule(order = 1)
    val composeTestRule = createEmptyComposeRule()

    @get:Rule(order = 2)
    val activityTestRule: PoetAssistantActivityTestRule<NewMainActivity> =
        PoetAssistantActivityTestRule(NewMainActivity::class.java, true)



    @Test
    fun testReverseLookupEnabled() {
        // TODO only use the first branch after migrating the ViewPager to HorizontalPager
        if (Build.FINGERPRINT == "robolectric") {
            openMenuItem(composeTestRule, R.string.action_settings)
            clickPreference(composeTestRule, activityTestRule.activity, R.string.thesaurus_reverse_lookup_setting_title)
            pressBack()
        } else {
            val settingsScreenViewModel = ViewModelProvider(activityTestRule.activity)[SettingsScreenViewModel::class.java]
            settingsScreenViewModel.onThesaurusReverseLookupChanged(true)
        }
        swipeViewPagerLeft(1)
        search(composeTestRule, "mistake")
        checkSynonym(composeTestRule, "blunder")
    }

    @Test
    fun testReverseLookupDisabled() {
        swipeViewPagerLeft(1)
        search(composeTestRule, "mistake")
        // Wait for the results to load, then check that the reverse synonym
        // is not in the list.
        composeTestRule.waitUntil(timeoutMillis = 5_000) {
            composeTestRule.onAllNodesWithTag(THESAURUS_SCREEN_CONTENT_LIST_TAG).fetchSemanticsNodes().isNotEmpty()
        }
        composeTestRule.onNodeWithTag("${THESAURUS_ITEM_ROW_TAG}blunder").assertDoesNotExist()
    }

    @Test
    fun testFilterWithReverseLookupEnabled() {
        val context: Context = activityTestRule.activity
        // TODO only use the first branch after migrating the ViewPager to HorizontalPager
        if (Build.FINGERPRINT == "robolectric") {
            openMenuItem(composeTestRule, R.string.action_settings)
            clickPreference(composeTestRule, activityTestRule.activity, R.string.thesaurus_reverse_lookup_setting_title)
            pressBack()
        } else {
            val settingsScreenViewModel = ViewModelProvider(activityTestRule.activity)[SettingsScreenViewModel::class.java]
            settingsScreenViewModel.onThesaurusReverseLookupChanged(true)
        }
        search(composeTestRule, "number")
        addFilter(composeTestRule, context, Tab.RHYMER, "mistake", "bloomer")
        checkRhyme(composeTestRule, "blunder")
    }

    @Test
    fun testFilterWithReverseLookupDisabled() {
        val context: Context = activityTestRule.activity
        search(composeTestRule, "number")
        addFilter(composeTestRule, context, Tab.RHYMER, "mistake", null)
        composeTestRule.waitForIdle()
        composeTestRule
            .onNodeWithTag("${RHYMER_ITEM_ROW_TAG}blunder")
            .assertDoesNotExist()
    }
}
