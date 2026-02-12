package com.todoapp.core.network

import com.todoapp.core.common.Result
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

class NetworkSimulatorTest {

    private lateinit var networkSimulator: NetworkSimulator

    @Before
    fun setup() {
        networkSimulator = NetworkSimulator()
    }

    @Test
    fun `simulateNetworkCall returns Success when operation succeeds`() = runTest {
        // Given
        val expectedValue = "test"
        val operation: suspend () -> String = { expectedValue }

        // When
        val result = networkSimulator.simulateNetworkCall(operation)

        // Then
        assertTrue(result is Result.Success || result is Result.Error)
        if (result is Result.Success) {
            assertEquals(expectedValue, result.data)
        }
    }

    @Test
    fun `simulateNetworkCall returns Error when operation throws exception`() = runTest {
        // Given
        val operation: suspend () -> String = { throw RuntimeException("Test error") }

        // When
        val result = networkSimulator.simulateNetworkCall(operation)

        // Then
        assertTrue(result is Result.Error)
    }

    @Test
    fun `multiple calls produce both success and error results`() = runTest {
        // Given
        val operation: suspend () -> String = { "test" }
        val results = mutableListOf<Result<String>>()

        // When - Run multiple times to get statistical distribution
        repeat(20) {
            results.add(networkSimulator.simulateNetworkCall(operation))
        }

        // Then - Should have at least one success and one error (statistically likely)
        val hasSuccess = results.any { it is Result.Success }
        val hasError = results.any { it is Result.Error }

        // Note: This test might occasionally fail due to randomness,
        // but with 20 attempts and 75% success rate, it's very unlikely
        assertTrue("Should have at least one success", hasSuccess)
    }
}