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

package ca.rmen.android.poetassistant.settings.ui.composables.previews

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import ca.rmen.android.poetassistant.settings.Settings
import ca.rmen.android.poetassistant.settings.TtsVoice
import ca.rmen.android.poetassistant.settings.ui.composables.SettingsVoiceSection
import ca.rmen.android.poetassistant.theme.AppTheme

@Composable
@Preview(showBackground = true)
fun SettingsVoiceSectionPreview() {
    AppTheme {
        SettingsVoiceSection(
            voices =
                listOf(
                    TtsVoice(Settings.VOICE_SYSTEM, "System voice"),
                    TtsVoice("en-us-x-1", "English (United States) Female 1"),
                ),
            selectedVoiceId = Settings.VOICE_SYSTEM,
            voiceSpeed = 100,
            voicePitch = 100,
            showSystemTtsSettingsRow = true,
            onVoiceSelected = {},
            onVoiceSpeedChanged = {},
            onVoicePitchChanged = {},
            onPreviewClicked = {},
            onOpenSystemTtsSettings = {},
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
@Preview(showBackground = true)
fun SettingsVoiceSectionNoVoicesPreview() {
    AppTheme {
        SettingsVoiceSection(
            voices = emptyList(),
            selectedVoiceId = Settings.VOICE_SYSTEM,
            voiceSpeed = 100,
            voicePitch = 100,
            showSystemTtsSettingsRow = false,
            onVoiceSelected = {},
            onVoiceSpeedChanged = {},
            onVoicePitchChanged = {},
            onPreviewClicked = {},
            onOpenSystemTtsSettings = {},
            modifier = Modifier.fillMaxWidth(),
        )
    }
}
