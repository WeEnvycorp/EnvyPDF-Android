package com.envycorp.envypdf.extensions

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.os.Handler
import android.os.Looper
import android.provider.DocumentsContract
import android.provider.MediaStore
import android.provider.OpenableColumns
import android.provider.Settings
import android.view.inputmethod.InputMethodManager
import com.envycorp.envypdf.helpers.Config
import java.io.File
import java.text.DecimalFormat
import java.util.Locale
import kotlin.math.log10
import kotlin.math.pow
import android.widget.Toast

val Context.config: Config get() = Config.newInstance(applicationContext)

val Context.baseConfig: Config get() = config

fun isTiramisuPlus(): Boolean = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU

// ---- Toasts ---------------------------------------------------------------

fun Context.toast(message: String, length: Int = Toast.LENGTH_SHORT) {
    try {
        if (Looper.myLooper() == Looper.getMainLooper()) {
            showToastNow(message, length)
        } else {
            Handler(Looper.getMainLooper()).post { showToastNow(message, length) }
        }
    } catch (_: RuntimeException) {
        // A toast is best-effort; never crash the UI over one.
    }
}

private fun Context.showToastNow(message: String, length: Int) {
    if (this is Activity && (isFinishing || isDestroyed)) return
    Toast.makeText(this, message, length).show()
}

fun Context.toast(resId: Int, length: Int = Toast.LENGTH_SHORT) {
    toast(getString(resId), length)
}

fun Context.showErrorToast(message: String, length: Int = Toast.LENGTH_LONG) {
    toast("Error: $message", length)
}

fun Context.showErrorToast(error: Throwable, length: Int = Toast.LENGTH_LONG) {
    showErrorToast(error.message ?: error.toString(), length)
}

// ---- Uri helpers ----------------------------------------------------------

fun Context.getFilenameFromUri(uri: Uri): String {
    if (uri.scheme == "file") {
        return File(uri.path ?: uri.toString()).name
    }
    val displayName = runCatching {
        contentResolver.query(
            uri,
            arrayOf(OpenableColumns.DISPLAY_NAME),
            null,
            null,
            null,
        )?.use { cursor ->
            if (cursor.moveToFirst()) cursor.getString(0) else null
        }
    }.getOrNull()
    return displayName?.takeIf { it.isNotBlank() }
        ?: uri.lastPathSegment?.substringAfterLast('/').orEmpty()
}

fun Context.getMimeTypeFromUri(uri: Uri): String {
    val fromExtension = uri.path
        ?.let { path ->
            val extension = path.substringAfterLast('.', "").lowercase(Locale.ROOT)
            if (extension.isEmpty()) null else mimeTypeForExtension(extension)
        }
        .orEmpty()
    if (fromExtension.isNotEmpty()) return fromExtension

    return runCatching { contentResolver.getType(uri).orEmpty() }.getOrDefault("")
}

private fun mimeTypeForExtension(extension: String): String? {
    val known = mapOf(
        "md" to "text/markdown",
        "markdown" to "text/markdown",
        "mdown" to "text/markdown",
        "mkd" to "text/markdown",
        "csv" to "text/csv",
        "tsv" to "text/tab-separated-values",
        "json" to "application/json",
        "xml" to "application/xml",
        "yaml" to "application/yaml",
        "yml" to "application/x-yaml",
        "toml" to "application/toml",
        "tex" to "application/x-tex",
        "xhtml" to "application/xhtml+xml",
        "htm" to "text/html",
        "html" to "text/html",
        "pdf" to "application/pdf",
        "docx" to "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
    )
    known[extension]?.let { return it }
    return android.webkit.MimeTypeMap.getSingleton()
        .getMimeTypeFromExtension(extension)
}

