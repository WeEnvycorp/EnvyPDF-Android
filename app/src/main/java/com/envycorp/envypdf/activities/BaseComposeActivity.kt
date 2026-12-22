package com.envycorp.envypdf.activities

import android.content.Context
import android.content.ContextWrapper
import android.content.res.Configuration
import android.content.res.Resources
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import com.envycorp.envypdf.extensions.config
import java.util.Locale

/**
 * Base for EnvyPDF's Compose activities.
 *
 * Applies the "Use English only" option on Android versions before 13, where
 * the system does not provide per-app language settings.
 */
abstract class BaseComposeActivity : ComponentActivity() {

    override fun attachBaseContext(newBase: Context) {
        val useEnglishOnly = newBase.config.useEnglish &&
            Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU
        if (useEnglishOnly) {
            val resources = newBase.resources
            val localeConfig = Configuration(resources.configuration).apply {
                setLocale(Locale.ENGLISH)
            }
            val localized = newBase.createConfigurationContext(localeConfig)
            super.attachBaseContext(LocalizedContext(newBase, localized.resources))
        } else {
            super.attachBaseContext(newBase)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
    }

    private class LocalizedContext(base: Context, private val localizedResources: Resources) :
        ContextWrapper(base) {
        override fun getResources(): Resources = localizedResources
    }
}
