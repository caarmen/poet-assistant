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

package ca.rmen.android.poetassistant.main.dictionaries.dictionary.data

import ca.rmen.android.poetassistant.di.qualifiers.IODispatcher
import ca.rmen.android.poetassistant.main.dictionaries.data.EmbeddedDb
import ca.rmen.android.poetassistant.main.dictionaries.dictionary.DictionaryEntry
import ca.rmen.android.poetassistant.main.dictionaries.dictionary.DictionaryRepository
import ca.rmen.android.poetassistant.main.dictionaries.dictionary.WordNotFoundException
import javax.inject.Inject
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext

/**
 * Implementation of DictionaryRepository using the existing EmbeddedDb class. This is the only
 * place in the new architecture where EmbeddedDb is used. Do not modify EmbeddedDb's package or
 * imports (per spec).
 *
 * @param embeddedDb The legacy embedded database access class.
 * @param ioDispatcher The coroutine dispatcher for IO operations.
 */
class EmbeddedDbDictionaryRepository
@Inject
constructor(
    private val embeddedDb: EmbeddedDb,
    @IODispatcher private val ioDispatcher: CoroutineDispatcher,
) : DictionaryRepository {

    /**
     * Looks up a word in the dictionary.
     *
     * @param word The word to look up.
     * @return The DictionaryEntry containing the word and its definitions.
     * @throws WordNotFoundException if the word is not found in the dictionary.
     */
    override suspend fun lookup(word: String): DictionaryEntry =
        withContext(ioDispatcher) {
            embeddedDb
                .query(
                    table = "dictionary",
                    projection = arrayOf("part_of_speech", "definition"),
                    selection = "word=?",
                    selectionArgs = arrayOf(word),
                )
                ?.use { cursor ->
                    if (cursor.count == 0) throw WordNotFoundException(word)
                    val result = mutableListOf<DictionaryEntry.DictionaryEntryDetails>()
                    while (cursor.moveToNext()) {
                        result.add(
                            DictionaryEntry.DictionaryEntryDetails(
                                partOfSpeech = cursor.getString(0),
                                definition = cursor.getString(1),
                            ),
                        )
                    }
                    DictionaryEntry(word, result)
                } ?: throw WordNotFoundException(word)
        }

    /**
     * Gets words that share the same stem as the given word.
     *
     * @param stem The stem to search for.
     * @return List of words that share this stem, or an empty list if none found.
     */
    override suspend fun getWordsByStem(stem: String): List<String> =
        withContext(ioDispatcher) {
            embeddedDb
                .query(
                    distinct = true,
                    table = "stems",
                    projection = arrayOf("word"),
                    selection = "stem=?",
                    selectionArgs = arrayOf(stem),
                    orderBy = null,
                    limit = null,
                )
                ?.use { cursor ->
                    buildList {
                        while (cursor.moveToNext()) {
                            add(cursor.getString(0))
                        }
                    }
                } ?: emptyList()
        }

    /**
     * Finds words matching the given SQLite pattern. Returns all matching words without applying
     * any limit. This replaces the legacy Dictionary.findWordsByPattern logic.
     *
     * @param pattern The SQLite pattern to match (using _ and % wildcards).
     * @return List of all words matching the pattern, sorted alphabetically.
     */
    override suspend fun findByPattern(pattern: String): List<String> =
        withContext(ioDispatcher) {
            embeddedDb
                .query(
                    distinct = true,
                    table = "dictionary",
                    projection = arrayOf("word"),
                    selection = "word LIKE ?",
                    selectionArgs = arrayOf(pattern),
                    orderBy = "word",
                    limit = null,
                )
                ?.use { cursor ->
                    buildList {
                        while (cursor.moveToNext()) {
                            add(cursor.getString(0))
                        }
                    }
                } ?: emptyList()
        }

    /**
     * Gets words with a google_ngram_frequency in the given range (exclusive bounds), sorted by
     * word ascending.
     *
     * @param minFrequency The minimum frequency (exclusive).
     * @param maxFrequency The maximum frequency (exclusive).
     * @return matching words, or an empty list if the dictionary DB is not loaded.
     */
    override suspend fun getWordsInFrequencyRange(
        minFrequency: Int,
        maxFrequency: Int,
    ): List<String> =
        withContext(ioDispatcher) {
            embeddedDb
                .query(
                    distinct = false,
                    table = "stems",
                    projection = arrayOf("word"),
                    selection = "google_ngram_frequency > ? AND google_ngram_frequency < ?",
                    selectionArgs = arrayOf(minFrequency.toString(), maxFrequency.toString()),
                    orderBy = "word ASC",
                    limit = null,
                )
                ?.use { cursor ->
                    buildList {
                        while (cursor.moveToNext()) {
                            add(cursor.getString(0))
                        }
                    }
                } ?: emptyList()
        }
}
