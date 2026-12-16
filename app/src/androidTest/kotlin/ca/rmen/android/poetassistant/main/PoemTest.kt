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
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performTextClearance
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.filters.LargeTest
import androidx.test.uiautomator.UiDevice
import ca.rmen.android.poetassistant.R
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import org.hamcrest.Matchers.lessThan
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File
import org.junit.Assert.assertThat
import org.junit.Assert.assertTrue
import junit.framework.TestCase.assertFalse

import androidx.test.platform.app.InstrumentationRegistry.getInstrumentation
import ca.rmen.android.poetassistant.main.TestAppUtils.typeAndSpeakPoem
import ca.rmen.android.poetassistant.main.TestUiUtils.openMenuItem
import ca.rmen.android.poetassistant.main.TestUiUtils.swipeViewPagerLeft
import ca.rmen.android.poetassistant.main.reader.ui.composables.READER_POEM_TEXT_FIELD_TAG
import ca.rmen.android.poetassistant.main.rules.CleanupTestRule

@LargeTest
@HiltAndroidTest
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
    fun exportAudioTest() {
        swipeViewPagerLeft(composeTestRule, 3)
        typeAndSpeakPoem(composeTestRule, "Will export some text")
        val exportDir = File(composeTestRule.activity.filesDir, "export")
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


}
