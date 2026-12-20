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
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.NavBackStack
import ca.rmen.android.poetassistant.Constants
import ca.rmen.android.poetassistant.main.ui.MainScreenViewModel
import ca.rmen.android.poetassistant.navigation.AppNavHost
import ca.rmen.android.poetassistant.navigation.AppNavKey
import ca.rmen.android.poetassistant.navigation.Main
import ca.rmen.android.poetassistant.settings.Theme
import ca.rmen.android.poetassistant.theme.AppTheme
import dagger.hilt.android.AndroidEntryPoint
import java.util.Locale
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

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge() // initial default; updated below on theme changes
        volumeControlStream = AudioManager.STREAM_MUSIC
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
            DisposableEffect(darkTheme, onMainScreen) {
                enableEdgeToEdge(
                    statusBarStyle =
                        when {
                            onMainScreen && darkTheme ->
                                SystemBarStyle.light(
                                    TRANSPARENT,
                                    TRANSPARENT,
                                ) // dark icons on light primary
                            onMainScreen ->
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
}
