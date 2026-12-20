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


import android.app.Activity
import android.app.Instrumentation
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.os.IBinder
import android.widget.Magnifier
import androidx.appcompat.widget.ActionBarContextView
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.hasTextExactly
import androidx.compose.ui.test.isDisplayed
import androidx.compose.ui.test.isNotDisplayed
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.longClick
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.test.espresso.Espresso.closeSoftKeyboard
import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.Espresso.pressBack
import androidx.test.espresso.NoMatchingRootException
import androidx.test.espresso.NoMatchingViewException
import androidx.test.espresso.PerformException
import androidx.test.espresso.ViewInteraction
import androidx.test.espresso.action.ViewActions.click
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.matcher.RootMatchers.isPlatformPopup
import androidx.test.espresso.matcher.ViewMatchers.isDescendantOfA
import androidx.test.espresso.matcher.ViewMatchers.isDisplayed
import androidx.test.espresso.matcher.ViewMatchers.withClassName
import androidx.test.espresso.matcher.ViewMatchers.withContentDescription
import androidx.test.espresso.matcher.ViewMatchers.withText
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.filters.LargeTest
import ca.rmen.android.poetassistant.R
import ca.rmen.android.poetassistant.main.MainActivity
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
import ca.rmen.android.poetassistant.main.reader.ui.WordCount
import ca.rmen.android.poetassistant.main.reader.ui.composables.READER_POEM_TEXT_FIELD_TAG
import ca.rmen.android.poetassistant.main.reader.ui.composables.READER_WORD_COUNT_TAG
import ca.rmen.android.poetassistant.main.reader.ui.composables.formatWordCount
import ca.rmen.android.poetassistant.main.rules.CleanupTestRule
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import dagger.hilt.android.testing.HiltTestApplication
import java.util.Locale
import junit.framework.AssertionFailedError
import org.hamcrest.Matchers.allOf
import org.hamcrest.Matchers.equalToIgnoringCase
import org.hamcrest.Matchers.`is`
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.Implementation
import org.robolectric.annotation.Implements
import org.robolectric.shadows.ShadowInstrumentation
import org.robolectric.util.ReflectionHelpers

@LargeTest
@HiltAndroidTest
@Config(application = HiltTestApplication::class)
@RunWith(AndroidJUnit4::class)
class PoemTest {

    @JvmField
    @Rule(order = 0)
    val hiltTestRule = HiltAndroidRule(this)

    @JvmField
    @Rule(order = 1)
    val cleanupTestRule = CleanupTestRule()

    @get:Rule(order = 2)
    val composeTestRule = createAndroidComposeRule<MainActivity>()


    @Test
    @Config(shadows=[MyShadowMagnifier::class, MyShadowInstrumentation::class])
    fun lookupFromPoemTest() {
        swipeViewPagerLeft(composeTestRule, 3)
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
        swipeViewPagerLeft(composeTestRule, 3)
        composeTestRule.onNodeWithTag(READER_POEM_TEXT_FIELD_TAG).performTouchInput { longClick(Offset(1f, 0f)) }
        clickPopupView("thesaurus")
        composeTestRule.onNode(hasTestTag(THESAURUS_HEADER_TEXT_TAG) and hasText(firstWord)).assertIsDisplayed()

        // Look up in the dictionary
        swipeViewPagerLeft(composeTestRule, 2)
        composeTestRule.onNodeWithTag(READER_POEM_TEXT_FIELD_TAG).performTouchInput { longClick(Offset(1f, 0f)) }
        clickPopupView("dictionary")
        composeTestRule.onNode(hasTestTag(DICTIONARY_HEADER_TEXT_TAG) and hasText(firstWord)).assertIsDisplayed()
    }

    @Test
    @Config(shadows=[MyShadowMagnifier::class])
    fun testLookupSetting() {
        openMenuItem(composeTestRule, R.string.action_settings)
        clickPreference(composeTestRule, composeTestRule.activity, R.string.pref_selection_lookup_title)
        pressBack()

        swipeViewPagerLeft(composeTestRule, 3)
        val poemText = "Here is a poem with lookup disabled"
        typePoem(composeTestRule, poemText)

        assertPopupMissing("rhymer")
        assertPopupMissing("thesaurus")
        assertPopupMissing("dictionary")
        closeSoftKeyboard()

        openMenuItem(composeTestRule, R.string.action_settings)
        clickPreference(composeTestRule, composeTestRule.activity, R.string.pref_selection_lookup_title)
        pressBack()

        assertPopupVisible("rhymer")
        assertPopupVisible("thesaurus")
        assertPopupVisible("dictionary")
    }

