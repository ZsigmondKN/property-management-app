package com.example.team07application.utils

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateListOf

data class NavEntry(
    val title: String,
    val content: @Composable (PaddingValues) -> Unit
)

// This is a basic framework for holding navigation state
class Navigator {
    private val _routeStack = mutableStateListOf<NavEntry>()
    val routeStack: List<NavEntry> get() = _routeStack

    val current: NavEntry? get() = routeStack.lastOrNull()

    // Use this to get to a specific page
    fun to(title: String, content: @Composable (PaddingValues) -> Unit) {
        _routeStack.add(NavEntry(title, content))
    }

    // Use this to simply go back one page
    fun pop() {
        if(_routeStack.isNotEmpty()) {
            _routeStack.removeAt(_routeStack.lastIndex)
        }
    }

    // Use this to reset the state and go to a specific page
    fun clearTo(title: String, content: @Composable (PaddingValues) -> Unit) {
        _routeStack.clear()
        to(title, content)
    }

}