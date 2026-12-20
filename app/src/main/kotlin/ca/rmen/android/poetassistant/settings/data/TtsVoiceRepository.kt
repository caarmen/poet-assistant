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

package ca.rmen.android.poetassistant.settings.data

import android.content.Context
import android.text.Html
import android.text.Html.FROM_HTML_MODE_COMPACT
import ca.rmen.android.poetassistant.R
import ca.rmen.android.poetassistant.settings.Settings
import ca.rmen.android.poetassistant.settings.TtsVoice
import ca.rmen.android.poetassistant.settings.VoiceRepository
import ca.rmen.android.poetassistant.tts.TtsEngineVoice
import ca.rmen.android.poetassistant.tts.TtsGateway
import dagger.hilt.android.qualifiers.ApplicationContext
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Voice enumeration via the TextToSpeech engine owned by [TtsGateway].
 *
 * Obtains the engine through the [TtsGateway.getVoices] accessor: the repository never owns a
 * TextToSpeech instance, so it lists the voices of the same engine which speaks the text.
 *
 * @param context The application context.
 * @param tts The application-scoped text-to-speech service.
 */
@Singleton
class TtsVoiceRepository
@Inject
constructor(
    @ApplicationContext private val context: Context,
    private val tts: TtsGateway,
) : VoiceRepository {

    override suspend fun getVoices(): List<TtsVoice> {
        val voices = tts.getVoices()
        val systemVoice =
            TtsVoice(Settings.VOICE_SYSTEM, context.getString(R.string.pref_voice_default))
        val deviceVoices =
            voices
                .asSequence()
                .filter { voice ->
                    !voice.isNetworkRequired && voice.isInstalled
                }
                .sortedWith(voiceComparator())
                .map { voice -> TtsVoice(voice.id, parseVoiceName(voice)) }
                .toList()
        return listOf(systemVoice) + deviceVoices
    }

    /**
     * @return a potentially readable display of the voice's name, as returned by Voice.getName().
     *   Examples: fr-fr-x-vlf#female_3 => French (France) - female 3 en-gb-x-fis#female_3 =>
     *   English (UK) - female 3 es-es-x-ana => Spanish (Spain)
     *
     * If the voice name doesn't match any of these patterns, the voice name itself is returned.
     */
    private fun parseVoiceName(voice: TtsEngineVoice): CharSequence {
        val voiceId = voice.id
        val tokens = voiceId.split("#")

        // convert "female_3" to "Female 3"; the gender is only used
        // when the voice id has exactly two parts.
        val gender =
            if (tokens.size == 2) {
                tokens[1]
                    .takeIf { it.isNotEmpty() }
                    ?.replace("_", " ")
                    ?.replaceFirstChar { it.uppercase() }
            } else {
                null
            }

        val language = voice.locale.getDisplayLanguage(Locale.getDefault())
        val country = voice.locale.getDisplayCountry(Locale.getDefault())
        return when {
            country.isNotEmpty() && gender != null ->
                // We have a country and a gender
                Html.fromHtml(
                    context.getString(
                        R.string.pref_voice_value_with_country,
                        language,
                        country,
                        gender,
                    ),
                    FROM_HTML_MODE_COMPACT,
                )
            country.isNotEmpty() ->
                // We have a country and no gender
                Html.fromHtml(
                    context.getString(
                        R.string.pref_voice_value_with_country,
                        language,
                        country,
                        voiceId,
                    ),
                    FROM_HTML_MODE_COMPACT,
                )
            gender != null ->
                // We have a gender but no country
                Html.fromHtml(
                    context.getString(R.string.pref_voice_value_without_country, language, gender),
                    FROM_HTML_MODE_COMPACT,
                )
            else ->
                // We have neither gender nor country.
                Html.fromHtml(
                    context.getString(R.string.pref_voice_value_without_country, language, voiceId),
                    FROM_HTML_MODE_COMPACT,
                )
        }
    }

    /**
     * Order voices by language and country, putting the voices using the device language and
     * country first; ties are broken by the display name.
     */
    private fun voiceComparator(): Comparator<TtsEngineVoice> {
        val deviceLanguage = Locale.getDefault().language
        val deviceCountry = Locale.getDefault().country
        return compareBy(
            { if (it.locale.language == deviceLanguage) 0 else 1 },
            {
                if (it.locale.language == deviceLanguage && it.locale.country == deviceCountry) 0
                else 1
            },
            { parseVoiceName(it).toString() },
        )
    }
}