    @Test
    fun testWordCount() {
        swipeViewPagerLeft(composeTestRule, 3)
        composeTestRule.onNodeWithTag(READER_WORD_COUNT_TAG).assertIsNotDisplayed()
        val poemText = "Here is some text"
        typePoem(composeTestRule, poemText)

        // "Here is some text" = 4 words, 17 characters
        val expectedWordCount =
            formatWordCount(composeTestRule.activity.resources, WordCount(4, 17))
        val wordCountWithText =
            hasTestTag(READER_WORD_COUNT_TAG) and hasTextExactly(expectedWordCount)

        // Wait for the debounced word count to show the final value
        composeTestRule.waitUntil(timeoutMillis = 5_000) {
            composeTestRule.onNode(wordCountWithText).isDisplayed()
        }
        composeTestRule.onNode(wordCountWithText).performClick()

        composeTestRule.onNodeWithText(composeTestRule.activity.getString(R.string.word_count_help_title))
            .assertIsDisplayed()
        composeTestRule.onNodeWithText(composeTestRule.activity.getString(android.R.string.ok))
            .performClick()
        checkTitleStripOrTab(composeTestRule, R.string.tab_reader)

        clearPoem(composeTestRule)
        composeTestRule.waitUntil(timeoutMillis = 5_000) {
            composeTestRule.onNodeWithTag(READER_WORD_COUNT_TAG).isNotDisplayed()
        }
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
        composeTestRule.waitForIdle()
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
                            isDescendantOfA(withClassName(`is`(ActionBarContextView::class.java.name))),),)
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

    /**
     * Add a no-op magnifier, because the default one causes issues when trying
     * to access the popup menu items.
     */
    @Implements(Magnifier::class)
    class MyShadowMagnifier {
        @Suppress("unused", "EmptyMethod")
        @Implementation fun show(sourceCenterX: Float, sourceCenterY: Float) {}

        @Implementation
        @Suppress("unused", "EmptyMethod")
        fun show(
            sourceCenterX: Float,
            sourceCenterY: Float,
            magnifierCenterX: Float,
            magnifierCenterY: Float,
        ) {}

        @Suppress("EmptyMethod")
        @Implementation fun update() {}

        @Suppress("EmptyMethod")
        @Implementation fun dismiss() {}
    }

    /**
     * Shadow to make PROCESS_TEXT action actually call onNewIntent on our activity.
     * Robolectric doesn't actually open the activity with this intent.
     * We need to force this in robolectric tests, as our test expects the MainActivity to
     * receive this intent.
     *
     * Note: we get the intent delivered with onNewIntent because the launch mode is
     * singleTask in the manifest.
     * See https://developer.android.com/guide/topics/manifest/activity-element#lmode
     */
    @Implements(value = Instrumentation::class)
    class MyShadowInstrumentation : ShadowInstrumentation() {
        @Implementation
        override fun execStartActivity(
            who: Context?,
            contextThread: IBinder?,
            token: IBinder?,
            target: Activity?,
            intent: Intent?,
            requestCode: Int,
            options: Bundle?,
        ): Instrumentation.ActivityResult? {
            val result =
                super.execStartActivity(
                    who,
                    contextThread,
                    token,
                    target,
                    intent,
                    requestCode,
                    options,
                )
            if (target != null && intent?.action == Intent.ACTION_PROCESS_TEXT) {
                // Note: this shadow only works in the specific tests in this file.
                // This is not a generic shadow which properly manages launching/updating
                // activities for all types of startActivity / startActivityForResult invocations.
                ReflectionHelpers.callInstanceMethod<Activity>(
                    target,
                    "onNewIntent",
                    ReflectionHelpers.ClassParameter(Intent::class.java, intent),
                )
            }
            return result
        }
    }
}
