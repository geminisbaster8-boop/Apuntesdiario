package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.AttachFile
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.CheckBox
import androidx.compose.material.icons.rounded.CheckBoxOutlineBlank
import androidx.compose.material.icons.rounded.CheckCircleOutline
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.FormatColorReset
import androidx.compose.material.icons.rounded.IosShare
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.Newspaper
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Spellcheck
import androidx.compose.material.icons.rounded.TextFields
import androidx.compose.material3.FilterChip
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.ai.AiFeedbackResult
import com.example.data.ai.AiReviewResult
import com.example.data.ai.StyleSuggestion
import com.example.data.export.DocumentExporter
import com.example.data.export.ExportFormat
import com.example.data.local.DateFormatStyle
import com.example.data.local.FontOption
import com.example.data.local.HighlighterColor
import com.example.data.local.PaperStyle
import com.example.data.local.PaperTone
import com.example.data.local.ParagraphKind
import com.example.data.local.ScrapbookImage
import com.example.data.local.StoryParagraph
import com.example.data.local.StoryProject
import com.example.data.local.TextHighlight
import com.example.ui.AiTaskState
import com.example.ui.components.AttachedGuideSheet
import com.example.ui.components.DateConfigDialog
import com.example.ui.components.ExportProjectSheet
import com.example.ui.components.PaperAndFontSheet
import com.example.ui.components.ScrapbookCard
import com.example.ui.components.SpellingReviewSheet
import com.example.ui.components.notebookBinderPaper
import com.example.ui.theme.DeskWalnut
import kotlinx.coroutines.launch

