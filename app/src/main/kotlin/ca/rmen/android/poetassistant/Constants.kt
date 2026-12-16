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

package ca.rmen.android.poetassistant

class Constants {
    companion object {
        const val TAG = "PoetAssistant/"
        const val DEEP_LINK_QUERY = "query"
        const val MAX_RESULTS = 500

        // Fully-qualified names of the manifest activity-aliases that handle
        // ACTION_PROCESS_TEXT. The aliases are manifest-only (no Kotlin class),
        // so they are referenced by class name string. These names are stable
        // identifiers: they must not change once shipped, because
        // SetSelectionLookupEnabledUseCase references them and the persisted
        // enabled/disabled state is keyed on the component name.
        const val PROCESS_TEXT_ALIAS_RHYMER =
            "ca.rmen.android.poetassistant.main.RhymerProcessTextAlias"
        const val PROCESS_TEXT_ALIAS_THESAURUS =
            "ca.rmen.android.poetassistant.main.ThesaurusProcessTextAlias"
        const val PROCESS_TEXT_ALIAS_DICTIONARY =
            "ca.rmen.android.poetassistant.main.DictionaryProcessTextAlias"
    }
}
