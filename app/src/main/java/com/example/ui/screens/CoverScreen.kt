package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.CaveatFontFamily
import com.example.ui.theme.CourierPrimeFontFamily
import com.example.ui.theme.LoraFontFamily
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

@Composable
fun CoverScreen(
    onOpenNotebook: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF141514))
            .statusBarsPadding()
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFF141514))
                .drawWithCache {
                    val spineWidth = (size.width * 0.115f).coerceIn(36.dp.toPx(), 64.dp.toPx())
                    val coverAreaWidth = (size.width - spineWidth).coerceAtLeast(1f)
                    val rng = Random(4219)
                    val marblePath = Path()
                    repeat(340) {
                        val cx = spineWidth + rng.nextFloat() * coverAreaWidth
                        val cy = rng.nextFloat() * size.height
                        val r = (rng.nextFloat() * 10f + 2.5f).dp.toPx()
                        val vertices = rng.nextInt(5, 8)
                        for (i in 0 until vertices) {
                            val angle = (i.toFloat() / vertices) * (2f * Math.PI.toFloat())
                            val wobble = 0.45f + rng.nextFloat() * 0.85f
                            val vx = cx + cos(angle) * wobble * r
                            val vy = cy + sin(angle) * wobble * r
                            if (i == 0) marblePath.moveTo(vx, vy) else marblePath.lineTo(vx, vy)
                        }
                        marblePath.close()
                    }
                    val vignetteBrush = Brush.radialGradient(
                        colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.28f)),
                        center = Offset(size.width * 0.55f, size.height * 0.45f),
                        radius = size.maxDimension * 0.75f
                    )
                    val spineBrush = Brush.horizontalGradient(
                        colors = listOf(
                            Color(0xFF1A1A1A),
                            Color(0xFF2B2B2B),
                            Color(0xFF161616)
                        )
                    )
                    val stitchEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 10f), 0f)
                    val stitchStroke = 1.2.dp.toPx()
                    val creaseStroke = 2.dp.toPx()

                    onDrawBehind {
                        drawPath(
                            path = marblePath,
                            color = Color(0xFFF3F1EA)
                        )
                        drawRect(brush = vignetteBrush)
                        drawRect(
                            brush = spineBrush,
                            topLeft = Offset.Zero,
                            size = Size(spineWidth, size.height)
                        )
                        drawLine(
                            color = Color(0xFF474747),
                            start = Offset(spineWidth * 0.78f, 0f),
                            end = Offset(spineWidth * 0.78f, size.height),
                            strokeWidth = stitchStroke,
                            pathEffect = stitchEffect
                        )
                        drawLine(
                            color = Color.Black.copy(alpha = 0.75f),
                            start = Offset(spineWidth, 0f),
                            end = Offset(spineWidth, size.height),
                            strokeWidth = creaseStroke
                        )
                    }
                }
                .clickable(onClick = onOpenNotebook)
                .testTag("notebook_cover_button")
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .navigationBarsPadding()
                    .padding(start = 52.dp, end = 24.dp, top = 24.dp, bottom = 28.dp)
            ) {
            // Top-Right Vintage Sticker Badge
            Surface(
                modifier = Modifier.align(Alignment.TopEnd),
                shape = RoundedCornerShape(4.dp),
                color = Color(0xFFFAF7EE),
                shadowElevation = 4.dp,
                border = BorderStroke(1.dp, Color(0xFFCCCCCC))
            ) {
                Text(
                    text = stringResource(R.string.cover_handmade_badge).uppercase(),
                    fontFamily = CourierPrimeFontFamily,
                    fontSize = 10.sp,
                    letterSpacing = 1.sp,
                    color = Color(0xFF2B2B2B),
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                )
            }

            // Classic White Composition Label Card
            Surface(
                onClick = onOpenNotebook,
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(bottom = 40.dp)
                    .widthIn(max = 360.dp)
                    .fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                color = Color(0xFFFCFBF7),
                shadowElevation = 8.dp,
                border = BorderStroke(2.dp, Color(0xFF1D1D1D))
            ) {
                Box(modifier = Modifier.padding(6.dp)) {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(17.dp),
                        color = Color.Transparent,
                        border = BorderStroke(1.dp, Color(0xFF333333))
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 22.dp, vertical = 22.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "COMPOSITION",
                                fontFamily = LoraFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 24.sp,
                                letterSpacing = 2.sp,
                                color = Color(0xFF191919),
                                textAlign = TextAlign.Center
                            )

                            Spacer(modifier = Modifier.height(10.dp))

                            Text(
                                text = "StoryCraft Notebook",
                                fontFamily = CaveatFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 30.sp,
                                color = Color(0xFF1F3A5F),
                                textAlign = TextAlign.Center
                            )
                            HorizontalDivider(
                                color = Color(0xFF555555),
                                thickness = 1.dp,
                                modifier = Modifier.padding(top = 2.dp, bottom = 10.dp)
                            )

                            Text(
                                text = stringResource(R.string.cover_subtitle),
                                fontFamily = CourierPrimeFontFamily,
                                fontSize = 11.sp,
                                color = Color(0xFF2B2B2B),
                                textAlign = TextAlign.Center
                            )
                            HorizontalDivider(
                                color = Color(0xFF888888),
                                thickness = 0.8.dp,
                                modifier = Modifier.padding(top = 4.dp, bottom = 12.dp)
                            )

                            Text(
                                text = "100 hojas • 200 páginas\nEdición Rayada & Blanca",
                                fontFamily = CourierPrimeFontFamily,
                                fontSize = 11.sp,
                                lineHeight = 16.sp,
                                color = Color(0xFF444444),
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }

            // Bottom Tap-to-Open Pill Button
            Surface(
                onClick = onOpenNotebook,
                modifier = Modifier.align(Alignment.BottomCenter),
                color = Color(0xE61B1B1B),
                shape = RoundedCornerShape(50),
                border = BorderStroke(1.dp, Color(0xFFEAE5DA).copy(alpha = 0.7f))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.LockOpen,
                        contentDescription = null,
                        tint = Color(0xFFFAF3E3),
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = stringResource(R.string.cover_tap_to_open),
                        fontFamily = CourierPrimeFontFamily,
                        fontSize = 13.sp,
                        color = Color(0xFFFAF3E3)
                    )
                }
            }
            }
        }
    }
}
