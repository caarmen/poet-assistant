package ca.rmen.android.poetassistant.main.dictionaries.dictionary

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
import androidx.fragment.app.viewModels
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ca.rmen.android.poetassistant.main.TabMenuActions
import ca.rmen.android.poetassistant.main.dictionaries.dictionary.ui.composables.DictionaryScreen
import ca.rmen.android.poetassistant.theme.AppTheme
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.MutableStateFlow

@AndroidEntryPoint
class DictionaryFragment : Fragment(), TabMenuActions {

    companion object {
        private const val ARG_INITIAL_QUERY = "initialQuery"
        fun create(initialQuery: String?): DictionaryFragment = DictionaryFragment().apply {
            arguments = Bundle(1).apply {
                putString(ARG_INITIAL_QUERY, initialQuery)
            }
        }
    }

    private val viewModel: DictionaryScreenViewModel by viewModels()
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
                val isVisible by isVisibleFlow.collectAsState()
                val query by queryShim.collectAsStateWithLifecycle()
                val shareRequested by shareRequestedShim.collectAsStateWithLifecycle()
                AppTheme {
                    if (isVisible) {
                        DictionaryScreen(
                            viewModel = viewModel,
                            query = query,
                            onQueryConsumed = { word ->
                                queryShim.compareAndSet(word, null)
                            },
                            shareRequested = shareRequested,
                            onShareConsumed = {
                                shareRequestedShim.compareAndSet(true, false)
                            },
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
                    viewModel.onWordSearched(it)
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
