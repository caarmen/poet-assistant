package ca.rmen.android.poetassistant.main

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.windowsizeclass.ExperimentalMaterial3WindowSizeClassApi
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.material3.windowsizeclass.calculateWindowSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import ca.rmen.android.poetassistant.main.dictionaries.search.ui.composables.MainSearchBar
import ca.rmen.android.poetassistant.theme.AppTheme

class NewMainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val tabs = listOf(Tab.RHYMER, Tab.THESAURUS)

        setContent {
            val navController = rememberNavController()
            val startDestination = Tab.RHYMER
            var selectedDestination by rememberSaveable { mutableIntStateOf(startDestination.ordinal) }

            AppTheme {
                @OptIn(ExperimentalMaterial3WindowSizeClassApi::class) val isLargeScreen =
                    calculateWindowSizeClass(this).widthSizeClass != WindowWidthSizeClass.Compact
                Scaffold(
                    topBar = {
                        Column(
                            modifier = Modifier.windowInsetsPadding(
                                WindowInsets.systemBars.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal)
                            )
                        ) {
                            MainSearchBar(
                                isLargeScreen = isLargeScreen,
                                menuItems = { emptyList() },
                                onMenuItemClick = {},
                                onSearch = {},
                                onExpandedChange = {},
                            )
                            PrimaryTabRow(selectedTabIndex = selectedDestination) {
                                tabs.forEachIndexed { index, destination ->
                                    Tab(
                                        selected = selectedDestination == index,
                                        onClick = {
                                            navController.navigate(route = destination.name)
                                            selectedDestination = index
                                        },
                                        text = {
                                            Text(
                                                text = destination.name,
                                                maxLines = 2,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    )
                                }
                            }
                        }
                    },
                ) { contentPadding ->
                    AppNavHost(
                        navController,
                        startDestination,
                        modifier = Modifier.padding(contentPadding)
                    )
                }
            }
        }
    }
}

@Composable
fun AppNavHost(
    navController: NavHostController,
    startDestination: Tab,
    modifier: Modifier = Modifier
) {
    NavHost(
        navController,
        startDestination = startDestination.name,
    ) {
        Tab.entries.forEach { destination ->
            composable(destination.name) {
                when (destination) {
                    Tab.RHYMER -> {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("Rhymer")
                        }
                    }

                    else -> {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("Thesaurus")
                        }
                    }
                }
            }
        }
    }
}
