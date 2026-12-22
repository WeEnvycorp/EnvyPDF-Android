package com.envycorp.envypdf.viewmodels

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import com.envycorp.envypdf.extensions.getFilenameFromUri
import com.envycorp.envypdf.R
import com.envycorp.envypdf.data.DocumentTooLargeException
import com.envycorp.envypdf.data.StructuredDocumentContent
import com.envycorp.envypdf.data.StructuredDocumentLoader
import com.envycorp.envypdf.models.DocumentKind
import java.io.IOException

internal class StructuredDocumentViewModel(
    application: Application,
) : AndroidViewModel(application) {
    private val loader = StructuredDocumentLoader(application.contentResolver)
    private val _uiState = MutableStateFlow(StructuredDocumentUiState())
    val uiState: StateFlow<StructuredDocumentUiState> = _uiState

    private var loadedUri: Uri? = null
    private val app: Application get() = getApplication()

    fun load(uri: Uri, kind: DocumentKind, force: Boolean = false) {
        if (!force && uri == loadedUri) {
            return
        }

        loadedUri = uri
        val title = app.getFilenameFromUri(uri)
        _uiState.value = StructuredDocumentUiState(
            title = title,
            isLoading = true,
        )

        viewModelScope.launch(Dispatchers.IO) {
            try {
                val result = loader.load(uri, kind, title)
                _uiState.update {
                    it.copy(
                        content = result.content,
                        canEdit = kind == DocumentKind.CSV && result.canEditText,
                        isLoading = false,
                        error = null,
                    )
                }
            } catch (error: OutOfMemoryError) {
                android.util.Log.e("EnvyPDF", "DOCX load out of memory", error)
                showOpenError(app.getString(R.string.document_too_large_to_view))
            } catch (error: DocumentTooLargeException) {
                android.util.Log.e("EnvyPDF", "DOCX load too large", error)
                showOpenError(app.getString(R.string.document_too_large_to_view))
            } catch (error: IOException) {
                android.util.Log.e("EnvyPDF", "DOCX load IO error", error)
                showOpenError()
            } catch (error: SecurityException) {
                android.util.Log.e("EnvyPDF", "DOCX load security error", error)
                showOpenError(app.getString(R.string.document_no_longer_available))
            } catch (error: RuntimeException) {
                android.util.Log.e("EnvyPDF", "DOCX load runtime error", error)
                showOpenError()
            }
        }
    }

    private fun showOpenError(message: String = app.getString(R.string.could_not_open_document)) {
        _uiState.update {
            it.copy(
                isLoading = false,
                error = message,
            )
        }
    }
}

internal data class StructuredDocumentUiState(
    val title: String = "",
    val content: StructuredDocumentContent? = null,
    val canEdit: Boolean = false,
    val isLoading: Boolean = false,
    val error: String? = null,
)
