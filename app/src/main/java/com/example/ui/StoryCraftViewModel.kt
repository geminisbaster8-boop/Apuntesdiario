package com.example.ui

import android.app.Application
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ai.AiFeedbackResult
import com.example.data.ai.AiFountainResult
import com.example.data.ai.AiRepository
import com.example.data.ai.AiReviewResult
import com.example.data.ai.PlaceholderAiRepository
import com.example.data.ai.StyleSuggestion
import com.example.data.export.DocumentExporter
import com.example.data.export.ExportFormat
import com.example.data.local.DateFormatStyle
import com.example.data.local.FontOption
import com.example.data.local.GuideNote
import com.example.data.local.PaperStyle
import com.example.data.local.PaperTone
import com.example.data.local.ParagraphKind
import com.example.data.local.ProjectStatus
import com.example.data.local.ScrapbookAdornment
import com.example.data.local.ScrapbookImage
import com.example.data.local.StoryDatabase
import com.example.data.local.StoryParagraph
import com.example.data.local.StoryProject
import com.example.data.local.StoryRepository
import com.example.data.local.TextHighlight
import com.example.data.local.HighlighterColor
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.UUID

enum class NotebookScreen {
    COVER,
    INDEX,
    EDITOR,
    SCREENPLAY
}

sealed interface AiTaskState<out T> {
    data object Idle : AiTaskState<Nothing>
    data object Loading : AiTaskState<Nothing>
    data class Ready<T>(val data: T) : AiTaskState<T>
    data class Error(val message: String) : AiTaskState<Nothing>
}

