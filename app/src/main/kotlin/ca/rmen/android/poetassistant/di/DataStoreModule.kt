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

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.SharedPreferencesMigration
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.preferencesDataStoreFile
import ca.rmen.android.poetassistant.di.qualifiers.IODispatcher
import ca.rmen.android.poetassistant.di.qualifiers.SerialDispatcher
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Qualifier
import javax.inject.Singleton
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob

@Qualifier @Retention(AnnotationRetention.BINARY) annotation class DataStoreRepositoryScope

@Qualifier @Retention(AnnotationRetention.BINARY) annotation class DataStoreScope

@Qualifier @Retention(AnnotationRetention.BINARY) annotation class SettingsDataStore

@Qualifier @Retention(AnnotationRetention.BINARY) annotation class PoemDataStore

@Module
@InstallIn(SingletonComponent::class)
object DataStoreModule {

    private val Context.legacySharedPrefsName: String
        get() = "${packageName}_preferences"

    @Singleton
    @Provides
    @DataStoreScope
    fun providesDataStoreScope(@IODispatcher ioDispatcher: CoroutineDispatcher) =
        CoroutineScope(ioDispatcher + SupervisorJob())

    @Singleton
    @Provides
    @DataStoreRepositoryScope
    fun providesDataStoreRepositoryScope(
        @SerialDispatcher dispatcher: CoroutineDispatcher,
    ): CoroutineScope {
        // Start writes one at a time, in the order they were requested.
        // DataStore itself serializes the actual updates.
        return CoroutineScope(dispatcher + SupervisorJob())
    }

    @Provides
    @Singleton
    @SettingsDataStore
    fun provideSettingsDataStore(
        @ApplicationContext context: Context,
        @DataStoreScope dataStoreScope: CoroutineScope,
    ): DataStore<Preferences> =
        PreferenceDataStoreFactory.create(
            corruptionHandler = null,
            migrations =
                listOf(
                    SharedPreferencesMigration(
                        context = context,
                        sharedPreferencesName = context.legacySharedPrefsName,
                        keysToMigrate =
                            setOf(
                                "PREF_LAYOUT",
                                "PREF_THEME",
                                "PREF_THESAURUS_REVERSE_LOOKUP_ENABLED",
                                "PREF_ALL_RHYMES_ENABLED",
                                "PREF_MATCH_AO_AA_ENABLED",
                                "PREF_MATCH_AOR_AO_ENABLED",
                                "PREF_WOTD_ENABLED",
                                "PREF_WOTD_NOTIFICATION_PRIORITY",
                                "PREF_VOICE",
                                "PREF_VOICE_SPEED_V3",
                                "PREF_VOICE_PITCH_V3",
                                "PREF_SELECTION_LOOKUP",
                                "PREF_TAB",
                            ),
                    ),
                ),
            scope = dataStoreScope,
        ) {
            context.preferencesDataStoreFile("settings")
        }

    @Provides
    @Singleton
    @PoemDataStore
    fun providePoemDataStore(
        @ApplicationContext context: Context,
        @DataStoreScope dataStoreScope: CoroutineScope,
    ): DataStore<Preferences> =
        PreferenceDataStoreFactory.create(
            corruptionHandler = null,
            migrations =
                listOf(
                    SharedPreferencesMigration(
                        context = context,
                        sharedPreferencesName = context.legacySharedPrefsName,
                        keysToMigrate = setOf("poem_text", "poem_uri", "poem_name"),
                    ),
                ),
            scope = dataStoreScope,
        ) {
            context.preferencesDataStoreFile("poem")
        }
}
