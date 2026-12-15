package com.envycorp.envypdf.extensions

import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.ClipData
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.TransactionTooLargeException
import android.provider.Settings
import androidx.annotation.RequiresApi
import org.fossify.commons.activities.CustomizationActivity
import org.fossify.commons.extensions.getMimeTypeFromUri
import org.fossify.commons.extensions.hideKeyboard
import org.fossify.commons.extensions.openDeviceSettings
import org.fossify.commons.extensions.showErrorToast
import org.fossify.commons.extensions.toast
import org.fossify.commons.helpers.APP_ICON_IDS
import org.fossify.commons.helpers.APP_LAUNCHER_NAME
import org.fossify.commons.models.FAQItem
import com.envycorp.envypdf.R

@Suppress("TooGenericExceptionCaught")
internal fun Activity.shareDocuments(uris: List<Uri>, mimeType: String = "") {
    if (uris.isEmpty()) return

    try {
        val contentType = mimeType.ifBlank { getMimeTypeFromUri(uris.first()) }
            .ifBlank { "application/octet-stream" }
        val clips = ClipData.newUri(
            contentResolver,
            getString(org.fossify.commons.R.string.share),
            uris.first(),
        ).apply {
            uris.drop(1).forEach { addItem(ClipData.Item(it)) }
        }
        val intent = Intent(if (uris.size == 1) Intent.ACTION_SEND else Intent.ACTION_SEND_MULTIPLE).apply {
            type = contentType
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            clipData = clips
            if (uris.size == 1) {
                putExtra(Intent.EXTRA_STREAM, uris.first())
            } else {
                putParcelableArrayListExtra(Intent.EXTRA_STREAM, ArrayList(uris))
            }
        }
        startActivity(Intent.createChooser(intent, getString(org.fossify.commons.R.string.share_via)))
    } catch (_: ActivityNotFoundException) {
        toast(org.fossify.commons.R.string.no_app_found)
    } catch (error: RuntimeException) {
        if (error.cause is TransactionTooLargeException) {
            toast(org.fossify.commons.R.string.maximum_share_reached)
        } else {
            showErrorToast(error)
        }
    }
}

internal fun Activity.startAboutActivity(
    appNameId: Int,
    licenseMask: Long,
    versionName: String,
    packageName: String,
    repositoryName: String,
    faqItems: ArrayList<FAQItem>,
    showFAQBeforeMail: Boolean,
    getAppIconIDs: ArrayList<Int> = getAppIconIDs(),
    getAppLauncherName: String = getString(R.string.app_launcher_name)
) {
    // EnvyPDF uses its own About screen (Envy Corp branding).
    // The old Fossify Commons AboutActivity is no longer used here.
    hideKeyboard()
    startActivity(
        Intent(
            applicationContext,
            com.envycorp.envypdf.activities.AboutActivity::class.java
        )
    )
}

internal fun Activity.startCustomizationActivity(
    getAppIconIDs: ArrayList<Int> = getAppIconIDs(),
    getAppLauncherName: String = getString(R.string.app_launcher_name)
) {
    // EnvyPDF uses its own Colours & theme page (Envy design + layout picker).
    startActivity(
        Intent(
            applicationContext,
            com.envycorp.envypdf.activities.EnvyCustomizeActivity::class.java,
        ),
    )
}


@RequiresApi(Build.VERSION_CODES.TIRAMISU)
internal fun Activity.launchChangeAppLanguageIntent() {
    try {
        Intent(Settings.ACTION_APP_LOCALE_SETTINGS).apply {
            data = Uri.fromParts("package", packageName, null)
            startActivity(this)
        }
    } catch (_: ActivityNotFoundException) {
        openDeviceSettings()
    } catch (_: SecurityException) {
        openDeviceSettings()
    }
}

// EnvyPDF has a single launcher icon by design (no color variants).
private fun getAppIconIDs() = arrayListOf(
    R.mipmap.ic_launcher
)
