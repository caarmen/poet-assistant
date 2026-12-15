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

package ca.rmen.android.poetassistant.about

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.runtime.collectAsState
import ca.rmen.android.poetassistant.about.usecases.OpenLicenseUseCase
import ca.rmen.android.poetassistant.theme.AppTheme
import dagger.hilt.android.AndroidEntryPoint

// Split into separate impl and base class to get full code coverage stats:
// https://medium.com/livefront/dagger-hilt-testing-injected-android-components-with-code-coverage-30089a1f6872

@AndroidEntryPoint
class LicenseActivity: LicenseActivityImpl()

open class LicenseActivityImpl : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val licenseViewModel: LicenseViewModel by viewModels()
        val title = intent.getStringExtra(OpenLicenseUseCase.EXTRA_TITLE)!!
        val licenseFile = intent.getStringExtra(OpenLicenseUseCase.EXTRA_LICENSE_TEXT_ASSET_FILE)!!
        licenseViewModel.readLicenseText(licenseFile)
        setContent {
            val licenseText = licenseViewModel.licenseText.collectAsState()
            AppTheme {
                LicenseScreen(
                    title = title,
                    licenseText = licenseText.value,
                    onBack = onBackPressedDispatcher::onBackPressed
                )
            }
        }
    }

}
