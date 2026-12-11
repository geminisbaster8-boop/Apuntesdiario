package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface StoryProjectDao {
    @Query("SELECT * FROM story_projects WHERE type = 'STORY' ORDER BY updatedAt DESC")
    fun observeStories(): Flow<List<StoryProjectEntity>>

    @Query("SELECT * FROM story_projects WHERE type = 'QUICK_NOTES' ORDER BY updatedAt DESC LIMIT 1")
    fun observeQuickNotes(): Flow<StoryProjectEntity?>

    @Query("SELECT * FROM story_projects WHERE id = :id")
    fun observeProjectById(id: Long): Flow<StoryProjectEntity?>

    @Query("SELECT * FROM story_projects WHERE id = :id")
    suspend fun getProjectById(id: Long): StoryProjectEntity?

    @Query("SELECT * FROM story_projects WHERE type = 'QUICK_NOTES' LIMIT 1")
    suspend fun getQuickNotesOnce(): StoryProjectEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: StoryProjectEntity): Long

    @Query("DELETE FROM story_projects WHERE id = :id")
    suspend fun deleteById(id: Long)
}
