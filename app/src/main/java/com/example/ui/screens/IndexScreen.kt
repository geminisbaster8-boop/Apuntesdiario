package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.local.ProjectStatus
import com.example.data.local.StoryProject
import com.example.ui.components.notebookBinderPaper
import com.example.ui.theme.CaveatFontFamily
import com.example.ui.theme.DeskWalnut
import com.example.ui.theme.LeatherDark
import com.example.ui.theme.LeatherWarm
import com.example.ui.theme.LoraFontFamily
import com.example.ui.theme.PaperCreamBg
import com.example.ui.theme.PaperCreamInk
import com.example.ui.theme.PaperCreamLine
import com.example.ui.theme.PaperCreamMargin
import com.example.ui.theme.PostItButter
import com.example.ui.theme.PostItInk
import com.example.ui.theme.PostItMint
import com.example.ui.theme.PostItPeach

@Composable
fun IndexScreen(
    stories: List<StoryProject>,
    onCloseToCover: () -> Unit,
    onCreateNewStory: () -> Unit,
    onOpenQuickNotes: () -> Unit,
    onOpenStory: (StoryProject) -> Unit,
    onDeleteStory: (Long) -> Unit
) {
    BackHandler { onCloseToCover() }

    var pendingDelete by remember { mutableStateOf<StoryProject?>(null) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF141514))
            .statusBarsPadding()
    ) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = PaperCreamBg
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .notebookBinderPaper(
                        paperStyle = com.example.data.local.PaperStyle.RULED,
                        tone = com.example.data.local.PaperTone.CREAM
                    )
            ) {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .navigationBarsPadding()
                        .padding(start = 54.dp, end = 18.dp),
                    contentPadding = PaddingValues(top = 16.dp, bottom = 32.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                        item {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = "PÁGINA 01 • ÍNDICE",
                                        fontSize = 11.sp,
                                        letterSpacing = 1.8.sp,
                                        color = LeatherWarm.copy(alpha = 0.8f),
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Text(
                                        text = stringResource(R.string.index_title),
                                        fontFamily = CaveatFontFamily,
                                        fontSize = 36.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = PaperCreamInk
                                    )
                                }

                                Surface(
                                    onClick = onCloseToCover,
                                    shape = RoundedCornerShape(10.dp),
                                    color = LeatherWarm.copy(alpha = 0.12f),
                                    border = BorderStroke(1.dp, LeatherWarm.copy(alpha = 0.25f)),
                                    modifier = Modifier.testTag("close_cover_button")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Rounded.MenuBook,
                                            contentDescription = "Cerrar libreta",
                                            tint = LeatherDark,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Text(
                                            text = "Portada",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = LeatherDark
                                        )
                                    }
                                }
                            }
                        }

                        // Sticky Note Cards (Post-its)
                        item {
                            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                                StickyNoteActionCard(
                                    title = stringResource(R.string.index_new_project),
                                    subtitle = stringResource(R.string.index_new_project_sub),
                                    noteColor = PostItButter,
                                    rotationDegrees = -1.2f,
                                    icon = {
                                        Icon(
                                            imageVector = Icons.Rounded.PushPin,
                                            contentDescription = null,
                                            tint = Color(0xFFB33A2E),
                                            modifier = Modifier.size(24.dp)
                                        )
                                    },
                                    trailingIcon = Icons.Rounded.Add,
                                    onClick = onCreateNewStory,
                                    testTag = "create_new_project_postit"
                                )

                                StickyNoteActionCard(
                                    title = stringResource(R.string.index_quick_notes),
                                    subtitle = stringResource(R.string.index_quick_notes_sub),
                                    noteColor = PostItMint,
                                    rotationDegrees = 1.0f,
                                    icon = {
                                        Icon(
                                            imageVector = Icons.Rounded.EditNote,
                                            contentDescription = null,
                                            tint = Color(0xFF2B6248),
                                            modifier = Modifier.size(26.dp)
                                        )
                                    },
                                    trailingIcon = null,
                                    onClick = onOpenQuickNotes,
                                    testTag = "open_quick_notes_postit"
                                )
                            }
                        }

                        // Saved Stories Header
                        item {
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.FolderOpen,
                                    contentDescription = null,
                                    tint = LeatherWarm
                                )
                                Text(
                                    text = stringResource(R.string.index_my_stories),
                                    fontFamily = LoraFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 20.sp,
                                    color = PaperCreamInk
                                )
                            }
                        }

                        if (stories.isEmpty()) {
                            item {
                                Surface(
                                    color = PostItPeach.copy(alpha = 0.55f),
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(1.dp, PaperCreamLine)
                                ) {
                                    Text(
                                        text = stringResource(R.string.index_empty_stories),
                                        fontFamily = CaveatFontFamily,
                                        fontSize = 22.sp,
                                        lineHeight = 28.sp,
                                        color = PostItInk,
                                        modifier = Modifier.padding(16.dp)
                                    )
                                }
                            }
                        } else {
                            items(stories, key = { it.id }) { story ->
                                StoryDraftIndexRow(
                                    project = story,
                                    onOpen = { onOpenStory(story) },
                                    onDelete = { pendingDelete = story }
                                )
                            }
                        }
                }
            }
        }
    }

    pendingDelete?.let { target ->
        AlertDialog(
            onDismissRequest = { pendingDelete = null },
            title = { Text("¿Eliminar borrador?") },
            text = {
                Text("Se borrará \"${target.title.ifBlank { "Historia sin título" }}\" de tu libreta local.")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onDeleteStory(target.id)
                        pendingDelete = null
                    }
                ) {
                    Text("Eliminar", color = MaterialTheme.colorScheme.tertiary)
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingDelete = null }) {
                    Text("Cancelar")
                }
            }
        )
    }
}

