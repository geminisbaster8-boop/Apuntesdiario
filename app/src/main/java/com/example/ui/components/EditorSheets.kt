package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Spellcheck
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ai.AiReviewResult
import com.example.data.ai.StyleSuggestion
import com.example.data.export.ExportFormat
import com.example.data.local.DateFormatStyle
import com.example.data.local.FontOption
import com.example.data.local.PaperStyle
import com.example.data.local.PaperTone
import com.example.ui.AiTaskState

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun PaperAndFontSheet(
    currentPaperStyle: PaperStyle,
    currentPaperTone: PaperTone,
    currentGlobalFont: FontOption,
    onSelectPaperStyle: (PaperStyle) -> Unit,
    onSelectPaperTone: (PaperTone) -> Unit,
    onSelectGlobalFont: (FontOption) -> Unit,
    onDismiss: () -> Unit
) {
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = "Personalizar Papel y Tipografía",
                style = MaterialTheme.typography.headlineMedium,
                fontSize = 22.sp
            )

            Text("Formato de Hoja", style = MaterialTheme.typography.titleMedium)
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                PaperStyle.entries.forEach { style ->
                    FilterChip(
                        selected = currentPaperStyle == style,
                        onClick = { onSelectPaperStyle(style) },
                        label = { Text(style.label) },
                        modifier = Modifier.testTag("paper_style_${style.name}")
                    )
                }
            }

            Text("Paleta de Confort Visual", style = MaterialTheme.typography.titleMedium)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                PaperTone.entries.forEach { tone ->
                    Surface(
                        onClick = { onSelectPaperTone(tone) },
                        shape = RoundedCornerShape(12.dp),
                        color = tone.backgroundColor,
                        border = BorderStroke(
                            width = if (currentPaperTone == tone) 2.5.dp else 1.dp,
                            color = if (currentPaperTone == tone) MaterialTheme.colorScheme.primary else tone.lineColor
                        ),
                        modifier = Modifier.testTag("paper_tone_${tone.name}")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(14.dp)
                                    .clip(CircleShape)
                                    .background(tone.inkColor)
                                    .border(1.dp, tone.lineColor, CircleShape)
                            )
                            Text(
                                text = tone.label,
                                color = tone.inkColor,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
            }

            Text("Tipografía Global", style = MaterialTheme.typography.titleMedium)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FontOption.entries.forEach { font ->
                    FilterChip(
                        selected = currentGlobalFont == font,
                        onClick = { onSelectGlobalFont(font) },
                        label = {
                            Text(
                                text = "${font.label} (${font.category})",
                                fontFamily = font.fontFamily,
                                fontSize = 14.sp
                            )
                        },
                        modifier = Modifier.testTag("global_font_${font.name}")
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
fun DateConfigDialog(
    currentDateText: String,
    currentFormat: DateFormatStyle,
    createdAt: Long,
    onSelectFormat: (DateFormatStyle) -> Unit,
    onSaveCustomText: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var draftText by remember(currentDateText) { mutableStateOf(currentDateText) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Fecha de Creación") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Elige un formato predefinido o edita la fecha manualmente:")
                DateFormatStyle.entries.forEach { style ->
                    val preview = style.format(createdAt)
                    Surface(
                        onClick = {
                            onSelectFormat(style)
                            draftText = preview
                        },
                        shape = RoundedCornerShape(10.dp),
                        color = if (currentFormat == style) {
                            MaterialTheme.colorScheme.primaryContainer
                        } else {
                            MaterialTheme.colorScheme.surfaceVariant
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(style.label, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                                Text(preview, fontSize = 12.sp)
                            }
                            if (currentFormat == style) {
                                Icon(Icons.Rounded.Check, contentDescription = null)
                            }
                        }
                    }
                }
                OutlinedTextField(
                    value = draftText,
                    onValueChange = { draftText = it },
                    label = { Text("Texto personalizado") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSaveCustomText(draftText)
                    onDismiss()
                }
            ) {
                Text("Guardar")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cerrar")
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SpellingReviewSheet(
    reviewState: AiTaskState<AiReviewResult>,
    onApplySuggestion: (StyleSuggestion) -> Unit,
    onDismiss: () -> Unit
) {
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Rounded.Spellcheck, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Text(
                    text = "Asistente de Ortografía y Estilo",
                    style = MaterialTheme.typography.headlineMedium,
                    fontSize = 21.sp
                )
            }

            when (reviewState) {
                AiTaskState.Idle -> Unit
                AiTaskState.Loading -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }
                is AiTaskState.Error -> {
                    Text(reviewState.message, color = MaterialTheme.colorScheme.tertiary)
                }
                is AiTaskState.Ready -> {
                    val result = reviewState.data
                    if (result.requiresFirebaseNotice) {
                        FirebaseAiNoticeBanner()
                    }
                    Text(
                        text = result.editorialSummary,
                        style = MaterialTheme.typography.bodyMedium
                    )
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(260.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(result.suggestions) { item ->
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    if (item.originalFragment.isNotBlank()) {
                                        Text(
                                            text = "Original: \"${item.originalFragment}\"",
                                            fontSize = 12.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Text(
                                        text = "Sugerencia: ${item.suggestion}",
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 14.sp
                                    )
                                    Text(
                                        text = item.explanation,
                                        fontSize = 12.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    if (item.isFromLanguageTool && item.suggestion != item.originalFragment) {
                                        TextButton(
                                            onClick = { onApplySuggestion(item) },
                                            modifier = Modifier.align(Alignment.End)
                                        ) {
                                            Text("Aplicar corrección")
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExportProjectSheet(
    onShareFormat: (ExportFormat) -> Unit,
    onSaveFormat: (ExportFormat) -> Unit,
    onDismiss: () -> Unit
) {
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "Exportar Proyecto",
                style = MaterialTheme.typography.headlineMedium,
                fontSize = 22.sp
            )
            ExportFormat.entries.forEach { format ->
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Description,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(format.label, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
                            Text(
                                text = format.subtitle,
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        OutlinedButton(
                            onClick = { onSaveFormat(format) },
                            modifier = Modifier.testTag("save_export_${format.name}")
                        ) {
                            Icon(Icons.Rounded.Download, contentDescription = "Guardar", modifier = Modifier.size(16.dp))
                        }
                        Spacer(modifier = Modifier.width(6.dp))
                        Button(
                            onClick = { onShareFormat(format) },
                            modifier = Modifier.testTag("share_export_${format.name}")
                        ) {
                            Icon(Icons.Rounded.Share, contentDescription = "Compartir", modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}
