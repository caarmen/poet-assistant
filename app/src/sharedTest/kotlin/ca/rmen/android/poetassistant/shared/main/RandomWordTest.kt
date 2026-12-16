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

import android.Manifest
import android.app.Application
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import android.view.View
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onChildren
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.test.core.app.ApplicationProvider
import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.assertion.ViewAssertions.doesNotExist
import androidx.test.espresso.matcher.ViewMatchers.withText
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.filters.LargeTest
import androidx.test.platform.app.InstrumentationRegistry
import ca.rmen.android.poetassistant.BuildConfig
import ca.rmen.android.poetassistant.R
import ca.rmen.android.poetassistant.main.CustomChecks.hasNonEmptyText
import ca.rmen.android.poetassistant.main.MainActivity
import ca.rmen.android.poetassistant.main.TestUiUtils.checkTitleStripOrTab
import ca.rmen.android.poetassistant.main.TestUiUtils.clickPreference
import ca.rmen.android.poetassistant.main.TestUiUtils.openMenuItem
import ca.rmen.android.poetassistant.main.TestUiUtils.swipeViewPagerLeft
import ca.rmen.android.poetassistant.main.TestUiUtils.swipeViewPagerRight
import ca.rmen.android.poetassistant.main.dictionaries.dictionary.ui.composables.DICTIONARY_HEADER_TEXT_TAG
import ca.rmen.android.poetassistant.main.favorites.ui.composables.FAVORITES_SCREEN_CONTENT_LIST_TAG
import ca.rmen.android.poetassistant.main.rules.CleanupTestRule
import ca.rmen.android.poetassistant.main.wotd.ui.composables.WOTD_SCREEN_CONTENT_LIST_TAG
import ca.rmen.android.poetassistant.settings.SettingsRepository
import ca.rmen.android.poetassistant.settings.WotdNotificationPriority
import ca.rmen.android.poetassistant.settings.ui.composables.SETTINGS_WOTD_NOTIFICATION_PRIORITY_ITEM_TAG_PREFIX
import ca.rmen.android.poetassistant.settings.ui.composables.SETTINGS_WOTD_NOTIFICATION_PRIORITY_ROW_TAG
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import dagger.hilt.android.testing.HiltTestApplication
import javax.inject.Inject
import org.hamcrest.Matcher
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import java.util.Calendar

@LargeTest
@HiltAndroidTest
@Config(application = HiltTestApplication::class)
@RunWith(AndroidJUnit4::class)
class RandomWordTest {

    @get:Rule(order = 0)
    val hiltTestRule: HiltAndroidRule = HiltAndroidRule(this)

    @get:Rule(order = 1)
    val cleanupTestRule = CleanupTestRule()

    @get:Rule(order = 2)
    val composeTestRule = createAndroidComposeRule<MainActivity>()

    @Inject
    lateinit var settingsRepository: SettingsRepository

    @Before
    fun setUp() {
        hiltTestRule.inject()
    }

    @Test
    fun randomWordTest() {
        openMenuItem(composeTestRule, R.string.action_random_word)
        composeTestRule.waitForIdle()
        checkTitleStripOrTab(composeTestRule, R.string.tab_dictionary)
        composeTestRule.onNode(hasTestTag(DICTIONARY_HEADER_TEXT_TAG) and hasNonEmptyText()).assertIsDisplayed()
    }

