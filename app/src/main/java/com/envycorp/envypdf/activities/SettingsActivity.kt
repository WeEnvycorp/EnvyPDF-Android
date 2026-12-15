package com.envycorp.envypdf.activities

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.fossify.commons.activities.BaseComposeActivity
import org.fossify.commons.compose.extensions.enableEdgeToEdgeSimple
import org.fossify.commons.helpers.isTiramisuPlus
import com.envycorp.envypdf.extensions.config
import com.envycorp.envypdf.extensions.launchChangeAppLanguageIntent
import com.envycorp.envypdf.extensions.startCustomizationActivity
import com.envycorp.envypdf.ui.screens.SettingsScreen
import com.envycorp.envypdf.ui.theme.DocumentsAppThemeSurface
import java.util.Locale
import kotlin.system.exitProcess

class SettingsActivity : BaseComposeActivity() {

    private val preferences by lazy { config }

    @SuppressLint("NewApi")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdgeSimple()
        setContent {
            DocumentsAppThemeSurface {
                val wasUseEnglishToggledFlow by preferences.wasUseEnglishToggledFlow
                    .collectAsStateWithLifecycle(preferences.wasUseEnglishToggled)
                val useEnglishFlow by preferences.useEnglishFlow
                    .collectAsStateWithLifecycle(preferences.useEnglish)
                val showCheckmarksOnSwitches by preferences.showCheckmarksOnSwitchesFlow
                    .collectAsStateWithLifecycle(preferences.showCheckmarksOnSwitches)
                val rememberPdfPage by preferences.rememberPdfPageFlow
                    .collectAsStateWithLifecycle(preferences.rememberPdfPage)
                val horizontalPdfPaging by preferences.pdfHorizontalPagingFlow
                    .collectAsStateWithLifecycle(preferences.pdfHorizontalPaging)
                val showPdfPageIndicator by preferences.pdfPageIndicatorFlow
                    .collectAsStateWithLifecycle(preferences.pdfPageIndicator)
                val showFileLocations by preferences.showFileLocationsFlow
                    .collectAsStateWithLifecycle(preferences.showFileLocations)
                val darkPages by preferences.pdfDarkPagesFlow
                    .collectAsStateWithLifecycle(preferences.pdfDarkPages)
                val autoHideReadingBars by preferences.pdfAutoHideReadingBarsFlow
                    .collectAsStateWithLifecycle(preferences.pdfAutoHideReadingBars)
                val displayLanguage = remember { Locale.getDefault().displayLanguage }
                val isUseEnglishEnabled by remember(wasUseEnglishToggledFlow) {
                    derivedStateOf {
                        (wasUseEnglishToggledFlow || Locale.getDefault().language != "en") && !isTiramisuPlus()
                    }
                }

                SettingsScreen(
                    displayLanguage = displayLanguage,
                    isUseEnglishEnabled = isUseEnglishEnabled,
                    isUseEnglishChecked = useEnglishFlow,
                    isShowingCheckmarksOnSwitches = showCheckmarksOnSwitches,
                    rememberPdfPage = rememberPdfPage,
                    horizontalPdfPaging = horizontalPdfPaging,
                    showPdfPageIndicator = showPdfPageIndicator,
                    showFileLocations = showFileLocations,
                    darkPages = darkPages,
                    autoHideReadingBars = autoHideReadingBars,
                    onUseEnglishPress = { isChecked ->
                        preferences.useEnglish = isChecked
                        exitProcess(0)
                    },
                    onSetupLanguagePress = ::launchChangeAppLanguageIntent,
                    onRememberPdfPageChange = { checked ->
                        preferences.rememberPdfPage = checked
                    },
                    onHorizontalPdfPagingChange = { checked ->
                        preferences.pdfHorizontalPaging = checked
                    },
                    onPdfPageIndicatorChange = { checked ->
                        preferences.pdfPageIndicator = checked
                    },
                    onShowFileLocationsChange = { checked ->
                        preferences.showFileLocations = checked
                    },
                    onDarkPagesChange = { checked ->
                        preferences.pdfDarkPages = checked
                    },
                    onAutoHideReadingBarsChange = { checked ->
                        preferences.pdfAutoHideReadingBars = checked
                    },
                    customizeColors = ::startCustomizationActivity,
                    onAbout = {
                        startActivity(Intent(this@SettingsActivity, AboutActivity::class.java))
                    },
                    goBack = ::finish
                )
            }
        }
    }
}
