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

package ca.rmen.android.poetassistant.main.dictionaries.patterns.ui.composables.previews

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import ca.rmen.android.poetassistant.Constants
import ca.rmen.android.poetassistant.main.dictionaries.patterns.PatternEntry
import ca.rmen.android.poetassistant.main.dictionaries.patterns.ui.PatternScreenState
import ca.rmen.android.poetassistant.main.dictionaries.patterns.ui.composables.PatternScreenContent
import ca.rmen.android.poetassistant.settings.Layout
import ca.rmen.android.poetassistant.theme.AppTheme

@Composable
@Preview(showBackground = true)
fun PatternScreenContentSuccessPreview() {
    AppTheme {
        PatternScreenContent(
            state =
                PatternScreenState.Success(
                    query = "example*",
                    entries =
                        listOf(
                            PatternEntry("example", true),
                            PatternEntry("examples", false),
                            PatternEntry("exampler", false),
                        ),
                    isCapped = false,
                ),
            layout = Layout.EFFICIENT,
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
fun PatternScreenContentSuccessCappedPreview() {
    AppTheme {
        PatternScreenContent(
            state =
                PatternScreenState.Success(
                    query = "test*",
                    entries =
                        List(Constants.MAX_RESULTS) { index ->
                            PatternEntry("word$index", index % 2 == 0)
                        },
                    isCapped = true,
                ),
            layout = Layout.CLEAN,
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
fun PatternScreenContentNotFoundPreview() {
    AppTheme {
        PatternScreenContent(
            state = PatternScreenState.NotFound("nonexistent"),
            layout = Layout.EFFICIENT,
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
fun PatternScreenContentIdlePreview() {
    AppTheme {
        PatternScreenContent(
            state = PatternScreenState.Idle,
            layout = Layout.EFFICIENT,
            externalAppMenuItemsProducer = { _ -> emptyList() },
            onSetFavorite = { _, _ -> },
            onCopy = {},
            onSearchInTab = { _, _ -> },
            onExternalAppSelected = { _, _ -> },
        )
    }
}
