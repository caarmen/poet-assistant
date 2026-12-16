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

import android.app.Application
import android.content.ComponentName
import android.content.Intent
import android.net.Uri
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.ComposeTestRule
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.filters.LargeTest
import ca.rmen.android.poetassistant.R
import ca.rmen.android.poetassistant.main.CustomChecks.checkFirstDefinition
import ca.rmen.android.poetassistant.main.CustomChecks.checkFirstSynonym
import ca.rmen.android.poetassistant.main.CustomChecks.checkRhymes
import ca.rmen.android.poetassistant.main.MainActivity
import ca.rmen.android.poetassistant.main.TestAppUtils
import ca.rmen.android.poetassistant.main.TestUiUtils.checkTitleStripOrTab
import ca.rmen.android.poetassistant.main.TestUiUtils.swipeViewPagerLeft
import ca.rmen.android.poetassistant.main.TestUiUtils.swipeViewPagerRight
import ca.rmen.android.poetassistant.main.dictionaries.dictionary.ui.composables.DICTIONARY_SCREEN_CONTENT_EMPTY_TAG
import ca.rmen.android.poetassistant.main.dictionaries.rhymes.ui.composables.RHYMER_SCREEN_CONTENT_EMPTY_TAG
import ca.rmen.android.poetassistant.main.dictionaries.thesaurus.ui.composables.THESAURUS_SCREEN_CONTENT_EMPTY_TAG
import ca.rmen.android.poetassistant.main.rules.CleanupTestRule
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
class IntentTest {

    @get:Rule(order = 0)
    val hiltTestRule: HiltAndroidRule = HiltAndroidRule(this)

    @get:Rule(order = 1)
    val cleanupTestRule = CleanupTestRule()

    @get:Rule(order = 2)
    val composeTestRule = createComposeRule()


