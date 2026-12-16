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
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.test.espresso.intent.Intents.intended
import androidx.test.espresso.intent.matcher.IntentMatchers.hasAction
import androidx.test.espresso.intent.matcher.IntentMatchers.hasExtra
import androidx.test.espresso.intent.rule.IntentsRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.filters.LargeTest
import ca.rmen.android.poetassistant.R
import ca.rmen.android.poetassistant.main.MainActivity
import ca.rmen.android.poetassistant.main.Tab
import ca.rmen.android.poetassistant.main.TestAppUtils.addFilter
import ca.rmen.android.poetassistant.main.TestAppUtils.search
import ca.rmen.android.poetassistant.main.TestAppUtils.typeAndSpeakPoem
import ca.rmen.android.poetassistant.main.TestUiUtils.openMenuItem
import ca.rmen.android.poetassistant.main.TestUiUtils.swipeViewPagerLeft
import ca.rmen.android.poetassistant.main.dictionaries.rhymes.ui.composables.RHYMER_ITEM_STAR_TAG
import ca.rmen.android.poetassistant.main.dictionaries.thesaurus.ui.composables.THESAURUS_SCREEN_CONTENT_LIST_TAG
import ca.rmen.android.poetassistant.main.rules.CleanupTestRule
import ca.rmen.android.poetassistant.main.wotd.ui.composables.WOTD_SCREEN_CONTENT_LIST_TAG
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import dagger.hilt.android.testing.HiltTestApplication
import org.hamcrest.Matchers.allOf
import org.hamcrest.Matchers.containsString
import org.hamcrest.Matchers.`is`
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

@LargeTest
@HiltAndroidTest
@Config(application = HiltTestApplication::class)
@RunWith(AndroidJUnit4::class)
class ShareTest {

    @get:Rule(order = 0)
    val hiltTestRule: HiltAndroidRule = HiltAndroidRule(this)

    @get:Rule(order = 1)
    val cleanupTestRule = CleanupTestRule()

    @get:Rule(order = 2)
    val composeTestRule = createAndroidComposeRule<MainActivity>()

    @get:Rule(order = 3)
    val intentsTestRule = IntentsRule()

    @Test
    fun shareRhymesTest() {
        search(composeTestRule, "merge")
        composeTestRule.waitForIdle()
        openMenuItem(composeTestRule, R.string.share)
        composeTestRule.waitForIdle()
        checkShareIntentContains("upsurge")
    }

    @Test
    fun shareDictionaryTest() {
        search(composeTestRule, "a")
        composeTestRule.waitForIdle()
        swipeViewPagerLeft(composeTestRule, 2)
        composeTestRule.waitForIdle()
        openMenuItem(composeTestRule, R.string.share)
        composeTestRule.waitForIdle()
        checkShareIntentContains("the blood group whose red cells carry the A antigen")
    }

    @Test
    fun sharePatternTest() {
        search(composeTestRule, "ho?t")
        composeTestRule.waitForIdle()
        openMenuItem(composeTestRule, R.string.share)
        composeTestRule.waitForIdle()
        checkShareIntentContains("host")
    }

    @Test
    fun shareWotdTest() {
        val context: Context = composeTestRule.activity
        openMenuItem(composeTestRule, R.string.action_wotd_history)
        // Wait for the history to load, not just for Compose to be idle:
        // the history loads on a background dispatcher, and the share menu
        // must not be tapped while the screen is still in the Idle state.
        composeTestRule.waitUntil(timeoutMillis = 5_000) {
            composeTestRule.onAllNodesWithTag(WOTD_SCREEN_CONTENT_LIST_TAG)
                .fetchSemanticsNodes().isNotEmpty()
        }
        openMenuItem(composeTestRule, R.string.share)
        composeTestRule.waitForIdle()
        checkShareIntentContains(context.getString(R.string.share_wotd_title))
    }

    @Test
    fun sharePoemTest() {
        swipeViewPagerLeft(composeTestRule, 3)
        val poemText = "Let us share a poem"
        typeAndSpeakPoem(composeTestRule, poemText)
        openMenuItem(composeTestRule, R.string.share_poem_text)
        checkShareIntentEquals(poemText)
    }

    @Test
    fun shareThesaurusTest() {
        search(composeTestRule, "splurge")
        swipeViewPagerLeft(composeTestRule, 1)
        // Wait for the results to load, not just for Compose to be idle:
        // the lookup loads on a background dispatcher, and the share menu
        // must not be tapped while the screen is still in the Idle state.
        composeTestRule.waitUntil(timeoutMillis = 5_000) {
            composeTestRule.onAllNodesWithTag(THESAURUS_SCREEN_CONTENT_LIST_TAG).fetchSemanticsNodes().isNotEmpty()
        }
        openMenuItem(composeTestRule, R.string.share)
        checkShareIntentContains("flaunt")
    }

    @Test
    fun shareFilteredThesaurusTest() {
        val context: Context = composeTestRule.activity
        search(composeTestRule, "happy")
        swipeViewPagerLeft(composeTestRule, 1)
        addFilter(composeTestRule, context, Tab.THESAURUS, "messed", "blessed")
        openMenuItem(composeTestRule, R.string.share)
        val expectedContent = context.getString(R.string.share_thesaurus_title_with_filter, "happy", "messed")
        checkShareIntentContains(expectedContent)
    }

    @Test
    fun shareFavoritesTest() {
        search(composeTestRule, "happy")
        composeTestRule.onNodeWithTag("${RHYMER_ITEM_STAR_TAG}snappy").performClick()
        composeTestRule.onNodeWithTag("${RHYMER_ITEM_STAR_TAG}crappy").performClick()
        swipeViewPagerLeft(composeTestRule, 4)
        openMenuItem(composeTestRule, R.string.share)
        checkShareIntentContains("snappy")
    }

    // Need to look at this: sometimes the app bar layout is hidden :(
    @Test
    fun shareRandomWordTest() {
        openMenuItem(composeTestRule, R.string.action_random_word)
        openMenuItem(composeTestRule, R.string.share)
        checkShareIntentContains("Definitions of")
    }

    private fun checkShareIntentContains(expectedText: String) {
        intended(allOf(
            hasAction(Intent.ACTION_CHOOSER),
            hasExtra(`is`(Intent.EXTRA_INTENT),
                allOf(
                    hasAction(Intent.ACTION_SEND),
                    hasExtra(containsString(Intent.EXTRA_TEXT), containsString(expectedText))
                )
            )
        ))
    }

    private fun checkShareIntentEquals(expectedText: String) {
        intended(allOf(hasAction(Intent.ACTION_CHOOSER),
            hasExtra(`is`(Intent.EXTRA_INTENT),
                allOf(hasAction(Intent.ACTION_SEND),
                    hasExtra(Intent.EXTRA_TEXT, expectedText)))))
    }

}
