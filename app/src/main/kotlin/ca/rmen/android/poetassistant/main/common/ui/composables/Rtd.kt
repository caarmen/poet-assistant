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

package ca.rmen.android.poetassistant.main.common.ui.composables

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import ca.rmen.android.poetassistant.R
import ca.rmen.android.poetassistant.main.Tab

const val ITEM_RHYMER_TAG = "ItemRhymer_"
const val ITEM_THESAURUS_TAG = "ItemThesaurus_"
const val ITEM_DICTIONARY_TAG = "ItemDictionary_"

/**
 * The R/T/D icons to open a word in the rhymer, thesaurus and dictionary tabs.
 *
 * @param word The word to open in the other tabs.
 * @param hasDefinition Whether the word has a dictionary definition. When false, the thesaurus and
 *   dictionary icons are dimmed (Material 3 disabled alpha) and not clickable; the rhymer icon is
 *   unaffected.
 * @param onSearchInTab Callback to request opening the word in a tab.
 */
@Composable
fun Rtd(
    word: String,
    hasDefinition: Boolean = true,
    onSearchInTab: (Tab) -> Unit,
) {
    Image(
        painter = painterResource(R.drawable.ic_rhymer),
        contentDescription = stringResource(R.string.tab_rhymer),
        colorFilter = ColorFilter.tint(MaterialTheme.colorScheme.primary),
        modifier =
            Modifier.size(44.dp)
                .padding(horizontal = 4.dp)
                .clickable(onClick = { onSearchInTab(Tab.RHYMER) })
                .testTag("$ITEM_RHYMER_TAG$word"),
    )
    Image(
        painter = painterResource(R.drawable.ic_thesaurus),
        contentDescription = stringResource(R.string.tab_thesaurus),
        colorFilter = ColorFilter.tint(MaterialTheme.colorScheme.primary),
        modifier =
            Modifier.size(44.dp)
                .padding(horizontal = 4.dp)
                .dimOrClickable(hasDefinition) { onSearchInTab(Tab.THESAURUS) }
                .testTag("$ITEM_THESAURUS_TAG$word"),
    )
    Image(
        painter = painterResource(R.drawable.ic_dictionary),
        contentDescription = stringResource(R.string.tab_dictionary),
        colorFilter = ColorFilter.tint(MaterialTheme.colorScheme.primary),
        modifier =
            Modifier.size(44.dp)
                .padding(horizontal = 4.dp)
                .dimOrClickable(hasDefinition) { onSearchInTab(Tab.DICTIONARY) }
                .testTag("$ITEM_DICTIONARY_TAG$word"),
    )
}

/** Clickable when the word has a definition; dimmed to the Material 3 disabled alpha otherwise. */
private fun Modifier.dimOrClickable(hasDefinition: Boolean, onClick: () -> Unit): Modifier =
    if (hasDefinition) clickable(onClick = onClick) else alpha(0.38f)
