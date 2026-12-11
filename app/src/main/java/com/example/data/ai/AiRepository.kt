package com.example.data.ai

import com.example.data.remote.LanguageToolApi
import com.example.data.remote.LanguageToolMatch
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

data class StyleSuggestion(
    val originalFragment: String,
    val suggestion: String,
    val explanation: String,
    val offset: Int = -1,
    val length: Int = 0,
    val isFromLanguageTool: Boolean = false
)

data class AiReviewResult(
    val suggestions: List<StyleSuggestion>,
    val editorialSummary: String,
    val requiresFirebaseNotice: Boolean = true,
    val languageToolUsed: Boolean = false
)

data class AiFountainResult(
    val fountainScript: String,
    val requiresFirebaseNotice: Boolean = true
)

data class AiFeedbackResult(
    val pacingAdvice: String,
    val characterConsistency: String,
    val plotTwistIdea: String,
    val requiresFirebaseNotice: Boolean = true
)

interface AiRepository {
    suspend fun reviewSpellingAndStyle(text: String): AiReviewResult
    suspend fun convertProseToFountain(title: String, prose: String): AiFountainResult
    suspend fun generateAttachedSheetFeedback(title: String, prose: String): AiFeedbackResult
}

/**
 * Combines the free public LanguageTool API for real Spanish orthography/grammar checking
 * with clearly labeled sample literary responses for Gemini-backed features until
 * Firebase AI Logic is enabled.
 */
class PlaceholderAiRepository(
    private val languageToolApi: LanguageToolApi = LanguageToolApi.create()
) : AiRepository {

    override suspend fun reviewSpellingAndStyle(text: String): AiReviewResult =
        withContext(Dispatchers.IO) {
            if (text.isBlank()) {
                return@withContext AiReviewResult(
                    suggestions = emptyList(),
                    editorialSummary = "Escribe al menos un párrafo para revisar ortografía y estilo.",
                    requiresFirebaseNotice = true,
                    languageToolUsed = false
                )
            }

            val ltMatches: List<LanguageToolMatch> = runCatching {
                languageToolApi.checkText(text = text, language = "es").matches
            }.getOrElse { emptyList() }

            val ltUsed = ltMatches.isNotEmpty()
            val ltSuggestions = ltMatches.take(8).map { match ->
                val safeEnd = (match.offset + match.length).coerceAtMost(text.length)
                val safeStart = match.offset.coerceIn(0, safeEnd)
                val fragment = text.substring(safeStart, safeEnd)
                val replacement = match.replacements.firstOrNull()?.value ?: fragment
                StyleSuggestion(
                    originalFragment = fragment,
                    suggestion = replacement,
                    explanation = match.shortMessage.ifBlank { match.message },
                    offset = safeStart,
                    length = safeEnd - safeStart,
                    isFromLanguageTool = true
                )
            }

            val sampleStyleTips = if (ltSuggestions.isEmpty()) {
                listOf(
                    StyleSuggestion(
                        originalFragment = text.lineSequence().firstOrNull()?.take(48).orEmpty(),
                        suggestion = "[Ejemplo de estilo IA] Considera abrir con un detalle sensorial concreto.",
                        explanation = "Nota de ejemplo: la revisión literaria con Gemini requiere habilitar Firebase AI Logic.",
                        isFromLanguageTool = false
                    )
                )
            } else {
                emptyList()
            }

            val summary = buildString {
                if (ltUsed) {
                    append("LanguageTool detectó ${ltMatches.size} ajuste(s) ortográficos o gramaticales gratuitos. ")
                } else {
                    append("Revisión gratuita completada (sin errores ortográficos evidentes o sin conexión a LanguageTool). ")
                }
                append("[Vista previa de estilo IA]: Habilita Firebase AI Logic para recibir edición literaria contextual con Gemini.")
            }

            AiReviewResult(
                suggestions = ltSuggestions + sampleStyleTips,
                editorialSummary = summary,
                requiresFirebaseNotice = true,
                languageToolUsed = ltUsed
            )
        }

    override suspend fun convertProseToFountain(title: String, prose: String): AiFountainResult =
        withContext(Dispatchers.Default) {
            val safeTitle = title.ifBlank { "SIN TÍTULO" }.uppercase()
            val lines = prose
                .split(Regex("\\n+"))
                .map { it.trim() }
                .filter { it.isNotBlank() }

            val bodyBuilder = StringBuilder()
            bodyBuilder.appendLine("Title: $safeTitle")
            bodyBuilder.appendLine("Credit: Borrador adaptado en StoryCraft")
            bodyBuilder.appendLine("Author: Autor")
            bodyBuilder.appendLine("Draft date: Vista previa Fountain")
            bodyBuilder.appendLine()
            bodyBuilder.appendLine("INT. ESCENA PRINCIPAL - DÍA")
            bodyBuilder.appendLine()

            if (lines.isEmpty()) {
                bodyBuilder.appendLine("La página espera la primera acción de tu historia.")
            } else {
                lines.forEach { line ->
                    val dialogueMatch = Regex("^([A-ZÁÉÍÓÚÑ][A-Za-zÁÉÍÓÚáéíóúÑñ\\s]{1,22}):\\s*(.+)$")
                        .find(line)
                    val dashDialogue = line.startsWith("—") || line.startsWith("-")
                    when {
                        dialogueMatch != null -> {
                            val speaker = dialogueMatch.groupValues[1].trim().uppercase()
                            val speech = dialogueMatch.groupValues[2].trim()
                            bodyBuilder.appendLine(speaker)
                            bodyBuilder.appendLine(speech)
                            bodyBuilder.appendLine()
                        }
                        dashDialogue -> {
                            bodyBuilder.appendLine("PERSONAJE")
                            bodyBuilder.appendLine("(con tono expresivo)")
                            bodyBuilder.appendLine(line.trimStart('—', '-', ' '))
                            bodyBuilder.appendLine()
                        }
                        else -> {
                            bodyBuilder.appendLine(line)
                            bodyBuilder.appendLine()
                        }
                    }
                }
            }

            bodyBuilder.appendLine("> FADE OUT.")

            AiFountainResult(
                fountainScript = bodyBuilder.toString().trimEnd(),
                requiresFirebaseNotice = true
            )
        }

    override suspend fun generateAttachedSheetFeedback(title: String, prose: String): AiFeedbackResult =
        withContext(Dispatchers.Default) {
            val words = prose.trim().split(Regex("\\s+")).count { it.isNotBlank() }
            val titleLabel = title.ifBlank { "este borrador" }
            AiFeedbackResult(
                pacingAdvice = "[Ejemplo] $titleLabel cuenta con $words palabras. Alterna frases breves de acción con pausas sensoriales para acelerar la tensión en el punto medio.",
                characterConsistency = "[Ejemplo] Verifica que la motivación inicial del protagonista se refleje en sus gestos y decisiones durante el diálogo.",
                plotTwistIdea = "[Ejemplo] Giro sugerido: un objeto cotidiano de la escena revela que otro personaje estuvo allí horas antes.",
                requiresFirebaseNotice = true
            )
        }
}
