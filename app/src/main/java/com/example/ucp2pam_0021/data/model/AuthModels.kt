package com.example.ucp2pam_0021.data.model

data class LoginRequest(
    val email: String,
    val password: String
)

data class RegisterRequest(
    val username: String,
    val email: String,
    val password: String
)

data class UserDto(
    val id: String = "",
    val username: String = ""
)

/** Respons login: {message, token, user{id, username}} */
data class LoginResponse(
    val message: String = "",
    val token: String = "",
    val user: UserDto? = null
)

/** Respons register: {message, data: user} */
data class RegisterResponse(
    val message: String = "",
    val data: UserDto? = null
)

/** Bentuk error dari backend: {message} */
data class ErrorResponse(
    val message: String? = null
)