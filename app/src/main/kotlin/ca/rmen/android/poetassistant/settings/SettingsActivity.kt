/*
 * Copyright (c) 2016 - present Carmen Alvarez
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

package ca.rmen.android.poetassistant.settings

import android.media.AudioManager
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.activity.compose.setContent
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.NavUtils
import ca.rmen.android.poetassistant.settings.ui.composables.SettingsScreen
import ca.rmen.android.poetassistant.theme.AppTheme
import dagger.hilt.android.AndroidEntryPoint

/**
 * The settings screen: a thin Compose host for [SettingsScreen].
 *
 * All screen logic, including the TTS lifecycle stop/restart, lives
 * in [SettingsScreen] and [SettingsScreenViewModel], so this host can
 * be removed when navigation moves to Navigation 3.
 */
@AndroidEntryPoint
class SettingsActivity : AppCompatActivity() {

    private val viewModel: SettingsScreenViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        volumeControlStream = AudioManager.STREAM_MUSIC
        setContent {
            AppTheme {
                SettingsScreen(
                    viewModel = viewModel,
                    onNavigateUp = { onSupportNavigateUp() },
                )
            }
        }
    }

    /**
     * Honors the manifest parentActivityName for up navigation.
     */
    override fun onSupportNavigateUp(): Boolean {
        NavUtils.navigateUpFromSameTask(this)
        return true
    }
}
