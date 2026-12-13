package ca.rmen.android.poetassistant.settings

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import ca.rmen.android.poetassistant.di.SettingsDataStore
import ca.rmen.android.poetassistant.main.Tab
import ca.rmen.android.poetassistant.di.IODispatcher
import ca.rmen.android.poetassistant.settings.data.SettingsKeys
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import javax.inject.Inject
import javax.inject.Singleton


@Singleton
class SettingsRepository @Inject constructor(
    @SettingsDataStore private val dataStore: DataStore<Preferences>,
    @IODispatcher private val ioDispatcher: CoroutineDispatcher,
) {

    companion object {
        private const val PREF_LAYOUT_CLEAN = "Clean"
        private const val PREF_LAYOUT_EFFICIENT = "Efficient"

        private const val PREF_THEME_LIGHT = "Light"
        private const val PREF_THEME_DARK = "Dark"
        private const val PREF_THEME_AUTO = "Auto"

        private const val PREF_WOTD_NOTIFICATION_PRIORITY_MAX = "max"
        private const val PREF_WOTD_NOTIFICATION_PRIORITY_HIGH = "high"
        private const val PREF_WOTD_NOTIFICATION_PRIORITY_DEFAULT = "default"
        private const val PREF_WOTD_NOTIFICATION_PRIORITY_LOW = "low"
        private const val PREF_WOTD_NOTIFICATION_PRIORITY_MIN = "min"

        private const val VOICE_SPEED_NORMAL = 100
        private const val VOICE_PITCH_NORMAL = 100
        private const val VOICE_SPEED_MIN = 0
        private const val VOICE_SPEED_MAX = 200
        private const val VOICE_PITCH_MIN = 0
        private const val VOICE_PITCH_MAX = 200

        private const val PREF_TAB_DEFAULT = "RHYMER"

    }

    private val scope = CoroutineScope(ioDispatcher)

    private fun Preferences.toSettings() = Settings(
        layout = when (this[SettingsKeys.LAYOUT]) {
            PREF_LAYOUT_CLEAN -> Layout.CLEAN
            else -> Layout.EFFICIENT
        },
        theme = when (this[SettingsKeys.THEME]) {
            PREF_THEME_LIGHT -> Theme.LIGHT
            PREF_THEME_DARK -> Theme.DARK
            else -> Theme.AUTO
        },
        isThesaurusReverseLookupEnabled = this[SettingsKeys.THESAURUS_REVERSE_LOOKUP_ENABLED] ?: false,
        isAllRhymesEnabled = this[SettingsKeys.ALL_RHYMES_ENABLED] ?: false,
        isAOAAMatchEnabled = this[SettingsKeys.MATCH_AO_AA_ENABLED] ?: false,
        isAORAOMatchEnabled = this[SettingsKeys.MATCH_AOR_AO_ENABLED] ?: false,
        // Defaults: WOTD disabled, priority default.
        // Unknown stored priority values map to DEFAULT.
        isWotdEnabled = this[SettingsKeys.WOTD_ENABLED] ?: false,
        wotdNotificationPriority = when (this[SettingsKeys.WOTD_NOTIFICATION_PRIORITY] ?: PREF_WOTD_NOTIFICATION_PRIORITY_DEFAULT) {
            PREF_WOTD_NOTIFICATION_PRIORITY_MAX -> WotdNotificationPriority.MAX
            PREF_WOTD_NOTIFICATION_PRIORITY_HIGH -> WotdNotificationPriority.HIGH
            PREF_WOTD_NOTIFICATION_PRIORITY_LOW -> WotdNotificationPriority.LOW
            PREF_WOTD_NOTIFICATION_PRIORITY_MIN -> WotdNotificationPriority.MIN
            else -> WotdNotificationPriority.DEFAULT
        },
        voice = this[SettingsKeys.VOICE] ?: Settings.VOICE_SYSTEM,
        voiceSpeed = this[SettingsKeys.VOICE_SPEED] ?: VOICE_SPEED_NORMAL,
        voicePitch = this[SettingsKeys.VOICE_PITCH] ?: VOICE_PITCH_NORMAL,
        isSelectionLookupEnabled = this[SettingsKeys.SELECTION_LOOKUP] ?: true,
    )

    val settingsFlow: StateFlow<Settings> = dataStore.data
        .map { prefs -> prefs.toSettings() }
        .stateIn(scope, SharingStarted.Eagerly, runBlocking {
            dataStore.data.first().toSettings()
        })

    val voiceFlow: StateFlow<String> = settingsFlow.map { it.voice }
        .stateIn(scope, SharingStarted.Eagerly, settingsFlow.value.voice)
    val voiceSpeedFlow: StateFlow<Int> = settingsFlow.map { it.voiceSpeed}
        .stateIn(scope, SharingStarted.Eagerly, settingsFlow.value.voiceSpeed)

    val voicePitchFlow: StateFlow<Int> = settingsFlow.map { it.voicePitch }
        .stateIn(scope, SharingStarted.Eagerly, settingsFlow.value.voicePitch)

    val tabFlow: StateFlow<Tab> = dataStore.data
        .map { prefs -> Tab.parse(prefs[SettingsKeys.TAB] ?: PREF_TAB_DEFAULT) ?: Tab.RHYMER }
        .stateIn(scope, SharingStarted.Eagerly, runBlocking {
            Tab.parse(dataStore.data.first()[SettingsKeys.TAB] ?: PREF_TAB_DEFAULT) ?: Tab.RHYMER}
        )

    fun setLayout(layout: Layout) {
        scope.launch {
            dataStore.edit { prefs ->
                prefs[SettingsKeys.LAYOUT] = when (layout) {
                    Layout.CLEAN -> PREF_LAYOUT_CLEAN
                    Layout.EFFICIENT -> PREF_LAYOUT_EFFICIENT
                }
            }
        }
    }

    var theme: Theme
        get() = settingsFlow.value.theme
        set(newValue) {
            scope.launch {
                dataStore.edit { prefs ->
                    prefs[SettingsKeys.THEME] = when (newValue) {
                        Theme.LIGHT -> PREF_THEME_LIGHT
                        Theme.DARK -> PREF_THEME_DARK
                        Theme.AUTO -> PREF_THEME_AUTO
                    }
                }
            }
        }

    var voice: String get() = settingsFlow.value.voice
        set(newValue) {
           scope.launch {
               dataStore.edit { prefs -> prefs[SettingsKeys.VOICE] = newValue }
           }
        }

    /**
     * Sets the voice speed. The value is clamped to the 0-200 range,
     * which is the range the sliders offer.
     */
    var voiceSpeed: Int get() = settingsFlow.value.voiceSpeed
        set(newValue) {
            scope.launch {
                dataStore.edit { prefs ->
                    prefs[SettingsKeys.VOICE_SPEED] = newValue.coerceIn(VOICE_SPEED_MIN, VOICE_SPEED_MAX)
                }
            }
        }

    /**
     * Sets the voice pitch. The value is clamped to the 0-200 range,
     * like the speed.
     */
    var voicePitch: Int get() = settingsFlow.value.voicePitch
        set(newValue) {
            scope.launch {
                dataStore.edit { prefs ->
                    prefs[SettingsKeys.VOICE_PITCH] = newValue.coerceIn(VOICE_PITCH_MIN, VOICE_PITCH_MAX)
                }
            }
        }

    fun setSelectionLookupEnabled(enabled: Boolean) {
        scope.launch {
            dataStore.edit { prefs -> prefs[SettingsKeys.SELECTION_LOOKUP] = enabled }
        }
    }

    fun setWotdEnabled(enabled: Boolean) {
        scope.launch {
            dataStore.edit { prefs -> prefs[SettingsKeys.WOTD_ENABLED] = enabled }
        }
    }

    fun setWotdNotificationPriority(priority: WotdNotificationPriority) {
        val value = when (priority) {
            WotdNotificationPriority.MAX -> PREF_WOTD_NOTIFICATION_PRIORITY_MAX
            WotdNotificationPriority.HIGH -> PREF_WOTD_NOTIFICATION_PRIORITY_HIGH
            WotdNotificationPriority.LOW -> PREF_WOTD_NOTIFICATION_PRIORITY_LOW
            WotdNotificationPriority.MIN -> PREF_WOTD_NOTIFICATION_PRIORITY_MIN
            WotdNotificationPriority.DEFAULT -> PREF_WOTD_NOTIFICATION_PRIORITY_DEFAULT
        }
        scope.launch {
            dataStore.edit { prefs -> prefs[SettingsKeys.WOTD_NOTIFICATION_PRIORITY] = value }
        }
    }

    fun setAllRhymesEnabled(enabled: Boolean) {
        scope.launch {
            dataStore.edit { prefs -> prefs[SettingsKeys.ALL_RHYMES_ENABLED] = enabled }
        }
    }

    fun setAOAAMatchEnabled(enabled: Boolean) {
        scope.launch {
            dataStore.edit { prefs -> prefs[SettingsKeys.MATCH_AO_AA_ENABLED] = enabled }
        }
    }

    fun setAORAOMatchEnabled(enabled: Boolean) {
        scope.launch {
            dataStore.edit { prefs -> prefs[SettingsKeys.MATCH_AOR_AO_ENABLED] = enabled }
        }
    }

    fun setThesaurusReverseLookupEnabled(enabled: Boolean) {
        scope.launch {
            dataStore.edit { prefs ->
                prefs[SettingsKeys.THESAURUS_REVERSE_LOOKUP_ENABLED] = enabled
            }
        }
    }

    /**
     * The last-opened tab: persisted app state, not a user setting.
     */
    var tab: Tab get() = tabFlow.value
        set(newValue) {
            scope.launch {
                dataStore.edit { prefs -> prefs[SettingsKeys.TAB] = newValue.name }
            }
        }

    /**
     * The app update time for which the WOTD migration last ran,
     * or -1 if it never ran.
     */
    suspend fun getWotdMigrationLastUpdateTime(): Long =
        dataStore.data
            .map { it[SettingsKeys.WOTD_MIGRATION_LAST_UPDATE_TIME] ?: -1L }
            .first()

    /**
     * Records the app update time for which the WOTD migration last ran.
     */
    suspend fun setWotdMigrationLastUpdateTime(time: Long) {
        dataStore.edit { prefs -> prefs[SettingsKeys.WOTD_MIGRATION_LAST_UPDATE_TIME] = time }
    }
}
