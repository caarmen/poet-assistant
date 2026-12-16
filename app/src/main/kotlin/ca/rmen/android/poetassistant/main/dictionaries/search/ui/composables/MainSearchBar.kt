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

package ca.rmen.android.poetassistant.main.dictionaries.search.ui.composables

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ca.rmen.android.poetassistant.main.dictionaries.search.suggestions.SuggestionsViewModel

@Composable
fun MainSearchBar(
    isLargeScreen: Boolean,
    menuItems: () -> List<SearchBarMenuItem>,
    onSearch: (String) -> Unit,
    onExpandedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val suggestionsViewModel: SuggestionsViewModel = hiltViewModel()
    val suggestions by suggestionsViewModel.suggestions.collectAsStateWithLifecycle()
    MainSearchBarContent(
        isLargeScreen = isLargeScreen,
        suggestions = suggestions,
        menuItems = menuItems,
        onQueryChange = suggestionsViewModel::setTypedText,
        onSearch = {
            suggestionsViewModel.addSuggestion(it)
            onSearch(it)
        },
        onExpandedChange = onExpandedChange,
    )
}
