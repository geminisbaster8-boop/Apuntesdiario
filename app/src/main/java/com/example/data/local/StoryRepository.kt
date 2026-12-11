package com.example.data.local

import android.content.Context
import android.net.Uri
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.io.File
import java.util.UUID

class StoryRepository(
    private val dao: StoryProjectDao,
    private val context: Context
) {
    private val moshi: Moshi = Moshi.Builder()
        .add(KotlinJsonAdapterFactory())
        .build()

    private val paragraphListAdapter = moshi.adapter<List<StoryParagraph>>(
        Types.newParameterizedType(List::class.java, StoryParagraph::class.java)
    )
    private val scrapbookListAdapter = moshi.adapter<List<ScrapbookImage>>(
        Types.newParameterizedType(List::class.java, ScrapbookImage::class.java)
    )
    private val guideNotesListAdapter = moshi.adapter<List<GuideNote>>(
        Types.newParameterizedType(List::class.java, GuideNote::class.java)
    )

    val stories: Flow<List<StoryProject>> = dao.observeStories().map { list ->
        list.map { it.toDomain() }
    }

    fun observeProject(id: Long): Flow<StoryProject?> =
        dao.observeProjectById(id).map { it?.toDomain() }

    suspend fun getOrCreateQuickNotes(): StoryProject {
        val existing = dao.getQuickNotesOnce()
        if (existing != null) return existing.toDomain()
        val now = System.currentTimeMillis()
        val quickNotes = StoryProject(
            title = "Bloc de Ideas Rápidas",
            type = ProjectType.QUICK_NOTES,
            status = ProjectStatus.IN_PROGRESS,
            paragraphs = listOf(StoryParagraph(text = "")),
            guideNotes = listOf(
                GuideNote(
                    category = "Personaje",
                    title = "Ficha rápida",
                    body = "Anota aquí rasgos, motivaciones o frases clave de tus personajes."
                )
            ),
            paperStyle = PaperStyle.RULED,
            paperTone = PaperTone.CREAM,
            globalFont = FontOption.CAVEAT,
            dateFormatStyle = DateFormatStyle.NUMERIC,
            dateText = DateFormatStyle.NUMERIC.format(now),
            createdAt = now,
            updatedAt = now
        )
        val id = dao.upsert(quickNotes.toEntity())
        return quickNotes.copy(id = id)
    }

    suspend fun createNewStory(): StoryProject {
        val now = System.currentTimeMillis()
        val fresh = StoryProject(
            title = "",
            type = ProjectType.STORY,
            status = ProjectStatus.DRAFT,
            paragraphs = listOf(StoryParagraph(text = "")),
            paperStyle = PaperStyle.RULED,
            paperTone = PaperTone.CREAM,
            globalFont = FontOption.LORA,
            dateFormatStyle = DateFormatStyle.TRADITIONAL,
            dateText = DateFormatStyle.TRADITIONAL.format(now),
            createdAt = now,
            updatedAt = now
        )
        val id = dao.upsert(fresh.toEntity())
        return fresh.copy(id = id)
    }

    suspend fun saveProject(project: StoryProject): Long {
        val updated = project.copy(updatedAt = System.currentTimeMillis())
        return dao.upsert(updated.toEntity())
    }

    suspend fun deleteStory(id: Long) {
        dao.deleteById(id)
    }

    suspend fun importScrapbookImage(uri: Uri): String? = withContext(Dispatchers.IO) {
        runCatching {
            val scrapbookDir = File(context.filesDir, "scrapbook").apply { mkdirs() }
            val destFile = File(scrapbookDir, "scrap_${UUID.randomUUID()}.jpg")
            context.contentResolver.openInputStream(uri)?.use { input ->
                destFile.outputStream().use { output ->
                    input.copyTo(output)
                }
            }
            destFile.absolutePath
        }.getOrNull()
    }

    private fun StoryProjectEntity.toDomain(): StoryProject {
        val parsedParagraphs = runCatching {
            paragraphListAdapter.fromJson(paragraphsJson)
        }.getOrNull().orEmpty().ifEmpty { listOf(StoryParagraph()) }

        val parsedScrapbook = runCatching {
            scrapbookListAdapter.fromJson(scrapbookJson)
        }.getOrNull().orEmpty()

        val parsedGuideNotes = runCatching {
            guideNotesListAdapter.fromJson(guideNotesJson)
        }.getOrNull().orEmpty()

        return StoryProject(
            id = id,
            title = title,
            type = ProjectType.entries.firstOrNull { it.name == type } ?: ProjectType.STORY,
            status = ProjectStatus.entries.firstOrNull { it.name == status } ?: ProjectStatus.DRAFT,
            paragraphs = parsedParagraphs,
            scrapbookImages = parsedScrapbook,
            guideNotes = parsedGuideNotes,
            fountainScript = fountainScript,
            paperStyle = PaperStyle.entries.firstOrNull { it.name == paperStyle } ?: PaperStyle.RULED,
            paperTone = PaperTone.entries.firstOrNull { it.name == paperTone } ?: PaperTone.CREAM,
            globalFont = FontOption.entries.firstOrNull { it.name == globalFont } ?: FontOption.LORA,
            dateText = dateText,
            dateFormatStyle = DateFormatStyle.entries.firstOrNull { it.name == dateFormatStyle }
                ?: DateFormatStyle.TRADITIONAL,
            createdAt = createdAt,
            updatedAt = updatedAt
        )
    }

    private fun StoryProject.toEntity(): StoryProjectEntity = StoryProjectEntity(
        id = id,
        title = title,
        type = type.name,
        status = status.name,
        paragraphsJson = paragraphListAdapter.toJson(paragraphs),
        scrapbookJson = scrapbookListAdapter.toJson(scrapbookImages),
        guideNotesJson = guideNotesListAdapter.toJson(guideNotes),
        fountainScript = fountainScript,
        paperStyle = paperStyle.name,
        paperTone = paperTone.name,
        globalFont = globalFont.name,
        dateText = dateText,
        dateFormatStyle = dateFormatStyle.name,
        createdAt = createdAt,
        updatedAt = updatedAt
    )
}
