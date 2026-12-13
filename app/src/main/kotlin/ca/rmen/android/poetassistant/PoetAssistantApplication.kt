/*
 * Copyright (c) 2016 - present Carmen Alvarez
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
package ca.rmen.android.poetassistant

import android.app.Application
import androidx.hilt.work.HiltWorkerFactory
import androidx.work.Configuration
import ca.rmen.android.poetassistant.main.wotd.work.WotdMigration
import ca.rmen.android.poetassistant.settings.usecases.ApplyThemeUseCase
import dagger.hilt.android.HiltAndroidApp
import ca.rmen.android.poetassistant.di.IODispatcher
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltAndroidApp
class PoetAssistantApplication : Application(), Configuration.Provider {

    @Inject
    lateinit var workerFactory: HiltWorkerFactory

    @Inject
    lateinit var wotdMigration: WotdMigration

    @Inject
    lateinit var applyThemeUseCase: ApplyThemeUseCase

    override val workManagerConfiguration: Configuration
        get() = Configuration.Builder()
            .setWorkerFactory(workerFactory)
            .build()

    @Inject
    @IODispatcher
    lateinit var ioDispatcher: CoroutineDispatcher

    private val scope : CoroutineScope by lazy {
        CoroutineScope(ioDispatcher)
    }

    override fun onCreate() {
        super.onCreate()
        scope.launch { wotdMigration.migrate() }
        applyThemeUseCase()
    }
}