    @Test
    fun onNewIntentViewQueryTest() {
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            composeTestRule.waitForIdle()
            scenario.onActivity { activity ->
                launchNewIntent(activity, Intent.ACTION_VIEW, "poetassistant://query/muffin")
            }
            checkTitleStripOrTab(composeTestRule, R.string.tab_dictionary)
            checkFirstDefinition(composeTestRule, "a sweet quick bread baked in a cup-shaped pan")
            swipeViewPagerRight(composeTestRule, 1)
            checkFirstSynonym(composeTestRule, "quick bread")
            composeTestRule.waitForIdle()
            swipeViewPagerRight(composeTestRule, 1)
            composeTestRule.waitForIdle()
            checkRhymes(composeTestRule, "mcguffin", "toughen")
        }
    }

    @Test
    fun onNewIntentViewRhymerTest() {
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            scenario.onActivity { activity ->
                launchNewIntent(activity, Intent.ACTION_VIEW, "poetassistant://rhymer/muffin")
            }
            checkRhymerOnly(composeTestRule, "mcguffin", "toughen")
        }
    }

    @Test
    fun onNewIntentViewThesaurusTest() {
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            scenario.onActivity { activity ->
                launchNewIntent(activity, Intent.ACTION_VIEW, "poetassistant://thesaurus/muffin")
            }
            checkThesaurusOnly(composeTestRule, "quick bread")
        }
    }

    @Test
    fun onNewIntentViewDictionaryTest() {
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            scenario.onActivity { activity ->
                launchNewIntent(activity, Intent.ACTION_VIEW, "poetassistant://dictionary/muffin")
            }
            checkDictionaryOnly(composeTestRule, "a sweet quick bread baked in a cup-shaped pan")
        }
    }

    @Test
    fun onCreateViewQueryTest() {
        val intent = Intent(Intent.ACTION_VIEW)
            .setData(Uri.parse("poetassistant://query/muffin"))
            .setComponent(ComponentName(ApplicationProvider.getApplicationContext<Application>(), MainActivity::class.java))
        ActivityScenario.launch<MainActivity>(intent).use {
            checkTitleStripOrTab(composeTestRule, R.string.tab_dictionary)
            checkFirstDefinition(composeTestRule, "a sweet quick bread baked in a cup-shaped pan")
            swipeViewPagerRight(composeTestRule, 1)
            checkFirstSynonym(composeTestRule, "quick bread")
            swipeViewPagerRight(composeTestRule, 1)
            checkRhymes(composeTestRule, "mcguffin", "toughen")
        }
    }

    @Test
    fun onCreateViewRhymerTest() {
        val intent = Intent(Intent.ACTION_VIEW)
            .setData(Uri.parse("poetassistant://rhymer/muffin"))
            .setComponent(ComponentName(ApplicationProvider.getApplicationContext<Application>(), MainActivity::class.java))
        ActivityScenario.launch<MainActivity>(intent).use {
            checkRhymerOnly(composeTestRule, "mcguffin", "toughen")
        }
    }

    @Test
    @Config(qualifiers = "w360dp-h640dp")
    fun onCreateViewThesaurusTest() {
        val intent = Intent(Intent.ACTION_VIEW)
            .setData(Uri.parse("poetassistant://thesaurus/muffin"))
            .setComponent(ComponentName(ApplicationProvider.getApplicationContext<Application>(), MainActivity::class.java))
        ActivityScenario.launch<MainActivity>(intent).use {
            checkThesaurusOnly(composeTestRule, "quick bread")
        }
    }

    @Test
    fun onCreateViewDictionaryTest() {
        val intent = Intent(Intent.ACTION_VIEW)
            .setData(Uri.parse("poetassistant://dictionary/muffin"))
            .setComponent(ComponentName(ApplicationProvider.getApplicationContext<Application>(), MainActivity::class.java))
        ActivityScenario.launch<MainActivity>(intent).use {
            checkDictionaryOnly(composeTestRule, "a sweet quick bread baked in a cup-shaped pan")
        }
    }

    private fun launchNewIntent(activity: MainActivity, action: String, data: String) {
        val intent = Intent(action)
        intent.setData(Uri.parse(data))
        TestAppUtils.onNewIntent(activity, intent)
    }

    private fun checkRhymerOnly(composeTestRule: ComposeTestRule, expectedRhyme1: String, expectedRhyme2: String) {
        checkTitleStripOrTab(composeTestRule, R.string.tab_rhymer)
        checkRhymes(composeTestRule, expectedRhyme1, expectedRhyme2)
        swipeViewPagerLeft(composeTestRule, 1)
        // Thesaurus
        composeTestRule.onNodeWithTag(THESAURUS_SCREEN_CONTENT_EMPTY_TAG).assertIsDisplayed()
        swipeViewPagerLeft(composeTestRule, 1)
        // Dictionary
        composeTestRule.onNodeWithTag(DICTIONARY_SCREEN_CONTENT_EMPTY_TAG).assertIsDisplayed()
    }

    private fun checkThesaurusOnly(composeTestRule: ComposeTestRule, expectedFirstSynonym: String) {
        checkTitleStripOrTab(composeTestRule, R.string.tab_thesaurus)
        checkFirstSynonym(composeTestRule, expectedFirstSynonym)
        swipeViewPagerLeft(composeTestRule, 1)
        // Dictionary
        composeTestRule.onNodeWithTag(DICTIONARY_SCREEN_CONTENT_EMPTY_TAG).assertIsDisplayed()
        swipeViewPagerRight(composeTestRule, 2)
        // Rhymer
        composeTestRule.onNodeWithTag(RHYMER_SCREEN_CONTENT_EMPTY_TAG).assertIsDisplayed()
    }

    private fun checkDictionaryOnly(composeTestRule: ComposeTestRule, expectedFirstDefinition: String) {
        checkTitleStripOrTab(composeTestRule, R.string.tab_dictionary)
        checkFirstDefinition(composeTestRule, expectedFirstDefinition)
        swipeViewPagerRight(composeTestRule, 1)
        // Thesaurus
        composeTestRule.onNodeWithTag(THESAURUS_SCREEN_CONTENT_EMPTY_TAG).assertIsDisplayed()
        swipeViewPagerRight(composeTestRule, 1)
        // Rhymer
        composeTestRule.onNodeWithTag(RHYMER_SCREEN_CONTENT_EMPTY_TAG).assertIsDisplayed()
    }
}
