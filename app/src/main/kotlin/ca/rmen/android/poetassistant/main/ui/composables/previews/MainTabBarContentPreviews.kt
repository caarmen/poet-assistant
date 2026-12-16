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
