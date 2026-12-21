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

package ca.rmen.android.poetassistant.main.dictionaries

import ca.rmen.android.poetassistant.main.dictionaries.data.EmbeddedDb
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Test

class TestDbHelper {

    companion object {
        private const val MAX_ARGS_PER_QUERY = 5
    }

    @Test
    fun testQueryCount() {
        assertEquals(1, EmbeddedDb.getQueryCount(1, MAX_ARGS_PER_QUERY))
        assertEquals(1, EmbeddedDb.getQueryCount(2, MAX_ARGS_PER_QUERY))
        assertEquals(1, EmbeddedDb.getQueryCount(3, MAX_ARGS_PER_QUERY))
        assertEquals(1, EmbeddedDb.getQueryCount(4, MAX_ARGS_PER_QUERY))
        assertEquals(1, EmbeddedDb.getQueryCount(5, MAX_ARGS_PER_QUERY))
        assertEquals(2, EmbeddedDb.getQueryCount(6, MAX_ARGS_PER_QUERY))
        assertEquals(2, EmbeddedDb.getQueryCount(7, MAX_ARGS_PER_QUERY))
        assertEquals(2, EmbeddedDb.getQueryCount(8, MAX_ARGS_PER_QUERY))
        assertEquals(2, EmbeddedDb.getQueryCount(9, MAX_ARGS_PER_QUERY))
        assertEquals(2, EmbeddedDb.getQueryCount(10, MAX_ARGS_PER_QUERY))
        assertEquals(3, EmbeddedDb.getQueryCount(11, MAX_ARGS_PER_QUERY))
    }

    @Test
    fun testArgCountInQuery() {
        assertEquals(MAX_ARGS_PER_QUERY, EmbeddedDb.getArgCountInQuery(11, MAX_ARGS_PER_QUERY, 0))
        assertEquals(MAX_ARGS_PER_QUERY, EmbeddedDb.getArgCountInQuery(11, MAX_ARGS_PER_QUERY, 1))
        assertEquals(1, EmbeddedDb.getArgCountInQuery(11, MAX_ARGS_PER_QUERY, 2))
    }

    @Test
    fun testArgsInQuery() {
        val args =
            arrayOf(
                "a",
                "b",
                "c",
                "d",
                "e",
                "f",
                "g",
                "h",
                "i",
                "j",
                "k",
            )
        assertArrayEquals(
            arrayOf("a", "b", "c", "d", "e"),
            EmbeddedDb.getArgsInQuery(args, 0, MAX_ARGS_PER_QUERY),
        )
        assertArrayEquals(
            arrayOf("f", "g", "h", "i", "j"),
            EmbeddedDb.getArgsInQuery(args, 1, MAX_ARGS_PER_QUERY),
        )
        assertArrayEquals(arrayOf("k"), EmbeddedDb.getArgsInQuery(args, 2, MAX_ARGS_PER_QUERY))
    }

    @Test
    fun testBuildInClause() {
        val clause = EmbeddedDb.buildInClause(5)
        assertEquals("(?,?,?,?,?)", clause)
    }

    @Test
    fun testArgCountInQuery_exactMultiple() {
        // Single full batch: the old code returned 0 here.
        assertEquals(MAX_ARGS_PER_QUERY, EmbeddedDb.getArgCountInQuery(5, MAX_ARGS_PER_QUERY, 0))
        // Two full batches: the old code returned 0 for the last query.
        assertEquals(MAX_ARGS_PER_QUERY, EmbeddedDb.getArgCountInQuery(10, MAX_ARGS_PER_QUERY, 0))
        assertEquals(MAX_ARGS_PER_QUERY, EmbeddedDb.getArgCountInQuery(10, MAX_ARGS_PER_QUERY, 1))
        // Three full batches.
        assertEquals(MAX_ARGS_PER_QUERY, EmbeddedDb.getArgCountInQuery(15, MAX_ARGS_PER_QUERY, 2))
    }

    @Test
    fun testArgsInQuery_exactMultiple() {
        val args = arrayOf("a", "b", "c", "d", "e", "f", "g", "h", "i", "j")
        assertArrayEquals(
            arrayOf("a", "b", "c", "d", "e"),
            EmbeddedDb.getArgsInQuery(args, 0, MAX_ARGS_PER_QUERY),
        )
        assertArrayEquals(
            arrayOf("f", "g", "h", "i", "j"),
            EmbeddedDb.getArgsInQuery(args, 1, MAX_ARGS_PER_QUERY),
        )
    }
}
