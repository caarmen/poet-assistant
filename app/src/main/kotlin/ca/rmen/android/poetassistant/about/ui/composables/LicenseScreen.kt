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
package ca.rmen.android.poetassistant.about.ui.composables

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import ca.rmen.android.poetassistant.ExcludeFromJacocoGeneratedReport
import ca.rmen.android.poetassistant.R
import ca.rmen.android.poetassistant.about.ui.LicenseViewModel
import ca.rmen.android.poetassistant.theme.AppTheme

@Composable
fun LicenseScreen(
    title: String,
    licenseFile: String,
    modifier: Modifier = Modifier,
    onNavigateUp: () -> Unit = {},
) {
    val viewModel: LicenseViewModel = hiltViewModel()
    LaunchedEffect(licenseFile) { viewModel.readLicenseText(licenseFile) }
    val licenseText = viewModel.licenseText.collectAsState()
    LicenseScreenContent(
        title = title,
        licenseText = licenseText.value,
        modifier = modifier,
        onNavigateUp = onNavigateUp,
    )
}

@Composable
fun LicenseScreenContent(
    title: String,
    licenseText: String,
    modifier: Modifier = Modifier,
    onNavigateUp: () -> Unit = {},
) {
    val horizontalScrollState = rememberScrollState()
    val verticalScrollState = rememberScrollState()
    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                colors =
                    TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        titleContentColor = MaterialTheme.colorScheme.onPrimary,
                        navigationIconContentColor = MaterialTheme.colorScheme.onPrimary,
                    ),
                title = {
                    Text(stringResource(R.string.license_title))
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateUp) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.action_bar_up_description),
                        )
                    }
                },
            )
        },
    ) { innerPadding ->
        Column(
            modifier =
                Modifier.padding(innerPadding)
                    .padding(16.dp)
                    .horizontalScroll(enabled = true, state = horizontalScrollState)
                    .verticalScroll(enabled = true, state = verticalScrollState),
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.headlineSmall,
                modifier = Modifier.padding(bottom = 16.dp),
            )
            Text(
                text = licenseText,
                style = MaterialTheme.typography.bodySmall,
            )
        }
    }
}

@Composable
@ExcludeFromJacocoGeneratedReport
@Preview(showBackground = true, heightDp = 300)
fun LicenseScreenContentPreview() {
    AppTheme {
        LicenseScreenContent(
            title = stringResource(R.string.about_license_thesaurus),
            licenseText =
                """
                The app uses the WordNet thesaurus.

                The WordNet thesaurus is used in LibreOffice and OpenOffice,
                in conjunction with other English-language dictionaries and thesauruses.

                The version of the WordNet thesaurus used in this thesaurus library is
                found in the LibreOffice repository: https://github.com/LibreOffice/dictionaries/tree/master/en
                The thesaurus file is th_en_US_v2.dat.

                Multiple license files exist in this folder of the LibreOffice repository:
                * README.txt contains a BSD license for the Hunspell en_US dictionary
                * license.txt contains a GPL v2 license
                * WordNet_license.txt contains a specific license from Princeton University.

                To the best of my knowledge, the WordNet_license.txt file is the relevant license
                for the thesaurus data used in the thesaurus library. The contents of that license are:

                ======================================================================
                WordNet Release 2.1

                This software and database is being provided to you, the LICENSEE, by
                Princeton University under the following license.  By obtaining, using
                and/or copying this software and database, you agree that you have
                read, understood, and will comply with these terms and conditions.:  

                """
                    .trimIndent(),
        )
    }
}
