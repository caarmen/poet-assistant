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

package ca.rmen.android.poetassistant.tts.adapter

import android.content.Context
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.util.Log
import ca.rmen.android.poetassistant.Constants
import ca.rmen.android.poetassistant.di.qualifiers.IODispatcher
import ca.rmen.android.poetassistant.di.qualifiers.MainDispatcher
import ca.rmen.android.poetassistant.settings.Settings
import ca.rmen.android.poetassistant.settings.SettingsRepository
import ca.rmen.android.poetassistant.tts.PoemAudioExport
import ca.rmen.android.poetassistant.tts.TtsEngineVoice
import ca.rmen.android.poetassistant.tts.TtsGateway
import ca.rmen.android.poetassistant.tts.TtsSplitter
import ca.rmen.android.poetassistant.tts.TtsState
import ca.rmen.android.poetassistant.tts.TtsState.TtsStatus
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.concurrent.atomics.AtomicInt
import kotlin.concurrent.atomics.ExperimentalAtomicApi
import kotlin.concurrent.atomics.decrementAndFetch
import kotlin.math.max
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.withContext

@Singleton
class AndroidTtsGateway
@Inject
constructor(
    @ApplicationContext private val context: Context,
    private val settingsRepository: SettingsRepository,
    @MainDispatcher private val mainDispatcher: CoroutineDispatcher,
    @IODispatcher private val ioDispatcher: CoroutineDispatcher,
) : TtsGateway {
    companion object {
        private val TAG = Constants.TAG + AndroidTtsGateway::class.java.simpleName
        private const val PAUSE_DURATION_MS = 500L
        private const val MIN_VOICE_PITCH = 0.25f
        private const val MIN_VOICE_SPEED = 0.25f
    }

    private val scope = CoroutineScope(mainDispatcher + SupervisorJob())

    private var textToSpeech: TextToSpeech? = null
    private val readyTextToSpeech: TextToSpeech?
        get() = textToSpeech.takeIf { ttsStatus == TextToSpeech.SUCCESS }

    private var ttsStatus = TextToSpeech.ERROR

    private val utteranceListener = UtteranceListener()

    override val ttsFlow: Flow<TtsState>
        field = MutableSharedFlow<TtsState>(replay = 1, extraBufferCapacity = 10)

    @OptIn(ExperimentalAtomicApi::class) private val utteranceCount = AtomicInt(0)

    init {
        settingsRepository.voiceFlow
            .onEach { readyTextToSpeech?.applyVoice(voiceId = it) }
            .launchIn(scope)
        settingsRepository.voiceSpeedFlow
            .onEach { readyTextToSpeech?.applySpeed(percent = it) }
            .launchIn(scope)
        settingsRepository.voicePitchFlow
            .onEach { readyTextToSpeech?.applyPitch(percent = it) }
            .launchIn(scope)
        initTextToSpeech()
    }

    private fun initTextToSpeech() {
        Log.v(TAG, "init")
        ttsFlow.tryEmit(
            TtsState(
                currentStatus = TtsStatus.INITIALIZED,
            ),
        )
        textToSpeech =
            TextToSpeech(context) { status -> onTtsStatus(status) }
                .apply {
                    setOnUtteranceProgressListener(utteranceListener)
                }
    }

    /**
     * Force a reinitialization of the TextToSpeech. One use case: if the user changed the default
     * engine, a restart is required to get the new list of voices.
     */
    override fun restart() {
        Log.v(TAG, "restart")
        shutdown()
        initTextToSpeech()
    }

    override fun getTtsState(): TtsState = ttsFlow.replayCache.last()

    override suspend fun getVoices(): List<TtsEngineVoice> {
        val tts = readyTextToSpeech ?: return emptyList()
        return withContext(ioDispatcher) {
            try {
                tts.voices
                    .filter { !it.name.isNullOrBlank() && it.locale != null }
                    .map {
                        TtsEngineVoice(
                            id = it.name,
                            locale = it.locale,
                            isNetworkRequired = it.isNetworkConnectionRequired,
                            isInstalled =
                                !it.features.contains(
                                    TextToSpeech.Engine.KEY_FEATURE_NOT_INSTALLED,
                                ),
                        )
                    }
            } catch (t: Throwable) {
                // This happens with engines which throw instead of
                // listing their voices (e.g. "SoundAbout TTS").
                Log.w(TAG, "Couldn't load the tts voices: ${t.message}", t)
                emptyList()
            }
        }
    }

    override fun isSpeaking(): Boolean = readyTextToSpeech?.isSpeaking == true

    @OptIn(ExperimentalAtomicApi::class)
    override fun speak(text: String) {
        val tts = readyTextToSpeech ?: return
        val splitText = TtsSplitter.split(text)
        utteranceCount.store(splitText.size)
        splitText.forEach {
            if (it.isEmpty()) {
                tts.playSilentUtterance(
                    PAUSE_DURATION_MS,
                    TextToSpeech.QUEUE_ADD,
                    TAG,
                )
            } else {
                tts.speak(it, TextToSpeech.QUEUE_ADD, null, TAG)
            }
        }
    }

    override fun speakToFile(
        text: String,
        coroutineScope: CoroutineScope,
        ioDispatcher: CoroutineDispatcher,
    ) {
        val tts = readyTextToSpeech ?: return
        val poemAudioExport = PoemAudioExport(context, this)
        poemAudioExport.speakToFile(tts, text, coroutineScope, ioDispatcher)
    }

    override fun stop() {
        readyTextToSpeech?.stop()
    }

    override fun shutdown() {
        textToSpeech?.let {
            it.setOnUtteranceProgressListener(null)
            it.shutdown()
            ttsStatus = TextToSpeech.ERROR
            ttsFlow.tryEmit(
                TtsState(TtsStatus.UNINITIALIZED),
            )
            textToSpeech = null
        }
    }

    private fun onTtsStatus(status: Int) {
        Log.v(TAG, "onInit: status = $status")
        ttsStatus = status

        if (status == TextToSpeech.SUCCESS) {
            readyTextToSpeech?.run {
                applyVoice(settingsRepository.getVoice())
                applySpeed(settingsRepository.getVoiceSpeed())
                applyPitch(settingsRepository.getVoicePitch())
            }
            ttsFlow.tryEmit(
                TtsState(
                    TtsStatus.INITIALIZED,
                ),
            )
        } else {
            ttsFlow.tryEmit(
                TtsState(
                    TtsStatus.UNINITIALIZED,
                ),
            )
        }
    }

    private inner class UtteranceListener : UtteranceProgressListener() {
        override fun onStart(utteranceId: String) {
            ttsFlow.tryEmit(
                TtsState(TtsStatus.SPEAKING, utteranceId),
            )
        }

        override fun onDone(utteranceId: String) = onUtteranceCompleted(utteranceId)

        @Deprecated("Deprecated in parent, but forced to implement")
        override fun onError(utteranceId: String) = onUtteranceError(utteranceId)

        override fun onError(utteranceId: String, errorCode: Int) {
            onUtteranceError(utteranceId)
        }

        override fun onStop(utteranceId: String, interrupted: Boolean) {
            onUtteranceCompleted(utteranceId)
        }

        @OptIn(ExperimentalAtomicApi::class)
        private fun onUtteranceCompleted(utteranceId: String) {
            val newUtteranceCount = utteranceCount.decrementAndFetch()
            if (newUtteranceCount <= 0) {
                utteranceCount.store(0)
                ttsFlow.tryEmit(
                    TtsState(
                        TtsStatus.UTTERANCE_COMPLETE,
                        utteranceId,
                    ),
                )
                ttsFlow.tryEmit(
                    TtsState(
                        TtsStatus.INITIALIZED,
                    ),
                )
            }
        }

        @OptIn(ExperimentalAtomicApi::class)
        private fun onUtteranceError(utteranceId: String) {
            utteranceCount.store(0)
            ttsFlow.tryEmit(
                TtsState(
                    TtsStatus.UTTERANCE_ERROR,
                    utteranceId,
                ),
            )
            ttsFlow.tryEmit(
                TtsState(
                    TtsStatus.INITIALIZED,
                    utteranceId,
                ),
            )
        }
    }

    private fun TextToSpeech.applyVoice(voiceId: String?) {
        try {
            val default = defaultVoice
            voice =
                if (voiceId == null || voiceId == Settings.VOICE_SYSTEM) default
                else voices.firstOrNull { it.name == voiceId } ?: default
        } catch (t: Throwable) {
            // Some engines (e.g. SoundAbout TTS) throw an NPE here
            Log.w(TAG, "Couldn't load the tts voices: ${t.message}", t)
        }
    }

    private fun TextToSpeech.applySpeed(percent: Int) {
        setSpeechRate(max(MIN_VOICE_SPEED, percent / 100f))
    }

    private fun TextToSpeech.applyPitch(percent: Int) {
        setPitch(max(MIN_VOICE_PITCH, percent / 100f))
    }
}
