/*
 * Copyright (c) 2017 - present Carmen Alvarez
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
import android.graphics.Bitmap
import android.os.SystemClock
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.test.core.app.ApplicationProvider
import androidx.test.espresso.Espresso
import androidx.test.filters.LargeTest
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.runner.screenshot.ScreenCapture
import androidx.test.runner.screenshot.ScreenCaptureProcessor
import androidx.test.runner.screenshot.Screenshot
import ca.rmen.android.poetassistant.R
import ca.rmen.android.poetassistant.main.dictionaries.rhymes.ui.composables.RHYMER_HEADER_STAR_TAG
import ca.rmen.android.poetassistant.main.rules.CleanupTestRule
import ca.rmen.android.poetassistant.settings.SettingsRepository
import ca.rmen.android.poetassistant.settings.Theme
import com.google.testing.junit.testparameterinjector.TestParameter
import com.google.testing.junit.testparameterinjector.TestParameterInjector
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import kotlinx.coroutines.runBlocking
import org.junit.Before
import org.junit.FixMethodOrder
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.junit.runners.MethodSorters
import java.io.File
import java.io.IOException
import javax.inject.Inject


@LargeTest
@HiltAndroidTest
@RunWith(TestParameterInjector::class)
@FixMethodOrder(MethodSorters.NAME_ASCENDING)
class ScreenshotTest {
    enum class ThemePreference(val value: Theme) {
        LIGHT(Theme.LIGHT),
        DARK(Theme.DARK)
    }

    @TestParameter
    lateinit var themePreference: ThemePreference

    private lateinit var deviceScreenshotsFolder: File

    @get:Rule(order=0)
    val hiltTestRule = HiltAndroidRule(this)

    @JvmField
    @Rule(order = 1)
    val cleanupTestRule = CleanupTestRule()

    @JvmField
    @Rule(order = 2)
    val composeTestRule = createAndroidComposeRule<MainActivity>()

    @Inject
    lateinit var settingsRepository: SettingsRepository

    @Before
    fun setup() {
        hiltTestRule.inject()
        // Set the theme
        InstrumentationRegistry.getInstrumentation().runOnMainSync {
            runBlocking {
                settingsRepository.setTheme(themePreference.value)
            }
        }

        // Create a fresh folder to store the screenshots
        deviceScreenshotsFolder = File(
            ApplicationProvider.getApplicationContext<Application>().getExternalFilesDir(null),
            "screenshots-${themePreference.value}"
        )
        if (deviceScreenshotsFolder.exists()) {
            deviceScreenshotsFolder.deleteRecursively()
        }
        deviceScreenshotsFolder.mkdirs()
    }

    @Test
    fun testTakeScreenshots() {
        starWords(
            "acquiesce",
            "askance",
            "benight",
            "deferential",
            "fractious",
            "implacable",
            "obfuscation",
            "peon",
            "possibleness"
        )
        TestAppUtils.search(composeTestRule, "chance")
        takeScreenshot("rhymer")
        TestUiUtils.swipeViewPagerLeft(composeTestRule, 1)
        takeScreenshot("thesaurus")
        TestUiUtils.swipeViewPagerLeft(composeTestRule, 1)
        takeScreenshot("dictionary")
        TestUiUtils.swipeViewPagerLeft(composeTestRule, 1)
        TestAppUtils.typePoem(composeTestRule, "Roses are red.\nViolets are blue.\nIf you are a poet,\nthis app is for you.")
        SystemClock.sleep(1000)
        takeScreenshot("composer")
        TestUiUtils.swipeViewPagerLeft(composeTestRule, 1)
        takeScreenshot("favorites")
        TestUiUtils.openMenuItem(composeTestRule, R.string.action_settings)
        takeScreenshot("settings")
    }

    private fun starWords(vararg words: String) {
        for (word in words) {
            TestAppUtils.search(composeTestRule, word)
            Espresso.onIdle()
            TestAppUtils.starQueryWord(composeTestRule, testTag = RHYMER_HEADER_STAR_TAG)
        }
    }

    private inner class Processor : ScreenCaptureProcessor {
        override fun process(capture: ScreenCapture): String {
            val deviceFile = File(deviceScreenshotsFolder, "${capture.name}.png")
            deviceFile.outputStream().use {
                capture.bitmap.compress(
                    Bitmap.CompressFormat.PNG,
                    0,
                    it,
                )
            }
            return deviceFile.absolutePath
        }
    }

    private val processor = Processor()

    // https://stackoverflow.com/questions/38519568/how-to-take-screenshot-at-the-point-where-test-fail-in-espresso
    private fun takeScreenshot(filename: String) {
        SystemClock.sleep(500) // :(
        Espresso.onIdle()
        val capture = Screenshot.capture()
        capture.setName(filename)
        capture.setFormat(Bitmap.CompressFormat.PNG)

        try {
            capture.process(setOf(processor))
        } catch (e: IOException) {
            e.printStackTrace()
        }
    }
}
