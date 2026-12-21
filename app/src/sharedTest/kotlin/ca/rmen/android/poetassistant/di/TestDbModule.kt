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

package ca.rmen.android.poetassistant.di

import android.app.Application
import androidx.room.Room
import androidx.sqlite.SQLiteDriver
import androidx.sqlite.driver.AndroidSQLiteDriver
import ca.rmen.android.poetassistant.UserDb
import ca.rmen.android.poetassistant.di.qualifiers.IODispatcher
import ca.rmen.android.poetassistant.main.TestAppUtils.isIntelMac
import ca.rmen.android.poetassistant.main.dictionaries.data.ReadOnlyBundledSQLiteDriver
import dagger.Module
import dagger.Provides
import dagger.hilt.components.SingletonComponent
import dagger.hilt.testing.TestInstallIn
import javax.inject.Singleton
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.asExecutor

@TestInstallIn(components = [SingletonComponent::class], replaces = [DbModule::class])
@Module
class TestDbModule {
    @Provides
    @Singleton
    fun providesUserDb(
        application: Application,
        @IODispatcher ioDispatcher: CoroutineDispatcher,
    ): UserDb {
        return Room.inMemoryDatabaseBuilder(
                application,
                UserDb::class.java,
            )
            .setTransactionExecutor(ioDispatcher.asExecutor())
            .setQueryExecutor(ioDispatcher.asExecutor())
            .build()
    }

    @Provides
    @Singleton
    fun providesSQLiteDriver(): SQLiteDriver {
        // Workaround to be able to run jvm tests on a mac intel machine.
        // Using The BundledSQLiteDriver on a mac intel machine causes this error:
        //   Cannot find a suitable SQLite binary for mac os x | x86_64.
        //   Please file a bug at https://issuetracker.google.com/issues/new?component=460784
        // Use the AndroidSQLiteDriver in this case
        return if (isIntelMac) {
            AndroidSQLiteDriver()
        } else {
            ReadOnlyBundledSQLiteDriver()
        }
    }
}
