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

package ca.rmen.android.poetassistant.tts

import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow

interface TtsGateway {
    val ttsFlow: Flow<TtsState>

    /**
     * Force a reinitialization of the TextToSpeech. One use case: if the user changed the default
     * engine, a restart is required to get the new list of voices.
     */
    fun restart()

    fun getTtsState(): TtsState

    suspend fun getVoices(): List<TtsEngineVoice>

    fun isSpeaking(): Boolean

    fun speak(text: String)

    fun speakToFile(
        text: String,
        coroutineScope: CoroutineScope,
        ioDispatcher: CoroutineDispatcher,
    )

    fun stop()

    fun shutdown()
}
