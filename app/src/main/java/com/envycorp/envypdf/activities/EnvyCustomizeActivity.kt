package com.envycorp.envypdf.activities

import android.os.Bundle
import androidx.activity.compose.setContent
import org.fossify.commons.activities.BaseComposeActivity
import org.fossify.commons.compose.extensions.enableEdgeToEdgeSimple
import com.envycorp.envypdf.ui.screens.EnvyCustomizeScreen
import com.envycorp.envypdf.ui.theme.DocumentsAppThemeSurface

// EnvyPDF's own Colours & theme page (replaces Commons' CustomizationActivity
// so the page matches Envy design and hosts the Document layout picker).
class EnvyCustomizeActivity : BaseComposeActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdgeSimple()
        setContent {
            DocumentsAppThemeSurface {
                EnvyCustomizeScreen(goBack = { finish() })
            }
        }
    }
}
