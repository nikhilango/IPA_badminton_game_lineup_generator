package com.example.lineupgenerator.service

import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.GenerativeBackend

class GeminiLineupService : LineupService {
    override suspend fun getLineup(prompt: String): String {
        val model = Firebase.ai(backend = GenerativeBackend.googleAI())
            .generativeModel("gemini-3-flash-preview")
        return model.generateContent(prompt).text ?: ""
    }
}