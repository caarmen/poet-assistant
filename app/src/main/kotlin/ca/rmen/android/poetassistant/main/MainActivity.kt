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

import android.content.Intent
import android.graphics.Color.TRANSPARENT
import android.media.AudioManager
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.serialization.NavBackStackSerializer
import androidx.savedstate.serialization.decodeFromSavedState
import androidx.savedstate.serialization.encodeToSavedState
import ca.rmen.android.poetassistant.Constants
import ca.rmen.android.poetassistant.main.ui.MainScreenViewModel
import ca.rmen.android.poetassistant.navigation.AppNavHost
import ca.rmen.android.poetassistant.navigation.AppNavKey
import ca.rmen.android.poetassistant.navigation.Main
import ca.rmen.android.poetassistant.settings.Theme
import ca.rmen.android.poetassistant.theme.AppTheme
import dagger.hilt.android.AndroidEntryPoint
import java.util.Locale
import kotlin.time.Duration.Companion.milliseconds
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow

@AndroidEntryPoint class MainActivity : MainActivityImpl()

open class MainActivityImpl : ComponentActivity() {

    private val mainScreenViewModel: MainScreenViewModel by viewModels()
    private val backStackFlow = MutableStateFlow(NavBackStack<AppNavKey>(Main))

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        processIntent(intent)
    }

    fun processIntent(intent: Intent) {
        when (intent.action) {
            Intent.ACTION_VIEW ->
                intent.data?.let { uri ->
                    backStackFlow.value = NavBackStack(Main)
                    mainScreenViewModel.onDeepLinkReceived(uri)
                }

            Intent.ACTION_PROCESS_TEXT -> {
                val text = intent.getCharSequenceExtra(Intent.EXTRA_PROCESS_TEXT)
                if (!text.isNullOrBlank()) {
                    val tab = tabForAlias(intent.component?.className)
                    if (tab != null) {
                        backStackFlow.value = NavBackStack(Main)
                        mainScreenViewModel.onProcessText(
                            tab,
                            text.toString().trim().lowercase(Locale.US),
                        )
                    }
                }
            }
        }
    }

    private fun tabForAlias(className: String?): Tab? =
        when (className) {
            Constants.PROCESS_TEXT_ALIAS_RHYMER -> Tab.RHYMER
            Constants.PROCESS_TEXT_ALIAS_THESAURUS -> Tab.THESAURUS
            Constants.PROCESS_TEXT_ALIAS_DICTIONARY -> Tab.DICTIONARY
            else -> null
        }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        saveBackStack(outState)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge() // initial default; updated below on theme changes
        volumeControlStream = AudioManager.STREAM_MUSIC
        restoreBackStack(savedInstanceState)
        processIntent(intent)

        setContent {
            val backStack = backStackFlow.collectAsStateWithLifecycle()
            val onMainScreen = backStack.value.lastOrNull() == Main
            val theme by mainScreenViewModel.theme.collectAsStateWithLifecycle()
            val darkTheme =
                when (theme) {
                    Theme.DARK -> true
                    Theme.LIGHT -> false
                    Theme.AUTO -> isSystemInDarkTheme()
                }
            // Debounced: follows the destination only after the nav transition settles
            var styleOnMain by remember { mutableStateOf(onMainScreen) }
            LaunchedEffect(onMainScreen) {
                if (onMainScreen != styleOnMain) {
                    delay(150.milliseconds) // roughly the midpoint of a 300ms nav transition
                    styleOnMain = onMainScreen
                }
            }
            DisposableEffect(darkTheme, styleOnMain) {
                enableEdgeToEdge(
                    statusBarStyle =
                        when {
                            styleOnMain && darkTheme ->
                                SystemBarStyle.light(
                                    TRANSPARENT,
                                    TRANSPARENT,
                                ) // dark icons on light primary
                            styleOnMain ->
                                SystemBarStyle.dark(TRANSPARENT) // light icons on dark primary
                            darkTheme ->
                                SystemBarStyle.dark(TRANSPARENT) // light icons on dark surface
                            else ->
                                SystemBarStyle.light(
                                    TRANSPARENT,
                                    TRANSPARENT,
                                ) // dark icons on light surface
                        },
                    navigationBarStyle =
                        SystemBarStyle.auto(
                            android.graphics.Color.argb(0xe6, 0xff, 0xff, 0xff),
                            android.graphics.Color.argb(0x80, 0x1b, 0x1b, 0x1b),
                        ) {
                            darkTheme
                        },
                )
                onDispose {}
            }
            AppTheme(darkTheme = darkTheme) {
                AppNavHost(
                    mainScreenViewModel = mainScreenViewModel,
                    backStack = backStack.value,
                )
            }
        }
    }

    /** Saves the backstack to the given bundle. */
    private fun saveBackStack(outState: Bundle) {
        try {
            val encoded = encodeToSavedState(backStackSerializer, backStackFlow.value)
            outState.putBundle(KEY_BACK_STACK, encoded)
        } catch (e: Exception) {
            Log.e(TAG, "Couldn't save the back stack", e)
        }
    }

    /**
     * Restores the back stack from the saved instance state.
     *
     * @return true if the back stack was restored, false if there was no saved back stack, or if it
     *   could not be decoded.
     */
    private fun restoreBackStack(savedInstanceState: Bundle?) {
        val bundle = savedInstanceState?.getBundle(KEY_BACK_STACK) ?: return
        try {
            backStackFlow.value = decodeFromSavedState(backStackSerializer, bundle)
        } catch (e: Exception) {
            Log.e(TAG, "Couldn't restore the back stack", e)
        }
    }

    private companion object {
        private const val KEY_BACK_STACK = "backStack"
        private val TAG = Constants.TAG + MainActivityImpl::class.java.simpleName
        private val backStackSerializer = NavBackStackSerializer<AppNavKey>()
    }
}
