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

import android.content.Context
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.text.TextUtils
import android.util.Log
import ca.rmen.android.poetassistant.Constants
import ca.rmen.android.poetassistant.di.qualifiers.MainDispatcher
import ca.rmen.android.poetassistant.settings.Settings
import ca.rmen.android.poetassistant.settings.SettingsRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.concurrent.atomics.AtomicInt
import kotlin.concurrent.atomics.ExperimentalAtomicApi
import kotlin.concurrent.atomics.decrementAndFetch
import kotlin.math.max
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.launch

@Singleton
class Tts
@Inject
constructor(
    @ApplicationContext private val context: Context,
    private val settingsRepository: SettingsRepository,
    @MainDispatcher private val mainDispatcher: CoroutineDispatcher,
) {
    companion object {
        private var TAG = Constants.TAG + Tts::class.java.simpleName
        private const val PAUSE_DURATION_MS = 500L
        private const val MIN_VOICE_PITCH = 0.25f
        private const val MIN_VOICE_SPEED = 0.25f
    }

    private val scope = CoroutineScope(mainDispatcher)

    private var mTextToSpeech: TextToSpeech? = null
    private var mTtsStatus = TextToSpeech.ERROR

    // The last voice/speed/pitch applied to the engine. The flow
    // collectors compare against these to re-apply only what changed.
    private var mVoice: String? = null
    private var mVoiceSpeed = 0
    private var mVoicePitch = 0

    private val mUtteranceListener = UtteranceListener()
    private val mInitListener = TtsInitListener()

    private val collectorJobs = mutableListOf<Job>()

    val ttsFlow: Flow<TtsState?>
        field = MutableSharedFlow<TtsState?>(replay = 1, extraBufferCapacity = 10)

    @OptIn(ExperimentalAtomicApi::class) private val utteranceCount = AtomicInt(0)

    init {
        collectorJobs += scope.launch {
            settingsRepository.voiceFlow.collect { voice ->
                if (isReady() && voice != mVoice) useVoiceFromSettings()
            }
        }
        collectorJobs += scope.launch {
            settingsRepository.voiceSpeedFlow.collect { speed ->
                if (isReady() && speed != mVoiceSpeed) setVoiceSpeedFromSettings()
            }
        }
        collectorJobs += scope.launch {
            settingsRepository.voicePitchFlow.collect { pitch ->
                if (isReady() && pitch != mVoicePitch) setVoicePitchFromSettings()
            }
        }
        init()
    }

    private fun init() {
        Log.v(TAG, "init: initListener = $mInitListener")
        ttsFlow.tryEmit(
            TtsState(
                previousStatus = null,
                currentStatus = TtsState.TtsStatus.INITIALIZED,
                utteranceId = null,
            ),
        )
        mTextToSpeech = TextToSpeech(context, mInitListener)
        mTextToSpeech?.setOnUtteranceProgressListener(mUtteranceListener)
    }

    fun getTextToSpeech(): TextToSpeech? {
        if (isReady()) return mTextToSpeech
        return null
    }

    /**
     * Force a reinitialization of the TextToSpeech. One use case: if the user changed the default
     * engine, a restart is required to get the new list of voices.
     */
    fun restart() {
        Log.v(TAG, "restart")
        shutdown()
        init()
    }

    fun getTtsState(): TtsState? = ttsFlow.replayCache.last()

    fun isSpeaking(): Boolean = isReady() && mTextToSpeech!!.isSpeaking

    @OptIn(ExperimentalAtomicApi::class)
    fun speak(text: String) {
        if (!isReady()) return
        val splitText = TtsSplitter.split(text)
        utteranceCount.store(splitText.size)
        splitText.forEach {
            if (TextUtils.isEmpty(it)) {
                mTextToSpeech?.playSilentUtterance(PAUSE_DURATION_MS, TextToSpeech.QUEUE_ADD, TAG)
            } else {
                mTextToSpeech?.speak(it, TextToSpeech.QUEUE_ADD, null, TAG)
            }
        }
    }

    fun speakToFile(
        text: String,
        coroutineScope: CoroutineScope,
        ioDispatcher: CoroutineDispatcher,
    ) {
        if (!isReady()) return
        val poemAudioExport = PoemAudioExport(context, this)
        poemAudioExport.speakToFile(mTextToSpeech!!, text, coroutineScope, ioDispatcher)
    }

    fun stop() {
        mTextToSpeech?.stop()
    }

    fun shutdown() {
        collectorJobs.forEach { it.cancel() }
        collectorJobs.clear()
        mTextToSpeech?.let {
            it.setOnUtteranceProgressListener(null)
            @Suppress("DEPRECATION") it.setOnUtteranceCompletedListener(null)
            it.shutdown()
            mTtsStatus = TextToSpeech.ERROR
            ttsFlow.tryEmit(
                TtsState(TtsState.TtsStatus.INITIALIZED, TtsState.TtsStatus.UNINITIALIZED, null),
            )
            mTextToSpeech = null
        }
    }

    private fun useVoiceFromSettings() {
        mVoice = settingsRepository.getVoice()
        useVoice(mTextToSpeech, mVoice)
    }

    private fun setVoiceSpeedFromSettings() {
        mVoiceSpeed = settingsRepository.getVoiceSpeed()
        mTextToSpeech?.setSpeechRate(max(MIN_VOICE_SPEED, mVoiceSpeed / 100f))
    }

    private fun setVoicePitchFromSettings() {
        mVoicePitch = settingsRepository.getVoicePitch()
        mTextToSpeech?.setPitch(max(MIN_VOICE_PITCH, mVoicePitch / 100f))
    }

    private fun useVoice(textToSpeech: TextToSpeech?, voiceId: String?) {
        if (textToSpeech != null) {
            try {
                if (voiceId == null || Settings.VOICE_SYSTEM == voiceId) {
                    textToSpeech.voice = textToSpeech.defaultVoice
                    Log.v(TAG, "Using default voice ${textToSpeech.defaultVoice}")
                } else {
                    textToSpeech.voice =
                        textToSpeech.voices
                            .asSequence()
                            .filter { voice ->
                                voiceId == voice.name
                            }
                            // If the user changed the tts engine in the system settings, we may not
                            // find
                            // the previous voice they selected.
                            .elementAtOrElse(0) { textToSpeech.defaultVoice }
                    Log.v(TAG, "Using voice ${textToSpeech.voice}")
                }
            } catch (t: Throwable) {
                // This happens if I choose "SoundAbout TTS" as the preferred engine.
                // That implementation throws a NullPointerException.
                Log.w(TAG, "Couldn't load the tts voices: ${t.message}", t)
            }
        }
    }

    private fun isReady() = mTextToSpeech != null && mTtsStatus == TextToSpeech.SUCCESS

    private inner class TtsInitListener : TextToSpeech.OnInitListener {
        override fun onInit(status: Int) {
            Log.v(TAG, "onInit: status = $status")
            mTtsStatus = status
            useVoiceFromSettings()

            if (status == TextToSpeech.SUCCESS) {
                setVoiceSpeedFromSettings()
                setVoicePitchFromSettings()
                ttsFlow.tryEmit(
                    TtsState(
                        TtsState.TtsStatus.UNINITIALIZED,
                        TtsState.TtsStatus.INITIALIZED,
                        null,
                    ),
                )
                ttsFlow.tryEmit(
                    TtsState(TtsState.TtsStatus.INITIALIZED, TtsState.TtsStatus.INITIALIZED, null),
                )
            } else {
                ttsFlow.tryEmit(
                    TtsState(
                        TtsState.TtsStatus.UNINITIALIZED,
                        TtsState.TtsStatus.UNINITIALIZED,
                        null,
                    ),
                )
            }
        }
    }

    private inner class UtteranceListener : UtteranceProgressListener() {
        override fun onStart(utteranceId: String) {
            ttsFlow.tryEmit(
                TtsState(TtsState.TtsStatus.INITIALIZED, TtsState.TtsStatus.SPEAKING, utteranceId),
            )
        }

        override fun onDone(utteranceId: String) = onUtteranceCompleted(utteranceId)

        @Deprecated("Deprecated in parent, but forced to implement")
        override fun onError(utteranceId: String) = onUtteranceError(utteranceId)

        override fun onError(utteranceId: String, errorCode: Int) {
            super.onError(utteranceId, errorCode)
            onUtteranceError(utteranceId)
        }

        override fun onStop(utteranceId: String, interrupted: Boolean) {
            super.onStop(utteranceId, interrupted)
            onUtteranceCompleted(utteranceId)
        }

        @OptIn(ExperimentalAtomicApi::class)
        private fun onUtteranceCompleted(utteranceId: String) {
            val newUtteranceCount = utteranceCount.decrementAndFetch()
            if (newUtteranceCount <= 0) {
                utteranceCount.store(0)
                ttsFlow.tryEmit(
                    TtsState(
                        TtsState.TtsStatus.SPEAKING,
                        TtsState.TtsStatus.UTTERANCE_COMPLETE,
                        utteranceId,
                    ),
                )
                ttsFlow.tryEmit(
                    TtsState(
                        TtsState.TtsStatus.UTTERANCE_COMPLETE,
                        TtsState.TtsStatus.INITIALIZED,
                        null,
                    ),
                )
            }
        }

        @OptIn(ExperimentalAtomicApi::class)
        private fun onUtteranceError(utteranceId: String) {
            utteranceCount.store(0)
            ttsFlow.tryEmit(
                TtsState(
                    TtsState.TtsStatus.SPEAKING,
                    TtsState.TtsStatus.UTTERANCE_ERROR,
                    utteranceId,
                ),
            )
            ttsFlow.tryEmit(
                TtsState(
                    TtsState.TtsStatus.UTTERANCE_ERROR,
                    TtsState.TtsStatus.INITIALIZED,
                    utteranceId,
                ),
            )
        }
    }
}
