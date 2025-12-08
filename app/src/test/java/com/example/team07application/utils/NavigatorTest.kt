package com.example.team07application.utils

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.runtime.Composable
import org.junit.Assert.*
import org.junit.Test

class NavigatorTest {

    private val dummyContent: @Composable (PaddingValues) -> Unit = { _ -> }
    private val dummyIcon: @Composable () -> Unit = {}

    @Test
    fun testTo_pushesNewEntry_andCurrentReflectsIt() {
        val nav = Navigator()
        nav.to("A", dummyContent)
        assertEquals(1, nav.routeStack.size)
        assertEquals("A", nav.current?.title)

        nav.to("B", dummyContent)
        assertEquals(2, nav.routeStack.size)
        assertEquals("B", nav.current?.title)
    }

    @Test
    fun testPop_removesLastEntry_andHandlesEmpty() {
        val nav = Navigator()
        nav.to("A", dummyContent)
        assertEquals(1, nav.routeStack.size)

        nav.pop()
        assertTrue(nav.routeStack.isEmpty())

        // popping empty stack should successfully do nothing without crashing
        nav.pop()
        assertTrue(nav.routeStack.isEmpty())
    }

    @Test
    fun testClearTo_resetsStack_andPushesSingleEntry() {
        val nav = Navigator()
        nav.to("A", dummyContent)
        nav.to("B", dummyContent)
        assertEquals(2, nav.routeStack.size)

        // Test that clearTo resets the stack with the new entry
        nav.clearTo("C", dummyContent)
        assertEquals(1, nav.routeStack.size)
        assertEquals("C", nav.current?.title)
    }

    @Test
    fun testUpdateTopButton_updatesCurrentEntryOnly_andClickInvokesAction() {
        val nav = Navigator()
        nav.to("A", dummyContent)

        val actionCalled = booleanArrayOf(false)
        val action = { actionCalled[0] = true }

        nav.updateTopButton(topButtonIcon = dummyIcon, topButtonAction = action)

        assertNotNull(nav.current?.topButtonIcon)
        assertNotNull(nav.current?.topButtonAction)
        assertEquals(1, nav.routeStack.size)

        // clicking should invoke the registered action
        nav.clickTopButton()
        assertTrue(actionCalled[0])
    }

    @Test
    fun testClearTopButton_removesButtonFields_whenPresent() {
        val nav = Navigator()
        val actionCalled = booleanArrayOf(false)
        val action = { actionCalled[0] = true }

        nav.to("A", dummyContent, topButtonIcon = dummyIcon, topButtonAction = action)
        assertNotNull(nav.current?.topButtonIcon)
        assertNotNull(nav.current?.topButtonAction)

        // The nav button should be completely removed
        nav.clearTopButton()
        assertNull(nav.current?.topButtonIcon)
        assertNull(nav.current?.topButtonAction)
    }

    @Test
    fun testClearTopButton_noop_whenNoButton() {
        val nav = Navigator()
        nav.to("A", dummyContent)
        assertNull(nav.current?.topButtonIcon)
        assertNull(nav.current?.topButtonAction)

        // should be a no-op when there is no top button
        nav.clearTopButton()
        assertNull(nav.current?.topButtonIcon)
        assertNull(nav.current?.topButtonAction)
    }

    @Test
    fun testClickTopButton_invokesAction_whenPresent_and_noop_whenAbsent() {
        val nav = Navigator()
        val counter = intArrayOf(0)
        // ensure the lambda returns Unit (use '+=' which yields Unit) instead of '++' which returns Int
        val action = { counter[0] += 1 }

        nav.to("A", dummyContent, topButtonIcon = dummyIcon, topButtonAction = action)
        nav.clickTopButton()
        assertEquals(1, counter[0])

        nav.clearTopButton()
        // no-op when absent
        nav.clickTopButton()
        assertEquals(1, counter[0])
    }

    @Test
    fun testOperations_onEmptyStack_areNoOps() {
        val nav = Navigator()

        // these should not throw
        nav.pop()
        nav.updateTopButton(topButtonIcon = dummyIcon, topButtonAction = {})
        nav.clearTopButton()
        nav.clickTopButton()

        assertNull(nav.current)
        assertTrue(nav.routeStack.isEmpty())
    }
}
