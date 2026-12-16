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

package ca.rmen.android.poetassistant.main.common.ui.composables.previews

import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import ca.rmen.android.poetassistant.main.common.ui.composables.WordPopupMenu
import ca.rmen.android.poetassistant.settings.Layout
import ca.rmen.android.poetassistant.theme.AppTheme

@Composable
@Preview(showBackground = true)
fun WordPopupMenuPreview() {
    AppTheme {
        WordPopupMenu(
            expanded = true,
            layout = Layout.CLEAN,
            externalAppMenuItems = emptyList(),
            onDismiss = {},
            onCopy = {},
            onSearchInTab = {},
            onExternalAppSelected = {},
            modifier = Modifier.width(200.dp),
        )
    }
}

@Composable
@Preview(showBackground = true)
fun WordPopupMenuEfficientPreview() {
    AppTheme {
        WordPopupMenu(
            expanded = true,
            layout = Layout.EFFICIENT,
            externalAppMenuItems = emptyList(),
            onDismiss = {},
            onCopy = {},
            onSearchInTab = {},
            onExternalAppSelected = {},
            modifier = Modifier.width(200.dp),
        )
    }
}
