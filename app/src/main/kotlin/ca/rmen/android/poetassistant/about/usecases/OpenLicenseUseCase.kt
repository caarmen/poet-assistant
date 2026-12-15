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
import android.content.Intent
import ca.rmen.android.poetassistant.about.LicenseActivity

/**
 * Use case for opening the license screen.
 * Called with a context parameter (not injected) as it requires an
 * activity context to start the license activity.
 */
class OpenLicenseUseCase {

    /**
     * Opens the license screen for the given license asset file.
     *
     * @param context The Android context used to start the activity.
     * @param title The license title shown on the license screen.
     * @param licenseAssetFile The asset file with the license text.
     */
    operator fun invoke(context: Context, title: String, licenseAssetFile: String) {
        context.startActivity(
            Intent(context, LicenseActivity::class.java)
                .putExtra(EXTRA_TITLE, title)
                .putExtra(EXTRA_LICENSE_TEXT_ASSET_FILE, licenseAssetFile)
        )
    }

    internal companion object {
        const val EXTRA_TITLE = "title"
        const val EXTRA_LICENSE_TEXT_ASSET_FILE = "license_text_asset_file"
    }
}
