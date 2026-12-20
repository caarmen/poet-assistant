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
import ca.rmen.android.poetassistant.UserDb
import ca.rmen.android.poetassistant.di.qualifiers.IODispatcher
import ca.rmen.android.poetassistant.di.qualifiers.MainDispatcher
import ca.rmen.android.poetassistant.main.dictionaries.data.EmbeddedDb
import ca.rmen.android.poetassistant.main.favorites.data.FavoritesRepository
import ca.rmen.android.poetassistant.main.search.data.SuggestionsRepository
import ca.rmen.android.poetassistant.settings.SettingsRepository
import ca.rmen.android.poetassistant.tts.Tts
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton
import kotlinx.coroutines.CoroutineDispatcher

@Module
@InstallIn(SingletonComponent::class)
class AppModule {

    @Provides
    @Singleton
    fun providesTts(
        application: Application,
        settingsRepository: SettingsRepository,
        @MainDispatcher mainDispatcher: CoroutineDispatcher,
    ): Tts = Tts(application, settingsRepository, mainDispatcher)

    @Provides
    @Singleton
    fun providesFavoritesRepository(
        application: Application,
        userDb: UserDb,
        @IODispatcher ioDispatcher: CoroutineDispatcher,
    ) = FavoritesRepository(application, ioDispatcher, userDb.favoriteDao())

    @Provides
    @Singleton
    fun providesSuggestions(
        userDb: UserDb,
        embeddedDb: EmbeddedDb,
        @IODispatcher ioDispatcher: CoroutineDispatcher,
    ) = SuggestionsRepository(userDb.suggestionDao(), embeddedDb, ioDispatcher)
}
