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

package ca.rmen.android.poetassistant.main.reader

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.Menu
import android.view.MenuInflater
import android.view.MenuItem
import android.view.View
import android.view.ViewGroup
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.rememberNestedScrollInteropConnection
import androidx.core.view.MenuHost
import androidx.core.view.MenuProvider
import androidx.fragment.app.Fragment
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LifecycleRegistry
import androidx.lifecycle.lifecycleScope
import ca.rmen.android.poetassistant.R
import ca.rmen.android.poetassistant.main.MenuHostProvider
import ca.rmen.android.poetassistant.main.reader.ui.composables.ReaderScreen
import ca.rmen.android.poetassistant.main.reader.usecases.PrintPoemUseCase
import ca.rmen.android.poetassistant.settings.SettingsActivity
import ca.rmen.android.poetassistant.theme.AppTheme
import com.google.android.material.snackbar.Snackbar
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * The reader tab: a Compose screen for writing and playing a poem.
 * The options menu (open/save/save-as files, share) keeps working
 * from the fragment; the share chooser is launched here because it
 * needs a Context.
 */
@AndroidEntryPoint
class ReaderFragment : Fragment() {

    @Inject
    lateinit var printPoemUseCase: PrintPoemUseCase

    private val isVisibleFlow = MutableStateFlow(false)
    private val isMenuVisible = MutableStateFlow(false)

    private val menuShim = MutableStateFlow<List<ca.rmen.android.poetassistant.main.reader.ui.composables.MenuItem>>(emptyList())
    private val menuActionsById = mutableMapOf<Int, () -> Unit>()

    // The host activity exposes an unattached toolbar as the MenuHost,
    // since there is no action bar anymore.
    private val menuHost: MenuHost?
        get() = (activity as? MenuHostProvider)?.menuHost

    // Dedicated lifecycle owner for the menu provider registration. Its
    // registry only reaches RESUMED while the reader tab is the visible
    // page (driven by setMenuVisibility), so the provider is active on
    // the reader tab only, not on every tab where this fragment is
    // RESUMED (offscreenPageLimit = 5).
    private val menuVisibilityLifecycleOwner = object : LifecycleOwner {
        private val registry = LifecycleRegistry(this)
        override val lifecycle: Lifecycle get() = registry
        fun setState(state: Lifecycle.State) {
            registry.currentState = state
        }
    }

    private val menuProvider = object : MenuProvider {
        override fun onCreateMenu(menu: Menu, menuInflater: MenuInflater) {
            // Hide the main share action on the reader tab. The base menu
            // provider re-inflates menu_main (share visible) on every
            // invalidate while this provider is not registered.
            menu.findItem(R.id.action_share)?.isVisible = false
            menuActionsById.clear()
            createMenuItems(menu, menuShim.value)
        }

        override fun onPrepareMenu(menu: Menu) {
            // In practice, onPrepareMenu isn't called.
            prepareMenuItems(menu, menuShim.value)
        }
        private fun createMenuItems(menu: Menu, items: List<ca.rmen.android.poetassistant.main.reader.ui.composables.MenuItem>) {
            items.forEach {
                if (it.children.isNotEmpty()) {
                    val subMenu = menu.addSubMenu(it.titleResId)
                    createMenuItems(subMenu, it.children)
                } else {
                    menu.add(Menu.NONE, it.id, Menu.NONE, it.titleResId).apply {
                        isEnabled = it.enabled
                    }
                    menuActionsById[it.id] = it.onSelected
                }
            }
        }
        private fun prepareMenuItems(menu: Menu, items: List<ca.rmen.android.poetassistant.main.reader.ui.composables.MenuItem>) {
            items.forEach {
                if (it.children.isNotEmpty()) {
                    prepareMenuItems(menu, it.children)
                }
                menu.findItem(it.id)?.isEnabled = it.enabled
            }
        }

        override fun onMenuItemSelected(menuItem: MenuItem): Boolean {
            val action = menuActionsById[menuItem.itemId]
            if (action != null) {
                action()
                return true
            }
            return false
        }
    }


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        (requireActivity() as? MenuHostProvider)?.menuHost?.addMenuProvider(
            menuProvider,
            menuVisibilityLifecycleOwner,
            Lifecycle.State.RESUMED,
        )
        // Drive the visibility-gated lifecycle from the visible-tab signal:
        // setMenuVisibility is only called with true for the primary page.
        lifecycleScope.launch {
            isMenuVisible.collect { menuVisible ->
                menuVisibilityLifecycleOwner.setState(
                    if (menuVisible) Lifecycle.State.RESUMED else Lifecycle.State.CREATED,
                )
                (requireActivity() as? MenuHostProvider)?.menuHost?.invalidateMenu()
            }
        }
        lifecycleScope.launch {
            menuShim.collect {
                menuHost?.invalidateMenu()
            }
        }
    }

    override fun setMenuVisibility(menuVisible: Boolean) {
        super.setMenuVisibility(menuVisible)
        isMenuVisible.value = menuVisible
    }

    override fun onDestroy() {
        menuHost?.removeMenuProvider(menuProvider)
        super.onDestroy()
    }

    override fun onResume() {
        super.onResume()
        isVisibleFlow.value = true
    }

    override fun onPause() {
        // Persist the poem on pause: a tab swipe pauses the reader
        // fragment.
        isVisibleFlow.value = false
        super.onPause()
    }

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
                var pendingOperation: Boolean by remember { mutableStateOf(false)}
                AppTheme {
                    if (isVisible || pendingOperation) {
                        ReaderScreen(
                            printPoemUseCase = printPoemUseCase,
                            onMenuChanged = { menu ->
                                menuShim.value = menu
                            },
                            onPendingOperation = { pending ->
                                pendingOperation = pending
                            },
                            onSnackbarText = ::onSnackbarText,
                            onTtsError = ::onTtsError,
                            onImeClosed = {
                                // TODO(Step 3): replace with an onRequestAppBarExpand callback;
                                // MainScreen will reset the TopAppBarScrollBehavior state to
                                // force the app bar expanded.
                            },
                            modifier = Modifier
                                .fillMaxSize()
                                .nestedScroll(rememberNestedScrollInteropConnection()),
                        )
                    }
                }
            }
        }
        return view
    }

    private fun onSnackbarText(text: String) {
        val root = view ?: return
        Snackbar.make(root, text, Snackbar.LENGTH_LONG).show()
    }

    private fun onTtsError(text: String) {
        val root = view ?: return
        val snackbar = Snackbar.make(root, text, Snackbar.LENGTH_LONG)
        val intent = Intent("com.android.settings.TTS_SETTINGS")
        if (intent.resolveActivity(root.context.packageManager) != null) {
            snackbar.setAction(R.string.tts_error_open_system_settings) { startActivity(intent) }
        } else {
            snackbar.setAction(R.string.tts_error_open_app_settings) {
                startActivity(Intent(requireContext(), SettingsActivity::class.java))
            }
        }
        snackbar.show()
    }
}
