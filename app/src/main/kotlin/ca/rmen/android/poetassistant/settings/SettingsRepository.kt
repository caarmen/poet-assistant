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

package ca.rmen.android.poetassistant.settings

import android.util.Log
import androidx.datastore.core.DataStore
import androidx.datastore.core.IOException
import androidx.datastore.preferences.core.MutablePreferences
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import ca.rmen.android.poetassistant.Constants
import ca.rmen.android.poetassistant.di.DataStoreRepositoryScope
import ca.rmen.android.poetassistant.di.SettingsDataStore
import ca.rmen.android.poetassistant.main.Tab
import ca.rmen.android.poetassistant.settings.data.SettingsKeys
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.runBlocking

@Singleton
class SettingsRepository
@Inject
constructor(
    @SettingsDataStore private val dataStore: DataStore<Preferences>,
    @DataStoreRepositoryScope private val scope: CoroutineScope,
) {

    companion object {
        private val TAG = Constants.TAG + SettingsRepository::class.simpleName

        private const val PREF_LAYOUT_CLEAN = "Clean"
        private const val PREF_LAYOUT_EFFICIENT = "Efficient"

        private const val PREF_THEME_LIGHT = "Light"
        private const val PREF_THEME_DARK = "Dark"
        private const val PREF_THEME_AUTO = "Auto"

        private const val PREF_WOTD_NOTIFICATION_PRIORITY_MAX = "max"
        private const val PREF_WOTD_NOTIFICATION_PRIORITY_HIGH = "high"
        private const val PREF_WOTD_NOTIFICATION_PRIORITY_DEFAULT = "default"
        private const val PREF_WOTD_NOTIFICATION_PRIORITY_LOW = "low"
        private const val PREF_WOTD_NOTIFICATION_PRIORITY_MIN = "min"

        private const val VOICE_SPEED_NORMAL = 100
        private const val VOICE_PITCH_NORMAL = 100
        private const val VOICE_SPEED_MIN = 0
        private const val VOICE_SPEED_MAX = 200
        private const val VOICE_PITCH_MIN = 0
        private const val VOICE_PITCH_MAX = 200

        private const val PREF_TAB_DEFAULT = "RHYMER"
    }

    // Blocks once: the getters need real values from the start.
    private val initialPrefs = runBlocking { dataStore.data.first() }

    private suspend fun update(transform: (MutablePreferences) -> Unit) {
        scope
            .async {
                try {
                    dataStore.edit(transform)
                } catch (e: IOException) {
                    Log.e(TAG, "Couldn't save settings", e)
                }
            }
            .await()
    }

    private fun Preferences.toSettings() =
        Settings(
            layout =
                when (this[SettingsKeys.LAYOUT]) {
                    PREF_LAYOUT_CLEAN -> Layout.CLEAN
                    else -> Layout.EFFICIENT
                },
            theme =
                when (this[SettingsKeys.THEME]) {
                    PREF_THEME_LIGHT -> Theme.LIGHT
                    PREF_THEME_DARK -> Theme.DARK
                    else -> Theme.AUTO
                },
            isThesaurusReverseLookupEnabled =
                this[SettingsKeys.THESAURUS_REVERSE_LOOKUP_ENABLED] ?: false,
            isAllRhymesEnabled = this[SettingsKeys.ALL_RHYMES_ENABLED] ?: false,
            isAOAAMatchEnabled = this[SettingsKeys.MATCH_AO_AA_ENABLED] ?: false,
            isAORAOMatchEnabled = this[SettingsKeys.MATCH_AOR_AO_ENABLED] ?: false,
            // Defaults: WOTD disabled, priority default.
            // Unknown stored priority values map to DEFAULT.
            isWotdEnabled = this[SettingsKeys.WOTD_ENABLED] ?: false,
            wotdNotificationPriority =
                when (
                    this[SettingsKeys.WOTD_NOTIFICATION_PRIORITY]
                        ?: PREF_WOTD_NOTIFICATION_PRIORITY_DEFAULT
                ) {
                    PREF_WOTD_NOTIFICATION_PRIORITY_MAX -> WotdNotificationPriority.MAX
                    PREF_WOTD_NOTIFICATION_PRIORITY_HIGH -> WotdNotificationPriority.HIGH
                    PREF_WOTD_NOTIFICATION_PRIORITY_LOW -> WotdNotificationPriority.LOW
                    PREF_WOTD_NOTIFICATION_PRIORITY_MIN -> WotdNotificationPriority.MIN
                    else -> WotdNotificationPriority.DEFAULT
                },
            voice = this[SettingsKeys.VOICE] ?: Settings.VOICE_SYSTEM,
            voiceSpeed = this[SettingsKeys.VOICE_SPEED] ?: VOICE_SPEED_NORMAL,
            voicePitch = this[SettingsKeys.VOICE_PITCH] ?: VOICE_PITCH_NORMAL,
            isSelectionLookupEnabled = this[SettingsKeys.SELECTION_LOOKUP] ?: true,
        )

    private fun Preferences.toTab() =
        Tab.parse(this[SettingsKeys.TAB] ?: PREF_TAB_DEFAULT) ?: Tab.RHYMER

    val settingsFlow: StateFlow<Settings> =
        dataStore.data
            .map { prefs -> prefs.toSettings() }
            .stateIn(scope, SharingStarted.Eagerly, initialPrefs.toSettings())

    val voiceFlow: StateFlow<String> =
        settingsFlow
            .map { it.voice }
            .stateIn(scope, SharingStarted.Eagerly, settingsFlow.value.voice)
    val voiceSpeedFlow: StateFlow<Int> =
        settingsFlow
            .map { it.voiceSpeed }
            .stateIn(scope, SharingStarted.Eagerly, settingsFlow.value.voiceSpeed)

    val voicePitchFlow: StateFlow<Int> =
        settingsFlow
            .map { it.voicePitch }
            .stateIn(scope, SharingStarted.Eagerly, settingsFlow.value.voicePitch)

    val tabFlow: StateFlow<Tab> =
        dataStore.data
            .map { prefs -> prefs.toTab() }
            .stateIn(scope, SharingStarted.Eagerly, initialPrefs.toTab())

    suspend fun setLayout(layout: Layout) {
        update { prefs ->
            prefs[SettingsKeys.LAYOUT] =
                when (layout) {
                    Layout.CLEAN -> PREF_LAYOUT_CLEAN
                    Layout.EFFICIENT -> PREF_LAYOUT_EFFICIENT
                }
        }
    }

    fun getTheme(): Theme = settingsFlow.value.theme

    suspend fun setTheme(theme: Theme) {
        update { prefs ->
            prefs[SettingsKeys.THEME] =
                when (theme) {
                    Theme.LIGHT -> PREF_THEME_LIGHT
                    Theme.DARK -> PREF_THEME_DARK
                    Theme.AUTO -> PREF_THEME_AUTO
                }
        }
    }

    fun getVoice(): String = settingsFlow.value.voice

    suspend fun setVoice(voice: String) {
        update { prefs -> prefs[SettingsKeys.VOICE] = voice }
    }

    /** Gets the voice speed. */
    fun getVoiceSpeed(): Int = settingsFlow.value.voiceSpeed

    /**
     * Sets the voice speed. The value is clamped to the 0-200 range, which is the range the sliders
     * offer.
     */
    suspend fun setVoiceSpeed(voiceSpeed: Int) {
        update { prefs ->
            prefs[SettingsKeys.VOICE_SPEED] = voiceSpeed.coerceIn(VOICE_SPEED_MIN, VOICE_SPEED_MAX)
        }
    }

    /** Gets the voice pitch. */
    fun getVoicePitch(): Int = settingsFlow.value.voicePitch

    /** Sets the voice pitch. The value is clamped to the 0-200 range, like the speed. */
    suspend fun setVoicePitch(voicePitch: Int) {
        update { prefs ->
            prefs[SettingsKeys.VOICE_PITCH] = voicePitch.coerceIn(VOICE_PITCH_MIN, VOICE_PITCH_MAX)
        }
    }

    suspend fun setSelectionLookupEnabled(enabled: Boolean) {
        update { prefs -> prefs[SettingsKeys.SELECTION_LOOKUP] = enabled }
    }

    suspend fun setWotdEnabled(enabled: Boolean) {
        update { prefs -> prefs[SettingsKeys.WOTD_ENABLED] = enabled }
    }

    suspend fun setWotdNotificationPriority(priority: WotdNotificationPriority) {
        val value =
            when (priority) {
                WotdNotificationPriority.MAX -> PREF_WOTD_NOTIFICATION_PRIORITY_MAX
                WotdNotificationPriority.HIGH -> PREF_WOTD_NOTIFICATION_PRIORITY_HIGH
                WotdNotificationPriority.LOW -> PREF_WOTD_NOTIFICATION_PRIORITY_LOW
                WotdNotificationPriority.MIN -> PREF_WOTD_NOTIFICATION_PRIORITY_MIN
                WotdNotificationPriority.DEFAULT -> PREF_WOTD_NOTIFICATION_PRIORITY_DEFAULT
            }
        update { prefs -> prefs[SettingsKeys.WOTD_NOTIFICATION_PRIORITY] = value }
    }

    suspend fun setAllRhymesEnabled(enabled: Boolean) {
        update { prefs -> prefs[SettingsKeys.ALL_RHYMES_ENABLED] = enabled }
    }

    suspend fun setAOAAMatchEnabled(enabled: Boolean) {
        update { prefs -> prefs[SettingsKeys.MATCH_AO_AA_ENABLED] = enabled }
    }

    suspend fun setAORAOMatchEnabled(enabled: Boolean) {
        update { prefs -> prefs[SettingsKeys.MATCH_AOR_AO_ENABLED] = enabled }
    }

    suspend fun setThesaurusReverseLookupEnabled(enabled: Boolean) {
        update { prefs ->
            prefs[SettingsKeys.THESAURUS_REVERSE_LOOKUP_ENABLED] = enabled
        }
    }

    /** The last-opened tab: persisted app state, not a user setting. */
    fun getTab(): Tab = tabFlow.value

    suspend fun setTab(newValue: Tab) {
        update { prefs -> prefs[SettingsKeys.TAB] = newValue.name }
    }

    /** The app update time for which the WOTD migration last ran, or -1 if it never ran. */
    suspend fun getWotdMigrationLastUpdateTime(): Long =
        dataStore.data.map { it[SettingsKeys.WOTD_MIGRATION_LAST_UPDATE_TIME] ?: -1L }.first()

    /** Records the app update time for which the WOTD migration last ran. */
    suspend fun setWotdMigrationLastUpdateTime(time: Long) {
        dataStore.edit { prefs -> prefs[SettingsKeys.WOTD_MIGRATION_LAST_UPDATE_TIME] = time }
    }
}
