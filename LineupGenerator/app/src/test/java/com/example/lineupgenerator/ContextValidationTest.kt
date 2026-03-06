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
    private fun createDetails(own: String = "Valid context length",
                              opp: String = "Valid context length") =
        TeamDetails(ownTeamContext = own, opponentsTeamContext = opp, gameFocus = "Mixed Doubles")

    @Test
    fun test_is_own_context_too_short_returns_true_under_15_chars() {
        val details = createDetails(own = "Too short")
        assertTrue(isOwnContextTooShort(details))
    }

    @Test
    fun test_is_own_context_too_short_returns_false_at_exactly_15_chars() {
        val details = createDetails(own = "123456789012345")
        assertFalse(isOwnContextTooShort(details))
    }

    @Test
    fun test_is_own_context_too_long_returns_true_over_550_chars() {
        val longString = "a".repeat(551)
        val details = createDetails(own = longString)
        assertTrue(isOwnContextTooLong(details))
    }

    @Test
    fun test_is_opponents_context_too_short_returns_false_for_blank_strings() {
        val details = createDetails(opp = "   ")
        assertFalse(isOpponentsContextTooShort(details))
    }

    @Test
    fun test_is_context_valid_returns_true_in_perfect_range() {
        val details = createDetails(
            own = "Our team is strong at the net.",
            opp = "They have a very good mixed doubles pair."
        )
        assertTrue(isContextValid(details))
    }

    @Test
    fun test_is_context_valid_returns_false_if_one_context_is_too_long() {
        val details = createDetails(
            own = "Our team is strong at the net.",
            opp = "a".repeat(600)
        )
        assertFalse(isContextValid(details))
    }
}