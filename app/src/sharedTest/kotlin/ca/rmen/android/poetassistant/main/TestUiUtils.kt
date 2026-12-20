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

package ca.rmen.android.poetassistant.main

import android.app.Application
import android.content.Context
import android.graphics.Bitmap
import android.os.Build
import androidx.annotation.StringRes
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.ComposeTestRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeLeft
import androidx.compose.ui.test.swipeRight
import androidx.test.core.app.ApplicationProvider
import ca.rmen.android.poetassistant.main.search.ui.composables.MENU_OVERFLOW_TAG
import ca.rmen.android.poetassistant.main.ui.composables.MAIN_PAGER_TAG
import ca.rmen.android.poetassistant.main.ui.composables.TABS_TITLE_STRIP_LABEL_TAG
import java.io.File

/**
 * Generic utility functions for Ui operations like opening a menu or swiping the screen.
 */
object TestUiUtils {

    fun openMenuItem(composeTestRule: ComposeTestRule, @StringRes titleRes: Int) {
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag(MENU_OVERFLOW_TAG).performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText(ApplicationProvider.getApplicationContext<Application>().getString(titleRes)).performClick()
        composeTestRule.waitForIdle()
    }

    fun swipeViewPagerLeft(composeTestRule: ComposeTestRule, count: Int) {
        val pager = composeTestRule.onNodeWithTag(MAIN_PAGER_TAG)
        repeat(count) {
            pager.performTouchInput { swipeLeft() }
            composeTestRule.waitForIdle()
        }
    }
    fun swipeViewPagerRight(composeTestRule: ComposeTestRule, count: Int) {
        val pager = composeTestRule.onNodeWithTag(MAIN_PAGER_TAG)
        repeat(count) {
            pager.performTouchInput { swipeRight() }
            composeTestRule.waitForIdle()
        }
    }

    fun checkTitleStripOrTab(composeTestRule: ComposeTestRule, @StringRes titleRes: Int) {
        val context = ApplicationProvider.getApplicationContext<Application>()
        val tabTitle = context.getString(titleRes)
        val tabTitleNodeExists = composeTestRule.onAllNodesWithTag("tab_$tabTitle", useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty()
        if (tabTitleNodeExists) {
            composeTestRule.onNodeWithTag("tab_$tabTitle").assertIsSelected()
        } else {
            composeTestRule.onNodeWithTag(TABS_TITLE_STRIP_LABEL_TAG).assertIsDisplayed()
                .assertTextEquals(tabTitle.uppercase())
        }
    }


    fun clickPreference(composeTestRule: ComposeTestRule, context: Context, @StringRes prefTitleRes: Int) {
        // Scroll to the preference in case it's not visible
        composeTestRule
            .onNode(hasScrollAction())
            .performScrollToNode(hasText(context.getString(prefTitleRes)))

        // Click on the preference
        composeTestRule
            .onNodeWithText(context.getString(prefTitleRes))
            .performClick()
    }

    @Suppress("unused") // This is useful sometimes when debugging
    fun captureScreenshot(composeTestRule: ComposeTestRule, path: String) {
        if (Build.FINGERPRINT != "robolectric") return
        val bitmap = composeTestRule.onRoot().captureToImage().asAndroidBitmap()
        File(path).outputStream().use {
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, it)
        }
    }

}
