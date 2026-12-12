package com.sparsh.dialer.data

internal data class RecentContactMatch(val contact: Contact, val phone: PhoneEntry)

internal data class RecentsSearchResult(
    val query: String,
    val missedOnly: Boolean,
    val rows: List<RecentItem>,
    val contactMatches: List<RecentContactMatch>,
)

/** Preserve history results; use saved contacts only when the active search has no matching calls. */
internal fun findRecentContactMatches(
    contacts: List<Contact>,
    query: String,
    hasMatchingCalls: Boolean,
): List<RecentContactMatch> {
    if (query.isBlank() || hasMatchingCalls) return emptyList()

    val digits = query.filter { it.isDigit() }
    return contacts.mapNotNull { contact ->
        val matchingPhone = if (digits.length >= 2) contact.numbers.firstOrNull { phone ->
            phone.key.contains(digits) ||
                phone.number.filter { it.isDigit() }.contains(digits) ||
                phone.normalizedNumber?.filter { it.isDigit() }?.contains(digits) == true
        } else null
        val phone = matchingPhone ?: contact.numbers.firstOrNull()
            ?.takeIf { contact.name.contains(query, ignoreCase = true) }
        phone?.let { RecentContactMatch(contact, it) }
    }
}
