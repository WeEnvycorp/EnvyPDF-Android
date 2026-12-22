package com.envycorp.envypdf.helpers

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.ContextCompat
import com.envycorp.envypdf.R
import com.envycorp.envypdf.models.AppThemeMode
import com.envycorp.envypdf.models.DocumentViewMode
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.distinctUntilChanged

const val FONT_TYPE_SYSTEM_DEFAULT = 0
const val FONT_TYPE_MONOSPACE = 1
const val FONT_TYPE_CUSTOM = 2

/**
 * EnvyPDF preferences.
 *
 * Self-contained replacement for the old shared library config object. The
 * SharedPreferences file name and key names are kept stable so existing
 * installs keep their documents, theme and reading preferences.
 */
class Config(context: Context) {
    private val appContext = context.applicationContext
    private val prefs: SharedPreferences =
        appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    companion object {
        private const val PREFS_NAME = "Prefs"

        private const val DOCUMENT_VIEW_MODE = "document_view_mode"
        private const val DOCUMENTS = "documents"
        private const val DOCUMENT_FOLDERS = "document_folders"
        private const val EDITOR_TEXT_ZOOM = "editor_text_zoom"
        private const val PDF_DARK_PAGES = "pdf_dark_pages"
        private const val AUTO_HIDE_READING_BARS = "auto_hide_reading_bars"
        private const val APP_THEME_MODE = "app_theme_mode"
        private const val PDF_HORIZONTAL_PAGING = "pdf_horizontal_paging"
        private const val PDF_PAGE_INDICATOR = "pdf_page_indicator"
        private const val REMEMBER_PDF_PAGE = "remember_pdf_page"
        private const val SHOW_FILE_LOCATIONS = "show_file_locations"
        private const val ENVY_THEME_APPLIED = "envy_theme_applied_v5"

        // Theme / appearance keys. Stable names from earlier releases.
        private const val TEXT_COLOR = "text_color"
        private const val BACKGROUND_COLOR = "background_color"
        private const val PRIMARY_COLOR = "primary_color_2"
        private const val ACCENT_COLOR = "accent_color"
        private const val APP_ICON_COLOR = "app_icon_color"
        private const val LAST_ICON_COLOR = "last_icon_color"
        private const val CUSTOM_TEXT_COLOR = "custom_text_color"
        private const val CUSTOM_BACKGROUND_COLOR = "custom_background_color"
        private const val CUSTOM_PRIMARY_COLOR = "custom_primary_color"
        private const val CUSTOM_ACCENT_COLOR = "custom_accent_color"
        private const val IS_SYSTEM_THEME_ENABLED = "is_using_system_theme"

        // Language and reading-aid keys.
        private const val USE_ENGLISH = "use_english"
        private const val WAS_USE_ENGLISH_TOGGLED = "was_use_english_toggled"
        private const val SHOW_CHECKMARKS_ON_SWITCHES = "show_checkmarks_on_switches"

        // Typeface keys.
        private const val CUSTOM_FONT_TYPE = "custom_font_type"
        private const val CUSTOM_FONT_FILE_NAME = "custom_font_file_name"

        fun newInstance(context: Context): Config = Config(context)
    }

    private val defaultPrimaryColor: Int
        get() = ContextCompat.getColor(appContext, R.color.color_primary)

    private val defaultBackgroundColor: Int
        get() = ContextCompat.getColor(appContext, R.color.envy_light_background)

    private val defaultTextColor: Int
        get() = ContextCompat.getColor(appContext, R.color.envy_light_text)

    // ---- Envy theme -------------------------------------------------------

    var envyThemeApplied: Boolean
        get() = prefs.getBoolean(ENVY_THEME_APPLIED, false)
        set(value) = prefs.edit().putBoolean(ENVY_THEME_APPLIED, value).apply()

    var primaryColor: Int
        get() = prefs.getInt(PRIMARY_COLOR, defaultPrimaryColor)
        set(value) = prefs.edit().putInt(PRIMARY_COLOR, value).apply()

    var accentColor: Int
        get() = prefs.getInt(ACCENT_COLOR, defaultPrimaryColor)
        set(value) = prefs.edit().putInt(ACCENT_COLOR, value).apply()

