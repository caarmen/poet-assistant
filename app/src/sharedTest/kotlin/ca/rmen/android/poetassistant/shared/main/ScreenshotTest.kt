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
import android.os.Build
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.filters.LargeTest
import androidx.test.platform.app.InstrumentationRegistry
import ca.rmen.android.poetassistant.R
import ca.rmen.android.poetassistant.main.MainActivity
import ca.rmen.android.poetassistant.main.TestAppUtils
import ca.rmen.android.poetassistant.main.TestUiUtils
import ca.rmen.android.poetassistant.main.TestUiUtils.captureScreenshot
import ca.rmen.android.poetassistant.main.dictionaries.rhymes.ui.composables.RHYMER_HEADER_STAR_TAG
import ca.rmen.android.poetassistant.main.rules.CleanupTestRule
import ca.rmen.android.poetassistant.settings.SettingsRepository
import ca.rmen.android.poetassistant.settings.Theme
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import dagger.hilt.android.testing.HiltTestApplication
import java.io.File
import javax.inject.Inject
import kotlinx.coroutines.runBlocking
import org.junit.Before
import org.junit.FixMethodOrder
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.junit.runners.MethodSorters
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@LargeTest
@HiltAndroidTest
@RunWith(AndroidJUnit4::class)
@Config(application = HiltTestApplication::class)
@FixMethodOrder(MethodSorters.NAME_ASCENDING)
class ScreenshotTest {

    private lateinit var deviceScreenshotsFolder: File

    @get:Rule(order = 0) val hiltTestRule = HiltAndroidRule(this)

    @get:Rule(order = 1) val cleanupTestRule = CleanupTestRule()

    @get:Rule(order = 2) val composeTestRule = createAndroidComposeRule<MainActivity>()

    @Inject lateinit var settingsRepository: SettingsRepository

    @Before
    fun setup() {
        hiltTestRule.inject()
    }

    private fun takeScreenshots(theme: Theme) {
        InstrumentationRegistry.getInstrumentation().runOnMainSync {
            runBlocking {
                settingsRepository.setTheme(theme)
            }
        }
        // Create a fresh folder to store the screenshots
        val parentFolder =
            if (Build.FINGERPRINT == "robolectric") {
                File(System.getProperty("screenshots.dir") ?: "/tmp/screenshots")
            } else {
                ApplicationProvider.getApplicationContext<Application>().getExternalFilesDir(null)
            }
        deviceScreenshotsFolder = File(parentFolder, "screenshots-${theme}")
        if (deviceScreenshotsFolder.exists()) {
            deviceScreenshotsFolder.deleteRecursively()
        }
        deviceScreenshotsFolder.mkdirs()
        starWords(
            "acquiesce",
            "askance",
            "benight",
            "deferential",
            "fractious",
            "implacable",
            "obfuscation",
            "peon",
            "possibleness",
        )
        TestAppUtils.search(composeTestRule, "chance")
        takeScreenshot("rhymer")
        TestUiUtils.swipeViewPagerLeft(composeTestRule, 1)
        takeScreenshot("thesaurus")
        TestUiUtils.swipeViewPagerLeft(composeTestRule, 1)
        takeScreenshot("dictionary")
        TestUiUtils.swipeViewPagerLeft(composeTestRule, 1)
        TestAppUtils.typePoem(
            composeTestRule,
            "Roses are red.\nViolets are blue.\nIf you are a poet,\nthis app is for you.",
        )
        takeScreenshot("composer")
        TestUiUtils.swipeViewPagerLeft(composeTestRule, 1)
        takeScreenshot("favorites")
        TestUiUtils.openMenuItem(composeTestRule, R.string.action_settings)
        takeScreenshot("settings")
    }

    @Config(qualifiers="w360dp-h640dp-xxhdpi")
    @GraphicsMode(GraphicsMode.Mode.NATIVE)
    @Test fun testScreenshotsLight() = takeScreenshots(Theme.LIGHT)

    @Config(qualifiers="w360dp-h640dp-xxhdpi")
    @GraphicsMode(GraphicsMode.Mode.NATIVE)
    @Test fun testScreenshotsDark() = takeScreenshots(Theme.DARK)

    private fun starWords(vararg words: String) {
        for (word in words) {
            TestAppUtils.search(composeTestRule, word)
            TestAppUtils.starQueryWord(composeTestRule, testTag = RHYMER_HEADER_STAR_TAG)
        }
    }

    private fun takeScreenshot(filename: String) {
        captureScreenshot(
            composeTestRule,
            "${deviceScreenshotsFolder.absolutePath}/${filename}.png",
        )
    }
}
