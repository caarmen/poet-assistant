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

package ca.rmen.android.poetassistant.main.favorites

import android.net.Uri
import ca.rmen.android.poetassistant.main.favorites.data.Favorite
import java.io.IOException
import kotlin.jvm.Throws
import kotlinx.coroutines.flow.Flow

interface FavoritesRepository {
    fun getIsFavoriteFlow(word: String): Flow<Boolean>

    fun getFavoritesFlow(): Flow<List<Favorite>>

    suspend fun getFavorites(): Set<String>

    @Throws(IOException::class) suspend fun exportFavorites(uri: Uri)

    suspend fun saveFavorite(word: String, isFavorite: Boolean)

    @Throws(IOException::class) suspend fun importFavorites(uri: Uri)

    suspend fun clear()
}
