package com.envycorp.envypdf.activities

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.net.toUri
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.fossify.commons.activities.BaseComposeActivity
import org.fossify.commons.compose.extensions.appLaunchedCompose
import org.fossify.commons.compose.extensions.enableEdgeToEdgeSimple
import org.fossify.commons.extensions.getFilenameFromUri
import org.fossify.commons.extensions.getMimeTypeFromUri
import org.fossify.commons.extensions.hideKeyboard
import org.fossify.commons.extensions.showErrorToast
import org.fossify.commons.extensions.toast
import org.fossify.commons.helpers.LICENSE_COMMONMARK
import org.fossify.commons.helpers.LICENSE_COMMONS_CSV
import org.fossify.commons.helpers.LICENSE_JSOUP
import org.fossify.commons.helpers.LICENSE_MAMMOTH
import org.fossify.commons.helpers.LICENSE_PDF_VIEWER
import org.fossify.commons.models.FAQItem
import com.envycorp.envypdf.BuildConfig
import com.envycorp.envypdf.R
import com.envycorp.envypdf.extensions.config
import com.envycorp.envypdf.extensions.shareDocuments
import com.envycorp.envypdf.extensions.startAboutActivity
import com.envycorp.envypdf.models.DocumentEntry
import com.envycorp.envypdf.models.DocumentKind
import com.envycorp.envypdf.ui.screens.DocumentsMainActions
import com.envycorp.envypdf.ui.screens.MainScreen
import com.envycorp.envypdf.ui.theme.DocumentsAppThemeSurface
import com.envycorp.envypdf.viewmodels.DocumentsHomeSection
import com.envycorp.envypdf.viewmodels.DocumentsViewModel

class MainActivity : BaseComposeActivity() {
    private var hasResumed = false

    private val viewModel by lazy {
        ViewModelProvider(
            this,
            DocumentsViewModel.factory(application)
        )[DocumentsViewModel::class.java]
    }

