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

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.rememberNestedScrollInteropConnection
import ca.rmen.android.poetassistant.main.Tab
import ca.rmen.android.poetassistant.main.dictionaries.dictionary.ui.composables.DictionaryScreen
import ca.rmen.android.poetassistant.main.dictionaries.patterns.ui.composables.PatternScreen
import ca.rmen.android.poetassistant.main.dictionaries.rhymes.ui.composables.RhymerScreen
import ca.rmen.android.poetassistant.main.dictionaries.thesaurus.ui.composables.ThesaurusScreen
import ca.rmen.android.poetassistant.main.favorites.ui.composables.FavoritesScreen
import ca.rmen.android.poetassistant.main.reader.ui.composables.MenuItem
import ca.rmen.android.poetassistant.main.reader.ui.composables.ReaderScreen
import ca.rmen.android.poetassistant.main.wotd.ui.composables.WotdScreen

const val MAIN_PAGER_TAG = "Main_Pager"

@Composable
fun MainTabContent(
    isLargeScreen: Boolean,
    tab: Tab,
    modifier: Modifier = Modifier,
    onImeClosed: () -> Unit = {},
    onQueryDictionaryConsumed: () -> Unit = {},
    onQueryPatternConsumed: () -> Unit = {},
    onQueryRhymerConsumed: () -> Unit = {},
    onQueryThesaurusConsumed: () -> Unit = {},
    onReaderMenuChanged: (List<MenuItem>) -> Unit = {},
    onSearchInTab: (String, Tab) -> Unit = { _, _ -> },
    onShareDictionaryConsumed: () -> Unit = {},
    onShareFavoritesConsumed: () -> Unit = {},
    onSharePatternConsumed: () -> Unit = {},
    onShareRhymerConsumed: () -> Unit = {},
    onShareThesaurusConsumed: () -> Unit = {},
    onShareWotdConsumed: () -> Unit = {},
    onSnackbarText: suspend (String) -> Unit = {},
    queryDictionary: String? = null,
    queryPattern: String? = null,
    queryRhymer: String? = null,
    queryThesaurus: String? = null,
    shareRequestedDictionary: Boolean = false,
    shareRequestedFavorites: Boolean = false,
    shareRequestedPattern: Boolean = false,
    shareRequestedRhymer: Boolean = false,
    shareRequestedThesaurus: Boolean = false,
    shareRequestedWotd: Boolean = false,
) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center,
    ) {
        when (tab) {
            Tab.RHYMER -> {
                RhymerScreen(
                    query = queryRhymer,
                    onQueryConsumed = onQueryRhymerConsumed,
                    shareRequested = shareRequestedRhymer,
                    onShareConsumed = onShareRhymerConsumed,
                    onSearchInTab = onSearchInTab,
                    onSnackbarText = onSnackbarText,
                    isLargeScreen = isLargeScreen,
                    modifier =
                        Modifier.fillMaxSize()
                            .nestedScroll(rememberNestedScrollInteropConnection()),
                )
            }

            Tab.THESAURUS -> {
                ThesaurusScreen(
                    query = queryThesaurus,
                    onQueryConsumed = onQueryThesaurusConsumed,
                    shareRequested = shareRequestedThesaurus,
                    onShareConsumed = onShareThesaurusConsumed,
                    isLargeScreen = isLargeScreen,
                    onSearchInTab = onSearchInTab,
                    onSnackbarText = onSnackbarText,
                    modifier =
                        Modifier.fillMaxSize()
                            .nestedScroll(rememberNestedScrollInteropConnection()),
                )
            }

            Tab.DICTIONARY -> {
                DictionaryScreen(
                    query = queryDictionary,
                    onQueryConsumed = onQueryDictionaryConsumed,
                    shareRequested = shareRequestedDictionary,
                    onShareConsumed = onShareDictionaryConsumed,
                    modifier =
                        Modifier.fillMaxSize()
                            .nestedScroll(rememberNestedScrollInteropConnection()),
                )
            }

            Tab.READER -> {
                ReaderScreen(
                    onMenuChanged = onReaderMenuChanged,
                    onSnackbarText = onSnackbarText,
                    onTtsError = {},
                    onImeClosed = onImeClosed,
                    modifier =
                        Modifier.fillMaxSize()
                            .nestedScroll(rememberNestedScrollInteropConnection()),
                )
            }

            Tab.FAVORITES -> {
                FavoritesScreen(
                    shareRequested = shareRequestedFavorites,
                    onShareConsumed = onShareFavoritesConsumed,
                    onSearchInTab = onSearchInTab,
                    onSnackbarText = onSnackbarText,
                    modifier =
                        Modifier.fillMaxSize()
                            .nestedScroll(rememberNestedScrollInteropConnection()),
                )
            }

            Tab.PATTERN -> {
                PatternScreen(
                    query = queryPattern,
                    onQueryConsumed = onQueryPatternConsumed,
                    shareRequested = shareRequestedPattern,
                    onShareConsumed = onSharePatternConsumed,
                    onSearchInTab = onSearchInTab,
                    onSnackbarText = onSnackbarText,
                    modifier =
                        Modifier.fillMaxSize()
                            .nestedScroll(rememberNestedScrollInteropConnection()),
                )
            }

            Tab.WOTD ->
                WotdScreen(
                    shareRequested = shareRequestedWotd,
                    onShareConsumed = onShareWotdConsumed,
                    onSearchInTab = onSearchInTab,
                    onSnackbarText = onSnackbarText,
                    modifier =
                        Modifier.fillMaxSize()
                            .nestedScroll(rememberNestedScrollInteropConnection()),
                )
        }
    }
}
