/*
 * Metrolist Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

@file:Suppress("FunctionName")

package com.metrolist.shared.ui.components

import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow

/**
 * Keeps [state] and a hoisted [value] in step. The hoisted value echoes each edit back a frame or more late, so echoes
 * are skipped: writing one into the field would erase the letters typed since.
 */
@Composable
fun SyncTextFieldState(
    state: TextFieldState,
    value: String,
    onValueChange: (String) -> Unit,
) {
    val latestValue by rememberUpdatedState(value)
    val latestOnValueChange by rememberUpdatedState(onValueChange)
    val sentEdits = remember(state) { ArrayDeque<String>() }

    LaunchedEffect(state, value) {
        val echo = sentEdits.indexOf(value)
        if (echo >= 0) {
            repeat(echo + 1) { sentEdits.removeFirst() }
        } else {
            sentEdits.clear()
            if (state.text.toString() != value) state.setTextAndPlaceCursorAtEnd(value)
        }
    }
    LaunchedEffect(state) {
        snapshotFlow { state.text.toString() }.collect { text ->
            if (text != (sentEdits.lastOrNull() ?: latestValue)) {
                sentEdits.addLast(text)
                latestOnValueChange(text)
            }
        }
    }
}
