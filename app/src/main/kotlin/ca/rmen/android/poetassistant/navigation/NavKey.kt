package ca.rmen.android.poetassistant.navigation

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable sealed interface AppNavKey : NavKey

@Serializable data object Main : AppNavKey

@Serializable data object About : AppNavKey

@Serializable data object Settings : AppNavKey

@Serializable data class License(val title: String, val assetFile: String) : AppNavKey
