package ca.rmen.android.poetassistant.main.dictionaries.patterns.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.rememberNestedScrollInteropConnection
import androidx.fragment.app.Fragment
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ca.rmen.android.poetassistant.main.TabMenuActions
import ca.rmen.android.poetassistant.main.dictionaries.patterns.ARG_INITIAL_QUERY
import ca.rmen.android.poetassistant.main.dictionaries.rt.OnWordClickListener
import ca.rmen.android.poetassistant.main.dictionaries.patterns.ui.composables.PatternScreen
import ca.rmen.android.poetassistant.main.dictionaries.patterns.PatternScreenViewModel
import ca.rmen.android.poetassistant.theme.AppTheme
import com.google.android.material.snackbar.Snackbar
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.MutableStateFlow

@AndroidEntryPoint
class PatternFragment : Fragment(), TabMenuActions {

    companion object {
        fun create(initialQuery: String?): PatternFragment = PatternFragment().apply {
            arguments = Bundle(1).apply {
                putString(ARG_INITIAL_QUERY, initialQuery)
            }
        }
    }

    private val isVisibleFlow = MutableStateFlow(false)
    private val queryShim = MutableStateFlow<String?>(null)
    private val shareRequestedShim = MutableStateFlow(false)

    override fun onResume() {
        super.onResume()
        isVisibleFlow.value = true
    }

    override fun onPause() {
        super.onPause()
        isVisibleFlow.value = false
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        val view = ComposeView(requireContext()).apply {
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
            setContent {
                val viewModel: PatternScreenViewModel = hiltViewModel()
                val isVisible by isVisibleFlow.collectAsState()
                val query by queryShim.collectAsStateWithLifecycle()
                val shareRequested by shareRequestedShim.collectAsStateWithLifecycle()
                AppTheme {
                    if (isVisible) {
                        PatternScreen(
                            viewModel = viewModel,
                            query = query,
                            onQueryConsumed = { word ->
                                queryShim.compareAndSet(word, null)
                            },
                            shareRequested = shareRequested,
                            onShareConsumed = {
                                shareRequestedShim.compareAndSet(true, false)
                            },
                            onSearchInTab = (requireActivity() as OnWordClickListener)::onWordClick,
                            onSnackbarText = {
                                Snackbar.make(requireView(), it, Snackbar.LENGTH_LONG).show()
                            },
                            modifier = Modifier
                                .fillMaxSize()
                                .nestedScroll(rememberNestedScrollInteropConnection())
                        )
                    }
                }
            }
        }
        return view
    }

    override fun onShare() {
        shareRequestedShim.value = true
    }

    fun query(word: String) {
        queryShim.value = word
    }
}
