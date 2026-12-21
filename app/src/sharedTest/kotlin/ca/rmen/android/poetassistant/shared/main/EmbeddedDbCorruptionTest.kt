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

package ca.rmen.android.poetassistant.shared.main

import android.content.Context
import androidx.test.ext.junit.runners.AndroidJUnit4
import ca.rmen.android.poetassistant.main.TestAppUtils.isIntelMac
import ca.rmen.android.poetassistant.main.dictionaries.data.EmbeddedDb
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import dagger.hilt.android.testing.HiltTestApplication
import java.io.File
import javax.inject.Inject
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertThrows
import org.junit.Assume.assumeFalse
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

@HiltAndroidTest
@Config(application = HiltTestApplication::class)
@RunWith(AndroidJUnit4::class)
class EmbeddedDbCorruptionTest {

    @get:Rule(order = 0) val hiltTestRule = HiltAndroidRule(this)

    @Inject lateinit var embeddedDb: EmbeddedDb
    @Inject @ApplicationContext lateinit var context: Context

    @Before
    fun setUp() {
        hiltTestRule.inject()
    }

    @After
    fun tearDown() {
        embeddedDb.close()
        dbFile.delete()
    }

    private val dbFile: File
        get() = File(context.getDir("databases", Context.MODE_PRIVATE), "poet_assistant.db")

    @Test
    fun query_onCorruptDb_restoresDbFromAssets() {
        assumeFalse(
            "Corrupt db detection works differently on BundledSQLiteDriver vs AndroidSQLiteDriver. BundledSQLiteDriver is used on prod, AndroidSQLiteDriver is used only on macOS Intel",
            isIntelMac,
        )
        // Force the initial copy and open.
        assertNotNull(embeddedDb.query("SELECT word FROM stems LIMIT 1") { it.getText(0) })
        embeddedDb.close()

        // Corrupt the db file.
        dbFile.writeBytes(byteArrayOf(1, 2, 3, 4))

        // This query hits the corruption, restores the db, returns null.
        embeddedDb.query("SELECT word FROM stems LIMIT 1") { it.getText(0) }

        // The next query works again on the restored db.
        assertNotNull(embeddedDb.query("SELECT word FROM stems LIMIT 1") { it.getText(0) })
        assertEquals("SQLite format 3", dbFile.readBytes().copyOfRange(0, 15).decodeToString())
    }

    @Test
    fun query_onPlainSqlError_rethrows() {
        // A syntax error is not corruption. It must propagate, not trigger a restore.
        assertThrows(android.database.SQLException::class.java) {
            embeddedDb.query("SELECT FROM nowhere") { it.getText(0) }
        }
    }
}
