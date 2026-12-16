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

package ca.rmen.android.poetassistant.testsupport

import ca.rmen.android.poetassistant.UserDb
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class RobolectricTestTeardownStrategy @Inject constructor(val userDb: UserDb) :
    TestTeardownStrategy {

    override fun tearDown() {
        // In Robolectric, each test gets a fresh Application instance, so the
        // @Singleton UserDb can be closed to avoid leaking SQLiteConnectionPools.
        userDb.close()
    }
}
