package ca.rmen.android.poetassistant.main.ui.composables

import android.content.res.Resources
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ca.rmen.android.poetassistant.R
import ca.rmen.android.poetassistant.about.AboutActivity
import ca.rmen.android.poetassistant.main.DeepLinkSearch
import ca.rmen.android.poetassistant.main.MainScreenViewModel
import ca.rmen.android.poetassistant.main.Tab
import ca.rmen.android.poetassistant.main.dictionaries.dictionary.usecases.GetRandomWordUseCase
import ca.rmen.android.poetassistant.main.dictionaries.search.ui.composables.MainSearchBar
import ca.rmen.android.poetassistant.main.dictionaries.search.ui.composables.SearchBarMenuItem
import ca.rmen.android.poetassistant.main.reader.ui.composables.MenuItem
import ca.rmen.android.poetassistant.main.reader.usecases.PrintPoemUseCase
import ca.rmen.android.poetassistant.settings.SettingsActivity
import ca.rmen.android.poetassistant.theme.AppTheme
import kotlinx.coroutines.launch

@Composable
fun MainScreen(
    mainScreenViewModel: MainScreenViewModel,
    isLargeScreen: Boolean,
    printPoemUseCase: PrintPoemUseCase,
    getRandomWordUseCase: GetRandomWordUseCase,
    onStartActivity: (Class<*>) -> Unit,
    modifier: Modifier = Modifier,
) {
    val defaultPages = listOf(
        Tab.RHYMER,
        Tab.THESAURUS,
        Tab.DICTIONARY,
        Tab.READER,
        Tab.FAVORITES,
    )

    val coroutineScope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    val resources = LocalResources.current

    val deepLinkSearch = mainScreenViewModel.deepLinkSearch.collectAsStateWithLifecycle()
    var pages by rememberSaveable { mutableStateOf(defaultPages) }
    val pagerState = rememberPagerState(pageCount = {
        pages.size
    }, initialPage = mainScreenViewModel.getSelectedTab().ordinal)
    LaunchedEffect(pagerState) {
        snapshotFlow { pagerState.currentPage }.collect { page ->
            mainScreenViewModel.setSelectedTab(pages[page])
        }
    }
    var queryRhymer by rememberSaveable { mutableStateOf<String?>(null) }
    var queryThesaurus by rememberSaveable { mutableStateOf<String?>(null) }
    var queryDictionary by rememberSaveable { mutableStateOf<String?>(null) }
    var queryPattern by rememberSaveable { mutableStateOf<String?>(null) }
    var shareRequestedRhymer by rememberSaveable { mutableStateOf(false) }
    var shareRequestedThesaurus by rememberSaveable { mutableStateOf(false) }
    var shareRequestedDictionary by rememberSaveable { mutableStateOf(false) }
    var shareRequestedReader by rememberSaveable { mutableStateOf(false) }
    var shareRequestedWotd by rememberSaveable { mutableStateOf(false) }
    var shareRequestedFavorites by rememberSaveable { mutableStateOf(false) }
    var shareRequestedPattern by rememberSaveable { mutableStateOf(false) }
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

            Tab.READER -> {
                shareRequestedReader = true
            }

            Tab.FAVORITES -> {
                shareRequestedFavorites = true
            }

            Tab.PATTERN -> {
                shareRequestedPattern = true
            }

            Tab.WOTD -> {
                shareRequestedWotd = true
            }
        }
    }

    fun search(queryTerm: String) {
        if (queryTerm.contains("?") || queryTerm.contains("*")) {
            queryPattern = queryTerm
            pages = defaultPages + Tab.PATTERN
            coroutineScope.launch {
                pagerState.scrollToPage(pages.size - 1)
            }
        } else {
            pages = defaultPages
            queryRhymer = queryTerm
            queryThesaurus = queryTerm
            queryDictionary = queryTerm
            if (pagerState.currentPage >= 3) {
                coroutineScope.launch {
                    pagerState.scrollToPage(0)
                }
            }
        }
    }

    var readerMenuItems by remember { mutableStateOf(listOf<SearchBarMenuItem>()) }
    val commonMenuItems = listOf(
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
                onStartActivity(SettingsActivity::class.java)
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
                onStartActivity(AboutActivity::class.java)
            }
        )
    )
    val menuItems = if (pagerState.currentPage == Tab.READER.ordinal) {
        readerMenuItems + commonMenuItems
    } else {
        commonMenuItems
    }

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

    LaunchedEffect(deepLinkSearch) {
        snapshotFlow { deepLinkSearch.value }.collect { dls ->
            dls?.let {
                when (it) {
                    is DeepLinkSearch.TabSearch -> {
                        onSearchInTab(it.word, it.tab)
                    }

                    is DeepLinkSearch.GlobalSearch -> {
                        search(it.word)
                        pagerState.scrollToPage(Tab.DICTIONARY.ordinal)
                    }
                }
                mainScreenViewModel.onDeepLinkProcessed()
            }
        }
    }

    AppTheme {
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
                    MainTabBarContent(
                        selectedTabIndex = pagerState.currentPage,
                        showTabText = resources.getBoolean(R.bool.tab_text),
                        showTabIcons = resources.getBoolean(R.bool.tab_icons),
                        pages = pages,
                        onTabClicked = { index ->
                            coroutineScope.launch {
                                // Call scroll to on pagerState
                                pagerState.scrollToPage(index)
                            }
                        },
                    )
                }
            },
        ) { contentPadding ->
            HorizontalPager(
                state = pagerState,
                beyondViewportPageCount = 5,
                modifier = Modifier
                    .padding(contentPadding)
                    .testTag(MAIN_PAGER_TAG)
            ) { page ->
                val tab = pages[page]
                MainTabContent(
                    isLargeScreen = isLargeScreen,
                    tab = tab,
                    printPoemUseCase = printPoemUseCase,
                    onQueryDictionaryConsumed = { queryDictionary = null },
                    onQueryPatternConsumed = { queryPattern = null },
                    onQueryRhymerConsumed = { queryRhymer = null },
                    onQueryThesaurusConsumed = { queryThesaurus = null },
                    onReaderMenuChanged = { menu ->
                        readerMenuItems = createMenuItems(resources, mutableListOf(), menu)
                    },
                    onSearchInTab = ::onSearchInTab,
                    onShareDictionaryConsumed = { shareRequestedDictionary = false },
                    onShareFavoritesConsumed = { shareRequestedFavorites = false },
                    onShareRhymerConsumed = { shareRequestedRhymer = false },
                    onSharePatternConsumed = { shareRequestedPattern = false },
                    onShareThesaurusConsumed = { shareRequestedThesaurus = false },
                    onShareWotdConsumed = { shareRequestedWotd = false },
                    onSnackbarText = { text ->
                        coroutineScope.launch {
                            snackbarHostState.showSnackbar(message = text)
                        }
                    },
                    queryDictionary = queryDictionary,
                    queryPattern = queryPattern,
                    queryRhymer = queryRhymer,
                    queryThesaurus = queryThesaurus,
                    shareRequestedDictionary = shareRequestedDictionary,
                    shareRequestedFavorites = shareRequestedFavorites,
                    shareRequestedPattern = shareRequestedPattern,
                    shareRequestedRhymer = shareRequestedRhymer,
                    shareRequestedThesaurus = shareRequestedThesaurus,
                    shareRequestedWotd = shareRequestedWotd,
                )
            }
        }
    }
}

private fun createMenuItems(
    resources: Resources,
    menu: MutableList<SearchBarMenuItem>,
    items: List<MenuItem>
): List<SearchBarMenuItem> {
    items.forEach {
        if (it.children.isNotEmpty()) {
            val subMenu = SearchBarMenuItem(
                title = resources.getString(it.titleResId),
                enabled = it.enabled,
                children = createMenuItems(resources, mutableListOf(), it.children),
            )
            menu.add(subMenu)
        } else {
            menu.add(
                SearchBarMenuItem(
                    title = resources.getString(it.titleResId),
                    enabled = it.enabled,
                    onSelected = it.onSelected,
                )
            )
        }
    }
    return menu
}

