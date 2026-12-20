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

package ca.rmen.android.poetassistant.tts.usecases

import android.content.Context
import androidx.annotation.StringRes
import ca.rmen.android.poetassistant.tts.TtsGateway
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject

/**
 * Use case for triggering text-to-speech. Wraps the existing Tts class to provide a reusable use
 * case across all tabs.
 *
 * @param context The application context, to resolve string resources.
 * @param tts The text-to-speech service.
 */
class SpeakTextUseCase
@Inject
constructor(
    @ApplicationContext private val context: Context,
    private val tts: TtsGateway,
) {

    /**
     * Speaks the given text using text-to-speech.
     *
     * @param text The text to speak.
     */
    operator fun invoke(text: String) {
        tts.speak(text)
    }

    /**
     * Speaks the given string resource using text-to-speech.
     *
     * @param textResId The resource id of the text to speak.
     */
    operator fun invoke(@StringRes textResId: Int) {
        invoke(context.getString(textResId))
    }
}
