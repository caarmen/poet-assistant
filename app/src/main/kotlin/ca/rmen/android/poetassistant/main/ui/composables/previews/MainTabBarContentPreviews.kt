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

package ca.rmen.android.poetassistant.main.ui.composables.previews

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.PreviewLightDark
import ca.rmen.android.poetassistant.main.Tab
import ca.rmen.android.poetassistant.main.ui.composables.MainTabBarContent
import ca.rmen.android.poetassistant.theme.AppTheme

@PreviewLightDark
@Composable
fun MainTabBarContentTabsPreview() {
    AppTheme {
        MainTabBarContent(
            selectedTabIndex = 0,
            showTabText = false,
            showTabIcons = true,
            pages =
                listOf(
                    Tab.RHYMER,
                    Tab.THESAURUS,
                    Tab.DICTIONARY,
                    Tab.READER,
                    Tab.FAVORITES,
                    Tab.PATTERN,
                    Tab.WOTD,
                ),
            onTabClicked = {},
        )
    }
}

@PreviewLightDark
@Composable
fun MainTabBarContentTextPreview() {
    AppTheme {
        MainTabBarContent(
            selectedTabIndex = 0,
            showTabText = true,
            showTabIcons = false,
            pages =
                listOf(
                    Tab.RHYMER,
                    Tab.THESAURUS,
                    Tab.DICTIONARY,
                    Tab.READER,
                    Tab.FAVORITES,
                ),
            onTabClicked = {},
        )
    }
}

@PreviewLightDark
@Composable
fun MainTabBarContentTextAndIconsPreview() {
    AppTheme {
        MainTabBarContent(
            selectedTabIndex = 0,
            showTabText = true,
            showTabIcons = true,
            pages =
                listOf(
                    Tab.RHYMER,
                    Tab.THESAURUS,
                    Tab.DICTIONARY,
                    Tab.READER,
                    Tab.FAVORITES,
                ),
            onTabClicked = {},
        )
    }
}
