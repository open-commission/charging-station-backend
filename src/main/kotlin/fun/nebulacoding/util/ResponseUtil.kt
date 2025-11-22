package `fun`.nebulacoding.util

import kotlinx.serialization.Serializable

@Serializable
data class ApiResponse<T>(
    val code: Int,
    val msg: String,
    val data: T?
)

object ResponseUtil {
    fun <T> success(data: T?, message: String = "Success"): ApiResponse<T> {
        return ApiResponse(
            code = 200,
            msg = message,
            data = data
        )
    }
    
    fun <T> error(code: Int = 500, message: String = "Internal Server Error", data: T? = null): ApiResponse<T> {
        return ApiResponse(
            code = code,
            msg = message,
            data = data
        )
    }
    
    fun <T> notFound(message: String = "Not Found"): ApiResponse<T> {
        return ApiResponse(
            code = 404,
            msg = message,
            data = null
        )
    }
    
    fun <T> badRequest(message: String = "Bad Request"): ApiResponse<T> {
        return ApiResponse(
            code = 400,
            msg = message,
            data = null
        )
    }
    
    fun <T> created(data: T?, message: String = "Created"): ApiResponse<T> {
        return ApiResponse(
            code = 201,
            msg = message,
            data = data
        )
    }
}