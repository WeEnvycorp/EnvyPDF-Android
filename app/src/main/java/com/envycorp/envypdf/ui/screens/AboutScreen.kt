package com.envycorp.envypdf.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.envycorp.envypdf.R
import org.fossify.commons.compose.theme.SimpleTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun AboutScreen(
    versionName: String,
    onBack: () -> Unit,
    onOpenWebsite: () -> Unit,
) {
    var showGplLicense by remember { mutableStateOf(false) }
    var showComponents by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val gplText = remember {
        context.resources.openRawResource(R.raw.gpl_license)
            .bufferedReader()
            .use { it.readText() }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("About EnvyPDF") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp),
        ) {
            // Hero card: Envy gradient with logo + name + version pill + tagline
            Surface(
                shape = RoundedCornerShape(28.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Box(
                    modifier = Modifier.background(
                        Brush.linearGradient(
                            colors = listOf(
                                SimpleTheme.colorScheme.primary,
                                SimpleTheme.colorScheme.tertiary,
                            ),
                        ),
                    ),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 24.dp, vertical = 28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Image(
                            painter = painterResource(R.drawable.envy_logo),
                            contentDescription = "EnvyPDF logo",
                            modifier = Modifier.size(96.dp),
                        )
                        Text(
                            text = "EnvyPDF",
                            modifier = Modifier.padding(top = 16.dp),
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                        )
                        Text(
                            text = "by Envy Corp",
                            modifier = Modifier.padding(top = 2.dp),
                            style = MaterialTheme.typography.titleSmall,
                            color = Color.White.copy(alpha = 0.85f),
                        )
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = Color.White.copy(alpha = 0.18f),
                            contentColor = Color.White,
                            modifier = Modifier.padding(top = 14.dp),
                        ) {
                            Text(
                                text = "Version $versionName",
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold,
                                color = Color.White,
                            )
                        }
                        Text(
                            text = "A calmer way to read PDFs.",
                            modifier = Modifier.padding(top = 14.dp),
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White.copy(alpha = 0.92f),
                            textAlign = TextAlign.Center,
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            EnvySettingsSection(title = "Envy Corp") {
                EnvySettingsRow(
                    icon = Icons.Filled.Favorite,
                    iconTint = Color(0xFFE91E63),
                    title = "Made with love in Gangarampur",
                    subtitle = "Designed by P SARKAR",
                ) {}
            }

            EnvySettingsSection(title = "Visit") {
                EnvySettingsRow(
                    icon = Icons.AutoMirrored.Rounded.OpenInNew,
                    iconTint = SimpleTheme.colorScheme.primary,
                    title = "envypdf.pages.dev",
                    subtitle = "Our official website",
                    onClick = onOpenWebsite,
                ) {
                    EnvyChevron()
                }
            }

            EnvySettingsSection(title = "Open source licenses") {
                EnvySettingsRow(
                    icon = Icons.Filled.Description,
                    iconTint = SimpleTheme.colorScheme.primary,
                    title = "GNU GPL v3.0 — full text",
                    subtitle = "The license EnvyPDF lives under",
                    onClick = { showGplLicense = true },
                ) {
                    EnvyChevron()
                }
                EnvyRowDivider()
                EnvySettingsRow(
                    icon = Icons.Filled.Code,
                    iconTint = Color(0xFF00897B),
                    title = "Third-party components",
                    subtitle = "Libraries that power EnvyPDF",
                    onClick = { showComponents = true },
                ) {
                    EnvyChevron()
                }
            }

            Text(
                text = "EnvyPDF for Android is based on Fossify Documents by Naveen Singh and the Fossify contributors, used under GPL-3.0-only. Original source: github.com/FossifyOrg/Documents",
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 20.dp),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )

            Text(
                text = "© 2026 Envy Corp. All rights reserved.",
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp, bottom = 24.dp),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
        }
    }

    if (showGplLicense) {
        AlertDialog(
            onDismissRequest = { showGplLicense = false },
            title = { Text("GNU GPL v3.0") },
            text = {
                Text(
                    text = gplText,
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.verticalScroll(rememberScrollState())
                )
            },
            confirmButton = {
                TextButton(onClick = { showGplLicense = false }) { Text("Close") }
            }
        )
    }

    if (showComponents) {
        AlertDialog(
            onDismissRequest = { showComponents = false },
            title = { Text("Third-party components") },
            text = {
                Text(
                    text = COMPONENT_LICENSES,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.verticalScroll(rememberScrollState())
                )
            },
            confirmButton = {
                TextButton(onClick = { showComponents = false }) { Text("Close") }
            }
        )
    }
}

private const val COMPONENT_LICENSES = """EnvyPDF for Android uses these open-source components, each under its own license:

• Fossify Documents (base app) — GPL-3.0-only
  by Naveen Singh and the Fossify contributors

• Fossify Commons (shared library) — GPL-3.0-only

• AndroidPdfViewer / PdfiumAndroid — Apache-2.0 / BSD-style native Pdfium

• Mammoth (DOCX reading) — MIT

• Jsoup (HTML parsing) — MIT

• Commons CSV — Apache-2.0

• CommonMark (Markdown) — BSD-2-Clause

• Jetpack Compose, AndroidX — Apache-2.0

Full license texts are available from the respective projects. This app as a whole is distributed under the GNU General Public License v3.0 — see the full text above."""
