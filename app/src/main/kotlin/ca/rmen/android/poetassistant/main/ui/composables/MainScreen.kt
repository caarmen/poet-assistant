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

package ca.rmen.android.poetassistant.main.ui.composables

import android.content.res.Resources
import androidx.activity.compose.LocalActivity
import androidx.compose.animation.core.animate
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.TopAppBarDefaults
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ca.rmen.android.poetassistant.R
import ca.rmen.android.poetassistant.main.MainScreenViewModel
import ca.rmen.android.poetassistant.main.Search
import ca.rmen.android.poetassistant.main.Tab
import ca.rmen.android.poetassistant.main.dictionaries.search.ui.composables.MainSearchBar
import ca.rmen.android.poetassistant.main.dictionaries.search.ui.composables.SearchBarMenuItem
import ca.rmen.android.poetassistant.main.reader.ui.composables.MenuItem
import ca.rmen.android.poetassistant.main.ui.tabBarDisplay
import ca.rmen.android.poetassistant.navigation.About
import ca.rmen.android.poetassistant.navigation.AppNavKey
import ca.rmen.android.poetassistant.navigation.Settings
import kotlin.math.roundToInt
import kotlinx.coroutines.launch

@Composable
fun MainScreen(
    mainScreenViewModel: MainScreenViewModel,
    onNavigate: (AppNavKey) -> Unit,
    modifier: Modifier = Modifier,
) {
    val defaultPages =
        listOf(
            Tab.RHYMER,
            Tab.THESAURUS,
            Tab.DICTIONARY,
            Tab.READER,
            Tab.FAVORITES,
        )

    @OptIn(ExperimentalMaterial3WindowSizeClassApi::class)
    val isLargeScreen: Boolean =
        LocalActivity.current?.let {
            calculateWindowSizeClass(it).widthSizeClass != WindowWidthSizeClass.Compact
        } ?: false

    val coroutineScope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    val resources = LocalResources.current

    val search = mainScreenViewModel.search.collectAsStateWithLifecycle()
    var pages by rememberSaveable { mutableStateOf(defaultPages) }
    val pagerState =
        rememberPagerState(
            pageCount = {
                pages.size
            },
            initialPage = mainScreenViewModel.getSelectedTab().ordinal,
        )
    LaunchedEffect(pagerState) {
        snapshotFlow { pagerState.currentPage }
            .collect { page ->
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

            Tab.FAVORITES -> {
                shareRequestedFavorites = true
            }

            Tab.PATTERN -> {
                shareRequestedPattern = true
            }

            Tab.WOTD -> {
                shareRequestedWotd = true
            }

            else -> {}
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
    val commonMenuItems =
        listOf(
            SearchBarMenuItem(
                title = stringResource(R.string.action_random_word),
                onSelected = {
                    mainScreenViewModel.requestRandomWord()
                },
            ),
            SearchBarMenuItem(
                title = stringResource(R.string.action_settings),
                onSelected = {
                    onNavigate(Settings)
                },
            ),
            SearchBarMenuItem(
                title = stringResource(R.string.share),
                onSelected = ::onShareMenuItemSelected,
            ),
            SearchBarMenuItem(
                title = stringResource(R.string.action_wotd_history),
                onSelected = {
                    pages = defaultPages + Tab.WOTD
                    coroutineScope.launch {
                        pagerState.scrollToPage(pages.size - 1)
                    }
                },
            ),
            SearchBarMenuItem(
                title = stringResource(R.string.action_about),
                onSelected = {
                    onNavigate(About)
                },
            ),
        )
    val menuItems =
        if (pagerState.currentPage == Tab.READER.ordinal) {
            readerMenuItems +
                commonMenuItems.filterNot { it.title == stringResource(R.string.share) }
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

    LaunchedEffect(search) {
        snapshotFlow { search.value }
            .collect { s ->
                s?.let {
                    when (it) {
                        is Search.TabSearch -> {
                            onSearchInTab(it.word, it.tab)
                        }

                        is Search.GlobalSearch -> {
                            search(it.word)
                            pagerState.scrollToPage(Tab.DICTIONARY.ordinal)
                        }
                    }
                    mainScreenViewModel.onDeepLinkProcessed()
                }
            }
    }

    @OptIn(ExperimentalMaterial3WindowSizeClassApi::class)
    val tabBarDisplay = tabBarDisplay(calculateWindowSizeClass(LocalActivity.current!!))
    val scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior()

    // Show the search bar again when switching tabs
    LaunchedEffect(pagerState.currentPage) {
        scrollBehavior.state.heightOffset = 0f
    }

    val expandTopBar: () -> Unit = {
        coroutineScope.launch {
            animate(
                initialValue = scrollBehavior.state.heightOffset,
                targetValue = 0f,
            ) { value, _ ->
                scrollBehavior.state.heightOffset = value
            }
        }
    }

    Scaffold(
        snackbarHost = {
            SnackbarHost(hostState = snackbarHostState)
        },
        topBar = {
            Box(
                modifier =
                    Modifier.background(MaterialTheme.colorScheme.primary)
                        .windowInsetsPadding(
                            WindowInsets.systemBars.only(
                                WindowInsetsSides.Top + WindowInsetsSides.Horizontal,
                            ),
                        ),
            ) {
                Column(
                    modifier =
                        Modifier.clipToBounds() // don't draw behind the status bar
                            .layout { measurable, constraints ->
                                val placeable = measurable.measure(constraints)
                                // How far it's allowed to collapse
                                scrollBehavior.state.heightOffsetLimit = -placeable.height.toFloat()
                                val offset = scrollBehavior.state.heightOffset.roundToInt()
                                val height = (placeable.height + offset).coerceAtLeast(0)
                                layout(placeable.width, height) {
                                    placeable.placeRelative(0, offset)
                                }
                            },
                ) {
                    MainSearchBar(
                        isLargeScreen = isLargeScreen,
                        menuItems = { menuItems },
                        onSearch = ::search,
                        onExpandedChange = {},
                    )
                    MainTabBarContent(
                        selectedTabIndex = pagerState.currentPage,
                        showTabText = tabBarDisplay.showText,
                        showTabIcons = tabBarDisplay.showIcons,
                        pages = pages,
                        onTabClicked = { index ->
                            coroutineScope.launch {
                                // Call scroll to on pagerState
                                pagerState.scrollToPage(index)
                            }
                        },
                    )
                }
            }
        },
        modifier = modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
    ) { contentPadding ->
        HorizontalPager(
            state = pagerState,
            beyondViewportPageCount = 5,
            modifier = Modifier.padding(contentPadding).testTag(MAIN_PAGER_TAG),
        ) { page ->
            val tab = pages[page]
            MainTabContent(
                isLargeScreen = isLargeScreen,
                tab = tab,
                onImeClosed = expandTopBar,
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
                    snackbarHostState.showSnackbar(message = text)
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

private fun createMenuItems(
    resources: Resources,
    menu: MutableList<SearchBarMenuItem>,
    items: List<MenuItem>,
): List<SearchBarMenuItem> {
    items.forEach {
        if (it.children.isNotEmpty()) {
            val subMenu =
                SearchBarMenuItem(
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
                ),
            )
        }
    }
    return menu
}
