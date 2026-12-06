package com.example.mylocalai.data.remote

import okhttp3.MediaType.Companion.toMediaType
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response

class ApiErrorTest {

    private fun httpError(code: Int, body: String): HttpException =
        HttpException(
            Response.error<Unit>(
                code,
                body.toResponseBody("application/json".toMediaType()),
            ),
        )

    @Test
    fun conflict_preservesServerDetail() {
        val detail = "The last tool operation may have been interrupted. " +
            "Inspect the task workspace and events, then resume with a short reconciliation note."
        val error = ApiError.from(httpError(409, """{"detail":"$detail"}"""))

        assertEquals(409, error.status)
        assertEquals(detail, error.message)
    }

    @Test
    fun capacityError_preservesServerDetail() {
        val detail = "Task capacity reached (2 running). Retry after a task completes."
        val error = ApiError.from(httpError(429, """{"detail":"$detail"}"""))

        assertEquals(429, error.status)
        assertEquals(detail, error.message)
    }

    @Test
    fun conflict_withoutBody_fallsBackToGenericMessage() {
        val error = ApiError.from(httpError(409, ""))

        assertEquals(409, error.status)
        assertEquals("Conflict on the server (HTTP 409).", error.message)
    }
}
