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

package ca.rmen.android.poetassistant.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

val lightColorTheme =
    lightColorScheme(
        background = LightBackground,
        error = LightError,
        onPrimary = LightOnPrimary,
        onSurface = LightOnSurface,
        primary = LightPrimary,
        surface = LightSurface,
        onBackground = LightOnBackground,
        onSecondary = LightOnSecondary,
    )

val darkColorTheme =
    darkColorScheme(
        background = DarkBackground,
        error = DarkError,
        onPrimary = DarkOnPrimary,
        onSurface = DarkOnSurface,
        primary = DarkPrimary,
        surface = DarkSurface,
        onBackground = DarkOnBackground,
        onSecondary = DarkOnSecondary,
    )

@Composable
fun AppTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = if (darkTheme) darkColorTheme else lightColorTheme,
        content = content,
    )
}
