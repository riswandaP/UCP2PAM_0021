package com.example.ucp2pam_0021.data.remote

import com.example.ucp2pam_0021.data.model.ApiResponse
import com.example.ucp2pam_0021.data.model.Hewan
import com.example.ucp2pam_0021.data.model.HewanRequest
import com.example.ucp2pam_0021.data.model.LoginRequest
import com.example.ucp2pam_0021.data.model.LoginResponse
import com.example.ucp2pam_0021.data.model.RegisterRequest
import com.example.ucp2pam_0021.data.model.RegisterResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface ApiService {

    @POST("auth/login")
    suspend fun login(@Body request: LoginRequest): Response<LoginResponse>

    @POST("auth/register")
    suspend fun register(@Body request: RegisterRequest): Response<RegisterResponse>

    @GET("hewan")
    suspend fun getHewanList(): Response<ApiResponse<List<Hewan>>>

    @GET("hewan/{id}")
    suspend fun getHewan(@Path("id") id: Int): Response<ApiResponse<Hewan>>

    @POST("hewan")
    suspend fun createHewan(@Body request: HewanRequest): Response<ApiResponse<Hewan>>

    @PUT("hewan/{id}")
    suspend fun updateHewan(
        @Path("id") id: Int,
        @Body request: HewanRequest
    ): Response<ApiResponse<Hewan>>

    @DELETE("hewan/{id}")
    suspend fun deleteHewan(@Path("id") id: Int): Response<ApiResponse<Unit>>
}