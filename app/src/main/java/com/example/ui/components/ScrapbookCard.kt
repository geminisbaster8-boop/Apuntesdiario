package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.RotateLeft
import androidx.compose.material.icons.automirrored.rounded.RotateRight
import androidx.compose.material.icons.rounded.AttachFile
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.local.ScrapbookAdornment
import com.example.data.local.ScrapbookImage
import com.example.ui.theme.CaveatFontFamily
import com.example.ui.theme.ClipSilver
import com.example.ui.theme.ClipSilverDark
import com.example.ui.theme.PostItInk
import com.example.ui.theme.WashiAmber
import com.example.ui.theme.WashiTeal
import java.io.File

@Composable
fun ScrapbookCard(
    image: ScrapbookImage,
    onUpdate: (ScrapbookImage) -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showControls by remember { mutableStateOf(false) }

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .padding(top = 14.dp, bottom = 6.dp)
                .fillMaxWidth(image.widthFraction.coerceIn(0.4f, 0.95f)),
            contentAlignment = Alignment.TopCenter
        ) {
            // Polaroid Paper Frame
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .graphicsLayer { rotationZ = image.rotationDegrees }
                    .shadow(8.dp, RoundedCornerShape(3.dp))
                    .clickable { showControls = !showControls }
                    .testTag("scrapbook_image_${image.id}"),
                color = Color(0xFFFCF9F2),
                shape = RoundedCornerShape(3.dp),
                border = BorderStroke(1.dp, Color(0xFFDCD3C2))
            ) {
                Column(modifier = Modifier.padding(10.dp)) {
                    AsyncImage(
                        model = File(image.filePath),
                        contentDescription = image.caption.ifBlank { "Imagen de scrapbook" },
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(180.dp)
                            .background(Color(0xFFE7DFD0))
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = image.caption.ifBlank { "Toca para ajustar" },
                            fontFamily = CaveatFontFamily,
                            fontSize = 20.sp,
                            color = PostItInk,
                            modifier = Modifier.weight(1f)
                        )
                        Icon(
                            imageVector = Icons.Rounded.Tune,
                            contentDescription = "Ajustar recorte",
                            tint = PostItInk.copy(alpha = 0.55f),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            // Optional Adornment (Washi Tape or Paperclip)
            when (image.adornmentEnum()) {
                ScrapbookAdornment.WASHI_TAPE -> {
                    Box(
                        modifier = Modifier
                            .offset(y = (-12).dp)
                            .graphicsLayer { rotationZ = -4f + image.rotationDegrees * 0.3f }
                            .width(96.dp)
                            .height(24.dp)
                            .background(WashiTeal, RoundedCornerShape(2.dp))
                    )
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .offset(x = (-10).dp, y = (-8).dp)
                            .graphicsLayer { rotationZ = 24f }
                            .width(44.dp)
                            .height(18.dp)
                            .background(WashiAmber, RoundedCornerShape(2.dp))
                    )
                }
                ScrapbookAdornment.PAPERCLIP -> {
                    Canvas(
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .offset(x = 18.dp, y = (-14).dp)
                            .size(width = 24.dp, height = 46.dp)
                    ) {
                        val path = Path().apply {
                            moveTo(size.width * 0.25f, size.height * 0.9f)
                            lineTo(size.width * 0.25f, size.height * 0.2f)
                            cubicTo(
                                size.width * 0.25f, 0f,
                                size.width * 0.85f, 0f,
                                size.width * 0.85f, size.height * 0.22f
                            )
                            lineTo(size.width * 0.85f, size.height * 0.78f)
                            cubicTo(
                                size.width * 0.85f, size.height * 0.96f,
                                size.width * 0.42f, size.height * 0.96f,
                                size.width * 0.42f, size.height * 0.75f
                            )
                            lineTo(size.width * 0.42f, size.height * 0.28f)
                        }
                        drawPath(
                            path = path,
                            color = ClipSilverDark,
                            style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
                        )
                        drawPath(
                            path = path,
                            color = ClipSilver,
                            style = Stroke(width = 1.8.dp.toPx(), cap = StrokeCap.Round)
                        )
                    }
                }
                ScrapbookAdornment.NONE -> Unit
            }
        }

        // Interactive Transform Controls (Resize, Free Rotation Left/Right, Adornment, Caption)
        AnimatedVisibility(visible = showControls) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 6.dp),
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceVariant,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Inclinación: ${image.rotationDegrees.toInt()}°",
                            style = MaterialTheme.typography.labelMedium
                        )
                        Row {
                            IconButton(
                                onClick = {
                                    onUpdate(
                                        image.copy(
                                            rotationDegrees = (image.rotationDegrees - 5f).coerceIn(-35f, 35f)
                                        )
                                    )
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.RotateLeft,
                                    contentDescription = "Inclinar a la izquierda"
                                )
                            }
                            IconButton(
                                onClick = {
                                    onUpdate(
                                        image.copy(
                                            rotationDegrees = (image.rotationDegrees + 5f).coerceIn(-35f, 35f)
                                        )
                                    )
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.RotateRight,
                                    contentDescription = "Inclinar a la derecha"
                                )
                            }
                            IconButton(onClick = onDelete) {
                                Icon(
                                    imageVector = Icons.Rounded.DeleteOutline,
                                    contentDescription = "Quitar imagen",
                                    tint = MaterialTheme.colorScheme.tertiary
                                )
                            }
                        }
                    }

                    Slider(
                        value = image.rotationDegrees,
                        onValueChange = { onUpdate(image.copy(rotationDegrees = it)) },
                        valueRange = -35f..35f
                    )

                    Text(
                        text = "Tamaño en hoja: ${(image.widthFraction * 100).toInt()}%",
                        style = MaterialTheme.typography.labelMedium
                    )
                    Slider(
                        value = image.widthFraction,
                        onValueChange = { onUpdate(image.copy(widthFraction = it)) },
                        valueRange = 0.40f..0.95f
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val nextAdornment = when (image.adornmentEnum()) {
                            ScrapbookAdornment.WASHI_TAPE -> ScrapbookAdornment.PAPERCLIP
                            ScrapbookAdornment.PAPERCLIP -> ScrapbookAdornment.NONE
                            ScrapbookAdornment.NONE -> ScrapbookAdornment.WASHI_TAPE
                        }
                        TextButton(
                            onClick = { onUpdate(image.copy(adornmentName = nextAdornment.name)) }
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AttachFile,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(image.adornmentEnum().label)
                        }
                    }

                    OutlinedTextField(
                        value = image.caption,
                        onValueChange = { onUpdate(image.copy(caption = it)) },
                        label = { Text("Pie de foto") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}
