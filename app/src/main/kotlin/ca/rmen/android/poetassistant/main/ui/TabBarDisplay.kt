package ca.rmen.android.poetassistant.main.ui

import androidx.compose.material3.windowsizeclass.WindowHeightSizeClass
import androidx.compose.material3.windowsizeclass.WindowSizeClass
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass

data class TabBarDisplay(
    val showIcons: Boolean,
    val showText: Boolean,
)

fun tabBarDisplay(sizeClass: WindowSizeClass): TabBarDisplay =
    when {
        // Big screen, show both icons and text
        sizeClass.widthSizeClass >= WindowWidthSizeClass.Medium &&
            sizeClass.heightSizeClass >= WindowHeightSizeClass.Medium ->
            TabBarDisplay(
                showIcons = true,
                showText = true,
            )

        // Small height but big width, probably a phone in landscape, just show text
        sizeClass.heightSizeClass == WindowHeightSizeClass.Compact &&
            sizeClass.widthSizeClass >= WindowWidthSizeClass.Medium ->
            TabBarDisplay(
                showIcons = false,
                showText = true,
            )

        // Phone in portrait: just icons
        else ->
            TabBarDisplay(
                showIcons = true,
                showText = false,
            )
    }
