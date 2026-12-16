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

import androidx.arch.core.executor.DefaultTaskExecutor
import androidx.test.espresso.IdlingResource
import androidx.test.espresso.idling.CountingIdlingResource
import decrementDelayed

class CountingIdlingResourceArchTaskExecutor() : DefaultTaskExecutor() {
    private val idlingResource =
        CountingIdlingResource("CountingIdlingResourceArchTaskExecutor", true)

    override fun executeOnDiskIO(runnable: Runnable) {
        idlingResource.increment()
        try {
            super.executeOnDiskIO(runnable)
        } finally {
            idlingResource.decrementDelayed(200)
        }
    }

    override fun postToMainThread(runnable: Runnable) {
        idlingResource.increment()
        try {
            super.postToMainThread(runnable)
        } finally {
            idlingResource.decrementDelayed(200)
        }
    }

    fun getIdlingResource(): IdlingResource = idlingResource
}
