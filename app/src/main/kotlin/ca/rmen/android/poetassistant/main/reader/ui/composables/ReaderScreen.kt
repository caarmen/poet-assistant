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

package ca.rmen.android.poetassistant.main.reader.ui.composables

import android.text.Html
import android.text.Html.FROM_HTML_MODE_COMPACT
import androidx.activity.compose.LocalActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.ime
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ca.rmen.android.poetassistant.R
import ca.rmen.android.poetassistant.main.common.usecases.ShareUseCase
import ca.rmen.android.poetassistant.main.reader.Poem
import ca.rmen.android.poetassistant.main.reader.ui.ReaderScreenViewModel
import ca.rmen.android.poetassistant.main.reader.usecases.PrintPoemUseCase
import kotlinx.coroutines.launch

const val READER_POEM_TEXT_FIELD_TAG = "Reader_Poem_Text_Field"
const val READER_PLAY_BUTTON_TAG = "Reader_Play_Button"
const val READER_CLEAR_CONFIRM_BUTTON_TAG = "Reader_Clear_Confirm_Button"

data class MenuItem(
    @StringRes val titleResId: Int,
    val onSelected: () -> Unit = {},
    val enabled: Boolean = true,
    val children: List<MenuItem> = emptyList(),
)

/**
 * Top-level composable for the reader screen. Collects the ViewModel state and events, and observes
 * the IME insets.
 *
 * @param onMenuChanged Callback to report the current menu items to the caller, so the app bar can
 *   render them.
 * @param onSnackbarText Callback to request showing a snackbar message.
 * @param onTtsError Callback to request showing the TTS error snackbar, which offers an action to
 *   open the system voice settings.
 * @param onImeClosed Called when the keyboard closes, to expand the app bar.
 * @param modifier The modifier for this composable.
 */