    var customPrimaryColor: Int
        get() = prefs.getInt(CUSTOM_PRIMARY_COLOR, primaryColor)
        set(value) = prefs.edit().putInt(CUSTOM_PRIMARY_COLOR, value).apply()

    var customAccentColor: Int
        get() = prefs.getInt(CUSTOM_ACCENT_COLOR, accentColor)
        set(value) = prefs.edit().putInt(CUSTOM_ACCENT_COLOR, value).apply()

    var backgroundColor: Int
        get() = prefs.getInt(BACKGROUND_COLOR, defaultBackgroundColor)
        set(value) = prefs.edit().putInt(BACKGROUND_COLOR, value).apply()

    var textColor: Int
        get() = prefs.getInt(TEXT_COLOR, defaultTextColor)
        set(value) = prefs.edit().putInt(TEXT_COLOR, value).apply()

    var customBackgroundColor: Int
        get() = prefs.getInt(CUSTOM_BACKGROUND_COLOR, backgroundColor)
        set(value) = prefs.edit().putInt(CUSTOM_BACKGROUND_COLOR, value).apply()

    var customTextColor: Int
        get() = prefs.getInt(CUSTOM_TEXT_COLOR, textColor)
        set(value) = prefs.edit().putInt(CUSTOM_TEXT_COLOR, value).apply()

    var isSystemThemeEnabled: Boolean
        get() = prefs.getBoolean(IS_SYSTEM_THEME_ENABLED, false)
        set(value) = prefs.edit().putBoolean(IS_SYSTEM_THEME_ENABLED, value).apply()

    var appIconColor: Int
        get() = prefs.getInt(APP_ICON_COLOR, defaultPrimaryColor)
        set(value) = prefs.edit().putInt(APP_ICON_COLOR, value).apply()

    var lastIconColor: Int
        get() = prefs.getInt(LAST_ICON_COLOR, defaultPrimaryColor)
        set(value) = prefs.edit().putInt(LAST_ICON_COLOR, value).apply()

    var appThemeMode: AppThemeMode
        get() = AppThemeMode.entries.firstOrNull {
            it.name == prefs.getString(APP_THEME_MODE, null)
        } ?: AppThemeMode.LIGHT
        set(value) = prefs.edit().putString(APP_THEME_MODE, value.name).apply()

    val appThemeModeFlow: Flow<AppThemeMode> =
        valueFlow(APP_THEME_MODE) { appThemeMode }

    // ---- Language / reading aids -----------------------------------------

    var useEnglish: Boolean
        get() = prefs.getBoolean(USE_ENGLISH, false)
        set(value) {
            wasUseEnglishToggled = true
            prefs.edit().putBoolean(USE_ENGLISH, value).commit()
        }

    val useEnglishFlow: Flow<Boolean> = valueFlow(USE_ENGLISH) { useEnglish }

    var wasUseEnglishToggled: Boolean
        get() = prefs.getBoolean(WAS_USE_ENGLISH_TOGGLED, false)
        set(value) = prefs.edit().putBoolean(WAS_USE_ENGLISH_TOGGLED, value).apply()

    val wasUseEnglishToggledFlow: Flow<Boolean> =
        valueFlow(WAS_USE_ENGLISH_TOGGLED) { wasUseEnglishToggled }

    var showCheckmarksOnSwitches: Boolean
        get() = prefs.getBoolean(SHOW_CHECKMARKS_ON_SWITCHES, false)
        set(value) = prefs.edit().putBoolean(SHOW_CHECKMARKS_ON_SWITCHES, value).apply()

    val showCheckmarksOnSwitchesFlow: Flow<Boolean> =
        valueFlow(SHOW_CHECKMARKS_ON_SWITCHES) { showCheckmarksOnSwitches }

    // ---- Typeface ---------------------------------------------------------

    var fontType: Int
        get() = prefs.getInt(CUSTOM_FONT_TYPE, FONT_TYPE_SYSTEM_DEFAULT)
        set(value) = prefs.edit().putInt(CUSTOM_FONT_TYPE, value).apply()

    var fontName: String
        get() = prefs.getString(CUSTOM_FONT_FILE_NAME, "").orEmpty()
        set(value) = prefs.edit().putString(CUSTOM_FONT_FILE_NAME, value).apply()

    // ---- Documents --------------------------------------------------------

