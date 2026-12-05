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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.rememberNestedScrollInteropConnection
import ca.rmen.android.poetassistant.main.dictionaries.rhymes.ui.composables.RhymerScreen
import ca.rmen.android.poetassistant.main.dictionaries.search.ui.composables.MainSearchBar
import ca.rmen.android.poetassistant.main.dictionaries.thesaurus.ui.composables.ThesaurusScreen
import ca.rmen.android.poetassistant.theme.AppTheme
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class NewMainActivity : NewMainActivityImpl()
open class NewMainActivityImpl : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            val pages = listOf(Tab.RHYMER, Tab.THESAURUS)
            val pagerState = rememberPagerState(pageCount = {
                pages.size
            })
            var query by rememberSaveable { mutableStateOf<String?>(null) }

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
                                onSearch = { queryTerm ->
                                    query = queryTerm
                                },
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
                        beyondViewportPageCount = 5,
                        modifier = Modifier.padding(contentPadding)
                    ) { page ->
                        when (pages[page]) {
                            Tab.RHYMER -> {
                                Box(
                                    modifier = Modifier.fillMaxSize(),
                                    contentAlignment = Alignment.Center
                                ) {
                                    RhymerScreen(
                                        query = query,
                                        onQueryConsumed = { word ->
                                        },
                                        shareRequested = false,
                                        onShareConsumed = { },
                                        onSearchInTab = { word, tab -> },
                                        onSnackbarText = {},
                                        isLargeScreen = isLargeScreen,
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .nestedScroll(rememberNestedScrollInteropConnection())
                                    )
                                }
                            }
                            else -> {
                                Box(
                                    modifier = Modifier.fillMaxSize(),
                                    contentAlignment = Alignment.Center
                                ) {
                                    ThesaurusScreen(
                                        query = query,
                                        onQueryConsumed = { word ->
                                        },
                                        shareRequested = false,
                                        onShareConsumed = {
                                        },
                                        isLargeScreen = isLargeScreen,
                                        onSearchInTab = { word, tab -> },
                                        onSnackbarText = {
                                        },
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .nestedScroll(rememberNestedScrollInteropConnection())
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