@OptIn(FlowPreview::class)
class StoryCraftViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: StoryRepository by lazy {
        val db = StoryDatabase.getInstance(application)
        StoryRepository(db.storyProjectDao(), application)
    }

    private val aiRepository: AiRepository by lazy {
        PlaceholderAiRepository()
    }

    private val _currentScreen = MutableStateFlow(NotebookScreen.COVER)
    val currentScreen: StateFlow<NotebookScreen> = _currentScreen.asStateFlow()

    val savedStories: StateFlow<List<StoryProject>> = repository.stories
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _activeProject = MutableStateFlow<StoryProject?>(null)
    val activeProject: StateFlow<StoryProject?> = _activeProject.asStateFlow()

    private val _autosaveLabel = MutableStateFlow("Guardado automático")
    val autosaveLabel: StateFlow<String> = _autosaveLabel.asStateFlow()

    private val _reviewState = MutableStateFlow<AiTaskState<AiReviewResult>>(AiTaskState.Idle)
    val reviewState: StateFlow<AiTaskState<AiReviewResult>> = _reviewState.asStateFlow()

    private val _guideFeedbackState = MutableStateFlow<AiTaskState<AiFeedbackResult>>(AiTaskState.Idle)
    val guideFeedbackState: StateFlow<AiTaskState<AiFeedbackResult>> = _guideFeedbackState.asStateFlow()

    private val _fountainState = MutableStateFlow<AiTaskState<AiFountainResult>>(AiTaskState.Idle)
    val fountainState: StateFlow<AiTaskState<AiFountainResult>> = _fountainState.asStateFlow()

    private val pendingSaveFlow = MutableStateFlow<StoryProject?>(null)
    private var projectObserverJob: Job? = null

    init {
        viewModelScope.launch {
            pendingSaveFlow
                .filterNotNull()
                .debounce(450L)
                .collect { project ->
                    if (project.id > 0L) {
                        repository.saveProject(project)
                        _autosaveLabel.value = "Guardado automático"
                    }
                }
        }
    }

    fun openNotebookCover() {
        _currentScreen.value = NotebookScreen.INDEX
    }

    fun closeToCover() {
        flushActiveSave()
        _currentScreen.value = NotebookScreen.COVER
    }

    fun navigateBackToIndex() {
        flushActiveSave()
        _reviewState.value = AiTaskState.Idle
        _guideFeedbackState.value = AiTaskState.Idle
        _currentScreen.value = NotebookScreen.INDEX
    }

    fun navigateBackToEditor() {
        _currentScreen.value = NotebookScreen.EDITOR
    }

    fun createAndOpenNewStory() {
        viewModelScope.launch {
            val created = repository.createNewStory()
            openProject(created)
        }
    }

    fun openQuickNotes() {
        viewModelScope.launch {
            val notes = repository.getOrCreateQuickNotes()
            openProject(notes)
        }
    }

    fun openExistingStory(project: StoryProject) {
        openProject(project)
    }

    fun deleteStory(id: Long) {
        viewModelScope.launch {
            repository.deleteStory(id)
        }
    }

    private fun openProject(project: StoryProject) {
        projectObserverJob?.cancel()
        _activeProject.value = project
        _reviewState.value = AiTaskState.Idle
        _guideFeedbackState.value = AiTaskState.Idle
        _fountainState.value = AiTaskState.Idle
        _autosaveLabel.value = "Guardado automático"
        _currentScreen.value = NotebookScreen.EDITOR
    }

    private fun updateProject(transform: (StoryProject) -> StoryProject) {
        val current = _activeProject.value ?: return
        val next = transform(current).copy(updatedAt = System.currentTimeMillis())
        _activeProject.value = next
        _autosaveLabel.value = "Guardando..."
        pendingSaveFlow.value = next
    }

    private fun flushActiveSave() {
        val current = _activeProject.value ?: return
        if (current.id > 0L) {
            viewModelScope.launch {
                repository.saveProject(current)
                _autosaveLabel.value = "Guardado automático"
            }
        }
    }

    fun updateTitle(newTitle: String) {
        updateProject { project ->
            val newStatus = if (project.status == ProjectStatus.DRAFT && newTitle.isNotBlank()) {
                ProjectStatus.IN_PROGRESS
            } else {
                project.status
            }
            project.copy(title = newTitle, status = newStatus)
        }
    }

    fun updateParagraphText(paragraphId: String, newText: String) {
        updateProject { project ->
            val updatedList = project.paragraphs.map { para ->
                if (para.id == paragraphId) {
                    val clippedHighlights = para.highlights.mapNotNull { hl ->
                        val s = hl.start.coerceIn(0, newText.length)
                        val e = hl.end.coerceIn(s, newText.length)
                        if (e > s) hl.copy(start = s, end = e) else null
                    }
                    para.copy(text = newText, highlights = clippedHighlights)
                } else {
                    para
                }
            }
            val newStatus = if (project.status == ProjectStatus.DRAFT && newText.isNotBlank()) {
                ProjectStatus.IN_PROGRESS
            } else {
                project.status
            }
            project.copy(paragraphs = updatedList, status = newStatus)
        }
    }

    fun addParagraphAfter(
        paragraphId: String? = null,
        kind: ParagraphKind = ParagraphKind.PROSE
    ) {
        updateProject { project ->
            val list = project.paragraphs.toMutableList()
            val newPara = StoryParagraph(
                id = UUID.randomUUID().toString(),
                text = "",
                kindName = kind.name
            )
            val idx = if (paragraphId == null) -1 else list.indexOfFirst { it.id == paragraphId }
            if (idx in list.indices) {
                list.add(idx + 1, newPara)
            } else {
                list.add(newPara)
            }
            project.copy(paragraphs = list)
        }
    }

    fun toggleChecklistItem(paragraphId: String) {
        updateProject { project ->
            project.copy(
                paragraphs = project.paragraphs.map { para ->
                    if (para.id == paragraphId) para.copy(isChecked = !para.isChecked) else para
                }
            )
        }
    }

    fun setParagraphKind(paragraphId: String, kind: ParagraphKind) {
        updateProject { project ->
            project.copy(
                paragraphs = project.paragraphs.map { para ->
                    if (para.id == paragraphId) para.copy(kindName = kind.name) else para
                }
            )
        }
    }

    fun deleteParagraph(paragraphId: String) {
        updateProject { project ->
            if (project.paragraphs.size <= 1) {
                project.copy(paragraphs = listOf(project.paragraphs.first().copy(text = "", highlights = emptyList())))
            } else {
                project.copy(paragraphs = project.paragraphs.filterNot { it.id == paragraphId })
            }
        }
    }

    fun setParagraphFont(paragraphId: String, fontOption: FontOption?) {
        updateProject { project ->
            project.copy(
                paragraphs = project.paragraphs.map { para ->
                    if (para.id == paragraphId) para.copy(fontOverrideName = fontOption?.name) else para
                }
            )
        }
    }

    fun addHighlight(
        paragraphId: String,
        start: Int,
        end: Int,
        color: HighlighterColor
    ) {
        updateProject { project ->
            project.copy(
                paragraphs = project.paragraphs.map { para ->
                    if (para.id == paragraphId && para.text.isNotEmpty()) {
                        val safeStart = start.coerceIn(0, para.text.length)
                        val safeEnd = end.coerceIn(0, para.text.length)
                        val (finalStart, finalEnd) = if (safeEnd > safeStart) {
                            safeStart to safeEnd
                        } else {
                            0 to para.text.length
                        }
                        val filtered = para.highlights.filterNot {
                            it.start < finalEnd && it.end > finalStart
                        }
                        para.copy(
                            highlights = filtered + TextHighlight(
                                start = finalStart,
                                end = finalEnd,
                                colorName = color.name
                            )
                        )
                    } else {
                        para
                    }
                }
            )
        }
    }

    fun clearParagraphHighlights(paragraphId: String) {
        updateProject { project ->
            project.copy(
                paragraphs = project.paragraphs.map { para ->
                    if (para.id == paragraphId) para.copy(highlights = emptyList()) else para
                }
            )
        }
    }

    fun setPaperStyle(style: PaperStyle) {
        updateProject { it.copy(paperStyle = style) }
    }

    fun setPaperTone(tone: PaperTone) {
        updateProject { it.copy(paperTone = tone) }
    }

    fun setGlobalFont(font: FontOption) {
        updateProject { it.copy(globalFont = font) }
    }

    fun setDateFormat(formatStyle: DateFormatStyle) {
        updateProject { project ->
            project.copy(
                dateFormatStyle = formatStyle,
                dateText = formatStyle.format(project.createdAt)
            )
        }
    }

    fun updateDateTextManual(customDateText: String) {
        updateProject { it.copy(dateText = customDateText) }
    }

    fun addScrapbookImageFromUri(uri: Uri) {
        viewModelScope.launch {
            val savedPath = repository.importScrapbookImage(uri) ?: return@launch
            val newImage = ScrapbookImage(
                filePath = savedPath,
                caption = "Recorte",
                widthFraction = 0.72f,
                rotationDegrees = -2.5f,
                adornmentName = ScrapbookAdornment.WASHI_TAPE.name
            )
            updateProject { project ->
                project.copy(scrapbookImages = project.scrapbookImages + newImage)
            }
        }
    }

    fun updateScrapbookImage(updated: ScrapbookImage) {
        updateProject { project ->
            project.copy(
                scrapbookImages = project.scrapbookImages.map {
                    if (it.id == updated.id) updated else it
                }
            )
        }
    }

    fun removeScrapbookImage(imageId: String) {
        updateProject { project ->
            project.copy(
                scrapbookImages = project.scrapbookImages.filterNot { it.id == imageId }
            )
        }
    }

    fun addGuideNote(category: String, title: String, body: String) {
        if (title.isBlank() && body.isBlank()) return
        val note = GuideNote(
            category = category,
            title = title.ifBlank { category },
            body = body
        )
        updateProject { project ->
            project.copy(guideNotes = listOf(note) + project.guideNotes)
        }
    }

    fun removeGuideNote(noteId: String) {
        updateProject { project ->
            project.copy(guideNotes = project.guideNotes.filterNot { it.id == noteId })
        }
    }

    fun runSpellingAndStyleReview(selectedText: String? = null) {
        val project = _activeProject.value ?: return
        val targetText = selectedText?.takeIf { it.isNotBlank() } ?: project.fullProse()
        viewModelScope.launch {
            _reviewState.value = AiTaskState.Loading
            runCatching {
                aiRepository.reviewSpellingAndStyle(targetText)
            }.onSuccess { result ->
                _reviewState.value = AiTaskState.Ready(result)
            }.onFailure { err ->
                _reviewState.value = AiTaskState.Error(
                    err.localizedMessage ?: "No se pudo completar la revisión."
                )
            }
        }
    }

    fun applyLanguageToolSuggestion(suggestion: StyleSuggestion) {
        if (!suggestion.isFromLanguageTool || suggestion.originalFragment.isBlank()) return
        val project = _activeProject.value ?: return
        var applied = false
        val updatedParagraphs = project.paragraphs.map { para ->
            if (!applied && para.text.contains(suggestion.originalFragment)) {
                applied = true
                para.copy(text = para.text.replaceFirst(suggestion.originalFragment, suggestion.suggestion))
            } else {
                para
            }
        }
        if (applied) {
            updateProject { it.copy(paragraphs = updatedParagraphs) }
        }
    }

    fun dismissReview() {
        _reviewState.value = AiTaskState.Idle
    }

    fun requestAttachedGuideFeedback() {
        val project = _activeProject.value ?: return
        viewModelScope.launch {
            _guideFeedbackState.value = AiTaskState.Loading
            runCatching {
                aiRepository.generateAttachedSheetFeedback(project.title, project.fullProse())
            }.onSuccess { feedback ->
                _guideFeedbackState.value = AiTaskState.Ready(feedback)
            }.onFailure { err ->
                _guideFeedbackState.value = AiTaskState.Error(
                    err.localizedMessage ?: "Error al generar notas de la hoja adjunta."
                )
            }
        }
    }

    fun convertToScreenplay() {
        val project = _activeProject.value ?: return
        viewModelScope.launch {
            _fountainState.value = AiTaskState.Loading
            _currentScreen.value = NotebookScreen.SCREENPLAY
            runCatching {
                aiRepository.convertProseToFountain(project.title, project.fullProse())
            }.onSuccess { result ->
                _fountainState.value = AiTaskState.Ready(result)
                updateProject {
                    it.copy(
                        fountainScript = result.fountainScript,
                        status = ProjectStatus.SCREENPLAY
                    )
                }
            }.onFailure { err ->
                _fountainState.value = AiTaskState.Error(
                    err.localizedMessage ?: "Error al convertir a guion Fountain."
                )
            }
        }
    }

    fun updateFountainScriptManual(script: String) {
        updateProject { it.copy(fountainScript = script) }
    }

    suspend fun buildShareIntent(context: Context, format: ExportFormat, isScreenplay: Boolean): Intent? {
        val project = _activeProject.value ?: return null
        return DocumentExporter.createShareIntent(context, project, format, isScreenplay)
    }

    suspend fun exportToUri(context: Context, uri: Uri, format: ExportFormat, isScreenplay: Boolean): Boolean {
        val project = _activeProject.value ?: return false
        return runCatching {
            context.contentResolver.openOutputStream(uri)?.use { out ->
                DocumentExporter.exportToStream(project, format, isScreenplay, out)
            }
            true
        }.getOrDefault(false)
    }
}
