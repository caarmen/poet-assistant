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

package ca.rmen.android.poetassistant.main.common.usecases

import android.content.Context
import android.content.Intent
import ca.rmen.android.poetassistant.main.common.models.ExternalAppMenuItem
import javax.inject.Inject

/**
 * Use case for opening an external app with text to process. Launches the specified external app
 * with the given text using ACTION_PROCESS_TEXT intent.
 */
class OpenExternalAppUseCase @Inject constructor() {
    /**
     * Opens the specified external app with the given text.
     *
     * @param text The text to be processed by the external app.
     * @param externalApp The external app to open.
     * @param context The Android context used to start the activity.
     */
    operator fun invoke(text: String, externalApp: ExternalAppMenuItem, context: Context) {
        val intent =
            Intent()
                .setAction(Intent.ACTION_PROCESS_TEXT)
                .putExtra(Intent.EXTRA_PROCESS_TEXT, text)
                .setType("text/plain")
                .putExtra(Intent.EXTRA_PROCESS_TEXT_READONLY, true)
                .setClassName(
                    externalApp.packageName,
                    externalApp.className,
                )
        context.startActivity(intent)
    }
}
