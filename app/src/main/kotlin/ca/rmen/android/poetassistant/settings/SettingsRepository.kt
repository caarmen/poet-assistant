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

import ca.rmen.android.poetassistant.main.Tab
import kotlinx.coroutines.flow.StateFlow

interface SettingsRepository {
    val settingsFlow: StateFlow<Settings>
    val voiceFlow: StateFlow<String>
    val voiceSpeedFlow: StateFlow<Int>
    val voicePitchFlow: StateFlow<Int>
    val tabFlow: StateFlow<Tab>

    suspend fun setLayout(layout: Layout)

    fun getTheme(): Theme

    suspend fun setTheme(theme: Theme)

    fun getVoice(): String

    suspend fun setVoice(voice: String)

    /** Gets the voice speed. */
    fun getVoiceSpeed(): Int

    /**
     * Sets the voice speed. The value is clamped to the 0-200 range, which is the range the sliders
     * offer.
     */
    suspend fun setVoiceSpeed(voiceSpeed: Int)

    /** Gets the voice pitch. */
    fun getVoicePitch(): Int

    /** Sets the voice pitch. The value is clamped to the 0-200 range, like the speed. */
    suspend fun setVoicePitch(voicePitch: Int)

    suspend fun setSelectionLookupEnabled(enabled: Boolean)

    suspend fun setWotdEnabled(enabled: Boolean)

    suspend fun setWotdNotificationPriority(priority: WotdNotificationPriority)

    suspend fun setAllRhymesEnabled(enabled: Boolean)

    suspend fun setAOAAMatchEnabled(enabled: Boolean)

    suspend fun setAORAOMatchEnabled(enabled: Boolean)

    suspend fun setThesaurusReverseLookupEnabled(enabled: Boolean)

    /** The last-opened tab: persisted app state, not a user setting. */
    fun getTab(): Tab

    suspend fun setTab(newValue: Tab)

    /** The app update time for which the WOTD migration last ran, or -1 if it never ran. */
    suspend fun getWotdMigrationLastUpdateTime(): Long

    /** Records the app update time for which the WOTD migration last ran. */
    suspend fun setWotdMigrationLastUpdateTime(time: Long)
}
