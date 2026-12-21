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

package ca.rmen.android.poetassistant.main.dictionaries.data

import android.annotation.SuppressLint
import android.content.Context
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteDatabaseCorruptException
import android.database.sqlite.SQLiteException
import android.util.Log
import ca.rmen.android.poetassistant.Constants
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.File
import java.io.IOException
import java.util.concurrent.locks.ReentrantLock
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.concurrent.withLock
import kotlin.math.ceil

/**
 * The embedded db is using SQLiteDatabase instead of an ORM like Room or SQLDelight.
 *
 * Room could be interesting, to have consistency in DB apis between the embedded db and the user
 * db. BUT: Room requires tables to have primary keys, which the embedded db doesn't.
 *
 * SQLDelight may be more lenient regarding primary keys, but having two ORMs in the same
 * application may not be optimal. At least SQLiteDatabase is included in Android (no additional
 * library is needed).
 */
@Singleton
class EmbeddedDb @Inject constructor(@param:ApplicationContext val context: Context) {
    companion object {
        private val TAG = Constants.TAG + EmbeddedDb::class.java.simpleName
        private const val MAX_QUERY_ARGUMENT_COUNT = 500
        private const val DB_NAME = "poet_assistant.db"
        private const val MAX_DB_RESTORE_ATTEMPTS = 3

        /**
         * SQLite doesn't support unlimited number of query arguments. If we have to do a mega huge
         * query, for example with a clause like `WHERE word in (?, ?, ?, ?, ?, ... ?)', with
         * thousands of `?' args, we will need to perform multiple queries each with a clause of a
         * subset of the args, and aggregate the results.
         *
         * @param totalArgCount the total number of arguments we have in our mega query.
         * @param maxArgCountPerQuery the total number of arguments a single query can allow.
         * @return the number of smaller queries which must be done.
         */
        fun getQueryCount(
            totalArgCount: Int,
            maxArgCountPerQuery: Int = MAX_QUERY_ARGUMENT_COUNT,
        ): Int {
            return ceil(totalArgCount.toDouble() / maxArgCountPerQuery).toInt()
        }

        /**
         * @return the number of arguments in the query at index queryNumber (0-based index).
         * @see #getQueryCount(int, int)
         */
        fun getArgCountInQuery(
            totalArgCount: Int,
            maxArgCountPerQuery: Int,
            queryNumber: Int,
        ): Int = minOf(maxArgCountPerQuery, totalArgCount - queryNumber * maxArgCountPerQuery)

        /**
         * @param allArgs the total set of arguments we need to process
         * @return the arguments in the query at index queryNumber (0-based index).
         * @see #getQueryCount(int, int)
         */
        fun getArgsInQuery(
            allArgs: Array<String>,
            queryNumber: Int,
            maxArgCount: Int = MAX_QUERY_ARGUMENT_COUNT,
        ): Array<String> {
            val argCountThisQuery = getArgCountInQuery(allArgs.size, maxArgCount, queryNumber)
            return Array(argCountThisQuery) { i ->
                allArgs[queryNumber * maxArgCount + i]
            }
        }

        fun buildInClause(size: Int): String = (0 until size).joinToString(",", "(", ")") { "?" }
    }

    private var db: SQLiteDatabase? = null
    private val lock = ReentrantLock()
    private var dbRestoreAttemptCount = 0
    private val dbDir = context.getDir("databases", Context.MODE_PRIVATE)
    private val dbFile = File(dbDir, DB_NAME)

    private fun getDb(): SQLiteDatabase? {
        open()
        return db
    }

    @SuppressLint("Recycle") // The caller must close the Cursor
    fun query(
        table: String,
        projection: Array<String>,
        selection: String,
        selectionArgs: Array<String>,
        distinct: Boolean = false,
        orderBy: String? = null,
        limit: String? = null,
    ): Cursor? {
        val db = getDb() ?: return null
        return try {
            val cursor = db.query(
                distinct,
                table,
                projection,
                selection,
                selectionArgs,
                null,
                null,
                orderBy,
                limit,
            )
            dbRestoreAttemptCount = 0
            cursor
        } catch (e: SQLiteDatabaseCorruptException) {
            handleDbCorruptException(e)
            null
        }
    }

    fun close() {
        lock.withLock {
            db?.let {
                it.close()
                db = null
            }
        }
    }

    /**
     * Issue #44 (https://github.com/caarmen/poet-assistant/issues/44): Some users reported an
     * {@link SQLiteDatabaseCorruptException}. If this happens, we try to recopy the db, up to a
     * limited number of times, before giving up.
     */
    private fun handleDbCorruptException(e: SQLiteDatabaseCorruptException) {
        Log.v(TAG, "Error querying db ${e.message}", e)
        if (dbRestoreAttemptCount >= MAX_DB_RESTORE_ATTEMPTS) {
            // Make the app crash.  We'll hopefully see if this is actually happening, by receiving
            // crash reports.
            throw RuntimeException(
                "Tried to recover the db $dbRestoreAttemptCount times. Giving up :(",
                e,
            )
        }
        lock.withLock {
            deleteDb()
            db = null
            open()
            dbRestoreAttemptCount++
        }
    }

    private fun open() {
        lock.withLock {
            if (db == null) {
                Log.v(TAG, "Open db $DB_NAME")
                copyDb()
                try {
                    val flags = SQLiteDatabase.OPEN_READONLY
                    db = SQLiteDatabase.openDatabase(dbFile.absolutePath, null, flags)
                } catch (e: SQLiteException) {
                    Log.w(TAG, "Could not open database $DB_NAME: ${e.message}", e)
                }
            }
        }
    }

    private fun copyDb() {
        if (dbFile.exists()) return

        Log.v(TAG, "$dbFile not found")

        val tmpDbFile = File(dbDir, "${DB_NAME}.tmp")

        try {
            context.assets.open(DB_NAME).use { input ->
                tmpDbFile.outputStream().use { output ->
                    input.copyTo(output)
                }
            }
            Log.v(TAG, "write $tmpDbFile")
        } catch (e: IOException) {
            Log.e(TAG, "Error writing to $dbFile: ${e.message}", e)
            deleteDb(tmpDbFile)
            return
        }
        if (!tmpDbFile.renameTo(dbFile)) {
            Log.e(TAG, "Error renaming $tmpDbFile to $dbFile")
            deleteDb(tmpDbFile)
            deleteDb()
        } else {
            Log.v(TAG, "Successfully wrote db to $dbFile")
        }
    }

    private fun deleteDb(file: File = dbFile) {
        if (file.exists()) {
            val deleted = file.delete()
            Log.v(TAG, "deleteDb: deletion of ${file.absolutePath}: $deleted")
        }
    }
}
