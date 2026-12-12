package com.sparsh.dialer.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class RecentsSearchTest {
    private val primary = PhoneEntry("+91 98765-43210", "9876543210", "Mobile")
    private val alternate = PhoneEntry("011 2345-6789", "1123456789", "Work", "+911123456789")
    private val saved = Contact(1L, "a", "Asha Sharma", null, false, listOf(primary, alternate), "", "A")
    private val contacts = listOf(saved)

    @Test fun nameMatchesWithoutCallHistory() {
        assertEquals(listOf(RecentContactMatch(saved, primary)), findRecentContactMatches(contacts, "sHaRmA", false))
    }

    @Test fun numberSearchUsesMatchingAlternateNumber() {
        assertEquals(listOf(RecentContactMatch(saved, alternate)), findRecentContactMatches(contacts, "+91 (11) 2345", false))
    }

    @Test fun historyMatchesSuppressFallback() {
        assertTrue(findRecentContactMatches(contacts, "Asha", true).isEmpty())
    }

    @Test fun blankAndUnmatchedQueriesDoNotShowContacts() {
        assertTrue(findRecentContactMatches(contacts, "  ", false).isEmpty())
        assertTrue(findRecentContactMatches(contacts, "Vikram", false).isEmpty())
        assertTrue(findRecentContactMatches(contacts, "9", false).isEmpty())
    }

    @Test fun contactsWithoutPhoneNumbersAreNotReturned() {
        assertTrue(findRecentContactMatches(listOf(saved.copy(numbers = emptyList())), "Asha", false).isEmpty())
    }
}
