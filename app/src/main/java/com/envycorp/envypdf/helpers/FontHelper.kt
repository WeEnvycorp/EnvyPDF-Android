package com.envycorp.envypdf.helpers

import android.content.Context
import java.io.File

/**
 * Font folder helper for EnvyPDF's reader preferences.
 */
object FontHelper {
    fun getFontsDir(context: Context): File {
        val dir = File(context.filesDir, "fonts")
        if (!dir.exists()) dir.mkdirs()
        return dir
    }
}
