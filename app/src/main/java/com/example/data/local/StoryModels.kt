package com.example.data.local

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import com.example.ui.theme.CaveatFontFamily
import com.example.ui.theme.CourierPrimeFontFamily
import com.example.ui.theme.DancingScriptFontFamily
import com.example.ui.theme.HighlightAmber
import com.example.ui.theme.HighlightButter
import com.example.ui.theme.HighlightOlive
import com.example.ui.theme.HighlightPeach
import com.example.ui.theme.HighlightRose
import com.example.ui.theme.InterFontFamily
import com.example.ui.theme.LoraFontFamily
import com.example.ui.theme.MerriweatherFontFamily
import com.example.ui.theme.PaperCreamBg
import com.example.ui.theme.PaperCreamInk
import com.example.ui.theme.PaperCreamLine
import com.example.ui.theme.PaperCreamMargin
import com.example.ui.theme.PaperMintBg
import com.example.ui.theme.PaperMintInk
import com.example.ui.theme.PaperMintLine
import com.example.ui.theme.PaperMintMargin
import com.example.ui.theme.PaperNightBg
import com.example.ui.theme.PaperNightInk
import com.example.ui.theme.PaperNightLine
import com.example.ui.theme.PaperNightMargin
import com.example.ui.theme.PaperSepiaBg
import com.example.ui.theme.PaperSepiaInk
import com.example.ui.theme.PaperSepiaLine
import com.example.ui.theme.PaperSepiaMargin
import com.example.ui.theme.RobotoFontFamily
import com.squareup.moshi.JsonClass
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

enum class ProjectType(val label: String) {
    STORY("Historia"),
    QUICK_NOTES("Bloc de Ideas")
}

enum class ProjectStatus(val label: String) {
    DRAFT("Borrador"),
    IN_PROGRESS("En progreso"),
    SCREENPLAY("Guion listo")
}

enum class PaperStyle(val label: String) {
    BLANK("Hoja Blanca"),
    RULED("Hoja a Rayas"),
    GRID("Cuadrícula")
}

enum class PaperTone(
    val label: String,
    val backgroundColor: Color,
    val lineColor: Color,
    val marginColor: Color,
    val inkColor: Color,
    val mutedInkColor: Color,
    val isDark: Boolean
) {
    CREAM(
        label = "Crema Marfil",
        backgroundColor = PaperCreamBg,
        lineColor = PaperCreamLine,
        marginColor = PaperCreamMargin,
        inkColor = PaperCreamInk,
        mutedInkColor = Color(0xFF746455),
        isDark = false
    ),
    MINT(
        label = "Verde Menta",
        backgroundColor = PaperMintBg,
        lineColor = PaperMintLine,
        marginColor = PaperMintMargin,
        inkColor = PaperMintInk,
        mutedInkColor = Color(0xFF53705E),
        isDark = false
    ),
    SEPIA(
        label = "Sepia Grafito",
        backgroundColor = PaperSepiaBg,
        lineColor = PaperSepiaLine,
        marginColor = PaperSepiaMargin,
        inkColor = PaperSepiaInk,
        mutedInkColor = Color(0xFF6B6054),
        isDark = false
    ),
    NIGHT(
        label = "Noche OLED",
        backgroundColor = PaperNightBg,
        lineColor = PaperNightLine,
        marginColor = PaperNightMargin,
        inkColor = PaperNightInk,
        mutedInkColor = Color(0xFF9EA5B0),
        isDark = true
    )
}

enum class FontOption(
    val label: String,
    val category: String,
    val fontFamily: FontFamily,
    val fontSizeSp: Float,
    val lineHeightSp: Float
) {
    LORA("Lora", "Editorial Serif", LoraFontFamily, 17f, 28f),
    MERRIWEATHER("Merriweather", "Editorial Serif", MerriweatherFontFamily, 16f, 28f),
    CAVEAT("Caveat", "Manuscrita", CaveatFontFamily, 22f, 30f),
    DANCING_SCRIPT("Dancing Script", "Manuscrita", DancingScriptFontFamily, 21f, 30f),
    COURIER_PRIME("Courier Prime", "Máquina de escribir", CourierPrimeFontFamily, 15.5f, 26f),
    INTER("Inter", "Moderna Sans", InterFontFamily, 16f, 26f),
    ROBOTO("Roboto", "Moderna Sans", RobotoFontFamily, 16f, 26f)
}

