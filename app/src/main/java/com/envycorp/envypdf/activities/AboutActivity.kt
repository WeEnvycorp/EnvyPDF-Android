package com.envycorp.envypdf.activities

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.compose.setContent
import org.fossify.commons.activities.BaseComposeActivity
import org.fossify.commons.compose.extensions.enableEdgeToEdgeSimple
import com.envycorp.envypdf.BuildConfig
import com.envycorp.envypdf.ui.screens.AboutScreen
import com.envycorp.envypdf.ui.theme.DocumentsAppThemeSurface

class AboutActivity : BaseComposeActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdgeSimple()
        setContent {
            DocumentsAppThemeSurface {
                AboutScreen(
                    versionName = BuildConfig.VERSION_NAME,
                    onBack = { finish() },
                    onOpenWebsite = {
                        startActivity(
                            Intent(Intent.ACTION_VIEW, Uri.parse(ENVY_WEBSITE))
                        )
                    }
                )
            }
        }
    }

    private companion object {
        const val ENVY_WEBSITE = "https://envypdf.pages.dev"
    }
}
