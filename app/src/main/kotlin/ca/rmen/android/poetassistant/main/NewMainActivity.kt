package ca.rmen.android.poetassistant.main

import android.content.Intent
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
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.windowsizeclass.ExperimentalMaterial3WindowSizeClassApi
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.material3.windowsizeclass.calculateWindowSizeClass
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.rememberNestedScrollInteropConnection
import androidx.compose.ui.res.stringResource
import ca.rmen.android.poetassistant.R
import ca.rmen.android.poetassistant.about.AboutActivity
import ca.rmen.android.poetassistant.main.dictionaries.dictionary.ui.composables.DictionaryScreen
import ca.rmen.android.poetassistant.main.dictionaries.dictionary.usecases.GetRandomWordUseCase
import ca.rmen.android.poetassistant.main.dictionaries.rhymes.ui.composables.RhymerScreen
import ca.rmen.android.poetassistant.main.dictionaries.search.ui.composables.MainSearchBar
import ca.rmen.android.poetassistant.main.dictionaries.search.ui.composables.SearchBarMenuItem
import ca.rmen.android.poetassistant.main.dictionaries.thesaurus.ui.composables.ThesaurusScreen
import ca.rmen.android.poetassistant.main.favorites.ui.composables.FavoritesScreen
import ca.rmen.android.poetassistant.main.wotd.ui.composables.WotdScreen
import ca.rmen.android.poetassistant.settings.SettingsActivity
import ca.rmen.android.poetassistant.theme.AppTheme
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class NewMainActivity : NewMainActivityImpl()
open class NewMainActivityImpl : ComponentActivity() {

    @Inject
    lateinit var getRandomWordUseCase: GetRandomWordUseCase

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            val defaultPages = listOf(
                Tab.RHYMER,
                Tab.THESAURUS,
                Tab.DICTIONARY,
                Tab.FAVORITES,
            )
            val coroutineScope = rememberCoroutineScope()
            val snackbarHostState = remember { SnackbarHostState() }

            var pages by rememberSaveable { mutableStateOf(defaultPages) }
            val pagerState = rememberPagerState(pageCount = {
                pages.size
            })
            var queryRhymer by rememberSaveable { mutableStateOf<String?>(null) }
            var queryThesaurus by rememberSaveable { mutableStateOf<String?>(null) }
            var queryDictionary by rememberSaveable { mutableStateOf<String?>(null) }
            var shareRequestedRhymer by rememberSaveable { mutableStateOf(false) }
            var shareRequestedThesaurus by rememberSaveable { mutableStateOf(false) }
            var shareRequestedDictionary by rememberSaveable { mutableStateOf(false) }
            var shareRequestedWotd by rememberSaveable { mutableStateOf(false) }
            var shareRequestedFavorites by rememberSaveable { mutableStateOf(false) }
            var menuItems by remember { mutableStateOf(listOf<SearchBarMenuItem>()) }
            fun onShareMenuItemSelected() {
                when (pages[pagerState.currentPage]) {
                    Tab.RHYMER -> {
                        shareRequestedRhymer = true
                    }

                    Tab.THESAURUS -> {
                        shareRequestedThesaurus = true
                    }

                    Tab.DICTIONARY -> {
                        shareRequestedDictionary = true
                    }

                    Tab.FAVORITES -> {
                        shareRequestedFavorites = true
                    }

                    Tab.WOTD -> {
                        shareRequestedWotd = true
                    }

                    else -> {}
                }
            }

            fun search(queryTerm: String) {
                pages = defaultPages
                queryRhymer = queryTerm
                queryThesaurus = queryTerm
                queryDictionary = queryTerm
            }

            menuItems = listOf(
                SearchBarMenuItem(
                    title = stringResource(R.string.action_random_word),
                    onSelected = {
                        coroutineScope.launch {
                            getRandomWordUseCase()?.let {
                                search(it)
                                pagerState.scrollToPage(Tab.DICTIONARY.ordinal)
                            }
                        }
                    }
                ),
                SearchBarMenuItem(
                    title = stringResource(R.string.action_settings),
                    onSelected = {
                        startActivity(Intent(this, SettingsActivity::class.java))
                    }
                ),
                SearchBarMenuItem(
                    title = stringResource(R.string.share),
                    onSelected = ::onShareMenuItemSelected,
                ),
                SearchBarMenuItem(
                    title = stringResource(R.string.action_wotd_history),
                    onSelected = {
                        pages = listOf(
                            Tab.RHYMER,
                            Tab.DICTIONARY,
                            Tab.THESAURUS,
                            Tab.FAVORITES,
                            Tab.WOTD
                        )
                        coroutineScope.launch {
                            pagerState.scrollToPage(pages.size - 1)
                        }
                    }
                ),
                SearchBarMenuItem(
                    title = stringResource(R.string.action_about),
                    onSelected = {
                        startActivity(Intent(this, AboutActivity::class.java))
                    }
                )
            )

