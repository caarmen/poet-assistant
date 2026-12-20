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
import ca.rmen.android.poetassistant.main.wotd.ui.WotdHistoryItem
import ca.rmen.android.poetassistant.main.wotd.ui.WotdScreenState
import ca.rmen.android.poetassistant.main.wotd.ui.composables.WotdScreenContent
import ca.rmen.android.poetassistant.settings.Layout
import ca.rmen.android.poetassistant.theme.AppTheme

@Composable
private fun WotdScreenContentPreviewContent(
    state: WotdScreenState,
    layout: Layout,
) {
    AppTheme {
        WotdScreenContent(
            state = state,
            layout = layout,
            externalAppMenuItemsProducer = { _ -> emptyList() },
            onSetFavorite = { _, _ -> },
            onCopy = {},
            onSearchInTab = { _, _ -> },
            onExternalAppSelected = { _, _ -> },
        )
    }
}

@Composable
@Preview(showBackground = true)
fun WotdScreenContentSuccessPreview() =
    WotdScreenContentPreviewContent(
        state =
            WotdScreenState.Success(
                entries =
                    listOf(
                        WotdHistoryItem("example", "Sep 27", true),
                        WotdHistoryItem("examples", "Sep 26", false),
                        WotdHistoryItem("exampler", "Sep 25", false),
                    ),
            ),
        layout = Layout.EFFICIENT,
    )

@Composable
@Preview(showBackground = true)
fun WotdScreenContentCleanPreview() =
    WotdScreenContentPreviewContent(
        state =
            WotdScreenState.Success(
                entries =
                    List(100) { index ->
                        WotdHistoryItem("word$index", "Sep ${index % 28 + 1}", index % 2 == 0)
                    },
            ),
        layout = Layout.CLEAN,
    )

@Composable
@Preview(showBackground = true)
fun WotdScreenContentEmptyPreview() =
    WotdScreenContentPreviewContent(
        state = WotdScreenState.Success(entries = emptyList()),
        layout = Layout.EFFICIENT,
    )

@Composable
@Preview(showBackground = true)
fun WotdScreenContentIdlePreview() =
    WotdScreenContentPreviewContent(
        state = WotdScreenState.Idle,
        layout = Layout.EFFICIENT,
    )
