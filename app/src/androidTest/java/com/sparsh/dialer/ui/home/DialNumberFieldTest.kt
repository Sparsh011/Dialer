package com.sparsh.dialer.ui.home

import android.content.ClipData
import android.content.ClipboardManager
import android.view.WindowInsets
import androidx.activity.ComponentActivity
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.text.TextRange
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Rule
import org.junit.Test

class DialNumberFieldTest {
    @get:Rule val ui = createAndroidComposeRule<ComponentActivity>()
    private val clipboard get() = ui.activity.getSystemService(ClipboardManager::class.java)

    @Test fun longPressPastesWhenEmptyThenSelectsWithoutShowingTheKeyboard() {
        val state = TextFieldState()
        ui.setContent { DialNumberField(state) }
        ui.runOnIdle { clipboard.setPrimaryClip(ClipData.newPlainText("test", "+91 98765-43210")) }
        ui.onNode(hasClickAction()).performTouchInput { longClick() }
        ui.runOnIdle { assertEquals("+919876543210", state.text.toString()) }
        ui.onNodeWithContentDescription("Phone number").performTouchInput { longClick() }
        ui.runOnIdle {
            assertFalse(state.selection.collapsed)
            assertFalse(ui.activity.window.decorView.rootWindowInsets.isVisible(WindowInsets.Type.ime()))
        }
    }

    @Test fun nativeCopyKeepsNumberAndCutRemovesSelectedDigits() {
        val state = TextFieldState("9876543210")
        ui.setContent { DialNumberField(state) }
        val field = ui.onNodeWithContentDescription("Phone number")
        field.performClick()
        ui.runOnIdle { state.edit { selection = TextRange(2, 6) } }
        field.performSemanticsAction(SemanticsActions.CopyText)
        ui.waitForIdle()
        ui.runOnIdle {
            assertEquals("7654", clipboard.primaryClip?.getItemAt(0)?.text.toString().dialChars())
            assertEquals("9876543210", state.text.toString())
            state.edit { selection = TextRange(2, 6) }
        }
        field.performSemanticsAction(SemanticsActions.CutText)
        ui.waitForIdle()
        ui.runOnIdle {
            assertEquals("7654", clipboard.primaryClip?.getItemAt(0)?.text.toString().dialChars())
            assertEquals("983210", state.text.toString())
        }
    }

    @Test fun keypadReplacesSelectionAndBackspacesAtCursor() {
        val state = TextFieldState("+123456", TextRange(5, 2))
        state.insertKey('9')
        assertEquals("+1956", state.text.toString())
        state.backspace()
        assertEquals("+156", state.text.toString())
        state.edit { selection = TextRange(1, 3) }
        state.backspace()
        assertEquals("+6", state.text.toString())
        state.edit { selection = TextRange.Zero }
        state.backspace()
        assertEquals("+6", state.text.toString())
    }

    @Test fun pasteSanitizesOnlyNewTextAndRejectsEmptyReplacement() {
        val state = TextFieldState("*123#")
        ui.setContent { DialNumberField(state) }
        val field = ui.onNodeWithContentDescription("Phone number")
        field.performClick()
        fun paste(text: String) {
            ui.runOnIdle {
                clipboard.setPrimaryClip(ClipData.newPlainText("test", text))
                state.edit { selection = TextRange(1, 4) }
            }
            field.performSemanticsAction(SemanticsActions.PasteText)
            ui.waitForIdle()
        }
        paste("none")
        assertEquals("*123#", state.text.toString())
        paste("2 (34)-5")
        assertEquals("*2345#", state.text.toString())
    }
}
