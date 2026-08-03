package com.example.data

import kotlinx.coroutines.flow.Flow

class JarvisRepository(private val dao: JarvisDao) {
    val allLogs: Flow<List<JarvisLogEntity>> = dao.getAllLogs()
    val allNotes: Flow<List<JarvisNoteEntity>> = dao.getAllNotes()

    suspend fun logEvent(sender: String, text: String, language: String = "EN", actionTaken: String? = null) {
        dao.insertLog(JarvisLogEntity(sender = sender, text = text, language = language, actionTaken = actionTaken))
    }

    suspend fun clearLogs() {
        dao.clearLogs()
    }

    suspend fun addNote(title: String, content: String, category: String = "NOTE") {
        dao.insertNote(JarvisNoteEntity(title = title, content = content, category = category))
    }

    suspend fun deleteNote(id: Long) {
        dao.deleteNote(id)
    }
}
