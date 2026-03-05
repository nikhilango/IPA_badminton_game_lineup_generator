package com.example.lineupgenerator

import com.example.lineupgenerator.service.LineupService
import kotlinx.coroutines.delay

class FakeLineupService : LineupService {
    override suspend fun getLineup(prompt: String): String {
        delay(1000)
        return """
                {
                  "lineups": [
                    { "type": "MS1", "player": "Axelsen" },
                    { "type": "MS2", "player": "Antonsen" },
                    { "type": "MS3", "player": "Vitidsarn" },
                    { "type": "WS",  "player": "Marin" },
                    { "type": "MD",  "player": "Liang, Wang" },
                    { "type": "WD",  "player": "Chen, Jia" },
                    { "type": "XD",  "player": "Zheng, Huang" }
                  ],
                  "tips": "Focus on high clears to the backcourt to reset the rally."
                }
                """
    }
}