            fun onSearchInTab(word: String, tab: Tab) {
                when (tab) {
                    Tab.RHYMER -> {
                        queryRhymer = word
                    }

                    Tab.THESAURUS -> {
                        queryThesaurus = word
                    }

                    Tab.DICTIONARY -> {
                        queryDictionary = word
                    }

                    else -> {}
                }
                coroutineScope.launch {
                    pagerState.scrollToPage(tab.ordinal)
                }
            }

            fun showSnackbar(text: String) {
                coroutineScope.launch {
                    snackbarHostState.showSnackbar(message = text)
                }
            }

            AppTheme {
                @OptIn(ExperimentalMaterial3WindowSizeClassApi::class) val isLargeScreen =
                    calculateWindowSizeClass(this).widthSizeClass != WindowWidthSizeClass.Compact
                Scaffold(
                    snackbarHost = {
                        SnackbarHost(hostState = snackbarHostState)
                    },
                    topBar = {
                        Column(
                            modifier = Modifier.windowInsetsPadding(
                                WindowInsets.systemBars.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal)
                            )
                        ) {
                            MainSearchBar(
                                isLargeScreen = isLargeScreen,
                                menuItems = { menuItems },
                                onSearch = ::search,
                                onExpandedChange = {},
                            )
                            PrimaryTabRow(selectedTabIndex = pagerState.currentPage) {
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
                                        query = queryRhymer,
                                        onQueryConsumed = {
                                            queryRhymer = null
                                        },
                                        shareRequested = shareRequestedRhymer,
                                        onShareConsumed = {
                                            shareRequestedRhymer = false
                                        },
                                        onSearchInTab = ::onSearchInTab,
                                        onSnackbarText = ::showSnackbar,
                                        isLargeScreen = isLargeScreen,
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .nestedScroll(rememberNestedScrollInteropConnection())
                                    )
                                }
                            }

                            Tab.THESAURUS -> {
                                Box(
                                    modifier = Modifier.fillMaxSize(),
                                    contentAlignment = Alignment.Center
                                ) {
                                    ThesaurusScreen(
                                        query = queryThesaurus,
                                        onQueryConsumed = {
                                            queryThesaurus = null
                                        },
                                        shareRequested = shareRequestedThesaurus,
                                        onShareConsumed = {
                                            shareRequestedThesaurus = false
                                        },
                                        isLargeScreen = isLargeScreen,
                                        onSearchInTab = ::onSearchInTab,
                                        onSnackbarText = ::showSnackbar,
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .nestedScroll(rememberNestedScrollInteropConnection())
                                    )
                                }
                            }

                            Tab.DICTIONARY -> {
                                Box(
                                    modifier = Modifier.fillMaxSize(),
                                    contentAlignment = Alignment.Center
                                ) {
                                    DictionaryScreen(
                                        query = queryDictionary,
                                        onQueryConsumed = {
                                            queryDictionary = null
                                        },
                                        shareRequested = shareRequestedDictionary,
                                        onShareConsumed = {
                                            shareRequestedDictionary = false
                                        },
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .nestedScroll(rememberNestedScrollInteropConnection())
                                    )
                                }
                            }

                            Tab.FAVORITES -> {
                                Box(
                                    modifier = Modifier.fillMaxSize(),
                                    contentAlignment = Alignment.Center
                                ) {
                                    FavoritesScreen(
                                        shareRequested = shareRequestedFavorites,
                                        onShareConsumed = {
                                            shareRequestedFavorites = false
                                        },
                                        onSearchInTab = ::onSearchInTab,
                                        onSnackbarText = ::showSnackbar,
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .nestedScroll(rememberNestedScrollInteropConnection())
                                    )
                                }
                            }

                            Tab.WOTD ->
                                Box(
                                    modifier = Modifier.fillMaxSize(),
                                    contentAlignment = Alignment.Center
                                ) {
                                    WotdScreen(
                                        shareRequested = shareRequestedWotd,
                                        onShareConsumed = {
                                            shareRequestedWotd = false
                                        },
                                        onSearchInTab = ::onSearchInTab,
                                        onSnackbarText = ::showSnackbar,
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .nestedScroll(rememberNestedScrollInteropConnection())
                                    )
                                }

                            else -> {}
                        }
                    }
                }
            }
        }
    }
}