fun Context.getRealPathFromURI(uri: Uri): String? {
    if (uri.scheme == "file") return uri.path

    val authority = uri.authority
    if (authority == DOWNLOADS_AUTHORITY) {
        val id = runCatching { DocumentsContract.getDocumentId(uri) }.getOrNull()
        if (id != null && id.all(Char::isDigit)) {
            val downloadUri = Uri.parse("content://downloads/public_downloads")
                .buildUpon()
                .appendPath(id)
                .build()
            queryDataColumn(downloadUri)?.let { return it }
        }
    } else if (authority == EXTERNAL_STORAGE_AUTHORITY) {
        val documentId = runCatching { DocumentsContract.getDocumentId(uri) }.getOrNull()
        val parts = documentId?.split(":", limit = 2)
        if (parts != null && parts.size == 2) {
            val volume = parts[0].lowercase(Locale.ROOT)
            val root = when (volume) {
                "primary" -> Environment.getExternalStorageDirectory().absolutePath
                "home" -> File(Environment.getExternalStorageDirectory(), Environment.DIRECTORY_DOCUMENTS)
                    .absolutePath
                else -> File("/storage", volume).absolutePath
            }
            return if (parts[1].isEmpty()) root else File(root, parts[1]).absolutePath
        }
    } else if (authority == MEDIA_AUTHORITY) {
        val documentId = runCatching { DocumentsContract.getDocumentId(uri) }.getOrNull()
        val parts = documentId?.split(":", limit = 2)
        if (parts != null && parts.size == 2) {
            val collection = when (parts[0]) {
                "video" -> MediaStore.Video.Media.EXTERNAL_CONTENT_URI
                "audio" -> MediaStore.Audio.Media.EXTERNAL_CONTENT_URI
                else -> MediaStore.Images.Media.EXTERNAL_CONTENT_URI
            }
            queryDataColumn(collection, "${MediaStore.MediaColumns._ID}=?", arrayOf(parts[1]))
                ?.let { return it }
        }
    }

    return queryDataColumn(uri)
}

private fun Context.queryDataColumn(
    uri: Uri,
    selection: String? = null,
    selectionArgs: Array<String>? = null,
): String? = runCatching {
    contentResolver.query(
        uri,
        arrayOf(MediaStore.MediaColumns.DATA),
        selection,
        selectionArgs,
        null,
    )?.use { cursor ->
        if (cursor.moveToFirst()) {
            val index = cursor.getColumnIndex(MediaStore.MediaColumns.DATA)
            if (index >= 0) cursor.getString(index)?.takeIf { it != "null" } else null
        } else {
            null
        }
    }
}.getOrNull()

// ---- Keyboard / settings --------------------------------------------------

fun Context.hideKeyboard() {
    val imm = getSystemService(Context.INPUT_METHOD_SERVICE) as? InputMethodManager ?: return
    val activity = findActivity()
    val tokenView = activity?.currentFocus ?: activity?.window?.decorView
    if (tokenView != null) {
        imm.hideSoftInputFromWindow(tokenView.windowToken, 0)
    }
    activity?.currentFocus?.clearFocus()
}

internal tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

fun Context.openDeviceSettings() {
    val intent = Intent(
        Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
        Uri.fromParts("package", packageName, null),
    )
    try {
        startActivity(intent)
    } catch (error: Exception) {
        showErrorToast(error)
    }
}

// ---- Formatting -----------------------------------------------------------

fun Long.formatSize(): String {
    if (this <= 0L) return "0 B"
    val units = arrayOf("B", "kB", "MB", "GB", "TB", "PB", "EB")
    val digitGroups = (log10(toDouble()) / log10(1000.0)).toInt().coerceIn(0, units.lastIndex)
    val value = this / 1000.0.pow(digitGroups)
    return "${DecimalFormat("#,##0.#").format(value)} ${units[digitGroups]}"
}

private const val DOWNLOADS_AUTHORITY = "com.android.providers.downloads.documents"
private const val EXTERNAL_STORAGE_AUTHORITY = "com.android.externalstorage.documents"
private const val MEDIA_AUTHORITY = "com.android.providers.media.documents"
