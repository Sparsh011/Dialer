package com.sparsh.dialer.ui.home

import android.content.ClipboardManager
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.input.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.InterceptPlatformTextInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sparsh.dialer.util.Fmt
import com.sparsh.dialer.util.rememberHaptics
import kotlinx.coroutines.awaitCancellation

internal fun String.dialChars() = filter { it.isDigit() || it in "+*#" }

internal fun TextFieldState.insertKey(key: Char) = edit {
    val start = selection.min
    replace(start, selection.max, key.toString())
    selection = TextRange(start + 1)
}

internal fun TextFieldState.backspace() = edit {
    val start = if (selection.collapsed) (selection.min - 1).coerceAtLeast(0) else selection.min
    delete(start, selection.max)
    selection = TextRange(start)
}

// Sanitize only inserted text. An invalid paste should not erase the selected number.
@OptIn(ExperimentalFoundationApi::class)
private val dialFilter = InputTransformation {
    changes.forEachChangeReversed { range, _ ->
        if (!range.collapsed) {
            val inserted = asCharSequence().substring(range.min, range.max)
            val cleaned = inserted.dialChars()
            if (cleaned.isEmpty()) revertAllChanges()
            else if (inserted != cleaned) replace(range.min, range.max, cleaned)
        }
    }
}

private fun displayNumber(input: String): String =
    if (input.isEmpty() || '*' in input || '#' in input) input
    else Fmt.number(input).takeIf { it.dialChars() == input } ?: input

// Insert only display separators so Compose maps both selection handles to raw digits.
private val formatting = OutputTransformation {
    displayNumber(toString()).forEachIndexed { i, c ->
        if (i >= length || charAt(i) != c) insert(i, c.toString())
    }
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
internal fun DialNumberField(state: TextFieldState) {
    val input = state.text.toString()
    val area = Modifier.fillMaxWidth().height(64.dp).padding(horizontal = 24.dp)
    if (input.isEmpty()) {
        // Keep the one-gesture paste shortcut when there is nothing to select.
        val context = LocalContext.current
        val haptics = rememberHaptics()
        Box(area.combinedClickable(
            interactionSource = null, indication = null, onClick = {},
            onLongClickLabel = "Paste number",
            onLongClick = {
                val clip = context.getSystemService(ClipboardManager::class.java).primaryClip
                val number = clip?.getItemAt(0)?.coerceToText(context)?.toString().orEmpty().dialChars()
                if (number.isNotEmpty()) {
                    haptics.heavy()
                    state.setTextAndPlaceCursorAtEnd(number)
                }
            },
        ))
        return
    }

    val shown = remember(input) { displayNumber(input) }
    val size = when {
        shown.length <= 12 -> 38.sp
        shown.length <= 16 -> 31.sp
        shown.length <= 20 -> 25.sp
        else -> 20.sp
    }
    Box(area, contentAlignment = Alignment.Center) {
        // Keep Android's selection toolbar and handles without opening a second keypad.
        InterceptPlatformTextInput(interceptor = { _, _ -> awaitCancellation() }) {
            BasicTextField(
                state = state,
                modifier = Modifier.fillMaxWidth().semantics { contentDescription = "Phone number" },
                lineLimits = TextFieldLineLimits.SingleLine,
                inputTransformation = dialFilter,
                outputTransformation = formatting,
                cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                textStyle = TextStyle(
                    fontSize = size, fontWeight = FontWeight.Light, letterSpacing = 0.5.sp,
                    color = MaterialTheme.colorScheme.onSurface, textAlign = TextAlign.Center,
                    textDirection = TextDirection.Ltr,
                ),
            )
        }
    }
}
