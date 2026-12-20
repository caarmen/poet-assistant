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

import android.app.Application
import android.net.Uri
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import ca.rmen.android.poetassistant.UserDb
import ca.rmen.android.poetassistant.main.favorites.data.RoomFavoritesRepository
import java.io.BufferedWriter
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.io.InputStream
import java.io.OutputStreamWriter
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.shadows.ShadowEnvironment

@RunWith(RobolectricTestRunner::class)
class TestFavoritesRepository {

    @Test
    @Throws(Exception::class)
    fun importTest() = runTest {
        val applicationContext = ApplicationProvider.getApplicationContext<Application>()
        val db =
            Room.databaseBuilder(
                    applicationContext,
                    UserDb::class.java,
                    "userdata.db",
                )
                .allowMainThreadQueries()
                .addMigrations(UserDb.MIGRATION_1_2)
                .build()
        val favoritesRepository =
            RoomFavoritesRepository(
                applicationContext,
                StandardTestDispatcher(testScheduler),
                db,
            )
        var favoriteWords = favoritesRepository.getFavorites()
        assertEquals(0, favoriteWords.size)
        val uri = createFavoritesFile()
        shadowOf(applicationContext.contentResolver).registerInputStream(uri, openInputStream(uri))
        favoritesRepository.importFavorites(uri)
        favoriteWords = favoritesRepository.getFavorites()
        assertEquals(2, favoriteWords.size)
        db.close()
    }

    @Throws(Exception::class)
    private fun createFavoritesFile(): Uri {
        val applicationContext = ApplicationProvider.getApplicationContext<Application>()
        ShadowEnvironment.setExternalStorageState(android.os.Environment.MEDIA_MOUNTED)
        val file = File(applicationContext.getExternalFilesDir(null), "my-favorite-words.txt")
        val writer = BufferedWriter(OutputStreamWriter(FileOutputStream(file)))
        writer.write("hello")
        writer.newLine()
        writer.write("tired")
        writer.newLine()
        writer.close()
        return Uri.fromFile(file)
    }

    @Throws(Exception::class)
    private fun openInputStream(uri: Uri): InputStream? {
        if ("file" == uri.scheme) {
            val file = File(uri.path!!)
            return FileInputStream(file)
        }
        return null
    }
}
