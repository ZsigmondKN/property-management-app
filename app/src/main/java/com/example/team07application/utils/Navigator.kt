package com.example.team07application.utils

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.RowScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateListOf

data class NavEntry(
    val title: String,
    val content: @Composable (PaddingValues) -> Unit,
    // Optional composable to render an icon button in the top app bar
    val topButtonIcon: (@Composable () -> Unit)? = null,
    // Optional callback invoked when the top navigation button is clicked
    val topButtonAction: (() -> Unit)? = null,
    // Optional list of composable and callback pairs containing icon buttons and click actions
    val topButtons: (@Composable RowScope.() -> Unit)? = null
)

// This is a basic framework for holding navigation state
class Navigator {
    private val _routeStack = mutableStateListOf<NavEntry>()
    val routeStack: List<NavEntry> get() = _routeStack

    val current: NavEntry? get() = routeStack.lastOrNull()

    // Use this to block back navigation
    // Mutable so callers (UI/pages) can set it when edits are in progress and clear it when discarding.
    var hasPendingChanges: Boolean = false

    // Use this to get to a specific page
    fun to(
        title: String,
        content: @Composable (PaddingValues) -> Unit,
        topButtonIcon: (@Composable () -> Unit)? = null,
        topButtonAction: (() -> Unit)? = null,
        topButtons: (@Composable RowScope.() -> Unit)? = null
    ) {
        _routeStack.add(NavEntry(title, content, topButtonIcon, topButtonAction, topButtons))
    }

    // Use this to simply go back one page
    fun pop() {
        if(_routeStack.isNotEmpty() && !hasPendingChanges) {
            _routeStack.removeAt(_routeStack.lastIndex)
        }
    }

    // Use this to reset the state and go to a specific page
    fun clearTo(
        title: String,
        content: @Composable (PaddingValues) -> Unit,
        topButtonIcon: (@Composable () -> Unit)? = null,
        topButtonAction: (() -> Unit)? = null,
        topButtons: (@Composable RowScope.() -> Unit)? = null
    ) {
        _routeStack.clear()
        to(title, content, topButtonIcon, topButtonAction, topButtons)
    }

    // Update the top button for the current page without pushing a new NavEntry.
    // This lets the page itself register its icon/action when it composes.
    fun updateTopButton(
        topButtonIcon: (@Composable () -> Unit)? = null,
        topButtonAction: (() -> Unit)? = null,
        topButtons: (@Composable RowScope.() -> Unit)? = null
    ) {
        if (_routeStack.isNotEmpty()) {
            val idx = _routeStack.lastIndex
            val current = _routeStack[idx]
            _routeStack[idx] = current.copy(
                topButtonIcon = topButtonIcon,
                topButtonAction = topButtonAction,
                topButtons = topButtons
            )
        }
    }

    // Remove top button from the current page
    fun clearTopButton() {
        if (_routeStack.isNotEmpty()) {
            val idx = _routeStack.lastIndex
            val current = _routeStack[idx]
            if (current.topButtonIcon != null || current.topButtonAction != null || current.topButtons != null) {
                _routeStack[idx] = current.copy(
                    topButtonIcon = null,
                    topButtonAction = null,
                    topButtons = null
                )
            }
        }
    }

    // Invoke the top button action for the current page (if any)
    @Suppress("unused")
    fun clickTopButton() {
        current?.topButtonAction?.invoke()
    }

}