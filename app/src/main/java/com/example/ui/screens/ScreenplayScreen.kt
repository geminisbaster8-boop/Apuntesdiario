package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.IosShare
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.ai.AiFountainResult
import com.example.data.export.DocumentExporter
import com.example.data.export.ExportFormat
import com.example.data.local.StoryProject
import com.example.ui.AiTaskState
import com.example.ui.components.ExportProjectSheet
import com.example.ui.components.FirebaseAiNoticeBanner
import com.example.ui.theme.CourierPrimeFontFamily
import com.example.ui.theme.DeskWalnut
import kotlinx.coroutines.launch

@Composable
fun ScreenplayScreen(
    project: StoryProject,
    fountainState: AiTaskState<AiFountainResult>,
    onBackToProse: () -> Unit,
    onUpdateFountainScript: (String) -> Unit,
    onBuildShareIntent: suspend (ExportFormat) -> Intent?,
    onExportToUri: suspend (Uri, ExportFormat) -> Boolean
) {
    BackHandler { onBackToProse() }

    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    var isEditingRaw by remember { mutableStateOf(false) }
    var showExportSheet by remember { mutableStateOf(false) }
    var pendingSaveFormat by remember { mutableStateOf<ExportFormat?>(null) }

    val createDocumentLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("*/*")
    ) { uri ->
        val format = pendingSaveFormat
        if (uri != null && format != null) {
            coroutineScope.launch {
                val ok = onExportToUri(uri, format)
                snackbarHostState.showSnackbar(
                    if (ok) "Guion guardado (${format.label})" else "Error al guardar"
                )
            }
        }
        pendingSaveFormat = null
    }

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        containerColor = Color(0xFF141514)
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(Color(0xFF141514))
                .statusBarsPadding()
                .imePadding()
        ) {
            Surface(
                modifier = Modifier.fillMaxSize(),
                color = Color(0xFFFCFBF7)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .navigationBarsPadding()
                ) {
                    // Top Toolbar
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xFFF2EFE7))
                            .padding(horizontal = 8.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = onBackToProse,
                                modifier = Modifier.testTag("screenplay_back_button")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                    contentDescription = stringResource(R.string.back_to_prose),
                                    tint = Color(0xFF1F1D1A)
                                )
                            }
                            Icon(
                                imageVector = Icons.Rounded.Movie,
                                contentDescription = null,
                                tint = Color(0xFF5A351C)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "FOUNTAIN",
                                fontFamily = CourierPrimeFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = Color(0xFF1F1D1A)
                            )
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            TextButton(onClick = { isEditingRaw = !isEditingRaw }) {
                                Icon(
                                    imageVector = if (isEditingRaw) Icons.Rounded.Visibility else Icons.Rounded.Edit,
                                    contentDescription = null,
                                    tint = Color(0xFF3A2110)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = if (isEditingRaw) "Maquetado" else "Editar",
                                    color = Color(0xFF3A2110)
                                )
                            }
                            Button(
                                onClick = { showExportSheet = true },
                                modifier = Modifier.testTag("screenplay_export_button")
                            ) {
                                Icon(Icons.Rounded.IosShare, contentDescription = null)
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Exportar")
                            }
                        }
                    }

                    when (fountainState) {
                        AiTaskState.Loading -> {
                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    CircularProgressIndicator()
                                    Spacer(modifier = Modifier.height(12.dp))
                                    Text(
                                        text = "Adaptando prosa a formato Fountain...",
                                        fontFamily = CourierPrimeFontFamily,
                                        color = Color(0xFF3A2110)
                                    )
                                }
                            }
                        }
                        is AiTaskState.Error -> {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(24.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(fountainState.message, color = MaterialTheme.colorScheme.tertiary)
                            }
                        }
                        else -> {
                            val scriptText = project.fountainScript
                            Column(
                                modifier = Modifier.fillMaxSize()
                            ) {
                                FirebaseAiNoticeBanner(
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                                )

                                if (isEditingRaw) {
                                    BasicTextField(
                                        value = scriptText,
                                        onValueChange = onUpdateFountainScript,
                                        textStyle = TextStyle(
                                            fontFamily = CourierPrimeFontFamily,
                                            fontSize = 13.5.sp,
                                            lineHeight = 20.sp,
                                            color = Color(0xFF1F1D1A)
                                        ),
                                        cursorBrush = SolidColor(Color(0xFF1F1D1A)),
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .padding(horizontal = 24.dp, vertical = 12.dp)
                                    )
                                } else {
                                    val lines = remember(scriptText) { scriptText.lines() }
                                    LazyColumn(
                                        modifier = Modifier.fillMaxSize(),
                                        contentPadding = PaddingValues(horizontal = 26.dp, vertical = 18.dp),
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        items(lines) { rawLine ->
                                            FountainFormattedLine(line = rawLine)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showExportSheet) {
        ExportProjectSheet(
            onShareFormat = { format ->
                showExportSheet = false
                coroutineScope.launch {
                    val shareIntent = onBuildShareIntent(format)
                    if (shareIntent != null) {
                        context.startActivity(Intent.createChooser(shareIntent, "Exportar ${format.label}"))
                    }
                }
            },
            onSaveFormat = { format ->
                showExportSheet = false
                pendingSaveFormat = format
                createDocumentLauncher.launch(DocumentExporter.suggestedFileName(project, format))
            },
            onDismiss = { showExportSheet = false }
        )
    }
}

@Composable
private fun FountainFormattedLine(line: String) {
    val trimmed = line.trim()
    val isSceneHeading = trimmed.startsWith("INT.") ||
        trimmed.startsWith("EXT.") ||
        trimmed.startsWith("INT/EXT.")
    val isTransition = trimmed.startsWith(">") ||
        (trimmed.endsWith(":") && trimmed == trimmed.uppercase() && trimmed.length < 24)
    val isCharacterCue = !isSceneHeading &&
        !isTransition &&
        trimmed.isNotEmpty() &&
        !trimmed.startsWith("Title:") &&
        !trimmed.startsWith("Credit:") &&
        !trimmed.startsWith("Author:") &&
        !trimmed.startsWith("Draft date:") &&
        trimmed == trimmed.uppercase() &&
        trimmed.length <= 32 &&
        trimmed.any { it.isLetter() }
    val isParenthetical = trimmed.startsWith("(") && trimmed.endsWith(")")
    val isMetadata = trimmed.startsWith("Title:") ||
        trimmed.startsWith("Credit:") ||
        trimmed.startsWith("Author:") ||
        trimmed.startsWith("Draft date:")

    when {
        trimmed.isEmpty() -> Spacer(modifier = Modifier.height(8.dp))
        isMetadata -> {
            Text(
                text = trimmed,
                fontFamily = CourierPrimeFontFamily,
                fontSize = 12.sp,
                color = Color(0xFF6B655D)
            )
        }
        isSceneHeading -> {
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = trimmed,
                fontFamily = CourierPrimeFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                color = Color(0xFF111111)
            )
        }
        isTransition -> {
            Text(
                text = trimmed.removePrefix(">").trim(),
                fontFamily = CourierPrimeFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                textAlign = TextAlign.End,
                color = Color(0xFF1F1D1A),
                modifier = Modifier.fillMaxWidth()
            )
        }
        isCharacterCue -> {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = trimmed,
                fontFamily = CourierPrimeFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 13.5.sp,
                textAlign = TextAlign.Center,
                color = Color(0xFF111111),
                modifier = Modifier.fillMaxWidth()
            )
        }
        isParenthetical -> {
            Text(
                text = trimmed,
                fontFamily = CourierPrimeFontFamily,
                fontStyle = FontStyle.Italic,
                fontSize = 12.5.sp,
                textAlign = TextAlign.Center,
                color = Color(0xFF4A453F),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 44.dp)
            )
        }
        else -> {
            Text(
                text = trimmed,
                fontFamily = CourierPrimeFontFamily,
                fontSize = 13.5.sp,
                lineHeight = 20.sp,
                color = Color(0xFF1F1D1A)
            )
        }
    }
}
