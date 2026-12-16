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

package ca.rmen.android.poetassistant.settings.data

import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey

object SettingsKeys {
    val LAYOUT = stringPreferencesKey("PREF_LAYOUT")
    val THEME = stringPreferencesKey("PREF_THEME")
    val THESAURUS_REVERSE_LOOKUP_ENABLED =
        booleanPreferencesKey("PREF_THESAURUS_REVERSE_LOOKUP_ENABLED")
    val ALL_RHYMES_ENABLED = booleanPreferencesKey("PREF_ALL_RHYMES_ENABLED")
    val MATCH_AO_AA_ENABLED = booleanPreferencesKey("PREF_MATCH_AO_AA_ENABLED")
    val MATCH_AOR_AO_ENABLED = booleanPreferencesKey("PREF_MATCH_AOR_AO_ENABLED")
    val WOTD_ENABLED = booleanPreferencesKey("PREF_WOTD_ENABLED")
    val WOTD_NOTIFICATION_PRIORITY = stringPreferencesKey("PREF_WOTD_NOTIFICATION_PRIORITY")
    val VOICE = stringPreferencesKey("PREF_VOICE")
    val VOICE_SPEED = intPreferencesKey("PREF_VOICE_SPEED_V3")
    val VOICE_PITCH = intPreferencesKey("PREF_VOICE_PITCH_V3")
    val SELECTION_LOOKUP = booleanPreferencesKey("PREF_SELECTION_LOOKUP")
    val TAB = stringPreferencesKey("PREF_TAB")

    // WOTD migration gate. Never shipped to prod, so not in the
    // SharedPreferencesMigration key set. Starts fresh in DataStore.
    val WOTD_MIGRATION_LAST_UPDATE_TIME = longPreferencesKey("PREF_WOTD_MIGRATION_LAST_UPDATE_TIME")
}