@Composable
fun EditorScreen(
    project: StoryProject,
    autosaveLabel: String,
    reviewState: AiTaskState<AiReviewResult>,
    guideFeedbackState: AiTaskState<AiFeedbackResult>,
    onBackToIndex: () -> Unit,
    onUpdateTitle: (String) -> Unit,
    onUpdateParagraphText: (String, String) -> Unit,
    onAddParagraphAfter: (String?, ParagraphKind) -> Unit,
    onToggleChecklist: (String) -> Unit,
    onDeleteParagraph: (String) -> Unit,
    onSetParagraphFont: (String, FontOption?) -> Unit,
    onAddHighlight: (String, Int, Int, HighlighterColor) -> Unit,
    onClearParagraphHighlights: (String) -> Unit,
    onSetPaperStyle: (PaperStyle) -> Unit,
    onSetPaperTone: (PaperTone) -> Unit,
    onSetGlobalFont: (FontOption) -> Unit,
    onSetDateFormat: (DateFormatStyle) -> Unit,
    onUpdateDateManual: (String) -> Unit,
    onAddScrapbookImage: (Uri) -> Unit,
    onUpdateScrapbookImage: (ScrapbookImage) -> Unit,
    onRemoveScrapbookImage: (String) -> Unit,
    onAddGuideNote: (String, String, String) -> Unit,
    onRemoveGuideNote: (String) -> Unit,
    onRequestGuideFeedback: () -> Unit,
    onRunSpellingReview: (String?) -> Unit,
    onApplySuggestion: (StyleSuggestion) -> Unit,
    onDismissReview: () -> Unit,
    onConvertToScreenplay: () -> Unit,
    onBuildShareIntent: suspend (ExportFormat) -> Intent?,
    onExportToUri: suspend (Uri, ExportFormat) -> Boolean
) {
    BackHandler { onBackToIndex() }

    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current
    val coroutineScope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    var showPaperFontSheet by remember { mutableStateOf(false) }
    var showDateDialog by remember { mutableStateOf(false) }
    var showExportSheet by remember { mutableStateOf(false) }
    var showGuideSheet by remember { mutableStateOf(false) }

    var activeParagraphId by remember { mutableStateOf<String?>(null) }
    var activeSelection by remember { mutableStateOf(TextRange.Zero) }
    var showParagraphFontPickerForId by remember { mutableStateOf<String?>(null) }

    var pendingSaveFormat by remember { mutableStateOf<ExportFormat?>(null) }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            onAddScrapbookImage(uri)
        }
    }

    val createDocumentLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("*/*")
    ) { uri ->
        val format = pendingSaveFormat
        if (uri != null && format != null) {
            coroutineScope.launch {
                val ok = onExportToUri(uri, format)
                snackbarHostState.showSnackbar(
                    if (ok) "Archivo guardado (${format.label})" else "No se pudo guardar el archivo"
                )
            }
        }
        pendingSaveFormat = null
    }

    val tone = project.paperTone

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        containerColor = Color(0xFF141514),
        bottomBar = {
            EditorBottomToolDock(
                tone = tone,
                onOpenPaperSettings = { showPaperFontSheet = true },
                onPickScrapbookImage = {
                    photoPickerLauncher.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                    )
                },
                onRunSpellCheck = {
                    val selectedText = activeParagraphId?.let { id ->
                        val para = project.paragraphs.firstOrNull { it.id == id }
                        if (para != null && activeSelection.length > 0) {
                            val s = activeSelection.min.coerceIn(0, para.text.length)
                            val e = activeSelection.max.coerceIn(s, para.text.length)
                            para.text.substring(s, e)
                        } else {
                            null
                        }
                    }
                    onRunSpellingReview(selectedText)
                },
                onConvertScreenplay = onConvertToScreenplay,
                onToggleGuideSheet = { showGuideSheet = !showGuideSheet },
                onOpenExport = { showExportSheet = true }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .statusBarsPadding()
                .imePadding()
        ) {
            // Full-Screen Ring-Binder Paper Canvas
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .notebookBinderPaper(paperStyle = project.paperStyle, tone = tone)
            ) {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(start = 52.dp, end = 16.dp),
                    contentPadding = PaddingValues(top = 12.dp, bottom = 36.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                        // Top Row: Back + Autosave + Editable Creation Date in Upper-Right Corner
                        item {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    IconButton(
                                        onClick = onBackToIndex,
                                        modifier = Modifier.testTag("editor_back_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                            contentDescription = "Volver al índice",
                                            tint = tone.inkColor
                                        )
                                    }
                                    Icon(
                                        imageVector = Icons.Rounded.CheckCircleOutline,
                                        contentDescription = null,
                                        tint = tone.mutedInkColor,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = autosaveLabel,
                                        fontSize = 11.sp,
                                        color = tone.mutedInkColor
                                    )
                                }

                                // Creation Date Badge in Upper-Right Corner
                                Surface(
                                    onClick = { showDateDialog = true },
                                    shape = RoundedCornerShape(8.dp),
                                    color = tone.lineColor.copy(alpha = 0.25f),
                                    border = BorderStroke(1.dp, tone.lineColor.copy(alpha = 0.65f)),
                                    modifier = Modifier.testTag("creation_date_badge")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.CalendarToday,
                                            contentDescription = "Editar fecha",
                                            tint = tone.mutedInkColor,
                                            modifier = Modifier.size(13.dp)
                                        )
                                        Text(
                                            text = project.dateText,
                                            fontFamily = project.globalFont.fontFamily,
                                            fontSize = 12.sp,
                                            color = tone.inkColor,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }

                        // Story Title Field
                        item {
                            BasicTextField(
                                value = project.title,
                                onValueChange = onUpdateTitle,
                                textStyle = TextStyle(
                                    fontFamily = project.globalFont.fontFamily,
                                    fontSize = 26.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = tone.inkColor
                                ),
                                cursorBrush = SolidColor(tone.inkColor),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("story_title_input"),
                                decorationBox = { innerTextField ->
                                    Box {
                                        if (project.title.isEmpty()) {
                                            Text(
                                                text = "Título de tu historia...",
                                                fontFamily = project.globalFont.fontFamily,
                                                fontSize = 26.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = tone.mutedInkColor.copy(alpha = 0.55f)
                                            )
                                        }
                                        innerTextField()
                                    }
                                }
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(1.dp)
                                    .background(tone.lineColor.copy(alpha = 0.7f))
                            )
                        }

                        // Editable Paragraphs with Per-Paragraph Fonts, Warm Highlights & Floating Context Menu
                        items(project.paragraphs, key = { it.id }) { paragraph ->
                            val isFocused = activeParagraphId == paragraph.id
                            val paragraphFont = paragraph.resolvedFont(project.globalFont)

                            ParagraphEditorBlock(
                                paragraph = paragraph,
                                fontOption = paragraphFont,
                                inkColor = tone.inkColor,
                                mutedInkColor = tone.mutedInkColor,
                                surfaceTint = tone.lineColor,
                                isDarkTone = tone.isDark,
                                isFocused = isFocused,
                                showFontPicker = showParagraphFontPickerForId == paragraph.id,
                                canDelete = project.paragraphs.size > 1,
                                onFocus = { activeParagraphId = paragraph.id },
                                onToggleCheck = { onToggleChecklist(paragraph.id) },
                                onTextSelectionChange = { newText, selection ->
                                    if (newText != paragraph.text) {
                                        onUpdateParagraphText(paragraph.id, newText)
                                    }
                                    activeSelection = selection
                                },
                                onCopy = {
                                    val copyStr = if (activeSelection.length > 0) {
                                        val s = activeSelection.min.coerceIn(0, paragraph.text.length)
                                        val e = activeSelection.max.coerceIn(s, paragraph.text.length)
                                        paragraph.text.substring(s, e)
                                    } else {
                                        paragraph.text
                                    }
                                    clipboardManager.setText(AnnotatedString(copyStr))
                                    coroutineScope.launch {
                                        snackbarHostState.showSnackbar("Texto copiado al portapapeles")
                                    }
                                },
                                onToggleFontPicker = {
                                    showParagraphFontPickerForId =
                                        if (showParagraphFontPickerForId == paragraph.id) null else paragraph.id
                                },
                                onSelectParagraphFont = { chosen ->
                                    onSetParagraphFont(paragraph.id, chosen)
                                    showParagraphFontPickerForId = null
                                },
                                onWebSearch = {
                                    val query = if (activeSelection.length > 0) {
                                        val s = activeSelection.min.coerceIn(0, paragraph.text.length)
                                        val e = activeSelection.max.coerceIn(s, paragraph.text.length)
                                        paragraph.text.substring(s, e)
                                    } else {
                                        paragraph.text.take(80)
                                    }.ifBlank { project.title.ifBlank { "escritura creativa" } }
                                    val searchUri = Uri.parse("https://www.google.com/search?q=${Uri.encode(query)}")
                                    runCatching {
                                        context.startActivity(Intent(Intent.ACTION_VIEW, searchUri))
                                    }
                                },
                                onApplyHighlight = { color ->
                                    val s = activeSelection.min
                                    val e = activeSelection.max
                                    onAddHighlight(paragraph.id, s, e, color)
                                },
                                onClearHighlights = { onClearParagraphHighlights(paragraph.id) },
                                onAddParagraphBelow = { onAddParagraphAfter(paragraph.id, ParagraphKind.PROSE) },
                                onDeleteParagraph = { onDeleteParagraph(paragraph.id) }
                            )
                        }

                        // Planner / Scrapbook Quick-Add Bar
                        item {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                QuickAddPill(
                                    icon = Icons.Rounded.Add,
                                    label = "Párrafo",
                                    tone = tone,
                                    onClick = { onAddParagraphAfter(null, ParagraphKind.PROSE) },
                                    testTag = "add_paragraph_button"
                                )
                                QuickAddPill(
                                    icon = Icons.Rounded.CheckBox,
                                    label = "Lista ☑",
                                    tone = tone,
                                    onClick = { onAddParagraphAfter(null, ParagraphKind.CHECKLIST) },
                                    testTag = "add_checklist_button"
                                )
                                QuickAddPill(
                                    icon = Icons.Rounded.Newspaper,
                                    label = "Recorte",
                                    tone = tone,
                                    onClick = { onAddParagraphAfter(null, ParagraphKind.CUTOUT_CARD) },
                                    testTag = "add_cutout_button"
                                )
                                QuickAddPill(
                                    icon = Icons.Rounded.AddPhotoAlternate,
                                    label = "Foto",
                                    tone = tone,
                                    onClick = {
                                        photoPickerLauncher.launch(
                                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                        )
                                    },
                                    testTag = "add_photo_inline_button"
                                )
                            }
                        }

                        // Scrapbook Images Embedded in the Page
                        if (project.scrapbookImages.isNotEmpty()) {
                            item {
                                Text(
                                    text = "Recortes Scrapbook",
                                    fontFamily = project.globalFont.fontFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 15.sp,
                                    color = tone.mutedInkColor
                                )
                            }
                            items(project.scrapbookImages, key = { it.id }) { img ->
                                ScrapbookCard(
                                    image = img,
                                    onUpdate = onUpdateScrapbookImage,
                                    onDelete = { onRemoveScrapbookImage(img.id) }
                                )
                            }
                        }
                    }
                }

            // Clipped Side Guide Sheet Overlay
            AnimatedVisibility(
                visible = showGuideSheet,
                enter = slideInHorizontally(initialOffsetX = { it }),
                exit = slideOutHorizontally(targetOffsetX = { it }),
                modifier = Modifier.align(Alignment.CenterEnd)
            ) {
                AttachedGuideSheet(
                    notes = project.guideNotes,
                    feedbackState = guideFeedbackState,
                    onAddNote = onAddGuideNote,
                    onDeleteNote = onRemoveGuideNote,
                    onRequestAiFeedback = onRequestGuideFeedback,
                    onClose = { showGuideSheet = false }
                )
            }
        }
    }

    if (showPaperFontSheet) {
        PaperAndFontSheet(
            currentPaperStyle = project.paperStyle,
            currentPaperTone = project.paperTone,
            currentGlobalFont = project.globalFont,
            onSelectPaperStyle = onSetPaperStyle,
            onSelectPaperTone = onSetPaperTone,
            onSelectGlobalFont = onSetGlobalFont,
            onDismiss = { showPaperFontSheet = false }
        )
    }

    if (showDateDialog) {
        DateConfigDialog(
            currentDateText = project.dateText,
            currentFormat = project.dateFormatStyle,
            createdAt = project.createdAt,
            onSelectFormat = onSetDateFormat,
            onSaveCustomText = onUpdateDateManual,
            onDismiss = { showDateDialog = false }
        )
    }

    if (reviewState !is AiTaskState.Idle) {
        SpellingReviewSheet(
            reviewState = reviewState,
            onApplySuggestion = { suggestion ->
                onApplySuggestion(suggestion)
                coroutineScope.launch {
                    snackbarHostState.showSnackbar("Corrección aplicada")
                }
            },
            onDismiss = onDismissReview
        )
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
private fun QuickAddPill(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    tone: PaperTone,
    onClick: () -> Unit,
    testTag: String
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(10.dp),
        color = tone.lineColor.copy(alpha = if (tone.isDark) 0.35f else 0.4f),
        border = BorderStroke(1.dp, tone.lineColor.copy(alpha = 0.8f)),
        modifier = Modifier.testTag(testTag)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = tone.inkColor,
                modifier = Modifier.size(15.dp)
            )
            Text(
                text = label,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                color = tone.inkColor
            )
        }
    }
}

