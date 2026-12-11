package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.ai.AiFeedbackResult
import com.example.data.local.GuideNote
import com.example.ui.AiTaskState
import com.example.ui.theme.CaveatFontFamily
import com.example.ui.theme.ClipSilver
import com.example.ui.theme.ClipSilverDark
import com.example.ui.theme.LeatherDark
import com.example.ui.theme.PaperCreamLine
import com.example.ui.theme.PostItButter
import com.example.ui.theme.PostItInk
import com.example.ui.theme.PostItLavender
import com.example.ui.theme.PostItMint

@Composable
fun AttachedGuideSheet(
    notes: List<GuideNote>,
    feedbackState: AiTaskState<AiFeedbackResult>,
    onAddNote: (category: String, title: String, body: String) -> Unit,
    onDeleteNote: (String) -> Unit,
    onRequestAiFeedback: () -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    var newCategory by remember { mutableStateOf("Personaje") }
    var newTitle by remember { mutableStateOf("") }
    var newBody by remember { mutableStateOf("") }

    Box(
        modifier = modifier
            .fillMaxHeight()
            .width(320.dp)
            .padding(top = 18.dp, bottom = 12.dp, end = 6.dp)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxHeight()
                .fillMaxWidth()
                .padding(top = 14.dp)
                .shadow(16.dp, RoundedCornerShape(topStart = 14.dp, bottomStart = 14.dp)),
            color = Color(0xFFFDF8EA),
            shape = RoundedCornerShape(topStart = 14.dp, bottomStart = 14.dp),
            border = BorderStroke(1.dp, PaperCreamLine)
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Hoja Adjunta",
                        fontFamily = CaveatFontFamily,
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Bold,
                        color = PostItInk
                    )
                    IconButton(onClick = onClose, modifier = Modifier.testTag("close_guide_sheet")) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Cerrar hoja adjunta",
                            tint = PostItInk
                        )
                    }
                }

                TabRow(
                    selectedTabIndex = selectedTab,
                    containerColor = Color.Transparent,
                    contentColor = LeatherDark
                ) {
                    Tab(
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 },
                        text = { Text("Fichas (${notes.size})") }
                    )
                    Tab(
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        text = { Text("Guía IA") }
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                if (selectedTab == 0) {
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        item {
                            Surface(
                                color = PostItButter.copy(alpha = 0.65f),
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, PaperCreamLine)
                            ) {
                                Column(
                                    modifier = Modifier.padding(10.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        listOf("Personaje", "Estructura", "Idea").forEach { cat ->
                                            FilterChip(
                                                selected = newCategory == cat,
                                                onClick = { newCategory = cat },
                                                label = { Text(cat, fontSize = 11.sp) }
                                            )
                                        }
                                    }
                                    OutlinedTextField(
                                        value = newTitle,
                                        onValueChange = { newTitle = it },
                                        label = { Text("Título o nombre") },
                                        singleLine = true,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    OutlinedTextField(
                                        value = newBody,
                                        onValueChange = { newBody = it },
                                        label = { Text("Rasgos, arco o nota...") },
                                        minLines = 2,
                                        maxLines = 4,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    Button(
                                        onClick = {
                                            onAddNote(newCategory, newTitle, newBody)
                                            newTitle = ""
                                            newBody = ""
                                        },
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Añadir Ficha")
                                    }
                                }
                            }
                        }

                        items(notes, key = { it.id }) { note ->
                            val chipColor = when (note.category) {
                                "Personaje" -> PostItMint
                                "Estructura" -> PostItLavender
                                else -> PostItButter
                            }
                            Surface(
                                color = Color.White,
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, PaperCreamLine)
                            ) {
                                Column(modifier = Modifier.padding(10.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Surface(color = chipColor, shape = RoundedCornerShape(50)) {
                                            Text(
                                                text = note.category,
                                                fontSize = 11.sp,
                                                color = PostItInk,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                            )
                                        }
                                        IconButton(
                                            onClick = { onDeleteNote(note.id) },
                                            modifier = Modifier.size(28.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.DeleteOutline,
                                                contentDescription = "Borrar ficha",
                                                tint = PostItInk.copy(alpha = 0.6f),
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }
                                    Text(
                                        text = note.title,
                                        fontWeight = FontWeight.Bold,
                                        color = PostItInk,
                                        fontSize = 15.sp
                                    )
                                    if (note.body.isNotBlank()) {
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = note.body,
                                            color = PostItInk.copy(alpha = 0.85f),
                                            fontSize = 13.sp
                                        )
                                    }
                                }
                            }
                        }
                    }
                } else {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = onRequestAiFeedback,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("request_clip_feedback_button")
                        ) {
                            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Analizar Borrador (3 Consejos)")
                        }

                        when (feedbackState) {
                            AiTaskState.Idle -> {
                                Text(
                                    text = "Pulsa el botón para obtener retroalimentación sobre ritmo de escena, coherencia de personajes y un giro sugerido.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = PostItInk.copy(alpha = 0.75f)
                                )
                            }
                            AiTaskState.Loading -> {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(24.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    CircularProgressIndicator()
                                }
                            }
                            is AiTaskState.Error -> {
                                Text(
                                    text = feedbackState.message,
                                    color = MaterialTheme.colorScheme.tertiary
                                )
                            }
                            is AiTaskState.Ready -> {
                                val data = feedbackState.data
                                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    if (data.requiresFirebaseNotice) {
                                        item { FirebaseAiNoticeBanner() }
                                    }
                                    item {
                                        FeedbackPointCard("1. Ritmo de la escena", data.pacingAdvice, PostItButter)
                                    }
                                    item {
                                        FeedbackPointCard("2. Coherencia de personajes", data.characterConsistency, PostItMint)
                                    }
                                    item {
                                        FeedbackPointCard("3. Giro argumental sugerido", data.plotTwistIdea, PostItLavender)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Drawn Metallic Paperclip Clamping the Top Edge
        Canvas(
            modifier = Modifier
                .align(Alignment.TopStart)
                .offset(x = 24.dp, y = 0.dp)
                .size(width = 28.dp, height = 42.dp)
        ) {
            val path = Path().apply {
                moveTo(size.width * 0.25f, size.height)
                lineTo(size.width * 0.25f, size.height * 0.2f)
                cubicTo(
                    size.width * 0.25f, 0f,
                    size.width * 0.85f, 0f,
                    size.width * 0.85f, size.height * 0.22f
                )
                lineTo(size.width * 0.85f, size.height * 0.8f)
                cubicTo(
                    size.width * 0.85f, size.height * 0.98f,
                    size.width * 0.45f, size.height * 0.98f,
                    size.width * 0.45f, size.height * 0.75f
                )
                lineTo(size.width * 0.45f, size.height * 0.3f)
            }
            drawPath(path, ClipSilverDark, style = Stroke(width = 3.5.dp.toPx(), cap = StrokeCap.Round))
            drawPath(path, ClipSilver, style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round))
        }
    }
}

@Composable
fun FirebaseAiNoticeBanner(modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = Color(0xFFFFF3CD),
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.dp, Color(0xFFE6C86E))
    ) {
        Row(
            modifier = Modifier.padding(10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.Top
        ) {
            Icon(
                imageVector = Icons.Rounded.Info,
                contentDescription = null,
                tint = Color(0xFF7A5A00),
                modifier = Modifier.size(18.dp)
            )
            Column {
                Text(
                    text = stringResource(R.string.firebase_ai_notice_title),
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    color = Color(0xFF5A4200)
                )
                Text(
                    text = stringResource(R.string.firebase_ai_notice_body),
                    fontSize = 11.5.sp,
                    lineHeight = 15.sp,
                    color = Color(0xFF5A4200)
                )
            }
        }
    }
}

@Composable
private fun FeedbackPointCard(title: String, body: String, tint: Color) {
    Surface(
        color = tint.copy(alpha = 0.55f),
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.dp, PaperCreamLine)
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Text(
                text = title,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                color = PostItInk
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = body,
                fontSize = 13.sp,
                lineHeight = 18.sp,
                color = PostItInk.copy(alpha = 0.9f)
            )
        }
    }
}
