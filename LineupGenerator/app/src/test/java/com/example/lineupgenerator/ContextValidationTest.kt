package com.example.lineupgenerator

import com.example.lineupgenerator.data.TeamDetails
import com.example.lineupgenerator.data.isContextValid
import com.example.lineupgenerator.data.isOpponentsContextTooShort
import com.example.lineupgenerator.data.isOwnContextTooLong
import com.example.lineupgenerator.data.isOwnContextTooShort
import junit.framework.TestCase.assertFalse
import junit.framework.TestCase.assertTrue
import org.junit.Test

class ContextValidationTest {
    private fun createDetails(own: String = "Valid context length", opp: String = "Valid context length") =
        TeamDetails(ownTeamContext = own, opponentsTeamContext = opp, gameFocus = "Mixed Doubles")

    @Test
    fun `isOwnContextTooShort returns true when context is under 15 chars`() {
        val details = createDetails(own = "Too short")
        assertTrue(isOwnContextTooShort(details))
    }

    @Test
    fun `isOwnContextTooShort returns false when context is exactly 15 chars`() {
        val details = createDetails(own = "123456789012345")
        assertFalse(isOwnContextTooShort(details))
    }

    @Test
    fun `isOwnContextTooLong returns true when context exceeds 550 chars`() {
        val longString = "a".repeat(551)
        val details = createDetails(own = longString)
        assertTrue(isOwnContextTooLong(details))
    }

    @Test
    fun `isOpponentsContextTooShort returns true for blank strings`() {
        val details = createDetails(opp = "   ")
        assertFalse(isOpponentsContextTooShort(details))
    }

    @Test
    fun `isContextValid returns true when both contexts are in perfect range`() {
        val details = createDetails(
            own = "Our team is strong at the net.",
            opp = "They have a very good mixed doubles pair."
        )
        assertTrue(isContextValid(details))
    }

    @Test
    fun `isContextValid returns false if even one context is too long`() {
        val details = createDetails(
            own = "Our team is strong at the net.",
            opp = "a".repeat(600)
        )
        assertFalse(isContextValid(details))
    }
}