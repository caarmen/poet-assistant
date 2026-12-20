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

package ca.rmen.android.poetassistant.main.reader.data

import android.util.Log
import androidx.core.net.toUri
import androidx.datastore.core.DataStore
import androidx.datastore.core.IOException
import androidx.datastore.preferences.core.MutablePreferences
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import ca.rmen.android.poetassistant.Constants
import ca.rmen.android.poetassistant.di.DataStoreRepositoryScope
import ca.rmen.android.poetassistant.di.PoemDataStore
import ca.rmen.android.poetassistant.main.reader.Poem
import ca.rmen.android.poetassistant.main.reader.PoemRepository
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

/**
 * [ca.rmen.android.poetassistant.main.reader.PoemRepository] backed by Preferences DataStore. The
 * DataStore file and keys are stable across app versions, so a user's poem survives app updates.
 */
@Singleton
class DataStorePoemRepository
@Inject
constructor(
    @PoemDataStore private val dataStore: DataStore<Preferences>,
    @DataStoreRepositoryScope private val scope: CoroutineScope,
) : PoemRepository {

    companion object {
        private val TAG = Constants.TAG + DataStorePoemRepository::class.simpleName
    }

    // Blocks once: Read the initial settings from disk
    private val initialPrefs = runBlocking { dataStore.data.first() }

    override val poem: StateFlow<Poem?> =
        dataStore.data
            .map { prefs -> prefs.toPoem() }
            .stateIn(scope, SharingStarted.Eagerly, initialPrefs.toPoem())

    override suspend fun setPoem(poem: Poem) {
        update { prefs ->
            when (poem) {
                is Poem.PersistedPoem -> {
                    prefs[PoemKeys.POEM_URI] = poem.uri.toString()
                    if (poem.name != null) {
                        prefs[PoemKeys.POEM_NAME] = poem.name
                    } else {
                        prefs.remove(PoemKeys.POEM_NAME)
                    }
                }
                is Poem.TempPoem -> {
                    prefs.remove(PoemKeys.POEM_URI)
                    prefs.remove(PoemKeys.POEM_NAME)
                }
            }
            prefs[PoemKeys.POEM_TEXT] = poem.text
        }
    }

    override suspend fun updatePoemText(text: String) {
        update { prefs -> prefs[PoemKeys.POEM_TEXT] = text }
    }

    override suspend fun clear() {
        update { prefs ->
            prefs.remove(PoemKeys.POEM_TEXT)
            prefs.remove(PoemKeys.POEM_URI)
            prefs.remove(PoemKeys.POEM_NAME)
        }
    }

    private suspend fun update(transform: (MutablePreferences) -> Unit) {
        scope
            .async {
                try {
                    dataStore.edit(transform)
                } catch (e: IOException) {
                    Log.e(TAG, "Couldn't save poem", e)
                }
            }
            .await()
    }

    private fun Preferences.toPoem(): Poem? {
        val uri = this[PoemKeys.POEM_URI]
        val text = this[PoemKeys.POEM_TEXT]
        return when {
            uri != null ->
                Poem.PersistedPoem(
                    uri.toUri(),
                    this[PoemKeys.POEM_NAME],
                    // A uri without a stored text reads as a persisted
                    // poem with an empty text.
                    text ?: "",
                )
            text != null -> Poem.TempPoem(text)
            else -> null
        }
    }
}
