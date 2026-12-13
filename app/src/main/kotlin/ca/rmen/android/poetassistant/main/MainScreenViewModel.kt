package ca.rmen.android.poetassistant.main

import android.net.Uri
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import ca.rmen.android.poetassistant.Constants
import ca.rmen.android.poetassistant.settings.SettingsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed class DeepLinkSearch {
    data class TabSearch(val word: String, val tab: Tab) : DeepLinkSearch()
    data class GlobalSearch(val word: String) : DeepLinkSearch()
}

@HiltViewModel
class MainScreenViewModel @Inject constructor(
    private val settingsRepository: SettingsRepository,
) : ViewModel() {

    companion object {
        private val TAG = Constants.TAG + MainScreenViewModel::class.java.simpleName
    }

    val deepLinkSearch: StateFlow<DeepLinkSearch?> field = MutableStateFlow(null)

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
            deepLinkSearch.value = DeepLinkSearch.GlobalSearch(word)
        } else {
            Tab.parse(host)?.let { tab ->
                deepLinkSearch.value = DeepLinkSearch.TabSearch(word, tab)
            }
        }
    }

    fun onProcessText(tab: Tab, query: String) {
        deepLinkSearch.value = DeepLinkSearch.TabSearch(query, tab)
    }

    fun onDeepLinkProcessed() {
        deepLinkSearch.value = null
    }
}