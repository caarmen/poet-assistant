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

package ca.rmen.android.poetassistant.shared.main

import android.content.Context
import android.content.Intent
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.test.espresso.intent.Intents.intended
import androidx.test.espresso.intent.matcher.IntentMatchers.hasAction
import androidx.test.espresso.intent.matcher.IntentMatchers.hasExtra
import androidx.test.espresso.intent.matcher.IntentMatchers.hasType
import androidx.test.espresso.intent.rule.IntentsRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.filters.LargeTest
import ca.rmen.android.poetassistant.R
import ca.rmen.android.poetassistant.main.CustomChecks.checkAllStarredWords
import ca.rmen.android.poetassistant.main.MainActivity
import ca.rmen.android.poetassistant.main.TestAppUtils.clearStarredWords
import ca.rmen.android.poetassistant.main.TestAppUtils.search
import ca.rmen.android.poetassistant.main.TestAppUtils.starQueryWord
import ca.rmen.android.poetassistant.main.TestAppUtils.unStarQueryWord
import ca.rmen.android.poetassistant.main.TestUiUtils.clickPreference
import ca.rmen.android.poetassistant.main.TestUiUtils.openMenuItem
import ca.rmen.android.poetassistant.main.TestUiUtils.swipeViewPagerLeft
import ca.rmen.android.poetassistant.main.TestUiUtils.swipeViewPagerRight
import ca.rmen.android.poetassistant.main.dictionaries.rhymes.ui.composables.RHYMER_HEADER_STAR_TAG
import ca.rmen.android.poetassistant.main.dictionaries.rhymes.ui.composables.RHYMER_ITEM_STAR_TAG
import ca.rmen.android.poetassistant.main.dictionaries.thesaurus.ui.composables.THESAURUS_HEADER_STAR_TAG
import ca.rmen.android.poetassistant.main.favorites.ui.composables.FAVORITE_ITEM_STAR_TAG
import ca.rmen.android.poetassistant.main.rules.CleanupTestRule
import ca.rmen.android.poetassistant.settings.ui.composables.SETTINGS_TOP_BAR_TITLE_TAG
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import dagger.hilt.android.testing.HiltTestApplication
import org.hamcrest.Matchers.allOf
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

@LargeTest
@HiltAndroidTest
@Config(application = HiltTestApplication::class)
@RunWith(AndroidJUnit4::class)
class FavoritesTest {

    @get:Rule(order = 0)
    val hiltTestRule: HiltAndroidRule = HiltAndroidRule(this)

    @get:Rule(order = 1)
    val cleanupTestRule = CleanupTestRule()

    @get:Rule(order = 2)
    val composeTestRule = createAndroidComposeRule<MainActivity>()

    @get:Rule(order = 3)
    val intentsTestRule = IntentsRule()

    @Test
    fun favoritesTest() {
        val context: Context = composeTestRule.activity
        search(composeTestRule, "cheesecake")
        starQueryWord(composeTestRule, testTag= RHYMER_HEADER_STAR_TAG)
        composeTestRule.onNodeWithTag("${RHYMER_ITEM_STAR_TAG}ache").performClick()
        swipeViewPagerLeft(composeTestRule, 4)
        checkAllStarredWords(context, composeTestRule, "cheesecake", "ache")
        swipeViewPagerRight(composeTestRule, 3)
        unStarQueryWord(composeTestRule, testTag = THESAURUS_HEADER_STAR_TAG)
        swipeViewPagerLeft(composeTestRule, 3)
        checkAllStarredWords(context, composeTestRule, "ache")
        composeTestRule.onNodeWithTag("${FAVORITE_ITEM_STAR_TAG}ache").performClick()
        checkAllStarredWords(context, composeTestRule)
        swipeViewPagerRight(composeTestRule, 2)
        starQueryWord(composeTestRule)
        swipeViewPagerLeft(composeTestRule, 2)
        checkAllStarredWords(context, composeTestRule, "cheesecake")
        clearStarredWords(composeTestRule)
        checkAllStarredWords(context, composeTestRule)
    }

    @Test
    fun exportTest() {
        openMenuItem(composeTestRule, R.string.action_settings)
        composeTestRule.onNodeWithTag(SETTINGS_TOP_BAR_TITLE_TAG).assertIsDisplayed()
        clickPreference(composeTestRule, composeTestRule.activity, R.string.action_export_favorites)
        intended(
            allOf(
                hasAction(Intent.ACTION_CREATE_DOCUMENT),
                hasType("text/plain"),
            ),
        )
    }

    @Test
    fun importTest() {
        openMenuItem(composeTestRule, R.string.action_settings)
        composeTestRule.onNodeWithTag(SETTINGS_TOP_BAR_TITLE_TAG).assertIsDisplayed()
        clickPreference(composeTestRule, composeTestRule.activity, R.string.action_import_favorites)
        intended(
            allOf(
                hasAction(Intent.ACTION_OPEN_DOCUMENT),
                hasType("*/*"),
                hasExtra(Intent.EXTRA_MIME_TYPES, arrayOf("text/plain"))
            ),
        )
    }
}
