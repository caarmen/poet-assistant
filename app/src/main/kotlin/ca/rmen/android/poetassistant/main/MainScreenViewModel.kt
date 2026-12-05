package ca.rmen.android.poetassistant.main

import androidx.lifecycle.ViewModel
import ca.rmen.android.poetassistant.settings.SettingsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class MainScreenViewModel @Inject constructor(
    private val settingsRepository: SettingsRepository,
) : ViewModel() {

    fun getSelectedTab() = settingsRepository.tab

    fun setSelectedTab(tab: Tab) {
        if (tab <= Tab.FAVORITES) {
            settingsRepository.tab = tab
        }
    }
}