@Composable
private fun StickyNoteActionCard(
    title: String,
    subtitle: String,
    noteColor: Color,
    rotationDegrees: Float,
    icon: @Composable () -> Unit,
    trailingIcon: androidx.compose.ui.graphics.vector.ImageVector?,
    onClick: () -> Unit,
    testTag: String
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer { rotationZ = rotationDegrees }
            .shadow(6.dp, RoundedCornerShape(4.dp))
            .clickable(onClick = onClick)
            .testTag(testTag),
        color = noteColor,
        shape = RoundedCornerShape(4.dp),
        border = BorderStroke(1.dp, Color.Black.copy(alpha = 0.08f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            icon()
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    fontFamily = CaveatFontFamily,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = PostItInk
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = PostItInk.copy(alpha = 0.78f)
                )
            }
            if (trailingIcon != null) {
                Icon(
                    imageVector = trailingIcon,
                    contentDescription = null,
                    tint = PostItInk
                )
            }
        }
    }
}

@Composable
private fun StoryDraftIndexRow(
    project: StoryProject,
    onOpen: () -> Unit,
    onDelete: () -> Unit
) {
    val statusColor = when (project.status) {
        ProjectStatus.DRAFT -> Color(0xFFEBD9B4)
        ProjectStatus.IN_PROGRESS -> PostItMint
        ProjectStatus.SCREENPLAY -> PostItPeach
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onOpen)
            .testTag("story_draft_${project.id}"),
        color = Color.White.copy(alpha = 0.65f),
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.dp, PaperCreamLine)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = project.title.ifBlank { "Borrador sin título" },
                    fontFamily = LoraFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 17.sp,
                    color = PaperCreamInk,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = project.dateText,
                        style = MaterialTheme.typography.labelMedium,
                        color = PaperCreamInk.copy(alpha = 0.65f)
                    )
                    Text(
                        text = "• ${project.wordCount()} pal.",
                        style = MaterialTheme.typography.labelMedium,
                        color = PaperCreamInk.copy(alpha = 0.65f)
                    )
                    Surface(
                        color = statusColor,
                        shape = RoundedCornerShape(50)
                    ) {
                        Text(
                            text = project.status.label,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            color = PostItInk,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                }
            }
            IconButton(
                onClick = onDelete,
                modifier = Modifier.testTag("delete_story_${project.id}")
            ) {
                Icon(
                    imageVector = Icons.Rounded.DeleteOutline,
                    contentDescription = "Eliminar historia",
                    tint = LeatherWarm.copy(alpha = 0.7f)
                )
            }
        }
    }
}
