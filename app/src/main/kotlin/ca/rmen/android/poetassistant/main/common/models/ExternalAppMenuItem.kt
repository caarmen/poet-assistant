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

package ca.rmen.android.poetassistant.main.common.models

import android.graphics.drawable.Drawable

/**
 * Represents an external app that supports the ACTION_PROCESS_TEXT intent. These apps can be shown
 * as menu items for processing text.
 *
 * @param label The display name of the app.
 * @param icon The app's icon drawable.
 * @param packageName The package name of the app.
 * @param className The class name of the activity that handles the intent.
 */
data class ExternalAppMenuItem(
    val label: String,
    val icon: Drawable,
    val packageName: String,
    val className: String,
)
