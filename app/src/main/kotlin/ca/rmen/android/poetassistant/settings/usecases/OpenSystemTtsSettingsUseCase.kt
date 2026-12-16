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

package ca.rmen.android.poetassistant.settings.usecases

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build

/**
 * Use case for the system text-to-speech settings screen. Owns the TTS settings intent: it reports
 * whether a system activity can handle it, and opens it. Called with a context parameter (not
 * injected) as it requires one.
 */
class OpenSystemTtsSettingsUseCase {

    /**
     * Returns true when a system activity can handle the TTS settings intent.
     *
     * @param context The Android context used to query the package manager.
     */
    fun canOpen(context: Context): Boolean {
        val intent = Intent(SYSTEM_TTS_SETTINGS_ACTION)
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            context.packageManager.resolveActivity(
                intent,
                PackageManager.ResolveInfoFlags.of(PackageManager.MATCH_DEFAULT_ONLY.toLong()),
            ) != null
        } else {
            @Suppress("DEPRECATION")
            intent.resolveActivity(context.packageManager) != null
        }
    }

    /**
     * Opens the system TTS settings screen.
     *
     * @param context The Android context used to start the activity.
     */
    operator fun invoke(context: Context) {
        context.startActivity(Intent(SYSTEM_TTS_SETTINGS_ACTION))
    }

    private companion object {
        const val SYSTEM_TTS_SETTINGS_ACTION = "com.android.settings.TTS_SETTINGS"
    }
}
