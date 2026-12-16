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

package ca.rmen.android.poetassistant.main.wotd.ui.composables.previews

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import ca.rmen.android.poetassistant.main.wotd.ui.composables.WotdItem
import ca.rmen.android.poetassistant.settings.Layout
import ca.rmen.android.poetassistant.theme.AppTheme

@Composable
private fun WotdItemPreviewContent(
    isFavorite: Boolean,
    layout: Layout,
) {
    AppTheme {
        WotdItem(
            word = "example",
            date = "Sep 27",
            isFavorite = isFavorite,
            layout = layout,
            externalAppMenuItemsProducer = { _ -> emptyList() },
            onSetFavorite = {},
            onCopy = {},
            onSearchInTab = {},
            onExternalAppSelected = { _, _ -> },
        )
    }
}

@Composable
@Preview(showBackground = true)
fun WotdItemPreview() = WotdItemPreviewContent(isFavorite = true, layout = Layout.EFFICIENT)

@Composable
@Preview(showBackground = true)
fun WotdItemCleanPreview() = WotdItemPreviewContent(isFavorite = false, layout = Layout.CLEAN)
