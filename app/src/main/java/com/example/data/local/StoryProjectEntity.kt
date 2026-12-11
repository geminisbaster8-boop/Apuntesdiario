package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "story_projects")
data class StoryProjectEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val title: String,
    val type: String,
    val status: String,
    val paragraphsJson: String,
    val scrapbookJson: String,
    val guideNotesJson: String,
    val fountainScript: String,
    val paperStyle: String,
    val paperTone: String,
    val globalFont: String,
    val dateText: String,
    val dateFormatStyle: String,
    val createdAt: Long,
    val updatedAt: Long
)
