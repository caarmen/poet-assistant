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

package ca.rmen.android.poetassistant.main.favorites.ui.composables.previews

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import ca.rmen.android.poetassistant.main.favorites.ui.composables.FavoritesScreenContent
import ca.rmen.android.poetassistant.settings.Layout
import ca.rmen.android.poetassistant.theme.AppTheme

@Composable
@Preview(showBackground = true)
fun FavoritesScreenContentPreview() {
    AppTheme {
        FavoritesScreenContent(
            favorites = listOf("apple", "banana", "cherry"),
            layout = Layout.CLEAN,
            externalAppMenuItemsProducer = { emptyList() },
            onToggleFavorite = {},
            onCopy = {},
            onSearchInTab = { _, _ -> },
            onExternalAppSelected = { _, _ -> },
            onDeleteAll = {},
            modifier = Modifier.fillMaxSize(),
        )
    }
}

@Composable
@Preview(showBackground = true)
fun FavoritesScreenContentEmptyPreview() {
    AppTheme {
        FavoritesScreenContent(
            favorites = emptyList(),
            layout = Layout.CLEAN,
            externalAppMenuItemsProducer = { emptyList() },
            onToggleFavorite = {},
            onCopy = {},
            onSearchInTab = { _, _ -> },
            onExternalAppSelected = { _, _ -> },
            onDeleteAll = {},
            modifier = Modifier.fillMaxSize(),
        )
    }
}
