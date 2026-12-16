package ca.rmen.android.poetassistant.navigation

import androidx.compose.runtime.Composable
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.ui.NavDisplay
import ca.rmen.android.poetassistant.about.AboutScreen
import ca.rmen.android.poetassistant.about.LicenseScreen
import ca.rmen.android.poetassistant.main.MainScreenViewModel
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