    private val openDocumentLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode != RESULT_OK) {
                return@registerForActivityResult
            }

            val data = result.data ?: return@registerForActivityResult
            val uri = data.data ?: return@registerForActivityResult
            viewModel.prepareDocument(uri, data.flags) { canRead ->
                if (canRead) {
                    launchDocument(uri)
                } else {
                    toast(R.string.document_no_longer_available)
                }
            }
        }

    private val openFolderLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode != RESULT_OK) {
                return@registerForActivityResult
            }

            val data = result.data ?: return@registerForActivityResult
            val uri = data.data ?: return@registerForActivityResult
            viewModel.rememberFolder(uri, data.flags)
        }

    private val createTextDocumentLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            handleCreatedDocument(result.resultCode, result.data, DocumentKind.TEXT)
        }

    private val createMarkdownDocumentLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            handleCreatedDocument(result.resultCode, result.data, DocumentKind.MARKDOWN)
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        applyEnvyThemeOnce()
        appLaunchedCompose(appId = BuildConfig.APPLICATION_ID)
        // NOTE: Commons' checkAppIconColor() intentionally not called here —
        // it performs launcher alias switching (many PackageManager IPCs) on
        // every launch. All EnvyPDF icon aliases share the same artwork and
        // the default (Green) alias stays enabled, so switching is unneeded.
        enableEdgeToEdgeSimple()
        setContent {
            DocumentsAppThemeSurface {
                val configuredViewMode by config.documentViewModeFlow
                    .collectAsStateWithLifecycle(config.documentViewMode)
                LaunchedEffect(configuredViewMode) {
                    viewModel.syncViewModeFromConfig()
                }
                val uiState = viewModel.uiState.collectAsStateWithLifecycle().value
                MainScreen(
                    uiState = uiState,
                    actions = documentsMainActions(),
                )
            }
        }
    }

    // EnvyPDF brand: Commons Compose theme reads primary/accent from BaseConfig prefs,
    // not from R.color.default_primary_color alone, so set Envy blue there once.
    // A sentinel pref ensures later user customisation in Settings is never overwritten.
    private fun applyEnvyThemeOnce() {
        val envyConfig = config
        if (!envyConfig.envyThemeApplied) {
            // IMPORTANT: Commons' DynamicTheme only honors exact Material palette
            // colors (lookupswitch on primaryColor); unknown hex falls back to
            // hardcoded md_green_900. So use Commons' own md_blue_800 resource int.
            val envyBlue = androidx.core.content.ContextCompat.getColor(
                this,
                org.fossify.commons.R.color.md_blue_800
            )
            envyConfig.primaryColor = envyBlue
            envyConfig.accentColor = envyBlue
            envyConfig.customPrimaryColor = envyBlue
            envyConfig.customAccentColor = envyBlue
            // Commons defaults to "system theme" (Material You); on Android <12 that
            // falls back to Commons' static green scheme and ignores primary color.
            // Turn it off once so the Custom theme (Envy blue) drives the colors.
            // Users can re-enable system theme in Settings if they wish.
            envyConfig.isSystemThemeEnabled = false
            // Keep launcher icon visible: Commons enables exactly one SplashActivity
            // color alias matching appIconColor; it must be a palette color too.
            envyConfig.appIconColor = envyBlue
            // Pre-mark icon color as already applied so Commons' first-run
            // checkAppIconColor() early-returns (no alias toggling/toasts —
            // EnvyPDF has a single launcher entry by design now).
            envyConfig.lastIconColor = envyBlue
            // EnvyPDF default look: calm LIGHT theme (white background, dark text),
            // like Envy PDF on Windows. Users can still switch to dark in Settings.
            envyConfig.backgroundColor = android.graphics.Color.WHITE
            envyConfig.textColor = android.graphics.Color.parseColor("#FF14181D")
            envyConfig.customBackgroundColor = android.graphics.Color.WHITE
            envyConfig.customTextColor = android.graphics.Color.parseColor("#FF14181D")
            envyConfig.envyThemeApplied = true
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.syncViewModeFromConfig()
        if (hasResumed) {
            viewModel.refreshVisibleFolder()
        } else {
            hasResumed = true
        }
    }

    private fun documentsMainActions() = DocumentsMainActions(
        openDocument = { openDocumentLauncher.launch(DocumentsViewModel.openDocumentIntent) },
        openFolder = { openFolderLauncher.launch(DocumentsViewModel.openFolderIntent) },
        newTextFile = {
            createTextDocumentLauncher.launch(
                DocumentsViewModel.createDocumentIntent(
                    mimeType = "text/plain",
                    title = getString(R.string.untitled_text_file),
                )
            )
        },
        newMarkdownFile = {
            createMarkdownDocumentLauncher.launch(
                DocumentsViewModel.createDocumentIntent(
                    mimeType = "text/markdown",
                    title = getString(R.string.untitled_markdown_file),
                )
            )
        },
        openSettings = ::launchSettings,
        openAbout = ::launchAbout,
        clearRecentDocuments = viewModel::clearRecentDocuments,
        onQueryChange = viewModel.onQueryChange,
        onFilterSelected = viewModel::onFilterSelected,
        onSortSelected = { viewModel.updateDisplayOptions(sort = it) },
        onViewModeSelected = { viewModel.updateDisplayOptions(viewMode = it) },
        onBack = viewModel::navigateBack,
        onShowHome = { viewModel.showSection(DocumentsHomeSection.HOME) },
        onShowRecent = { viewModel.showSection(DocumentsHomeSection.RECENT) },
        onShowFolders = { viewModel.showSection(DocumentsHomeSection.FOLDERS) },
        onShowFavorites = { viewModel.showSection(DocumentsHomeSection.FAVORITES) },
        onBreadcrumbClick = viewModel::navigateToBreadcrumb,
        onRetryFolder = viewModel::refreshVisibleFolder,
        onFolderClick = { viewModel.showSection(DocumentsHomeSection.FOLDER, it) },
        onDocumentClick = { document ->
            viewModel.prepareDocument(document.uri.toUri()) { canRead ->
                if (canRead) {
                    launchDocument(document.uri.toUri(), document.kind)
                } else {
                    toast(R.string.document_no_longer_available)
                }
            }
        },
        onToggleDocumentSelection = viewModel::toggleDocumentSelection,
        onToggleFolderSelection = viewModel::toggleFolderSelection,
        onSelectAll = viewModel::selectAllVisibleItems,
        clearSelection = viewModel::clearSelection,
        onOpenWith = ::openWith,
        onShareDocuments = ::shareDocuments,
        onRemoveSelection = viewModel::removeSelectedItems,
        onToggleSelectedFavorites = viewModel::toggleSelectedFavorites,
    )

    private fun handleCreatedDocument(resultCode: Int, data: Intent?, kind: DocumentKind) {
        val uri = data?.data
        if (resultCode == RESULT_OK && uri != null) {
            viewModel.prepareDocument(uri, data.flags) { canRead ->
                if (canRead) {
                    launchDocument(uri, kind)
                } else {
                    toast(R.string.document_no_longer_available)
                }
            }
        }
    }

    private fun launchDocument(uri: Uri) {
        val kind = DocumentKind.fromName(getFilenameFromUri(uri), getMimeTypeFromUri(uri))
        launchDocument(uri, kind)
    }

    private fun launchDocument(uri: Uri, kind: DocumentKind) {
        hideKeyboard()
        try {
            when (kind) {
                DocumentKind.PDF -> {
                    startActivity(
                        Intent(this, PDFViewerActivity::class.java).apply {
                            data = uri
                        }
                    )
                }

                DocumentKind.TEXT,
                DocumentKind.MARKDOWN -> {
                    startActivity(TextDocumentActivity.newIntent(this, uri, kind))
                }

                DocumentKind.DOCX,
                DocumentKind.CSV,
                DocumentKind.HTML -> {
                    startActivity(StructuredDocumentActivity.newIntent(this, uri, kind))
                }

                DocumentKind.OTHER -> toast(R.string.unsupported_document_type)
            }
        } catch (_: SecurityException) {
            toast(R.string.document_no_longer_available)
        }
    }

    private fun openWith(document: DocumentEntry) {
        hideKeyboard()
        viewModel.validateDocuments(listOf(document)) { readable, unavailableCount ->
            if (unavailableCount > 0 || readable.isEmpty()) {
                toast(R.string.document_no_longer_available)
                return@validateDocuments
            }

            val uri = document.uri.toUri()
            val mimeType = document.mimeType.ifBlank { "*/*" }
            val intent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(uri, mimeType)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }

            launchExternalIntent(
                Intent.createChooser(intent, getString(org.fossify.commons.R.string.open_with)),
            )
        }
    }

    private fun shareDocuments(documents: List<DocumentEntry>) {
        hideKeyboard()
        viewModel.validateDocuments(documents) { readable, unavailableCount ->
            if (unavailableCount > 0) {
                toast(R.string.some_documents_no_longer_available)
            }
            if (readable.isEmpty()) {
                return@validateDocuments
            }

            val uris = readable.map { it.uri.toUri() }
            val mimeType = readable.map { it.mimeType }.filter { it.isNotBlank() }.distinct()
                .singleOrNull() ?: "*/*"
            shareDocuments(uris, mimeType)
        }
    }

    private fun launchSettings() {
        hideKeyboard()
        startActivity(Intent(this, SettingsActivity::class.java))
    }

    private fun launchAbout() {
        val licenses =
            LICENSE_PDF_VIEWER or
                LICENSE_MAMMOTH or
                LICENSE_COMMONMARK or
                LICENSE_JSOUP or
                LICENSE_COMMONS_CSV
        val faqItems = ArrayList<FAQItem>()
        if (resources.getBoolean(org.fossify.commons.R.bool.is_google_play_build)) {
            faqItems.add(
                FAQItem(
                    title = org.fossify.commons.R.string.faq_2_title_commons,
                    text = org.fossify.commons.R.string.faq_2_text_commons
                )
            )
            faqItems.add(
                FAQItem(
                    title = org.fossify.commons.R.string.faq_6_title_commons,
                    text = org.fossify.commons.R.string.faq_6_text_commons
                )
            )
        }

        startAboutActivity(
            appNameId = R.string.app_name,
            licenseMask = licenses,
            versionName = BuildConfig.VERSION_NAME,
            packageName = packageName,
            repositoryName = "EnvyPDF-Android",
            faqItems = faqItems,
            showFAQBeforeMail = false
        )
    }
}

private fun MainActivity.launchExternalIntent(intent: Intent) {
    try {
        startActivity(intent)
    } catch (_: ActivityNotFoundException) {
        toast(org.fossify.commons.R.string.no_app_found)
    } catch (error: SecurityException) {
        showErrorToast(error)
    } catch (error: IllegalArgumentException) {
        showErrorToast(error)
    }
}
