package com.example.ucp2pam_0021.data

import com.example.ucp2pam_0021.data.local.TokenManager
import com.example.ucp2pam_0021.data.model.Hewan
import com.example.ucp2pam_0021.data.model.HewanRequest
import com.example.ucp2pam_0021.data.model.LoginRequest
import com.example.ucp2pam_0021.data.model.LoginResponse
import com.example.ucp2pam_0021.data.model.RegisterRequest
import com.example.ucp2pam_0021.data.model.RegisterResponse
import com.example.ucp2pam_0021.data.remote.ApiService
import com.google.gson.JsonParser
import kotlinx.coroutines.flow.Flow
import retrofit2.Response
import java.io.IOException

interface TernakRepository {
    val token: Flow<String?>
    val username: Flow<String?>

    suspend fun login(email: String, password: String): ApiResult<LoginResponse>
    suspend fun register(username: String, email: String, password: String): ApiResult<RegisterResponse>
    suspend fun logout()

    suspend fun getHewanList(): ApiResult<List<Hewan>>
    suspend fun getHewan(id: Int): ApiResult<Hewan>
    suspend fun createHewan(request: HewanRequest): ApiResult<Hewan>
    suspend fun updateHewan(id: Int, request: HewanRequest): ApiResult<Hewan>
    suspend fun deleteHewan(id: Int): ApiResult<String>
}

class NetworkTernakRepository(
    private val apiService: ApiService,
    private val tokenManager: TokenManager
) : TernakRepository {

    override val token: Flow<String?> = tokenManager.token
    override val username: Flow<String?> = tokenManager.username

    override suspend fun login(email: String, password: String): ApiResult<LoginResponse> {
        val result = safeApiCall { apiService.login(LoginRequest(email, password)) }
        if (result is ApiResult.Success) {
            val body = result.data
            if (body.token.isBlank()) {
                return ApiResult.Error("Token tidak diterima dari server")
            }
            tokenManager.saveSession(body.token, body.user?.username ?: email)
        }
        return result
    }

    override suspend fun register(
        username: String,
        email: String,
        password: String
    ): ApiResult<RegisterResponse> =
        safeApiCall { apiService.register(RegisterRequest(username, email, password)) }

    override suspend fun logout() {
        tokenManager.clearSession()
    }

    override suspend fun getHewanList(): ApiResult<List<Hewan>> =
        when (val r = hewanCall { apiService.getHewanList() }) {
            is ApiResult.Success -> ApiResult.Success(r.data.data ?: emptyList())
            is ApiResult.Error -> r
        }

    override suspend fun getHewan(id: Int): ApiResult<Hewan> =
        when (val r = hewanCall { apiService.getHewan(id) }) {
            is ApiResult.Success -> r.data.data
                ?.let { ApiResult.Success(it) }
                ?: ApiResult.Error("Data hewan tidak ditemukan")
            is ApiResult.Error -> r
        }

    override suspend fun createHewan(request: HewanRequest): ApiResult<Hewan> =
        when (val r = hewanCall { apiService.createHewan(request) }) {
            is ApiResult.Success -> r.data.data
                ?.let { ApiResult.Success(it) }
                ?: ApiResult.Error("Respons server kosong")
            is ApiResult.Error -> r
        }

    override suspend fun updateHewan(id: Int, request: HewanRequest): ApiResult<Hewan> =
        when (val r = hewanCall { apiService.updateHewan(id, request) }) {
            is ApiResult.Success -> r.data.data
                ?.let { ApiResult.Success(it) }
                ?: ApiResult.Error("Respons server kosong")
            is ApiResult.Error -> r
        }

    override suspend fun deleteHewan(id: Int): ApiResult<String> =
        when (val r = hewanCall { apiService.deleteHewan(id) }) {
            is ApiResult.Success -> ApiResult.Success(r.data.message)
            is ApiResult.Error -> r
        }

    /**
     * Khusus endpoint yang butuh token: kalau server membalas 401/403
     * (token hilang, salah, atau kedaluwarsa), sesi dihapus sehingga
     * aplikasi otomatis kembali ke halaman Login.
     */
    private suspend fun <T> hewanCall(call: suspend () -> Response<T>): ApiResult<T> {
        val result = safeApiCall(call)
        if (result is ApiResult.Error && (result.code == 401 || result.code == 403)) {
            tokenManager.clearSession()
            return ApiResult.Error("Sesi berakhir, silakan login kembali", result.code)
        }
        return result
    }
}

private suspend fun <T> safeApiCall(call: suspend () -> Response<T>): ApiResult<T> {
    return try {
        val response = call()
        if (response.isSuccessful) {
            val body = response.body()
            if (body != null) {
                ApiResult.Success(body)
            } else {
                ApiResult.Error("Respons kosong dari server", response.code())
            }
        } else {
            val message = parseErrorMessage(response.errorBody()?.string())
                ?: "Terjadi kesalahan (kode ${response.code()})"
            ApiResult.Error(message, response.code())
        }
    } catch (e: IOException) {
        ApiResult.Error("Tidak dapat terhubung ke server. Pastikan backend sudah berjalan.")
    } catch (e: Exception) {
        ApiResult.Error(e.message ?: "Terjadi kesalahan tidak terduga")
    }
}

/** Backend membalas error sebagai {message} atau {errors:[{msg}]} (validasi register). */
private fun parseErrorMessage(raw: String?): String? {
    if (raw.isNullOrBlank()) return null
    return try {
        val obj = JsonParser.parseString(raw).asJsonObject
        when {
            obj.has("message") && !obj.get("message").isJsonNull ->
                obj.get("message").asString
            obj.has("errors") && obj.get("errors").isJsonArray -> {
                val arr = obj.getAsJsonArray("errors")
                if (arr.size() > 0) arr.get(0).asJsonObject.get("msg").asString else null
            }
            else -> null
        }
    } catch (e: Exception) {
        null
    }
}