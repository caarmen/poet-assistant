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

package ca.rmen.android.poetassistant.about.usecases

import android.content.Context
import android.content.pm.PackageManager
import ca.rmen.android.poetassistant.R

/**
 * Use case for the formatted "app version" line of the about screen. Called with a context
 * parameter (not injected) as it requires one.
 */
class GetAppVersionTextUseCase {

    /**
     * Returns the formatted app version text, e.g. "Poet Assistant v1.0".
     *
     * @param context The Android context used for the package manager and string resources.
     */
    operator fun invoke(context: Context): String {
        val versionName =
            try {
                context.packageManager.getPackageInfo(context.packageName, 0).versionName
            } catch (_: PackageManager.NameNotFoundException) {
                // Should never happen
                ""
            }
        return context.getString(
            R.string.about_app_version,
            context.getString(R.string.app_name),
            versionName,
        )
    }
}
