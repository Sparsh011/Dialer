package com.sparsh.dialer.ui.home

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import com.sparsh.dialer.AppActions
import com.sparsh.dialer.LocalActions
import com.sparsh.dialer.Screen
import com.sparsh.dialer.data.Contact
import com.sparsh.dialer.data.PhoneEntry
import com.sparsh.dialer.data.findRecentContactMatches
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class RecentContactRowTest {
    @get:Rule val ui = createComposeRule()

    @Test fun detailsAndBothCallGesturesUseTheMatchingNumber() {
        val mobile = PhoneEntry("9876543210", "9876543210", "Mobile")
        val work = PhoneEntry("011 2345-6789", "1123456789", "Work")
        val contact = Contact(1, "a", "Asha", null, false, listOf(mobile, work), "", "A")
        val match = findRecentContactMatches(listOf(contact), "011 2345", false).single()
        val calls = mutableListOf<Pair<String, Boolean>>()
        var opened: Screen? = null
        val actions = AppActions(
            call = { number, _, choose -> calls.add(number to choose) },
            open = { opened = it }, callRecent = {}, message = {}, back = {}, requestDefault = {},
        )
        ui.setContent {
            CompositionLocalProvider(LocalActions provides actions) { RecentContactRow(match) }
        }
        ui.onNodeWithText("Asha").performClick()
        assertEquals(Screen.Detail(work.number), opened)
        assertTrue(calls.isEmpty())
        val call = ui.onNodeWithContentDescription("Call Asha")
        call.performTouchInput { click() }
        call.performTouchInput { longClick() }
        assertEquals(listOf(work.number to false, work.number to true), calls)
    }
}
