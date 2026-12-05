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


import android.os.SystemClock
import androidx.appcompat.widget.ActionBarContextView
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotDisplayed
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createEmptyComposeRule
import androidx.compose.ui.test.longClick
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextClearance
import androidx.compose.ui.test.performTouchInput
import androidx.lifecycle.ViewModelProvider
import androidx.test.espresso.Espresso.closeSoftKeyboard
import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.Espresso.pressBack
import androidx.test.espresso.NoMatchingRootException
import androidx.test.espresso.NoMatchingViewException
import androidx.test.espresso.PerformException
import androidx.test.espresso.ViewInteraction
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.filters.LargeTest
import androidx.test.uiautomator.UiDevice
import ca.rmen.android.poetassistant.R
import ca.rmen.android.poetassistant.main.reader.WordCount
import ca.rmen.android.poetassistant.main.reader.ui.composables.formatWordCount
import ca.rmen.android.poetassistant.main.rules.PoetAssistantActivityTestRule
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import org.hamcrest.Matchers.allOf
import org.hamcrest.Matchers.equalToIgnoringCase
import org.hamcrest.Matchers.`is`
import org.hamcrest.Matchers.lessThan
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File
import java.util.Locale
import junit.framework.AssertionFailedError
import org.junit.Assert.assertThat
import org.junit.Assert.assertTrue
import junit.framework.TestCase.assertFalse

import androidx.test.espresso.action.ViewActions.click
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.matcher.RootMatchers.isPlatformPopup
import androidx.test.espresso.matcher.ViewMatchers.isDescendantOfA
import androidx.test.espresso.matcher.ViewMatchers.isDisplayed
import androidx.test.espresso.matcher.ViewMatchers.withClassName
import androidx.test.espresso.matcher.ViewMatchers.withContentDescription
import androidx.test.espresso.matcher.ViewMatchers.withText
import androidx.test.platform.app.InstrumentationRegistry.getInstrumentation
import ca.rmen.android.poetassistant.main.TestAppUtils.clearPoem
import ca.rmen.android.poetassistant.main.TestAppUtils.typeAndSpeakPoem
import ca.rmen.android.poetassistant.main.TestAppUtils.typePoem
import ca.rmen.android.poetassistant.main.TestUiUtils.checkTitleStripOrTab
import ca.rmen.android.poetassistant.main.TestUiUtils.clickPreference
import ca.rmen.android.poetassistant.main.TestUiUtils.openMenuItem
import ca.rmen.android.poetassistant.main.TestUiUtils.swipeViewPagerLeft
import ca.rmen.android.poetassistant.main.dictionaries.dictionary.ui.composables.DICTIONARY_HEADER_TEXT_TAG
import ca.rmen.android.poetassistant.main.dictionaries.rhymes.ui.composables.RHYMER_HEADER_TEXT_TAG
import ca.rmen.android.poetassistant.main.dictionaries.thesaurus.ui.composables.THESAURUS_HEADER_TEXT_TAG
import ca.rmen.android.poetassistant.main.reader.ui.composables.READER_POEM_TEXT_FIELD_TAG
import ca.rmen.android.poetassistant.main.reader.ui.composables.READER_WORD_COUNT_TAG
import ca.rmen.android.poetassistant.settings.SettingsScreenViewModel

@LargeTest
@HiltAndroidTest
@RunWith(AndroidJUnit4::class)
class PoemTest {

    @JvmField
    @Rule(order = 0)
    val hiltTestRule = HiltAndroidRule(this)

    @get:Rule(order = 1)
    val composeTestRule = createEmptyComposeRule()

    @JvmField
    @Rule(order = 2)
    val activityTestRule: PoetAssistantActivityTestRule<NewMainActivity> = PoetAssistantActivityTestRule(NewMainActivity::class.java, true)

    @Test
    fun exportAudioTest() {
        swipeViewPagerLeft(3)
        typeAndSpeakPoem(composeTestRule, "Will export some text")
        val exportDir = File(activityTestRule.activity.filesDir, "export")
        val poemFile = File(exportDir, "poem.wav")
        assertFalse(poemFile.exists())
        openMenuItem(composeTestRule, R.string.share_poem_audio)
        assertTrue(poemFile.exists())
        val length1 = poemFile.length()
        val fileDate1 = poemFile.lastModified()

        // Try another one

        UiDevice.getInstance(getInstrumentation()).pressBack()
        composeTestRule.onNodeWithTag(READER_POEM_TEXT_FIELD_TAG).performTextClearance()
        SystemClock.sleep(250)
        typeAndSpeakPoem(composeTestRule, "Will export some text which is a bit longer")
        openMenuItem(composeTestRule, R.string.share_poem_audio)
        assertTrue(poemFile.exists())
        val length2 = poemFile.length()
        val fileDate2 = poemFile.lastModified()
        assertThat("Expected second file to be newer than first file", fileDate1, lessThan(fileDate2))
        assertThat("Expected second file to be larger than first file", length1, lessThan(length2))
    }

