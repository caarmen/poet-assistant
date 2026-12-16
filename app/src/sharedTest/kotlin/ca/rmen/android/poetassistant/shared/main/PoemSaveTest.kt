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
import android.content.Context
import android.net.Uri
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.filters.LargeTest
import ca.rmen.android.poetassistant.R
import ca.rmen.android.poetassistant.di.PoemDataStore
import ca.rmen.android.poetassistant.main.reader.data.PoemKeys
import ca.rmen.android.poetassistant.main.MainActivity
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue

import ca.rmen.android.poetassistant.main.TestAppUtils.typeAndSpeakPoem
import ca.rmen.android.poetassistant.main.TestUiUtils.openMenuItem
import ca.rmen.android.poetassistant.main.TestUiUtils.swipeViewPagerLeft
import ca.rmen.android.poetassistant.main.rules.CleanupTestRule
import dagger.hilt.android.testing.HiltTestApplication
import kotlinx.coroutines.runBlocking
import org.junit.Before
import org.robolectric.annotation.Config
import javax.inject.Inject

@LargeTest
@HiltAndroidTest
@Config(application = HiltTestApplication::class)
@RunWith(AndroidJUnit4::class)
class PoemSaveTest {

    @JvmField
    @Rule(order = 0)
    val hiltTestRule = HiltAndroidRule(this)

    @JvmField
    @Rule(order = 1)
    val cleanupTestRule = CleanupTestRule()

    @JvmField
    @Rule(order = 2)
    val composeTestRule = createAndroidComposeRule<MainActivity>()

    @Inject
    @PoemDataStore
    lateinit var poemDataStore: DataStore<Preferences>

    @Before
    fun setUp() {
        hiltTestRule.inject()
        fakeExistingPoemFilePref()
    }

    @Test
    fun saveTest() {
        swipeViewPagerLeft(composeTestRule, 3)
        val poemFile = getPoemFile()
        assertFalse(poemFile.exists())
        typeAndSpeakPoem(composeTestRule, "Let's save a file")
        openMenuItem(composeTestRule, R.string.file)
        composeTestRule.onNodeWithText(composeTestRule.activity.getString(R.string.file_save)).performClick()
        composeTestRule.waitForIdle()
        assertTrue(poemFile.exists())
    }

    private fun fakeExistingPoemFilePref() {
        val poemFile = getPoemFile()

        runBlocking {
            poemDataStore.edit { prefs ->
                prefs[PoemKeys.POEM_URI] = Uri.fromFile(poemFile).toString()
                prefs[PoemKeys.POEM_NAME] = "testpoem"
            }
        }
    }

    private fun getPoemFile(): File {
        val context: Context = ApplicationProvider.getApplicationContext<Application>()
        return File(context.filesDir, "testpoem.txt")
    }
}
