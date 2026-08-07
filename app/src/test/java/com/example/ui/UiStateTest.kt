package com.example.ui

import org.junit.Assert.*
import org.junit.Test

/**
 * Unit tests for the UiState sealed interface.
 */
class UiStateTest {

    @Test
    fun uiState_idle_creation() {
        val idleState = UiState.Idle
        
        assertTrue("Idle state should be of type Idle", idleState is UiState.Idle)
    }

    @Test
    fun uiState_loading_creation() {
        val loadingState = UiState.Loading
        
        assertTrue("Loading state should be of type Loading", loadingState is UiState.Loading)
    }

    @Test
    fun uiState_success_creation() {
        val responseText = "Test medical response"
        val isOnline = true
        
        val successState = UiState.Success(responseText, isOnline)
        
        assertTrue("Success state should be of type Success", successState is UiState.Success)
        assertEquals(responseText, (successState as UiState.Success).response)
        assertEquals(isOnline, successState.isModeOnline)
    }

    @Test
    fun uiState_success_withOfflineMode() {
        val responseText = "Offline simulation response"
        val isOnline = false
        
        val successState = UiState.Success(responseText, isOnline)
        
        assertEquals(responseText, (successState as UiState.Success).response)
        assertFalse(successState.isModeOnline)
    }

    @Test
    fun uiState_error_creation() {
        val errorMessage = "Test error message"
        
        val errorState = UiState.Error(errorMessage)
        
        assertTrue("Error state should be of type Error", errorState is UiState.Error)
        assertEquals(errorMessage, (errorState as UiState.Error).errorMessage)
    }

    @Test
    fun uiState_error_emptyMessage() {
        val errorMessage = ""
        
        val errorState = UiState.Error(errorMessage)
        
        assertEquals("", (errorState as UiState.Error).errorMessage)
    }

    @Test
    fun uiState_whenExpression_handling() {
        val states = listOf(
            UiState.Idle,
            UiState.Loading,
            UiState.Success("Response", true),
            UiState.Error("Error occurred")
        )
        
        var idleCount = 0
        var loadingCount = 0
        var successCount = 0
        var errorCount = 0
        
        for (state in states) {
            when (state) {
                is UiState.Idle -> idleCount++
                is UiState.Loading -> loadingCount++
                is UiState.Success -> successCount++
                is UiState.Error -> errorCount++
            }
        }
        
        assertEquals(1, idleCount)
        assertEquals(1, loadingCount)
        assertEquals(1, successCount)
        assertEquals(1, errorCount)
    }
}
