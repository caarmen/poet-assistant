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

package ca.rmen.android.poetassistant.navigation

import androidx.compose.runtime.Composable
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.ui.NavDisplay
import ca.rmen.android.poetassistant.about.ui.composables.AboutScreen
import ca.rmen.android.poetassistant.about.ui.composables.LicenseScreen
import ca.rmen.android.poetassistant.main.ui.MainScreenViewModel
import ca.rmen.android.poetassistant.main.ui.composables.MainScreen
import ca.rmen.android.poetassistant.settings.ui.composables.SettingsScreen

@Composable
fun AppNavHost(
    mainScreenViewModel: MainScreenViewModel,
    backStack: NavBackStack<AppNavKey>,
) {
    NavDisplay(
        backStack = backStack,
        onBack = { backStack.removeLastOrNull() },
        entryProvider =
            entryProvider {
                entry<Main> {
                    MainScreen(
                        mainScreenViewModel = mainScreenViewModel,
                        onNavigate = { key -> backStack.add(key) },
                    )
                }
                entry<About> {
                    AboutScreen(
                        onNavigateUp = { backStack.removeLastOrNull() },
                        onOpenLicense = { title, assetFile ->
                            backStack.add(License(title, assetFile))
                        },
                    )
                }
                entry<Settings> {
                    SettingsScreen(
                        onNavigateUp = { backStack.removeLastOrNull() },
                    )
                }
                entry<License> { key ->
                    LicenseScreen(
                        title = key.title,
                        licenseFile = key.assetFile,
                        onNavigateUp = { backStack.removeLastOrNull() },
                    )
                }
            },
    )
}
