package com.example.ternakku.repositori

import com.example.ternakku.apiservice.TernakApiService
import com.example.ternakku.local.TokenManager
import com.example.ternakku.modeldata.ErrorResponse
import com.example.ternakku.modeldata.Hewan
import com.example.ternakku.modeldata.HewanRequest
import com.example.ternakku.modeldata.LoginRequest
import com.example.ternakku.modeldata.LoginResponse
import com.example.ternakku.modeldata.RegisterRequest
import com.google.gson.Gson
import retrofit2.Response

interface TernakRepository {
    suspend fun login(email: String, password: String): Result<LoginResponse>
    suspend fun register(username: String, email: String, password: String): Result<String>
    suspend fun logout()
    suspend fun getAllHewan(): Result<List<Hewan>>
    suspend fun getHewanById(id: Int): Result<Hewan>
    suspend fun createHewan(request: HewanRequest): Result<Hewan>
    suspend fun updateHewan(id: Int, request: HewanRequest): Result<Hewan>
    suspend fun deleteHewan(id: Int): Result<String>
}

class NetworkTernakRepository(
    private val apiService: TernakApiService,
    private val tokenManager: TokenManager
) : TernakRepository {

    private val gson = Gson()

    private fun <T> parseError(response: Response<T>): String {
        return try {
            val errorBody = response.errorBody()?.string()
            if (!errorBody.isNullOrBlank()) {
                val parsed = gson.fromJson(errorBody, ErrorResponse::class.java)
                when {
                    !parsed.errors.isNullOrEmpty() -> parsed.errors.joinToString("\n") { it.message }
                    !parsed.message.isNullOrBlank() -> parsed.message
                    else -> "Terjadi kesalahan (${response.code()})"
                }
            } else {
                "Terjadi kesalahan jaringan (${response.code()})"
            }
        } catch (e: Exception) {
            "Gagal memproses respons server (${response.code()})"
        }
    }

    override suspend fun login(email: String, password: String): Result<LoginResponse> {
        return try {
            val response = apiService.login(LoginRequest(email, password))
            if (response.isSuccessful && response.body() != null) {
                val body = response.body()!!
                tokenManager.saveSession(body.token, body.user.username)
                Result.success(body)
            } else {
                Result.failure(Exception(parseError(response)))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Tidak dapat terhubung ke server: ${e.localizedMessage}"))
        }
    }

    override suspend fun register(username: String, email: String, password: String): Result<String> {
        return try {
            val response = apiService.register(RegisterRequest(username, email, password))
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!.message)
            } else {
                Result.failure(Exception(parseError(response)))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Tidak dapat terhubung ke server: ${e.localizedMessage}"))
        }
    }

    override suspend fun logout() {
        tokenManager.clearSession()
    }

    override suspend fun getAllHewan(): Result<List<Hewan>> {
        return try {
            val response = apiService.getAllHewan()
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!.data)
            } else {
                Result.failure(Exception(parseError(response)))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Gagal memuat data ternak: ${e.localizedMessage}"))
        }
    }

    override suspend fun getHewanById(id: Int): Result<Hewan> {
        return try {
            val response = apiService.getHewanById(id)
            if (response.isSuccessful && response.body()?.data != null) {
                Result.success(response.body()!!.data!!)
            } else {
                Result.failure(Exception(parseError(response)))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Gagal memuat detail hewan: ${e.localizedMessage}"))
        }
    }

    override suspend fun createHewan(request: HewanRequest): Result<Hewan> {
        return try {
            val response = apiService.createHewan(request)
            if (response.isSuccessful && response.body()?.data != null) {
                Result.success(response.body()!!.data!!)
            } else {
                Result.failure(Exception(parseError(response)))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Gagal menambah data ternak: ${e.localizedMessage}"))
        }
    }

    override suspend fun updateHewan(id: Int, request: HewanRequest): Result<Hewan> {
        return try {
            val response = apiService.updateHewan(id, request)
            if (response.isSuccessful && response.body()?.data != null) {
                Result.success(response.body()!!.data!!)
            } else {
                Result.failure(Exception(parseError(response)))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Gagal memperbarui data ternak: ${e.localizedMessage}"))
        }
    }

    override suspend fun deleteHewan(id: Int): Result<String> {
        return try {
            val response = apiService.deleteHewan(id)
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!.message)
            } else {
                Result.failure(Exception(parseError(response)))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Gagal menghapus data ternak: ${e.localizedMessage}"))
        }
    }
}