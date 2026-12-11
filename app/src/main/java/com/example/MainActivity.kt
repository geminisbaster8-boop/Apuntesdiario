package com.example

import android.graphics.Color as AndroidColor
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.NotebookScreen
import com.example.ui.StoryCraftViewModel
import com.example.ui.screens.CoverScreen
import com.example.ui.screens.EditorScreen
import com.example.ui.screens.IndexScreen
import com.example.ui.screens.ScreenplayScreen
import com.example.ui.theme.StoryCraftTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(AndroidColor.rgb(20, 21, 20))
        )
        setContent {
            val viewModel: StoryCraftViewModel = viewModel()
            val currentScreen by viewModel.currentScreen.collectAsStateWithLifecycle()
            val savedStories by viewModel.savedStories.collectAsStateWithLifecycle()
            val activeProject by viewModel.activeProject.collectAsStateWithLifecycle()
            val autosaveLabel by viewModel.autosaveLabel.collectAsStateWithLifecycle()
            val reviewState by viewModel.reviewState.collectAsStateWithLifecycle()
            val guideFeedbackState by viewModel.guideFeedbackState.collectAsStateWithLifecycle()
            val fountainState by viewModel.fountainState.collectAsStateWithLifecycle()

            val isDarkPaper = activeProject?.paperTone?.isDark == true &&
                currentScreen == NotebookScreen.EDITOR

            StoryCraftTheme(darkTheme = isDarkPaper) {
                AnimatedContent(
                    targetState = currentScreen,
                    transitionSpec = {
                        (slideInHorizontally(
                            animationSpec = tween(320),
                            initialOffsetX = { fullWidth -> fullWidth / 3 }
                        ) + fadeIn(animationSpec = tween(260))) togetherWith
                            (slideOutHorizontally(
                                animationSpec = tween(260),
                                targetOffsetX = { fullWidth -> -fullWidth / 4 }
                            ) + fadeOut(animationSpec = tween(220)))
                    },
                    label = "notebook_page_transition"
                ) { screen ->
                    when (screen) {
                        NotebookScreen.COVER -> {
                            CoverScreen(
                                onOpenNotebook = { viewModel.openNotebookCover() }
                            )
                        }

                        NotebookScreen.INDEX -> {
                            IndexScreen(
                                stories = savedStories,
                                onCloseToCover = { viewModel.closeToCover() },
                                onCreateNewStory = { viewModel.createAndOpenNewStory() },
                                onOpenQuickNotes = { viewModel.openQuickNotes() },
                                onOpenStory = { viewModel.openExistingStory(it) },
                                onDeleteStory = { viewModel.deleteStory(it) }
                            )
                        }

                        NotebookScreen.EDITOR -> {
                            val project = activeProject
                            if (project != null) {
                                EditorScreen(
                                    project = project,
                                    autosaveLabel = autosaveLabel,
                                    reviewState = reviewState,
                                    guideFeedbackState = guideFeedbackState,
                                    onBackToIndex = { viewModel.navigateBackToIndex() },
                                    onUpdateTitle = viewModel::updateTitle,
                                    onUpdateParagraphText = viewModel::updateParagraphText,
                                    onAddParagraphAfter = viewModel::addParagraphAfter,
                                    onToggleChecklist = viewModel::toggleChecklistItem,
                                    onDeleteParagraph = viewModel::deleteParagraph,
                                    onSetParagraphFont = viewModel::setParagraphFont,
                                    onAddHighlight = viewModel::addHighlight,
                                    onClearParagraphHighlights = viewModel::clearParagraphHighlights,
                                    onSetPaperStyle = viewModel::setPaperStyle,
                                    onSetPaperTone = viewModel::setPaperTone,
                                    onSetGlobalFont = viewModel::setGlobalFont,
                                    onSetDateFormat = viewModel::setDateFormat,
                                    onUpdateDateManual = viewModel::updateDateTextManual,
                                    onAddScrapbookImage = viewModel::addScrapbookImageFromUri,
                                    onUpdateScrapbookImage = viewModel::updateScrapbookImage,
                                    onRemoveScrapbookImage = viewModel::removeScrapbookImage,
                                    onAddGuideNote = viewModel::addGuideNote,
                                    onRemoveGuideNote = viewModel::removeGuideNote,
                                    onRequestGuideFeedback = viewModel::requestAttachedGuideFeedback,
                                    onRunSpellingReview = viewModel::runSpellingAndStyleReview,
                                    onApplySuggestion = viewModel::applyLanguageToolSuggestion,
                                    onDismissReview = viewModel::dismissReview,
                                    onConvertToScreenplay = viewModel::convertToScreenplay,
                                    onBuildShareIntent = { format ->
                                        viewModel.buildShareIntent(this@MainActivity, format, isScreenplay = false)
                                    },
                                    onExportToUri = { uri, format ->
                                        viewModel.exportToUri(this@MainActivity, uri, format, isScreenplay = false)
                                    }
                                )
                            }
                        }

                        NotebookScreen.SCREENPLAY -> {
                            val project = activeProject
                            if (project != null) {
                                ScreenplayScreen(
                                    project = project,
                                    fountainState = fountainState,
                                    onBackToProse = { viewModel.navigateBackToEditor() },
                                    onUpdateFountainScript = viewModel::updateFountainScriptManual,
                                    onBuildShareIntent = { format ->
                                        viewModel.buildShareIntent(this@MainActivity, format, isScreenplay = true)
                                    },
                                    onExportToUri = { uri, format ->
                                        viewModel.exportToUri(this@MainActivity, uri, format, isScreenplay = true)
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
