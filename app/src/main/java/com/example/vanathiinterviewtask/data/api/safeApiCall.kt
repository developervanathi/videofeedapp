package com.example.vanathiinterviewtask.data.api
import com.example.vanathiinterviewtask.domain.model.Result
import retrofit2.Response

/**
 * Executes a Retrofit suspend call and wraps the result in a [Result].
 * Handles HTTP errors, empty bodies, and network exceptions uniformly.
 */
suspend fun <T> safeApiCall(call: suspend () -> Response<T>): Result<T> {
    return try {
        val response = call()
        when {
            response.isSuccessful -> {
                val body = response.body()
                if (body != null) {
                    Result.Success(body)
                } else {
                    Result.Error("Empty response body")
                }
            }
            response.code() == 429 -> Result.Error("Rate limit exceeded. Please try again later.")
            response.code() == 401 -> Result.Error("Unauthorized. Check your API key.")
            else -> Result.Error("API error ${response.code()}: ${response.message()}")
        }
    } catch (e: Exception) {
        Result.Error(e.message ?: "Unknown network error")
    }
}