    @Test
    fun lookupFromPoemTest() {
        swipeViewPagerLeft(3)
        val poemText = "Here is a poem"
        typeAndSpeakPoem(composeTestRule, poemText)

        // Look up in the rhymer
        // Long press on the left part of the EditText, to select the first word
        val firstWord = poemText.substring(0, poemText.indexOf(' ')).lowercase(Locale.getDefault())
        composeTestRule.onNodeWithTag(READER_POEM_TEXT_FIELD_TAG).performTouchInput { longClick(Offset(1f, 0f)) }

        // Select the "rhymer" popup
        clickPopupView("rhymer")
        checkTitleStripOrTab(composeTestRule, R.string.tab_rhymer)
        composeTestRule.onNode(hasTestTag(RHYMER_HEADER_TEXT_TAG) and hasText(firstWord)).assertIsDisplayed()

        // Look up in the thesaurus
        swipeViewPagerLeft(3)
        composeTestRule.onNodeWithTag(READER_POEM_TEXT_FIELD_TAG).performTouchInput { longClick(Offset(1f, 0f)) }
        clickPopupView("thesaurus")
        composeTestRule.onNode(hasTestTag(THESAURUS_HEADER_TEXT_TAG) and hasText(firstWord)).assertIsDisplayed()

        // Look up in the dictionary
        swipeViewPagerLeft(2)
        composeTestRule.onNodeWithTag(READER_POEM_TEXT_FIELD_TAG).performTouchInput { longClick(Offset(1f, 0f)) }
        clickPopupView("dictionary")
        composeTestRule.onNode(hasTestTag(DICTIONARY_HEADER_TEXT_TAG) and hasText(firstWord)).assertIsDisplayed()
    }

    @Test
    fun testLookupSetting() {
        val settingsScreenViewModel = ViewModelProvider(activityTestRule.activity)[SettingsScreenViewModel::class.java]
        // TODO only use the first branch after migrating the ViewPager to HorizontalPager
        if (false) {
            openMenuItem(composeTestRule, R.string.action_settings)
            clickPreference(composeTestRule, activityTestRule.activity, R.string.pref_selection_lookup_title)
            pressBack()
        } else {
            settingsScreenViewModel.onSelectionLookupChanged(false)
        }

        swipeViewPagerLeft(3)
        val poemText = "Here is a poem with lookup disabled"
        typePoem(composeTestRule, poemText)

        assertPopupMissing("rhymer")
        assertPopupMissing("thesaurus")
        assertPopupMissing("dictionary")
        closeSoftKeyboard()

        // TODO only use the first branch after migrating the ViewPager to HorizontalPager
        if (false) {
            openMenuItem(composeTestRule, R.string.action_settings)
            clickPreference(composeTestRule, activityTestRule.activity, R.string.pref_selection_lookup_title)
            pressBack()
        } else {
            settingsScreenViewModel.onSelectionLookupChanged(true)
        }

        assertPopupVisible("rhymer")
        assertPopupVisible("thesaurus")
        assertPopupVisible("dictionary")
    }

    @Test
    fun testWordCount() {
        swipeViewPagerLeft(3)
        composeTestRule.onNodeWithTag(READER_WORD_COUNT_TAG).assertIsNotDisplayed()
        val poemText = "Here is some text"
        typePoem(composeTestRule, poemText)
        // Need to wait for the debounce to finish
        SystemClock.sleep(1000)
        composeTestRule.onNodeWithTag(READER_WORD_COUNT_TAG)
            .assertIsDisplayed()
            .assertTextEquals(
                // "Here is some text" = 4 words, 17 characters
                formatWordCount(activityTestRule.activity.resources, WordCount(4, 17)),
            )
            .performClick()
        composeTestRule.onNodeWithText(activityTestRule.activity.getString(R.string.word_count_help_title))
            .assertIsDisplayed()
        composeTestRule.onNodeWithText(activityTestRule.activity.getString(android.R.string.ok))
            .performClick()
        checkTitleStripOrTab(composeTestRule, R.string.tab_reader)

        clearPoem(composeTestRule)
        SystemClock.sleep(1000)
        composeTestRule.onNodeWithTag(READER_WORD_COUNT_TAG).assertIsNotDisplayed()
    }

    private fun assertPopupVisible(label: String) {
        composeTestRule.onNodeWithTag(READER_POEM_TEXT_FIELD_TAG).assertIsDisplayed().performClick()
        composeTestRule.onNodeWithTag(READER_POEM_TEXT_FIELD_TAG).performTouchInput { longClick(Offset(1f, 0f)) }
        getPopupView(label).check(matches(isDisplayed()))
        pressBack()
    }

    private fun assertPopupMissing(label: String) {
        composeTestRule.onNodeWithTag(READER_POEM_TEXT_FIELD_TAG).performTouchInput { longClick(Offset(1f, 0f)) }
        var exceptionThrown = false
        try {
            getPopupView(label)
        } catch (_: NoMatchingViewException) {
            exceptionThrown = true
        }
        assertTrue(exceptionThrown)
    }

    private fun getPopupView(label: String): ViewInteraction {
        SystemClock.sleep(220)
        try {
            val result = onView(withText(equalToIgnoringCase(label))).inRoot(isPlatformPopup())
            result.check(matches(isDisplayed()))
            return result
        } catch (e: Throwable) {
            when (e) {
                is PerformException,
                is NoMatchingRootException,
                is NoMatchingViewException,
                is AssertionFailedError -> {
                    // I haven't yet found a better way to handle this :(
                    // On smaller screens the items are hidden behind an overflow item with id "overflow" which is inaccessible
                    try {
                        onView(withContentDescription("More options")).inRoot(isPlatformPopup()).perform(click())
                        val result = onView(withText(equalToIgnoringCase(label))).inRoot(isPlatformPopup())
                        result.check(matches(isDisplayed()))
                        return result
                    } catch (_: NoMatchingRootException) {
                        onView(allOf(
                            withContentDescription("More options"),
                            isDescendantOfA(withClassName(`is`(ActionBarContextView::class.java.name)))))
                            .perform(click())
                        return onView(withText(equalToIgnoringCase(label)))
                    }

                }
                else -> throw e
            }
        }
    }

    private fun clickPopupView(label: String) {
        getPopupView(label).perform(click())
    }
}
