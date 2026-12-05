package ca.rmen.android.poetassistant.main

import android.content.Intent
import android.content.res.Resources
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.windowsizeclass.ExperimentalMaterial3WindowSizeClassApi
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.material3.windowsizeclass.calculateWindowSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.rememberNestedScrollInteropConnection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ca.rmen.android.poetassistant.R
import ca.rmen.android.poetassistant.about.AboutActivity
import ca.rmen.android.poetassistant.main.dictionaries.dictionary.ui.composables.DictionaryScreen
import ca.rmen.android.poetassistant.main.dictionaries.dictionary.usecases.GetRandomWordUseCase
import ca.rmen.android.poetassistant.main.dictionaries.patterns.ui.composables.PatternScreen
import ca.rmen.android.poetassistant.main.dictionaries.rhymes.ui.composables.RhymerScreen
import ca.rmen.android.poetassistant.main.dictionaries.search.ui.composables.MainSearchBar
import ca.rmen.android.poetassistant.main.dictionaries.search.ui.composables.SearchBarMenuItem
import ca.rmen.android.poetassistant.main.dictionaries.thesaurus.ui.composables.ThesaurusScreen
import ca.rmen.android.poetassistant.main.favorites.ui.composables.FavoritesScreen
import ca.rmen.android.poetassistant.main.reader.ui.composables.MenuItem
import ca.rmen.android.poetassistant.main.reader.ui.composables.ReaderScreen
import ca.rmen.android.poetassistant.main.reader.usecases.PrintPoemUseCase
import ca.rmen.android.poetassistant.main.ui.composables.TABS_TITLE_STRIP_LABEL_TAG
import ca.rmen.android.poetassistant.main.wotd.ui.composables.WotdScreen
import ca.rmen.android.poetassistant.settings.SettingsActivity
import ca.rmen.android.poetassistant.theme.AppTheme
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import javax.inject.Inject

const val MAIN_PAGER_TAG = "Main_Pager"

@AndroidEntryPoint
class NewMainActivity : NewMainActivityImpl()
open class NewMainActivityImpl : ComponentActivity() {

    @Inject
    lateinit var getRandomWordUseCase: GetRandomWordUseCase

    @Inject
    lateinit var printPoemUseCase: PrintPoemUseCase

    private val mainScreenViewModel: MainScreenViewModel by viewModels()

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        if (intent.action == Intent.ACTION_VIEW) {
            processIntent(intent)
        }
    }

    fun processIntent(intent: Intent) {
        intent.data?.let { uri ->
            mainScreenViewModel.onDeepLinkReceived(uri)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        processIntent(intent)

        setContent {
            val defaultPages = listOf(
                Tab.RHYMER,
                Tab.THESAURUS,
                Tab.DICTIONARY,
                Tab.READER,
                Tab.FAVORITES,
            )

            val coroutineScope = rememberCoroutineScope()
            val snackbarHostState = remember { SnackbarHostState() }
            val showTabText = resources.getBoolean(R.bool.tab_text)
            val showTabIcons = resources.getBoolean(R.bool.tab_icons)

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

            fun showSnackbar(text: String) {
                coroutineScope.launch {
                    snackbarHostState.showSnackbar(message = text)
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
                                pages.forEachIndexed { index, tab ->
                                    val tabLabel = tabName(tab)
                                    Tab(
                                        text = if (showTabText) {
                                            { Text(tabLabel) }
                                        } else null,
                                        icon = if (showTabIcons) {
                                            {
                                                Icon(
                                                    painterResource(tabIcon(tab)),
                                                    contentDescription = tabLabel
                                                )
                                            }
                                        } else null,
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
                            // Icon-only tabs (showTabText=false): show the selected tab's
                            // name as a strip below the tabs, replacing the legacy
                            // PagerTitleStrip: same background as the tab row, with a
                            // bottom divider.
                            if (!showTabText) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(MaterialTheme.colorScheme.surface),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(
                                        text = tabName(pages[pagerState.currentPage]),
                                        style = MaterialTheme.typography.labelSmall,
                                        modifier = Modifier.testTag(TABS_TITLE_STRIP_LABEL_TAG)
                                    )
                                }
                                HorizontalDivider()
                            }
                        }
                    },
                ) { contentPadding ->
                    HorizontalPager(
                        state = pagerState,
                        beyondViewportPageCount = 5,
                        modifier = Modifier.padding(contentPadding).testTag(MAIN_PAGER_TAG)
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

                            Tab.READER -> {
                                Box(
                                    modifier = Modifier.fillMaxSize(),
                                    contentAlignment = Alignment.Center
                                ) {
                                    ReaderScreen(
                                        printPoemUseCase = printPoemUseCase,
                                        onMenuChanged = { menu ->
                                            readerMenuItems =
                                                createMenuItems(resources, mutableListOf(), menu)
                                        },
                                        onSnackbarText = ::showSnackbar,
                                        onTtsError = {},
                                        onImeClosed = {
                                            // TODO(Step 3): replace with an onRequestAppBarExpand callback;
                                            // MainScreen will reset the TopAppBarScrollBehavior state to
                                            // force the app bar expanded.
                                        },
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .nestedScroll(rememberNestedScrollInteropConnection()),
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

                            Tab.PATTERN -> {
                                Box(
                                    modifier = Modifier.fillMaxSize(),
                                    contentAlignment = Alignment.Center
                                ) {
                                    PatternScreen(
                                        query = queryPattern,
                                        onQueryConsumed = {
                                            queryPattern = null
                                        },
                                        shareRequested = shareRequestedPattern,
                                        onShareConsumed = {
                                            shareRequestedPattern = false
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
                        }
                    }
                }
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

@Composable
private fun tabName(tab: Tab): String = when (tab) {
    Tab.PATTERN -> stringResource(R.string.tab_pattern)
    Tab.FAVORITES -> stringResource(R.string.tab_favorites)
    Tab.WOTD -> stringResource(R.string.tab_wotd)
    Tab.RHYMER -> stringResource(R.string.tab_rhymer)
    Tab.THESAURUS -> stringResource(R.string.tab_thesaurus)
    Tab.DICTIONARY -> stringResource(R.string.tab_dictionary)
    Tab.READER -> stringResource(R.string.tab_reader)
}

@DrawableRes
private fun tabIcon(tab: Tab): Int = when (tab) {
    // Use the vector _default variants: the ic_tab_* top-level drawables are
    // state-list selectors, which painterResource cannot load in tests. Tab
    // already tints the icon based on the selected state.
    Tab.PATTERN -> R.drawable.ic_tab_pattern_default
    Tab.FAVORITES -> R.drawable.ic_tab_star_default
    Tab.WOTD -> R.drawable.ic_tab_wotd_default
    Tab.RHYMER -> R.drawable.ic_tab_rhymer_default
    Tab.THESAURUS -> R.drawable.ic_tab_thesaurus_default
    Tab.DICTIONARY -> R.drawable.ic_tab_dictionary_default
    Tab.READER -> R.drawable.ic_tab_reader_default
}
