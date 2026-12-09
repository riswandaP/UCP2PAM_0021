package com.example.ucp2pam_0021.data.model

/** Pembungkus respons endpoint hewan: {success, message, data}. */
data class ApiResponse<T>(
    val success: Boolean = false,
    val message: String = "",
    val data: T? = null
)