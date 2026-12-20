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

package ca.rmen.android.poetassistant.main.dictionaries.dictionary.ui.composables.previews

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import ca.rmen.android.poetassistant.main.dictionaries.dictionary.DictionaryEntry
import ca.rmen.android.poetassistant.main.dictionaries.dictionary.ui.DictionaryScreenState
import ca.rmen.android.poetassistant.main.dictionaries.dictionary.ui.composables.DictionaryScreenContent
import ca.rmen.android.poetassistant.theme.AppTheme

@Composable
@Preview(showBackground = true)
fun DictionaryScreenContentSuccessPreview() {
    AppTheme {
        DictionaryScreenContent(
            state =
                DictionaryScreenState.Success(
                    entry =
                        DictionaryEntry(
                            word = "hello",
                            details =
                                listOf(
                                    DictionaryEntry.DictionaryEntryDetails(
                                        partOfSpeech = "v",
                                        definition = "to express greetings",
                                    ),
                                    DictionaryEntry.DictionaryEntryDetails(
                                        partOfSpeech = "n",
                                        definition = "an expression of greeting",
                                    ),
                                ),
                        ),
                    isFavorite = false,
                ),
            onToggleFavorite = { _, _ -> },
            onSpeakWord = {},
            onSearchWeb = {},
        )
    }
}

@Composable
@Preview(showBackground = true)
fun DictionaryScreenContentNotFoundPreview() {
    AppTheme {
        DictionaryScreenContent(
            state = DictionaryScreenState.NotFound("test", isFavorite = false),
            onToggleFavorite = { _, _ -> },
            onSpeakWord = {},
            onSearchWeb = {},
        )
    }
}

@Composable
@Preview(showBackground = true)
fun DictionaryScreenContentIdlePreview() {
    AppTheme {
        DictionaryScreenContent(
            state = DictionaryScreenState.Idle,
            onToggleFavorite = { _, _ -> },
            onSpeakWord = {},
            onSearchWeb = {},
        )
    }
}
