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

package ca.rmen.android.poetassistant.main.favorites.ui

import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import ca.rmen.android.poetassistant.R
import ca.rmen.android.poetassistant.main.common.models.Share
import ca.rmen.android.poetassistant.main.common.usecases.GetProcessTextMenuItemsUseCase
import ca.rmen.android.poetassistant.main.favorites.data.FavoritesRepository
import ca.rmen.android.poetassistant.main.favorites.usecases.CreateFavoritesShareUseCase
import ca.rmen.android.poetassistant.settings.Layout
import ca.rmen.android.poetassistant.settings.SettingsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@HiltViewModel
class FavoritesScreenViewModel
@Inject
constructor(
    settingsRepository: SettingsRepository,
    private val favoritesRepository: FavoritesRepository,
    private val createFavoritesShareUseCase: CreateFavoritesShareUseCase,
    private val getProcessTextMenuItemsUseCase: GetProcessTextMenuItemsUseCase,
) : ViewModel() {

    /** Alphabetically sorted list of favorite words as StateFlow. */
    val favorites: StateFlow<List<String>> =
        favoritesRepository
            .getFavoritesFlow()
            .map { favEntities -> favEntities.map { it.getWord() }.sorted() }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000),
                initialValue = emptyList(),
            )

    /** Current layout setting from DataStore, observed dynamically. */
    val layout: StateFlow<Layout> =
        settingsRepository.settingsFlow
            .map {
                it.layout
            }
            .distinctUntilChanged()
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000),
                initialValue = settingsRepository.settingsFlow.value.layout,
            )

    /** Snackbar message resource ID to display. Null means no snackbar should be shown. */
    @StringRes
    val snackbarTextResId: StateFlow<Int?>
        field = MutableStateFlow(null)

    /** Share data to be shared. Null means no share action is pending. */
    val share: StateFlow<Share?>
        field = MutableStateFlow(null)

    /**
     * Retrieves external apps that support process text for the given word.
     *
     * @param word The word to process with external apps.
     * @return List of external app menu items that can process the text.
     */
    suspend fun getExternalAppMenuItems(word: String) = getProcessTextMenuItemsUseCase(word)

    /**
     * Initiates sharing of the favorites list. Creates share content via
     * CreateFavoritesShareUseCase and exposes it through the share StateFlow.
     */
    fun onShare() {
        viewModelScope.launch {
            share.value = createFavoritesShareUseCase.invoke()
        }
    }

    /**
     * The share content was shared.
     *
     * Reset the share to null.
     */
    fun onShareSent() {
        share.value = null
    }

    /**
     * Toggle a word's favorite status. In the Favorites tab, this will always remove the word (set
     * isFavorite to false).
     */
    fun onToggleFavorite(word: String) {
        viewModelScope.launch {
            favoritesRepository.saveFavorite(word, false)
        }
    }

    /**
     * Called when text is copied to clipboard. Sets snackbarTextResId to trigger showing the
     * "Copied to clipboard" message.
     */
    fun onCopiedText() {
        snackbarTextResId.value = R.string.snackbar_copied_text
    }

    /**
     * Called when the snackbar has been shown. Resets snackbarTextResId to null to hide the
     * snackbar.
     */
    fun onSnackbarShown() {
        snackbarTextResId.value = null
    }

    /** Clear all favorites. */
    fun onDeleteAll() {
        viewModelScope.launch {
            favoritesRepository.clear()
            snackbarTextResId.value = R.string.favorites_cleared
        }
    }
}
