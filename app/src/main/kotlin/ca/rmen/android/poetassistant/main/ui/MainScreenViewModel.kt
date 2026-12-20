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

package ca.rmen.android.poetassistant.main.ui

import android.net.Uri
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import ca.rmen.android.poetassistant.Constants
import ca.rmen.android.poetassistant.main.Tab
import ca.rmen.android.poetassistant.main.dictionaries.dictionary.usecases.GetRandomWordUseCase
import ca.rmen.android.poetassistant.settings.SettingsRepository
import ca.rmen.android.poetassistant.settings.Theme
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed class Search {
    data class TabSearch(val word: String, val tab: Tab) : Search()

    data class GlobalSearch(val word: String) : Search()
}

@HiltViewModel
class MainScreenViewModel
@Inject
constructor(
    private val settingsRepository: SettingsRepository,
    private val getRandomWordUseCase: GetRandomWordUseCase,
) : ViewModel() {

    companion object {
        private val TAG = Constants.TAG + MainScreenViewModel::class.java.simpleName
    }

    val theme: StateFlow<Theme> =
        settingsRepository.settingsFlow
            .map { it.theme }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000),
                initialValue = settingsRepository.getTheme(),
            )

    val search: StateFlow<Search?>
        field = MutableStateFlow(null)

    fun getSelectedTab() = settingsRepository.getTab()

    fun setSelectedTab(tab: Tab) {
        if (tab <= Tab.FAVORITES) {
            viewModelScope.launch {
                settingsRepository.setTab(tab)
            }
        }
    }

    fun onDeepLinkReceived(uri: Uri) {
        Log.d(TAG, "handleDeepLink, uri=$uri")
        val word = uri.lastPathSegment
        val host = uri.host
        if (word.isNullOrBlank() || host.isNullOrBlank()) {
            return
        }
        if (Constants.DEEP_LINK_QUERY == host) {
            search.value = Search.GlobalSearch(word)
        } else {
            Tab.parse(host)?.let { tab ->
                search.value = Search.TabSearch(word, tab)
            }
        }
    }

    fun requestRandomWord() {
        viewModelScope.launch {
            getRandomWordUseCase()?.let { randomWord ->
                search.value = Search.GlobalSearch(randomWord)
            }
        }
    }

    fun onProcessText(tab: Tab, query: String) {
        search.value = Search.TabSearch(query, tab)
    }

    fun onDeepLinkProcessed() {
        search.value = null
    }
}