@Composable
private fun ParagraphEditorBlock(
    paragraph: StoryParagraph,
    fontOption: FontOption,
    inkColor: Color,
    mutedInkColor: Color,
    surfaceTint: Color,
    isDarkTone: Boolean,
    isFocused: Boolean,
    showFontPicker: Boolean,
    canDelete: Boolean,
    onFocus: () -> Unit,
    onToggleCheck: () -> Unit,
    onTextSelectionChange: (String, TextRange) -> Unit,
    onCopy: () -> Unit,
    onToggleFontPicker: () -> Unit,
    onSelectParagraphFont: (FontOption?) -> Unit,
    onWebSearch: () -> Unit,
    onApplyHighlight: (HighlighterColor) -> Unit,
    onClearHighlights: () -> Unit,
    onAddParagraphBelow: () -> Unit,
    onDeleteParagraph: () -> Unit
) {
    var tfv by remember(paragraph.id) {
        mutableStateOf(TextFieldValue(text = paragraph.text))
    }
    if (tfv.text != paragraph.text) {
        tfv = tfv.copy(text = paragraph.text)
    }

    val visualTransformation = remember(paragraph.highlights) {
        HighlightVisualTransformation(paragraph.highlights)
    }

    val kind = paragraph.resolvedKind()

    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        // Floating Contextual Menu when Focused
        AnimatedVisibility(visible = isFocused) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = Color(0xFF2B211A),
                shadowElevation = 6.dp,
                border = BorderStroke(1.dp, Color(0xFF6B5342))
            ) {
                Column(modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)) {
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        TextButton(onClick = onCopy, modifier = Modifier.testTag("ctx_copy_button")) {
                            Icon(Icons.Rounded.ContentCopy, contentDescription = null, tint = Color(0xFFFAF3E3), modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(stringResource(R.string.action_copy), color = Color(0xFFFAF3E3), fontSize = 12.sp)
                        }
                        TextButton(onClick = onToggleFontPicker, modifier = Modifier.testTag("ctx_font_button")) {
                            Icon(Icons.Rounded.TextFields, contentDescription = null, tint = Color(0xFFFDF0A6), modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(stringResource(R.string.action_paragraph_font), color = Color(0xFFFDF0A6), fontSize = 12.sp)
                        }
                        TextButton(onClick = onWebSearch, modifier = Modifier.testTag("ctx_search_button")) {
                            Icon(Icons.Rounded.Public, contentDescription = null, tint = Color(0xFFCFEAD9), modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(stringResource(R.string.action_web_search), color = Color(0xFFCFEAD9), fontSize = 12.sp)
                        }

                        // Warm Highlighter Color Swatches
                        HighlighterColor.entries.forEach { hlColor ->
                            Box(
                                modifier = Modifier
                                    .padding(horizontal = 3.dp)
                                    .size(24.dp)
                                    .clip(CircleShape)
                                    .background(hlColor.color.copy(alpha = 0.95f))
                                    .border(1.dp, Color.White.copy(alpha = 0.6f), CircleShape)
                                    .clickable { onApplyHighlight(hlColor) }
                                    .testTag("highlight_${hlColor.name}")
                            )
                        }

                        if (paragraph.highlights.isNotEmpty()) {
                            IconButton(onClick = onClearHighlights, modifier = Modifier.size(32.dp)) {
                                Icon(
                                    imageVector = Icons.Rounded.FormatColorReset,
                                    contentDescription = "Quitar resaltado",
                                    tint = Color(0xFFFBD1B7),
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }

                        IconButton(onClick = onAddParagraphBelow, modifier = Modifier.size(32.dp)) {
                            Icon(
                                imageVector = Icons.Rounded.Add,
                                contentDescription = "Insertar párrafo debajo",
                                tint = Color.White,
                                modifier = Modifier.size(17.dp)
                            )
                        }

                        if (canDelete) {
                            IconButton(onClick = onDeleteParagraph, modifier = Modifier.size(32.dp)) {
                                Icon(
                                    imageVector = Icons.Rounded.DeleteOutline,
                                    contentDescription = "Eliminar párrafo",
                                    tint = Color(0xFFF7A98B),
                                    modifier = Modifier.size(17.dp)
                                )
                            }
                        }
                    }

                    AnimatedVisibility(visible = showFontPicker) {
                        Row(
                            modifier = Modifier
                                .horizontalScroll(rememberScrollState())
                                .padding(bottom = 4.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            FilterChip(
                                selected = paragraph.fontOverrideName == null,
                                onClick = { onSelectParagraphFont(null) },
                                label = { Text("Global", fontSize = 11.sp, color = Color.White) }
                            )
                            FontOption.entries.forEach { option ->
                                FilterChip(
                                    selected = paragraph.fontOverrideName == option.name,
                                    onClick = { onSelectParagraphFont(option) },
                                    label = {
                                        Text(
                                            text = option.label,
                                            fontFamily = option.fontFamily,
                                            fontSize = 12.sp,
                                            color = Color.White
                                        )
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }

        val textColor = if (kind == ParagraphKind.CHECKLIST && paragraph.isChecked) {
            mutedInkColor.copy(alpha = 0.7f)
        } else {
            inkColor
        }
        val textDecoration = if (kind == ParagraphKind.CHECKLIST && paragraph.isChecked) {
            TextDecoration.LineThrough
        } else {
            TextDecoration.None
        }

        val editorField: @Composable (Modifier, String, androidx.compose.ui.unit.Dp) -> Unit =
            { fieldMod, placeholder, minH ->
                BasicTextField(
                    value = tfv,
                    onValueChange = { updated ->
                        tfv = updated
                        onTextSelectionChange(updated.text, updated.selection)
                    },
                    visualTransformation = visualTransformation,
                    textStyle = TextStyle(
                        fontFamily = fontOption.fontFamily,
                        fontSize = fontOption.fontSizeSp.sp,
                        lineHeight = fontOption.lineHeightSp.sp,
                        color = textColor,
                        textDecoration = textDecoration
                    ),
                    cursorBrush = SolidColor(inkColor),
                    modifier = fieldMod
                        .onFocusChanged { if (it.isFocused) onFocus() }
                        .testTag("paragraph_input_${paragraph.id}"),
                    decorationBox = { inner ->
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .then(if (minH > 0.dp) Modifier.defaultMinSize(minHeight = minH) else Modifier)
                                .then(
                                    if (isFocused) {
                                        Modifier
                                            .background(surfaceTint.copy(alpha = 0.14f), RoundedCornerShape(6.dp))
                                            .padding(horizontal = 6.dp, vertical = 4.dp)
                                    } else {
                                        Modifier
                                    }
                                )
                        ) {
                            if (paragraph.text.isEmpty()) {
                                Text(
                                    text = placeholder,
                                    fontFamily = fontOption.fontFamily,
                                    fontSize = fontOption.fontSizeSp.sp,
                                    lineHeight = fontOption.lineHeightSp.sp,
                                    color = mutedInkColor.copy(alpha = 0.5f)
                                )
                            }
                            inner()
                        }
                    }
                )
            }

        when (kind) {
            ParagraphKind.PROSE -> {
                editorField(
                    Modifier.fillMaxWidth().padding(vertical = 4.dp),
                    "Escribe aquí tu historia...",
                    84.dp
                )
            }

            ParagraphKind.CHECKLIST -> {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.Top
                ) {
                    IconButton(
                        onClick = onToggleCheck,
                        modifier = Modifier
                            .size(36.dp)
                            .testTag("checklist_toggle_${paragraph.id}")
                    ) {
                        Icon(
                            imageVector = if (paragraph.isChecked) {
                                Icons.Rounded.CheckBox
                            } else {
                                Icons.Rounded.CheckBoxOutlineBlank
                            },
                            contentDescription = "Marcar tarea",
                            tint = inkColor
                        )
                    }
                    editorField(
                        Modifier.weight(1f).padding(top = 4.dp),
                        "Nota o tarea en la lista...",
                        32.dp
                    )
                }
            }

            ParagraphKind.CUTOUT_CARD -> {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .graphicsLayer { rotationZ = -0.6f },
                    shape = RoundedCornerShape(4.dp),
                    color = if (isDarkTone) Color(0xFF20242A) else Color(0xFFEFE3CB),
                    shadowElevation = 4.dp,
                    border = BorderStroke(1.5.dp, if (isDarkTone) Color(0xFF454C56) else Color(0xFF8C775C))
                ) {
                    Box(modifier = Modifier.padding(4.dp)) {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(2.dp),
                            color = Color.Transparent,
                            border = BorderStroke(0.8.dp, if (isDarkTone) Color(0xFF5A626E) else Color(0xFFB5A184))
                        ) {
                            editorField(
                                Modifier.fillMaxWidth().padding(10.dp),
                                "Recorte vintage, cita o ficha...",
                                42.dp
                            )
                        }
                    }
                }
            }
        }
    }
}

private class HighlightVisualTransformation(
    private val highlights: List<TextHighlight>
) : VisualTransformation {
    override fun filter(text: AnnotatedString): TransformedText {
        val annotated = buildAnnotatedString {
            append(text.text)
            highlights.forEach { hl ->
                val start = hl.start.coerceIn(0, text.text.length)
                val end = hl.end.coerceIn(start, text.text.length)
                if (end > start) {
                    addStyle(
                        style = SpanStyle(background = hl.colorEnum().color),
                        start = start,
                        end = end
                    )
                }
            }
        }
        return TransformedText(annotated, OffsetMapping.Identity)
    }
}

@Composable
private fun EditorBottomToolDock(
    tone: PaperTone,
    onOpenPaperSettings: () -> Unit,
    onPickScrapbookImage: () -> Unit,
    onRunSpellCheck: () -> Unit,
    onConvertScreenplay: () -> Unit,
    onToggleGuideSheet: () -> Unit,
    onOpenExport: () -> Unit
) {
    Surface(
        color = if (tone.isDark) Color(0xFF1A1D22) else Color(0xFF3A2110),
        shadowElevation = 12.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 10.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            DockActionButton(
                icon = Icons.Rounded.Palette,
                label = "Papel",
                onClick = onOpenPaperSettings,
                testTag = "dock_paper_settings"
            )
            DockActionButton(
                icon = Icons.Rounded.AddPhotoAlternate,
                label = "Scrapbook",
                onClick = onPickScrapbookImage,
                testTag = "dock_add_scrapbook"
            )
            DockActionButton(
                icon = Icons.Rounded.Spellcheck,
                label = "Ortografía",
                onClick = onRunSpellCheck,
                testTag = "dock_spell_check"
            )
            DockActionButton(
                icon = Icons.Rounded.Movie,
                label = "A Guion",
                onClick = onConvertScreenplay,
                testTag = "dock_to_screenplay"
            )
            DockActionButton(
                icon = Icons.Rounded.AttachFile,
                label = "Hoja Guía",
                onClick = onToggleGuideSheet,
                testTag = "dock_guide_sheet"
            )
            DockActionButton(
                icon = Icons.Rounded.IosShare,
                label = "Exportar",
                onClick = onOpenExport,
                testTag = "dock_export"
            )
        }
    }
}

@Composable
private fun DockActionButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    onClick: () -> Unit,
    testTag: String
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = Color.White.copy(alpha = 0.1f),
        modifier = Modifier.testTag(testTag)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = Color(0xFFFAF3E3),
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = label,
                fontSize = 11.sp,
                color = Color(0xFFFAF3E3)
            )
        }
    }
}
