package com.example.ucp2pam_0021.data.model

import com.google.gson.annotations.SerializedName

data class Hewan(
    val id: Int = 0,
    val nama: String = "",
    val jenis: String = "",
    @SerializedName("tanggal_lahir")
    val tanggalLahir: String? = null,
    val harga: Int = 0,
    val status: String = "tersedia"
)

/** Body untuk POST (tambah) dan PUT (ubah). */
data class HewanRequest(
    val nama: String,
    val jenis: String,
    @SerializedName("tanggal_lahir")
    val tanggalLahir: String?,
    val harga: Int,
    val status: String
)