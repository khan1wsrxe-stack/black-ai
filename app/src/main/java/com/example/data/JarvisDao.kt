package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface JarvisDao {
    @Query("SELECT * FROM jarvis_logs ORDER BY timestamp DESC LIMIT 100")
    fun getAllLogs(): Flow<List<JarvisLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLog(log: JarvisLogEntity)

    @Query("DELETE FROM jarvis_logs")
    suspend fun clearLogs()

    @Query("SELECT * FROM jarvis_notes ORDER BY timestamp DESC")
    fun getAllNotes(): Flow<List<JarvisNoteEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNote(note: JarvisNoteEntity)

    @Query("DELETE FROM jarvis_notes WHERE id = :id")
    suspend fun deleteNote(id: Long)
}
