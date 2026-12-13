package ca.rmen.android.poetassistant.main.reader.data

import android.util.Log
import androidx.core.net.toUri
import androidx.datastore.core.DataStore
import androidx.datastore.core.IOException
import androidx.datastore.preferences.core.MutablePreferences
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import ca.rmen.android.poetassistant.di.PoemDataStore
import ca.rmen.android.poetassistant.di.IODispatcher
import ca.rmen.android.poetassistant.Constants
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import javax.inject.Inject
import javax.inject.Singleton

/**
 * [PoemRepository] backed by Preferences DataStore.
 * The DataStore file and keys are stable across app versions, so a
 * user's poem survives app updates.
 */
@Singleton
class DataStorePoemRepository @Inject constructor(
    @PoemDataStore private val dataStore: DataStore<Preferences>,
    @IODispatcher private val ioDispatcher: CoroutineDispatcher,
) : PoemRepository {

    companion object {
        private val TAG = Constants.TAG + DataStorePoemRepository::class.simpleName
    }

    private val scope = CoroutineScope(ioDispatcher)
    private val writes = Channel<(MutablePreferences) -> Unit>(Channel.UNLIMITED)

    init {
        scope.launch {
            for (change in writes) {
                try {
                    dataStore.edit { change(it) }
                } catch (e: IOException) {
                    Log.e(TAG, "Couldn't save", e)
                }
            }
        }
    }

    override val poem: StateFlow<Poem?> = dataStore.data
        .map { prefs -> prefs.toPoem() }
        .stateIn(scope, SharingStarted.Eagerly, runBlocking { dataStore.data.first().toPoem() })

    override fun setPoem(poem: Poem) {
        scope.launch {
            dataStore.edit { prefs ->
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
    }

    override fun updatePoemText(text: String) {
        scope.launch {
            dataStore.edit { prefs -> prefs[PoemKeys.POEM_TEXT] = text }
        }
    }

    override fun clear() {
        scope.launch {
            dataStore.edit { prefs ->
                prefs.remove(PoemKeys.POEM_TEXT)
                prefs.remove(PoemKeys.POEM_URI)
                prefs.remove(PoemKeys.POEM_NAME)
            }
        }
    }

    private fun Preferences.toPoem(): Poem? {
        val uri = this[PoemKeys.POEM_URI]
        val text = this[PoemKeys.POEM_TEXT]
        return when {
            uri != null -> Poem.PersistedPoem(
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
