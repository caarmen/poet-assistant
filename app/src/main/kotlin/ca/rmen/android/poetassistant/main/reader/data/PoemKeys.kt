package ca.rmen.android.poetassistant.main.reader.data

import androidx.datastore.preferences.core.stringPreferencesKey

object PoemKeys {
    val POEM_TEXT = stringPreferencesKey("poem_text")
    val POEM_URI = stringPreferencesKey("poem_uri")
    val POEM_NAME = stringPreferencesKey("poem_name")
}
