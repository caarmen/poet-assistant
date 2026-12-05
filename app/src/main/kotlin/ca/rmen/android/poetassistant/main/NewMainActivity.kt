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
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.windowsizeclass.ExperimentalMaterial3WindowSizeClassApi
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.material3.windowsizeclass.calculateWindowSizeClass
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import ca.rmen.android.poetassistant.main.dictionaries.search.ui.composables.MainSearchBar
import ca.rmen.android.poetassistant.theme.AppTheme
import kotlinx.coroutines.launch

class NewMainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            val pages = listOf(Tab.RHYMER, Tab.THESAURUS)
            val pagerState = rememberPagerState(pageCount = {
                pages.size
            })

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
                            PrimaryTabRow(selectedTabIndex = pagerState.currentPage) {
                                val coroutineScope = rememberCoroutineScope()
                                pages.forEachIndexed { index, title ->
                                    Tab(
                                        text = { Text(title.name) },
                                        selected = pagerState.currentPage == index,
                                        onClick = {
                                            coroutineScope.launch {
                                                // Call scroll to on pagerState
                                                pagerState.scrollToPage(index)
                                            }
                                        }
                                    )
                                }
                            }
                        }
                    },
                ) { contentPadding ->
                    HorizontalPager(
                        state = pagerState,
                        modifier = Modifier.padding(contentPadding)
                    ) { page ->
                        when (pages[page]) {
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
    }
}