enum class DateFormatStyle(val label: String) {
    NUMERIC("Numérico corto"),
    TRADITIONAL("Texto tradicional"),
    STAMP("Sello calendario");

    fun format(timestamp: Long): String {
        val locale = Locale("es", "ES")
        val date = Date(timestamp)
        return when (this) {
            NUMERIC -> SimpleDateFormat("dd/MM/yyyy", locale).format(date)
            TRADITIONAL -> {
                val day = SimpleDateFormat("d", locale).format(date)
                val month = SimpleDateFormat("MMMM", locale).format(date)
                    .replaceFirstChar { it.titlecase(locale) }
                val year = SimpleDateFormat("yyyy", locale).format(date)
                "$day de $month, $year"
            }
            STAMP -> SimpleDateFormat("dd MMM yyyy", locale).format(date).uppercase(locale)
        }
    }
}

enum class HighlighterColor(val label: String, val color: Color) {
    BUTTER_YELLOW("Amarillo manteca", HighlightButter),
    PEACH_CORAL("Durazno coral", HighlightPeach),
    OLIVE_MINT("Verde oliva", HighlightOlive),
    TERRACOTTA_AMBER("Terracota ámbar", HighlightAmber),
    DUSTY_ROSE("Rosa empolvado", HighlightRose)
}

enum class ScrapbookAdornment(val label: String) {
    WASHI_TAPE("Cinta Washi"),
    PAPERCLIP("Clip Metálico"),
    NONE("Sin adorno")
}

@JsonClass(generateAdapter = true)
data class TextHighlight(
    val start: Int,
    val end: Int,
    val colorName: String
) {
    fun colorEnum(): HighlighterColor =
        HighlighterColor.entries.firstOrNull { it.name == colorName } ?: HighlighterColor.BUTTER_YELLOW
}

enum class ParagraphKind(val label: String) {
    PROSE("Párrafo"),
    CHECKLIST("Lista"),
    CUTOUT_CARD("Recorte")
}

@JsonClass(generateAdapter = true)
data class StoryParagraph(
    val id: String = UUID.randomUUID().toString(),
    val text: String = "",
    val fontOverrideName: String? = null,
    val highlights: List<TextHighlight> = emptyList(),
    val kindName: String = ParagraphKind.PROSE.name,
    val isChecked: Boolean = false
) {
    fun resolvedFont(globalFont: FontOption): FontOption =
        fontOverrideName?.let { name -> FontOption.entries.firstOrNull { it.name == name } } ?: globalFont

    fun resolvedKind(): ParagraphKind =
        ParagraphKind.entries.firstOrNull { it.name == kindName } ?: ParagraphKind.PROSE
}

@JsonClass(generateAdapter = true)
data class ScrapbookImage(
    val id: String = UUID.randomUUID().toString(),
    val filePath: String,
    val caption: String = "",
    val widthFraction: Float = 0.65f,
    val rotationDegrees: Float = -3f,
    val adornmentName: String = ScrapbookAdornment.WASHI_TAPE.name
) {
    fun adornmentEnum(): ScrapbookAdornment =
        ScrapbookAdornment.entries.firstOrNull { it.name == adornmentName }
            ?: ScrapbookAdornment.WASHI_TAPE
}

@JsonClass(generateAdapter = true)
data class GuideNote(
    val id: String = UUID.randomUUID().toString(),
    val category: String = "Personaje",
    val title: String = "",
    val body: String = ""
)

data class StoryProject(
    val id: Long = 0L,
    val title: String = "",
    val type: ProjectType = ProjectType.STORY,
    val status: ProjectStatus = ProjectStatus.DRAFT,
    val paragraphs: List<StoryParagraph> = listOf(StoryParagraph()),
    val scrapbookImages: List<ScrapbookImage> = emptyList(),
    val guideNotes: List<GuideNote> = emptyList(),
    val fountainScript: String = "",
    val paperStyle: PaperStyle = PaperStyle.RULED,
    val paperTone: PaperTone = PaperTone.CREAM,
    val globalFont: FontOption = FontOption.LORA,
    val dateText: String = DateFormatStyle.TRADITIONAL.format(System.currentTimeMillis()),
    val dateFormatStyle: DateFormatStyle = DateFormatStyle.TRADITIONAL,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
) {
    fun fullProse(): String = paragraphs.joinToString("\n\n") { it.text }.trim()
    fun wordCount(): Int = paragraphs
        .flatMap { it.text.trim().split(Regex("\\s+")) }
        .count { it.isNotBlank() }
}
