package com.example.ucp2pam_0021.viewmodel

import com.example.ucp2pam_0021.data.model.HewanRequest
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** Mengembalikan Date jika teks berformat YYYY-MM-DD dan tanggalnya benar-benar ada. */
fun parseTanggal(text: String): Date? {
    if (!Regex("""\d{4}-\d{2}-\d{2}""").matches(text)) return null
    return try {
        SimpleDateFormat("yyyy-MM-dd", Locale.US).apply { isLenient = false }.parse(text)
    } catch (e: Exception) {
        null
    }
}

sealed interface HasilValidasi {
    data class Valid(val request: HewanRequest) : HasilValidasi
    data class Invalid(val pesan: String) : HasilValidasi
}

/** Validasi form hewan yang dipakai bersama oleh halaman Tambah dan Ubah. */
fun validasiHewan(
    nama: String,
    jenis: String,
    tanggalLahir: String,
    harga: String,
    status: String
): HasilValidasi {
    val namaBersih = nama.trim()
    val jenisBersih = jenis.trim()
    val tanggal = tanggalLahir.trim()
    val hargaInt = harga.toIntOrNull()

    return when {
        namaBersih.isBlank() -> HasilValidasi.Invalid("Nama hewan wajib diisi")
        jenisBersih.isBlank() -> HasilValidasi.Invalid("Jenis hewan wajib diisi")
        harga.isBlank() -> HasilValidasi.Invalid("Harga wajib diisi")
        hargaInt == null -> HasilValidasi.Invalid("Harga terlalu besar")
        hargaInt <= 0 -> HasilValidasi.Invalid("Harga harus lebih dari 0")
        tanggal.isNotEmpty() && parseTanggal(tanggal) == null ->
            HasilValidasi.Invalid("Format tanggal harus YYYY-MM-DD, contoh: 2025-03-21")
        tanggal.isNotEmpty() && parseTanggal(tanggal)!!.after(Date()) ->
            HasilValidasi.Invalid("Tanggal lahir tidak boleh di masa depan")
        else -> HasilValidasi.Valid(
            HewanRequest(
                nama = namaBersih,
                jenis = jenisBersih,
                tanggalLahir = tanggal.ifEmpty { null },
                harga = hargaInt,
                status = status
            )
        )
    }
}