@Composable
fun ReaderScreen(
    onMenuChanged: (List<MenuItem>) -> Unit,
    onSnackbarText: suspend (String) -> Unit,
    onTtsError: (String) -> Unit,
    onImeClosed: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val viewModel: ReaderScreenViewModel = hiltViewModel()
    val printPoemUseCase = remember { PrintPoemUseCase() }
    val context = LocalContext.current
    val localActivity = LocalActivity.current
    val state by viewModel.state.collectAsStateWithLifecycle()
    val shareState by viewModel.share.collectAsStateWithLifecycle()
    val printState by viewModel.print.collectAsStateWithLifecycle()
    val event by viewModel.event.collectAsStateWithLifecycle()
    val composableScope = rememberCoroutineScope()

    val shareUseCase = remember { ShareUseCase() }

    var newPoemDialogState: Boolean by remember { mutableStateOf(false) }

    val openPoemLauncher =
        rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
            // A canceled picker yields a null uri: do nothing.
            uri?.let(viewModel::onOpenPoem)
        }

    val saveAsPoemLauncher =
        rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("text/plain")) {
            uri ->
            uri?.let(viewModel::onSavePoemAs)
        }

    LifecycleEventEffect(Lifecycle.Event.ON_PAUSE) {
        viewModel.onPersistPoem()
    }

    val eventSnackbarText =
        when (val currentEvent = event) {
            null -> null
            is ReaderScreenViewModel.ReaderEvent.TtsError ->
                Html.fromHtml(stringResource(R.string.tts_error), FROM_HTML_MODE_COMPACT).toString()
            is ReaderScreenViewModel.ReaderEvent.PoemOpened ->
                stringResource(R.string.file_opened, currentEvent.fileName ?: "")
            is ReaderScreenViewModel.ReaderEvent.PoemSaved ->
                stringResource(R.string.file_saved, currentEvent.fileName ?: "")
            is ReaderScreenViewModel.ReaderEvent.PoemOpenError ->
                stringResource(R.string.file_opened_error)
            is ReaderScreenViewModel.ReaderEvent.PoemSaveError ->
                stringResource(R.string.file_saved_error)
            is ReaderScreenViewModel.ReaderEvent.PoemSharedAsAudio ->
                stringResource(R.string.share_poem_audio_snackbar)
        }

    LaunchedEffect(event) {
        val text = eventSnackbarText ?: return@LaunchedEffect
        if (event is ReaderScreenViewModel.ReaderEvent.TtsError) onTtsError(text)
        else onSnackbarText(text)
        viewModel.onEventHandled()
    }

    LaunchedEffect(shareState) {
        shareState?.let { share ->
            shareUseCase(share, context)
            viewModel.onShareSent()
        }
    }

    LaunchedEffect(printState) {
        printState?.let {
            composableScope.launch {
                localActivity?.let { activity ->
                    printPoemUseCase(activity, it.poemName, it.poemContent)
                    viewModel.onPoemPrinted()
                }
            }
        }
    }

    // Expand the app bar when the keyboard closes.
    val density = LocalDensity.current
    val isImeVisible = WindowInsets.ime.getBottom(density) > 0
    var wasImeVisible by remember { mutableStateOf(isImeVisible) }
    LaunchedEffect(isImeVisible) {
        if (wasImeVisible && !isImeVisible) onImeClosed()
        wasImeVisible = isImeVisible
    }

    var showWordCountHelpDialog by remember { mutableStateOf(false) }

    val hasSavedPoem = state.poem is Poem.PersistedPoem
    val hasPoemText = state.textFieldValue.text.isNotEmpty()
    val menu: List<MenuItem> =
        listOf(
            MenuItem(
                titleResId = R.string.file,
                children =
                    listOf(
                        MenuItem(
                            titleResId = R.string.file_new,
                            enabled = hasPoemText,
                            onSelected = {
                                newPoemDialogState = true
                            },
                        ),
                        MenuItem(
                            titleResId = R.string.file_open,
                            onSelected = {
                                openPoemLauncher.launch(arrayOf("text/plain"))
                            },
                        ),
                        MenuItem(
                            titleResId = R.string.file_save,
                            enabled = hasSavedPoem,
                            onSelected = {
                                viewModel.onSavePoem()
                            },
                        ),
                        MenuItem(
                            titleResId = R.string.file_save_as,
                            enabled = hasPoemText,
                            onSelected = {
                                val filename = viewModel.getSaveAsFilename()
                                if (!filename.isNullOrBlank()) {
                                    saveAsPoemLauncher.launch(filename)
                                }
                            },
                        ),
                        MenuItem(
                            titleResId = R.string.file_print,
                            enabled = hasPoemText,
                            onSelected = {
                                localActivity?.let {
                                    viewModel.onPrintPoem()
                                }
                            },
                        ),
                    ),
            ),
            MenuItem(
                titleResId = R.string.share_poem_text,
                enabled = state.textFieldValue.text.isNotEmpty(),
                onSelected = {
                    viewModel.onSharePoem()
                },
            ),
            MenuItem(
                titleResId = R.string.share_poem_audio,
                enabled = state.textFieldValue.text.isNotEmpty(),
                onSelected = {
                    viewModel.onSharePoemAsAudio()
                },
            ),
        )

    SideEffect {
        onMenuChanged(menu)
    }

    ReaderScreenContent(
        state = state,
        onPoemEdited = viewModel::onPoemEdited,
        onPlayClicked = viewModel::onPlayClicked,
        onWordCountClicked = { showWordCountHelpDialog = true },
        modifier = modifier,
    )

    if (showWordCountHelpDialog) {
        ReaderWordCountHelpDialog(onDismiss = { showWordCountHelpDialog = false })
    }
    if (newPoemDialogState) {
        AlertDialog(
            text = {
                Text(
                    text = stringResource(R.string.file_new_confirm_title),
                    style = MaterialTheme.typography.bodyMedium,
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.onClearPoemConfirmClicked()
                        newPoemDialogState = false
                    },
                    modifier = Modifier.testTag(READER_CLEAR_CONFIRM_BUTTON_TAG),
                ) {
                    Text(stringResource(R.string.action_clear))
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        newPoemDialogState = false
                    },
                ) {
                    Text(stringResource(android.R.string.cancel))
                }
            },
            onDismissRequest = {
                newPoemDialogState = false
            },
        )
    }
}
