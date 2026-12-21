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

package ca.rmen.android.poetassistant.main.search.data

import android.text.TextUtils
import ca.rmen.android.poetassistant.UserDb
import ca.rmen.android.poetassistant.di.qualifiers.IODispatcher
import ca.rmen.android.poetassistant.main.dictionaries.data.EmbeddedDb
import ca.rmen.android.poetassistant.main.search.Entry
import ca.rmen.android.poetassistant.main.search.Source
import ca.rmen.android.poetassistant.main.search.SuggestionsRepository
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext

@Singleton
class RoomSuggestionsRepository
@Inject
constructor(
    userDb: UserDb,
    private val embeddedDb: EmbeddedDb,
    @IODispatcher private val ioDispatcher: CoroutineDispatcher,
) : SuggestionsRepository {

    companion object {
        private const val MAX_PREFIX_MATCHES = 10
    }

    private val suggestionDao = userDb.suggestionDao()

    override suspend fun getSuggestions(filter: String?): List<Entry> {
        return withContext(ioDispatcher) {
            val history =
                suggestionDao
                    .getSuggestions()
                    .map { Entry(Source.HISTORY, it.word) }
                    .asSequence()
                    .filter { TextUtils.isEmpty(filter) || it.word.contains(filter!!) }
                    .distinct()
                    .sortedBy { it.word }
                    .toList()

            val similarSoundingWords =
                if (filter.isNullOrBlank()) emptyList()
                else
                    findWordsWithPrefix(filter.trim().lowercase(Locale.getDefault())).map {
                        Entry(Source.DICTIONARY, it)
                    }

            history + similarSoundingWords
        }
    }

    override suspend fun addSuggestion(suggestion: String) =
        withContext(ioDispatcher) {
            suggestionDao.insertAll(Suggestion(suggestion))
        }

    override suspend fun clear() =
        withContext(ioDispatcher) {
            suggestionDao.deleteAll()
        }

    /** @return at most limit words starting with the given prefix */
    private fun findWordsWithPrefix(prefix: String): Array<String> {
        val projection = arrayOf("word")
        val selection = "has_definition=1 AND word LIKE ?"
        val selectionArgs = arrayOf("$prefix%")
        val orderBy = "word"
        embeddedDb
            .query(
                distinct = true,
                table = "word_variants",
                projection = projection,
                selection = selection,
                selectionArgs = selectionArgs,
                orderBy = orderBy,
                limit = MAX_PREFIX_MATCHES.toString(),
            )
            ?.use { cursor ->
                if (cursor.count > 0) {
                    val result = Array(cursor.count) { "" }
                    while (cursor.moveToNext()) {
                        result[cursor.position] = cursor.getString(0)
                    }
                    return result
                }
            }
        return emptyArray()
    }
}
