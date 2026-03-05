package com.example.lineupgenerator.service

interface LineupService {
    suspend fun getLineup(prompt: String): String
}