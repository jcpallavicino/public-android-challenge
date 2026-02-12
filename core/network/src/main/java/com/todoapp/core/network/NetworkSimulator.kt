package com.todoapp.core.network

import com.todoapp.core.common.Result
import kotlinx.coroutines.delay
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.random.Random

/**
 * Simulates network operations with random delays and failures.
 * Success rate: 75%
 * Delay range: 500ms - 2500ms
 */
@Singleton
class NetworkSimulator @Inject constructor() {

    companion object {
        private const val MIN_DELAY_MS = 500L
        private const val MAX_DELAY_MS = 2500L
        private const val SUCCESS_RATE = 0.75
    }

    /**
     * Simulates a network call with random delay and potential failure.
     * @param operation The operation to execute if the network call succeeds
     * @return Result wrapping the operation result or error
     */
    suspend fun <T> simulateNetworkCall(operation: suspend () -> T): Result<T> {
        return try {
            // Random delay between 500ms and 2500ms
            val delay = Random.nextLong(MIN_DELAY_MS, MAX_DELAY_MS + 1)
            delay(delay)

            // 75% success rate
            val isSuccess = Random.nextDouble() < SUCCESS_RATE
            
            if (isSuccess) {
                val result = operation()
                Result.Success(result)
            } else {
                Result.Error(NetworkException("Network call failed"))
            }
        } catch (e: Exception) {
            Result.Error(e)
        }
    }
}

/**
 * Custom exception for network failures
 */
class NetworkException(message: String) : Exception(message)
