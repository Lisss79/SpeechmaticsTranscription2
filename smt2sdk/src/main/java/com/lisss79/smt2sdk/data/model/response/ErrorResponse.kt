package com.lisss79.smt2sdk.data.model.response

import androidx.annotation.Keep
import kotlinx.serialization.Serializable
import java.net.HttpURLConnection

@Serializable
@Keep
data class ErrorResponse(
    val code: Int,
    val error: String,
    val detail: String? = null,
) {
    companion object {
        fun unauthorized() = ErrorResponse(
            code = HttpURLConnection.HTTP_UNAUTHORIZED,
            error = "unauthorized",
            detail = ""
        )

        fun unknown(code: Int) = ErrorResponse(
            code = code,
            error = "unknown",
            detail = ""
        )
    }
}
