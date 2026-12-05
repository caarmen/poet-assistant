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
    onMenuItemClick: (Int) -> Unit = {},
) {
    val suggestionsViewModel: SuggestionsViewModel = hiltViewModel()
    val suggestions by suggestionsViewModel.suggestions.collectAsStateWithLifecycle()
    MainSearchBarContent(
        isLargeScreen = isLargeScreen,
        suggestions = suggestions,
        menuItems = menuItems,
        onMenuItemClick = onMenuItemClick,
        onQueryChange = suggestionsViewModel::setTypedText,
        onSearch = {
            suggestionsViewModel.addSuggestion(it)
            onSearch(it)
        },
        onExpandedChange = onExpandedChange,
    )
}