    var documentViewMode: DocumentViewMode
        get() = DocumentViewMode.entries.firstOrNull {
            it.name == prefs.getString(DOCUMENT_VIEW_MODE, null)
        } ?: DocumentViewMode.LIST
        set(value) = prefs.edit().putString(DOCUMENT_VIEW_MODE, value.name).apply()

    val documentViewModeFlow: Flow<DocumentViewMode> =
        valueFlow(DOCUMENT_VIEW_MODE) { documentViewMode }

    var documentsJson: String
        get() = prefs.getString(DOCUMENTS, "[]").orEmpty()
        set(value) = prefs.edit().putString(DOCUMENTS, value).apply()

    val documentsJsonFlow: Flow<String> = valueFlow(DOCUMENTS) { documentsJson }

    var documentFoldersJson: String
        get() = prefs.getString(DOCUMENT_FOLDERS, "[]").orEmpty()
        set(value) = prefs.edit().putString(DOCUMENT_FOLDERS, value).apply()

    val documentFoldersJsonFlow: Flow<String> =
        valueFlow(DOCUMENT_FOLDERS) { documentFoldersJson }

    var editorTextZoom: Float
        get() = prefs.getFloat(EDITOR_TEXT_ZOOM, 1f)
        set(value) = prefs.edit().putFloat(EDITOR_TEXT_ZOOM, value).apply()

    // ---- PDF reading ------------------------------------------------------

    var pdfDarkPages: Boolean
        get() = prefs.getBoolean(PDF_DARK_PAGES, false)
        set(value) = prefs.edit().putBoolean(PDF_DARK_PAGES, value).apply()

    val pdfDarkPagesFlow: Flow<Boolean> = valueFlow(PDF_DARK_PAGES) { pdfDarkPages }

    var pdfAutoHideReadingBars: Boolean
        get() = prefs.getBoolean(AUTO_HIDE_READING_BARS, true)
        set(value) = prefs.edit().putBoolean(AUTO_HIDE_READING_BARS, value).apply()

    val pdfAutoHideReadingBarsFlow: Flow<Boolean> =
        valueFlow(AUTO_HIDE_READING_BARS) { pdfAutoHideReadingBars }

    var pdfHorizontalPaging: Boolean
        get() = prefs.getBoolean(PDF_HORIZONTAL_PAGING, false)
        set(value) = prefs.edit().putBoolean(PDF_HORIZONTAL_PAGING, value).apply()

    val pdfHorizontalPagingFlow: Flow<Boolean> =
        valueFlow(PDF_HORIZONTAL_PAGING) { pdfHorizontalPaging }

    var pdfPageIndicator: Boolean
        get() = prefs.getBoolean(PDF_PAGE_INDICATOR, true)
        set(value) = prefs.edit().putBoolean(PDF_PAGE_INDICATOR, value).apply()

    val pdfPageIndicatorFlow: Flow<Boolean> =
        valueFlow(PDF_PAGE_INDICATOR) { pdfPageIndicator }

    var rememberPdfPage: Boolean
        get() = prefs.getBoolean(REMEMBER_PDF_PAGE, true)
        set(value) = prefs.edit().putBoolean(REMEMBER_PDF_PAGE, value).apply()

    val rememberPdfPageFlow: Flow<Boolean> =
        valueFlow(REMEMBER_PDF_PAGE) { rememberPdfPage }

    var showFileLocations: Boolean
        get() = prefs.getBoolean(SHOW_FILE_LOCATIONS, false)
        set(value) = prefs.edit().putBoolean(SHOW_FILE_LOCATIONS, value).apply()

    val showFileLocationsFlow: Flow<Boolean> =
        valueFlow(SHOW_FILE_LOCATIONS) { showFileLocations }

    // ---- Reactive helpers -------------------------------------------------

    private fun <T> valueFlow(key: String, read: () -> T): Flow<T> = callbackFlow {
        send(read())
        val listener = SharedPreferences.OnSharedPreferenceChangeListener { _, changedKey ->
            if (changedKey == null || changedKey == key) {
                trySend(read())
            }
        }
        prefs.registerOnSharedPreferenceChangeListener(listener)
        awaitClose { prefs.unregisterOnSharedPreferenceChangeListener(listener) }
    }.distinctUntilChanged()
}
