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

import ca.rmen.android.poetassistant.main.reader.PoemFileRepository
import ca.rmen.android.poetassistant.main.reader.PoemRepository
import ca.rmen.android.poetassistant.main.reader.data.ContentResolverPoemFileRepository
import ca.rmen.android.poetassistant.main.reader.data.DataStorePoemRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * Hilt module for reader bindings. Binds the PoemRepository and PoemFileRepository interfaces to
 * their implementations.
 */
@Module
@InstallIn(SingletonComponent::class)
@Suppress("unused")
abstract class ReaderModule {

    @Binds
    @Singleton
    abstract fun bindPoemRepository(
        impl: DataStorePoemRepository,
    ): PoemRepository

    @Binds
    @Singleton
    abstract fun bindPoemFileRepository(
        impl: ContentResolverPoemFileRepository,
    ): PoemFileRepository
}
