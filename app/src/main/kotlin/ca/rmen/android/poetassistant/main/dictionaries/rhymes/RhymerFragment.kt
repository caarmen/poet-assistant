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

package ca.rmen.android.poetassistant.main.dictionaries.rhymes

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.windowsizeclass.ExperimentalMaterial3WindowSizeClassApi
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.material3.windowsizeclass.calculateWindowSizeClass
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.rememberNestedScrollInteropConnection
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ca.rmen.android.poetassistant.main.TabMenuActions
import ca.rmen.android.poetassistant.main.common.usecases.OpenExternalAppUseCase
import ca.rmen.android.poetassistant.main.common.usecases.OpenExternalSearchUseCase
import ca.rmen.android.poetassistant.main.common.usecases.ShareUseCase
import ca.rmen.android.poetassistant.main.dictionaries.rt.OnWordClickListener
import ca.rmen.android.poetassistant.main.dictionaries.rhymes.ui.composables.RhymerScreen
import ca.rmen.android.poetassistant.theme.AppTheme
import com.google.android.material.snackbar.Snackbar
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.MutableStateFlow
import javax.inject.Inject

@AndroidEntryPoint
class RhymerFragment : Fragment(), TabMenuActions {

    companion object {
        private const val ARG_INITIAL_QUERY = "initialQuery"
        fun create(initialQuery: String?): RhymerFragment = RhymerFragment().apply {
            arguments = Bundle(1).apply {
                putString(ARG_INITIAL_QUERY, initialQuery)
            }
        }
    }

    @Inject
    lateinit var shareUseCase: ShareUseCase

    @Inject
    lateinit var openExternalAppUseCase: OpenExternalAppUseCase

    @Inject
    lateinit var openExternalSearchUseCase: OpenExternalSearchUseCase

    private val viewModel: RhymerScreenViewModel by viewModels()
    private val isVisibleFlow = MutableStateFlow(false)

    override fun onResume() {
        super.onResume()
        isVisibleFlow.value = true
    }

    override fun onPause() {
        super.onPause()
        isVisibleFlow.value = false
    }

    private val queryShim = MutableStateFlow<String?>(null)

    @OptIn(ExperimentalMaterial3WindowSizeClassApi::class)
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View {
        val view = ComposeView(requireContext()).apply {
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
            setContent {
                val isVisible by isVisibleFlow.collectAsState()
                val query by queryShim.collectAsStateWithLifecycle()
                // Large screens show alternating row colors in result lists.
                val isLargeScreen =
                    calculateWindowSizeClass(requireActivity()).widthSizeClass != WindowWidthSizeClass.Compact
                AppTheme {
                    if (isVisible) {
                        RhymerScreen(
                            viewModel = viewModel,
                            query = query,
                            onQueryConsumed = { word ->
                                queryShim.compareAndSet(word, null)
                            },
                            shareUseCase = shareUseCase,
                            openExternalAppUseCase = openExternalAppUseCase,
                            openExternalSearchUseCase = openExternalSearchUseCase,
                            onSearchInTab = (requireActivity() as OnWordClickListener)::onWordClick,
                            onSnackbarText = {
                                Snackbar.make(requireView(), it, Snackbar.LENGTH_LONG).show()
                            },
                            isLargeScreen = isLargeScreen,
                            modifier = Modifier
                                .fillMaxSize()
                                .nestedScroll(rememberNestedScrollInteropConnection())
                        )
                    }
                }
            }

            // Set the initial query if one was provided
            if (requireArguments().containsKey(ARG_INITIAL_QUERY)) {
                requireArguments().getString(ARG_INITIAL_QUERY)?.let {
                    viewModel.onInitialQuerySearched(it)
                }
            }
        }
        return view
    }

    override fun onShare() {
        viewModel.onShare()
    }

    fun query(word: String) {
        queryShim.value = word
    }
}