    @Test
    fun wotdNotificationPriorityPresenceTest() {
        openMenuItem(composeTestRule, R.string.action_settings)
        val prioritySettingMatcher: Matcher<View> = withText(R.string.wotd_setting_system_notification_priority_title)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            onView(prioritySettingMatcher).check(doesNotExist())
        } else {
            // TODO update this to look for the wotd page
            /*
            onView(withId(R.id.wotd_recycler_view))
                .perform(scrollTo<ResultListAdapter.ResultListEntryViewHolder>(hasDescendant(prioritySettingMatcher)))
            onView(prioritySettingMatcher).check(matches(isDisplayed()))
             */
        }
    }

    @Test
    fun wotdNotificationPriorityEnabledTest() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            return // The setting isn't available on O+
        }
        openMenuItem(composeTestRule, R.string.action_settings)
        composeTestRule
            .onNode(hasScrollAction())
            .performScrollToNode(hasTestTag(SETTINGS_WOTD_NOTIFICATION_PRIORITY_ROW_TAG))
        // The priority row is disabled while the wotd switch is off.
        composeTestRule
            .onNode(hasTestTag(SETTINGS_WOTD_NOTIFICATION_PRIORITY_ROW_TAG))
            .assertIsNotEnabled()
        // The priority row is enabled when the wotd switch is on.
        clickPreference(composeTestRule, composeTestRule.activity, R.string.wotd_setting_title)
        composeTestRule
            .onNode(hasTestTag(SETTINGS_WOTD_NOTIFICATION_PRIORITY_ROW_TAG))
            .assertIsEnabled()
    }

    @Test
    fun wotdNotificationPrioritySelectionTest() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            return // The setting isn't available on O+
        }
        openMenuItem(composeTestRule, R.string.action_settings)
        // The priority row is disabled while the wotd switch is off:
        // turn wotd on first.
        clickPreference(composeTestRule, composeTestRule.activity, R.string.wotd_setting_title)

        // The default priority is DEFAULT.
        assertEquals(WotdNotificationPriority.DEFAULT, wotdNotificationPriority())

        // Selecting each dropdown item stores the value.
        for (priority in WotdNotificationPriority.entries) {
            composeTestRule
                .onNode(hasScrollAction())
                .performScrollToNode(hasTestTag(SETTINGS_WOTD_NOTIFICATION_PRIORITY_ROW_TAG))
            composeTestRule
                .onNode(hasTestTag(SETTINGS_WOTD_NOTIFICATION_PRIORITY_ROW_TAG))
                .performClick()
            composeTestRule
                .onNode(hasTestTag(SETTINGS_WOTD_NOTIFICATION_PRIORITY_ITEM_TAG_PREFIX + priority.name))
                .performClick()
            assertEquals(priority, wotdNotificationPriority())
        }
    }

    @Test
    fun openWotdListTest() {
        openMenuItem(composeTestRule, R.string.action_wotd_history)
        val context = composeTestRule.activity
        val wotdListMatcher = hasTestTag(WOTD_SCREEN_CONTENT_LIST_TAG)
        val listNode = composeTestRule.onNodeWithTag(WOTD_SCREEN_CONTENT_LIST_TAG)
        listNode.assertIsDisplayed()
        // Check that the date in the first (most recent) entry in the Wotd list contains today's date.
        val dayOfMonth = Calendar.getInstance().get(Calendar.DAY_OF_MONTH).toString()
        listNode.onChildren().onFirst().assertTextContains(dayOfMonth, substring = true)
        // The row buttons are identified by their content descriptions, not their test tags:
        // the tags contain the word of the day (and the date for the star), which is not
        // known in this test. The content descriptions are shared with other screens,
        // so they are scoped to the Wotd list, and onFirst() selects the most recent row.
        composeTestRule.onAllNodes(
            hasContentDescription(context.getString(R.string.tab_rhymer)) and hasAnyAncestor(wotdListMatcher)
        ).onFirst().performClick()
        swipeViewPagerLeft(composeTestRule, 5)
        composeTestRule.onAllNodes(
            hasContentDescription(context.getString(R.string.tab_thesaurus)) and hasAnyAncestor(wotdListMatcher)
        ).onFirst().performClick()
        swipeViewPagerLeft(composeTestRule, 4)
        composeTestRule.onAllNodes(
            hasContentDescription(context.getString(R.string.tab_dictionary)) and hasAnyAncestor(wotdListMatcher)
        ).onFirst().performClick()
        swipeViewPagerLeft(composeTestRule, 3)
        // Star the word of the day
        composeTestRule.onAllNodes(
            hasContentDescription(context.getString(R.string.content_description_toggle_favorite)) and hasAnyAncestor(wotdListMatcher)
        ).onFirst().performClick()
        swipeViewPagerRight(composeTestRule, 1)
        composeTestRule.onNodeWithTag(FAVORITES_SCREEN_CONTENT_LIST_TAG)
            .onChildren().assertCountEquals(1)
    }

    @Test
    fun wotdNotificationTest() {
        openMenuItem(composeTestRule, R.string.action_settings)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            InstrumentationRegistry.getInstrumentation().uiAutomation.grantRuntimePermission(BuildConfig.APPLICATION_ID, Manifest.permission.POST_NOTIFICATIONS)
        }
        clickPreference(composeTestRule, composeTestRule.activity, R.string.wotd_setting_title)
        composeTestRule.waitForIdle()
        val notificationManager = ApplicationProvider.getApplicationContext<Application>().getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        assertNotNull(notificationManager)
        val activeNotifications = notificationManager.activeNotifications
        var foundNotification = false
        for (statusBarNotification in activeNotifications) {
            statusBarNotification.notification
            val title = statusBarNotification.notification.extras.getCharSequence("android.title")
            if (title != null && title.toString().startsWith(composeTestRule.activity.getString(R.string.wotd_setting_title))) {
                foundNotification = true
                break
            }
        }
        assertTrue("Didn't find a Wotd notification", foundNotification)

        // Disable it again
        clickPreference(composeTestRule, composeTestRule.activity, R.string.wotd_setting_title)
    }

    private fun wotdNotificationPriority(): WotdNotificationPriority =
        settingsRepository.settingsFlow.value.wotdNotificationPriority
}
