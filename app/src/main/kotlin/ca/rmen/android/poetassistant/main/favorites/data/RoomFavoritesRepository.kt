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

package ca.rmen.android.poetassistant.main.favorites.data

import android.content.Context
import android.net.Uri
import android.text.TextUtils
import android.util.Log
import ca.rmen.android.poetassistant.Constants
import ca.rmen.android.poetassistant.UserDb
import ca.rmen.android.poetassistant.di.qualifiers.IODispatcher
import ca.rmen.android.poetassistant.main.favorites.FavoritesRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.BufferedReader
import java.io.BufferedWriter
import java.io.IOException
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

@Singleton
class RoomFavoritesRepository
@Inject
constructor(
    @ApplicationContext private val context: Context,
    @IODispatcher private val ioDispatcher: CoroutineDispatcher,
    userDb: UserDb,
) : FavoritesRepository {
    companion object {
        private val TAG = Constants.TAG + FavoritesRepository::class.java.simpleName
    }

    private val favoriteDao = userDb.favoriteDao()

    override fun getIsFavoriteFlow(word: String): Flow<Boolean> {
        return favoriteDao.getCountFlow(word).map { count -> count > 0 }
    }

    override fun getFavoritesFlow(): Flow<List<Favorite>> = favoriteDao.getFavoritesFlow()

    override suspend fun getFavorites(): Set<String> {
        return favoriteDao.getFavorites().map(Favorite::getWord).toSet()
    }

    @Throws(IOException::class)
    override suspend fun exportFavorites(uri: Uri) {
        withContext(ioDispatcher) {
            val outputStream =
                context.contentResolver.openOutputStream(uri)
                    ?: throw IOException("Can't open null output stream")
            BufferedWriter(OutputStreamWriter(outputStream)).use { writer ->
                val favorites = getFavorites()
                favorites.forEach {
                    writer.write(it)
                    writer.newLine()
                }
            }
        }
    }

    override suspend fun saveFavorite(word: String, isFavorite: Boolean) {
        if (isFavorite) favoriteDao.insert(Favorite(word)) else removeFavorite(word)
    }

    @Throws(IOException::class)
    override suspend fun importFavorites(uri: Uri) {
        withContext(ioDispatcher) {
            val inputStream =
                context.contentResolver.openInputStream(uri)
                    ?: throw IOException("Can't open null input stream")
            val favorites = getFavorites().toMutableList()
            val favoritesToAdd = HashSet<Favorite>()
            BufferedReader(InputStreamReader(inputStream)).use { reader ->
                reader.forEachLine { line ->
                    if (!TextUtils.isEmpty(line)) {
                        val favorite = line.trim().lowercase(Locale.getDefault())
                        if (!TextUtils.isEmpty(favorite) && !favorites.contains(favorite)) {
                            favorites.add(favorite)
                            favoritesToAdd.add(Favorite(favorite))
                        }
                    }
                }
                favoriteDao.insertAll(favoritesToAdd.toTypedArray())
            }
        }
    }

    private suspend fun removeFavorite(favorite: String) {
        Log.v(TAG, "removeFavorite $favorite")
        favoriteDao.delete(Favorite(favorite))
    }

    override suspend fun clear() {
        favoriteDao.deleteAll()
    }
}
