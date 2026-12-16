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

package ca.rmen.android.poetassistant.settings

import androidx.core.app.NotificationCompat

enum class Theme {
    LIGHT,
    DARK,
    AUTO,
}

enum class Layout {
    CLEAN,
    EFFICIENT,
}

/**
 * Priority for the WOTD system notification. Only has an effect below API 26; above it the
 * notification channel importance governs.
 */
enum class WotdNotificationPriority(val priority: Int) {
    MAX(NotificationCompat.PRIORITY_MAX),
    HIGH(NotificationCompat.PRIORITY_HIGH),
    DEFAULT(NotificationCompat.PRIORITY_DEFAULT),
    LOW(NotificationCompat.PRIORITY_LOW),
    MIN(NotificationCompat.PRIORITY_MIN),
}

data class Settings(
    val layout: Layout,
    val theme: Theme,
    val isThesaurusReverseLookupEnabled: Boolean,
    val isAllRhymesEnabled: Boolean,
    val isAOAAMatchEnabled: Boolean,
    val isAORAOMatchEnabled: Boolean,
    val isWotdEnabled: Boolean,
    val wotdNotificationPriority: WotdNotificationPriority,
    val voice: String,
    val voiceSpeed: Int,
    val voicePitch: Int,
    val isSelectionLookupEnabled: Boolean,
) {
    companion object {
        /**
         * Sentinel voice value meaning "use the system default voice". The value is stored in the
         * shared preferences: keep it stable, so stored settings stay valid.
         */
        const val VOICE_SYSTEM = "VOICE_SYSTEM"
    }
}
