package com.sparsh.dialer.data

import com.sparsh.dialer.util.Fmt

internal data class RecentContactMatch(val contact: Contact, val phone: PhoneEntry)

internal data class RecentsSearchResult(
    val query: String,
    val missedOnly: Boolean,
    val rows: List<RecentItem>,
    val contactMatches: List<RecentContactMatch>,
)

/** Use the same number rules for history and contacts. Digits in a name aren't a phone query. */
internal class RecentsNumberQuery(query: String) {
    private val digits = if (query.any { it.isLetter() }) "" else query.filter { it.isDigit() }
    private val internationalKey = digits.takeIf { it.length > 10 }?.let(Fmt::key)

    fun matches(key: String, number: String, normalized: String? = null): Boolean =
        digits.length >= 2 && (key == internationalKey || key.contains(digits) ||
            number.filter { it.isDigit() }.contains(digits) ||
            normalized?.filter { it.isDigit() }?.contains(digits) == true)
}

/** Preserve history results; use saved contacts only when the active search has no matching calls. */
internal fun findRecentContactMatches(
    contacts: List<Contact>,
    query: String,
    hasMatchingCalls: Boolean,
): List<RecentContactMatch> {
    if (query.isBlank() || hasMatchingCalls) return emptyList()

    val numberQuery = RecentsNumberQuery(query)
    return contacts.mapNotNull { contact ->
        val matchingPhone = contact.numbers.firstOrNull { phone ->
            numberQuery.matches(phone.key, phone.number, phone.normalizedNumber)
        }
        val phone = matchingPhone ?: contact.numbers.firstOrNull()
            ?.takeIf { contact.name.contains(query, ignoreCase = true) }
        phone?.let { RecentContactMatch(contact, it) }
    }
}
