package com.example.lineupgenerator

import com.example.lineupgenerator.data.Player
import com.example.lineupgenerator.data.isNameTooLong
import com.example.lineupgenerator.data.isNameTooShort
import com.example.lineupgenerator.data.lineupDetailsCorrect
import com.example.lineupgenerator.data.playerNamesCorrect
import org.junit.Assert.*
import org.junit.Test


class LineupLogicTest {
    private fun createPlayer(name: String, gender: String) =
        Player(id = 0, name = name, level = 1, gender = gender)

    @Test
    fun `isNameTooShort returns true for 1 character names`() {
        val player = createPlayer("A", "m")
        assertTrue(isNameTooShort(player))
    }

    @Test
    fun `isNameTooShort returns false for valid length names`() {
        val player = createPlayer("Nikhil", "m")
        assertFalse(isNameTooShort(player))
    }

    @Test
    fun `isNameTooLong returns true for names over 10 characters`() {
        val player = createPlayer("ThisIsAVeryLongName", "m")
        assertTrue(isNameTooLong(player))
    }

    @Test
    fun `lineupDetailsCorrect returns true for exactly 3 men and 2 women`() {
        val players = listOf(
            createPlayer("M1", "m"), createPlayer("M2", "m"),
            createPlayer("M3", "m"),
            createPlayer("W1", "f"), createPlayer("W2", "f")
        )
        assertTrue(lineupDetailsCorrect(players))
    }

    @Test
    fun `lineupDetailsCorrect returns false if not enough women`() {
        val players = listOf(
            createPlayer("M1", "m"), createPlayer("M2", "m"),
            createPlayer("M3", "m"),
            createPlayer("W1", "f")
        )
        assertFalse(lineupDetailsCorrect(players))
    }

    @Test
    fun `playerNamesCorrect returns false if even one name is invalid`() {
        val players = listOf(
            createPlayer("Valid", "m"),
            createPlayer("A", "m"),
            createPlayer("JaneDoe", "f")
        )
        assertFalse(playerNamesCorrect(players))
    }
}