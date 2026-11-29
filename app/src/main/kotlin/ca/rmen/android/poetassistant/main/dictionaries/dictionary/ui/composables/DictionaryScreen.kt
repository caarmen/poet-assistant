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

package ca.rmen.android.poetassistant.main.dictionaries.dictionary.ui.composables

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ca.rmen.android.poetassistant.main.common.usecases.OpenExternalSearchUseCase
import ca.rmen.android.poetassistant.main.common.usecases.ShareUseCase
import ca.rmen.android.poetassistant.main.dictionaries.dictionary.DictionaryScreenViewModel

/**
 * Top-level composable for the Dictionary screen.
 * Observes the ViewModel state and displays the appropriate UI.
 *
 * @param query The word to search, or null if no search was requested.
 * @param onQueryConsumed Callback to indicate that the query was consumed.
 * @param shareRequested True when a share was requested from outside the screen.
 * @param onShareConsumed Callback to indicate that the share request was consumed.
 * @param modifier The modifier for this composable.
 */
@Composable
fun DictionaryScreen(
    query: String?,
    onQueryConsumed: (String) -> Unit,
    shareRequested: Boolean,
    onShareConsumed: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val viewModel: DictionaryScreenViewModel = hiltViewModel()
    val context = LocalContext.current
    val shareUseCase = remember { ShareUseCase() }
    val openExternalSearchUseCase = remember { OpenExternalSearchUseCase() }
    val state by viewModel.state.collectAsStateWithLifecycle()

    val shareState by viewModel.share.collectAsStateWithLifecycle()

    LaunchedEffect(shareState) {
        shareState?.let {
            shareUseCase(it, context)
            viewModel.onShareSent()
        }
    }

    LaunchedEffect(query) {
        query?.let {
            viewModel.onWordSearched(it)
            onQueryConsumed(it)
        }
    }

    LaunchedEffect(shareRequested) {
        if (shareRequested) {
            viewModel.onShare()
            onShareConsumed()
        }
    }

    DictionaryScreenContent(
        state = state,
        onToggleFavorite = { word, isFavorite ->
            viewModel.onSetFavorite(word, isFavorite)
        },
        onSpeakWord = { word ->
            viewModel.onSpeakWord(word)
        },
        onSearchWeb = { word ->
            openExternalSearchUseCase(word, context)
        },
        modifier = modifier,
    )
}
