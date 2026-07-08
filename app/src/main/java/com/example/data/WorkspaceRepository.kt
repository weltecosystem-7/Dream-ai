package com.example.data

import com.example.data.api.GeminiModel
import com.example.data.api.GeminiRepository
import com.example.data.api.Content
import com.example.data.db.WorkspaceArtifact
import com.example.data.db.WorkspaceDao
import kotlinx.coroutines.flow.Flow

class WorkspaceRepository(private val dao: WorkspaceDao) {

    val allArtifacts: Flow<List<WorkspaceArtifact>> = dao.getAllArtifacts()

    fun getArtifactsByType(type: String): Flow<List<WorkspaceArtifact>> = dao.getArtifactsByType(type)

    suspend fun saveArtifact(title: String, type: String, content: String, extraData: String? = null): Long {
        val artifact = WorkspaceArtifact(
            title = title,
            type = type,
            content = content,
            extraData = extraData
        )
        return dao.insertArtifact(artifact)
    }

    suspend fun deleteArtifactById(id: Int) {
        dao.deleteArtifactById(id)
    }

    suspend fun clearAll() {
        dao.clearAllArtifacts()
    }

    suspend fun generateAICreation(
        prompt: String,
        model: GeminiModel,
        systemInstruction: String? = null,
        enableSearch: Boolean = false,
        conversationHistory: List<Content> = emptyList()
    ): Pair<String, List<String>> {
        return GeminiRepository.generateText(
            prompt = prompt,
            model = model,
            systemInstruction = systemInstruction,
            enableSearch = enableSearch,
            conversationHistory = conversationHistory
        )
    }
}
