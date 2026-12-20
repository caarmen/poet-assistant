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

package ca.rmen.android.poetassistant.main.dictionaries.thesaurus.ui.composables.previews

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import ca.rmen.android.poetassistant.main.dictionaries.thesaurus.ui.ThesaurusListItem
import ca.rmen.android.poetassistant.main.dictionaries.thesaurus.ui.ThesaurusScreenState
import ca.rmen.android.poetassistant.main.dictionaries.thesaurus.ui.composables.ThesaurusScreenContent
import ca.rmen.android.poetassistant.settings.Layout
import ca.rmen.android.poetassistant.theme.AppTheme

private val ENTRIES =
    listOf(
        ThesaurusListItem.WordTypeHeading("noun"),
        ThesaurusListItem.RelationTypeHeading("Synonyms:"),
        ThesaurusListItem.Word("love", true),
        ThesaurusListItem.Word("affection", false),
        ThesaurusListItem.WordTypeHeading("verb"),
        ThesaurusListItem.RelationTypeHeading("Antonyms:"),
        ThesaurusListItem.Word("hate", false),
    )

@Composable
private fun ThesaurusScreenContentPreviewContent(
    state: ThesaurusScreenState,
    layout: Layout,
    isLargeScreen: Boolean,
) {
    AppTheme {
        ThesaurusScreenContent(
            state = state,
            layout = layout,
            isLargeScreen = isLargeScreen,
            externalAppMenuItemsProducer = { _ -> emptyList() },
            onSetFavorite = { _, _ -> },
            onSpeakWord = {},
            onSearchWeb = {},
            onCopy = {},
            onRhymeFilter = {},
            onClearRhymeFilter = {},
            onSearchInTab = { _, _ -> },
            onExternalAppSelected = { _, _ -> },
        )
    }
}

@Composable
@Preview(showBackground = true)
fun ThesaurusScreenContentSuccessPreview() {
    ThesaurusScreenContentPreviewContent(
        state =
            ThesaurusScreenState.Success(
                word = "love",
                isFavorite = true,
                rhymeFilter = null,
                entries = ENTRIES,
            ),
        layout = Layout.EFFICIENT,
        isLargeScreen = false,
    )
}

@Composable
@Preview(showBackground = true)
fun ThesaurusScreenContentSuccessLargeScreenPreview() {
    ThesaurusScreenContentPreviewContent(
        state =
            ThesaurusScreenState.Success(
                word = "love",
                isFavorite = true,
                rhymeFilter = null,
                entries = ENTRIES,
            ),
        layout = Layout.EFFICIENT,
        isLargeScreen = true,
    )
}

@Composable
@Preview(showBackground = true)
fun ThesaurusScreenContentSuccessWithFilterPreview() {
    ThesaurusScreenContentPreviewContent(
        state =
            ThesaurusScreenState.Success(
                word = "love",
                isFavorite = false,
                rhymeFilter = "yesterday",
                entries = ENTRIES,
            ),
        layout = Layout.CLEAN,
        isLargeScreen = false,
    )
}

@Composable
@Preview(showBackground = true)
fun ThesaurusScreenContentNotFoundPreview() {
    ThesaurusScreenContentPreviewContent(
        state =
            ThesaurusScreenState.NotFound(
                word = "asdfgh",
                isFavorite = false,
                rhymeFilter = null,
            ),
        layout = Layout.EFFICIENT,
        isLargeScreen = false,
    )
}

@Composable
@Preview(showBackground = true)
fun ThesaurusScreenContentIdlePreview() {
    ThesaurusScreenContentPreviewContent(
        state = ThesaurusScreenState.Idle,
        layout = Layout.EFFICIENT,
        isLargeScreen = false,
    )
}
