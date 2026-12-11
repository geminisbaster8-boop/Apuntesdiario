package com.example.ui.components

import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.example.data.local.PaperStyle
import com.example.data.local.PaperTone

/**
 * Draws full-bleed notebook paper (Blank, Ruled, or Grid) with vintage edge patina
 * and 6 metallic binder rings (3 top + 3 bottom) along the left margin.
 */
fun Modifier.notebookBinderPaper(
    paperStyle: PaperStyle,
    tone: PaperTone
): Modifier = this.drawWithCache {
    val lineSpacing = 28.dp.toPx()
    val marginX = 44.dp.toPx()
    val holeX = 32.dp.toPx()
    val ringLeft = (-8).dp.toPx()
    val ringWidth = 42.dp.toPx()
    val ringHeight = 10.dp.toPx()
    val ringPositions = listOf(0.14f, 0.22f, 0.30f, 0.70f, 0.78f, 0.86f)

    val topShadow = Brush.verticalGradient(
        colors = listOf(
            Color.Black.copy(alpha = if (tone.isDark) 0.35f else 0.12f),
            Color.Transparent
        ),
        startY = 0f,
        endY = 26.dp.toPx()
    )
    val bottomShadow = Brush.verticalGradient(
        colors = listOf(
            Color.Transparent,
            Color.Black.copy(alpha = if (tone.isDark) 0.35f else 0.14f)
        ),
        startY = (size.height - 28.dp.toPx()).coerceAtLeast(0f),
        endY = size.height
    )
    val leftShadow = Brush.horizontalGradient(
        colors = listOf(
            Color.Black.copy(alpha = if (tone.isDark) 0.45f else 0.18f),
            Color.Transparent
        ),
        startX = 0f,
        endX = 24.dp.toPx()
    )
    val rightShadow = Brush.horizontalGradient(
        colors = listOf(
            Color.Transparent,
            Color.Black.copy(alpha = if (tone.isDark) 0.35f else 0.10f)
        ),
        startX = (size.width - 18.dp.toPx()).coerceAtLeast(0f),
        endX = size.width
    )
    val ringMetalBrush = Brush.verticalGradient(
        colors = listOf(
            Color(0xFF7B8086),
            Color(0xFFE7EAEE),
            Color(0xFFA7AEB5),
            Color(0xFF555A60)
        )
    )

    onDrawBehind {
        // Paper base
        drawRect(color = tone.backgroundColor)

        // Ruled or Grid lines
        when (paperStyle) {
            PaperStyle.BLANK -> Unit
            PaperStyle.RULED -> {
                var y = 64.dp.toPx()
                while (y < size.height) {
                    drawLine(
                        color = tone.lineColor.copy(alpha = if (tone.isDark) 0.48f else 0.72f),
                        start = Offset(marginX - 6.dp.toPx(), y),
                        end = Offset(size.width, y),
                        strokeWidth = 1.dp.toPx()
                    )
                    y += lineSpacing
                }
                drawLine(
                    color = tone.marginColor.copy(alpha = 0.55f),
                    start = Offset(marginX, 0f),
                    end = Offset(marginX, size.height),
                    strokeWidth = 1.3.dp.toPx()
                )
            }
            PaperStyle.GRID -> {
                val gridStep = 22.dp.toPx()
                var y = gridStep
                while (y < size.height) {
                    drawLine(
                        color = tone.lineColor.copy(alpha = if (tone.isDark) 0.38f else 0.55f),
                        start = Offset(marginX - 6.dp.toPx(), y),
                        end = Offset(size.width, y),
                        strokeWidth = 0.85.dp.toPx()
                    )
                    y += gridStep
                }
                var x = marginX
                while (x < size.width) {
                    drawLine(
                        color = tone.lineColor.copy(alpha = if (tone.isDark) 0.38f else 0.55f),
                        start = Offset(x, 0f),
                        end = Offset(x, size.height),
                        strokeWidth = 0.85.dp.toPx()
                    )
                    x += gridStep
                }
                drawLine(
                    color = tone.marginColor.copy(alpha = 0.45f),
                    start = Offset(marginX, 0f),
                    end = Offset(marginX, size.height),
                    strokeWidth = 1.3.dp.toPx()
                )
            }
        }

        // Vintage distressed edge vignette
        drawRect(brush = topShadow)
        drawRect(brush = bottomShadow)
        drawRect(brush = leftShadow)
        drawRect(brush = rightShadow)

        // Punched holes + 6 metallic planner binder rings (3 top + 3 bottom)
        ringPositions.forEach { frac ->
            val cy = size.height * frac
            // Punched hole shadow & interior
            drawCircle(
                color = if (tone.isDark) Color(0xFF040506) else Color(0xFF3E352D),
                radius = 5.5.dp.toPx(),
                center = Offset(holeX, cy)
            )
            // Ring drop shadow
            drawRoundRect(
                color = Color.Black.copy(alpha = 0.28f),
                topLeft = Offset(ringLeft, cy - ringHeight / 2f + 2.5.dp.toPx()),
                size = Size(ringWidth, ringHeight),
                cornerRadius = CornerRadius(ringHeight / 2f, ringHeight / 2f)
            )
            // Chrome binder ring
            drawRoundRect(
                brush = ringMetalBrush,
                topLeft = Offset(ringLeft, cy - ringHeight / 2f),
                size = Size(ringWidth, ringHeight),
                cornerRadius = CornerRadius(ringHeight / 2f, ringHeight / 2f)
            )
            drawRoundRect(
                color = Color(0xFF3F4348),
                topLeft = Offset(ringLeft, cy - ringHeight / 2f),
                size = Size(ringWidth, ringHeight),
                cornerRadius = CornerRadius(ringHeight / 2f, ringHeight / 2f),
                style = Stroke(width = 0.8.dp.toPx())
            )
        }
    }
}
