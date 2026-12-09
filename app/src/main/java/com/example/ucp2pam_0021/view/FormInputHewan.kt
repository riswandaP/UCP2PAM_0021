package com.example.ucp2pam_0021.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp

/** Form hewan yang dipakai bersama oleh halaman Tambah (Entry) dan Ubah (Edit). */
@Composable
fun FormInputHewan(
    nama: String,
    jenis: String,
    tanggalLahir: String,
    harga: String,
    status: String,
    enabled: Boolean,
    onNamaChange: (String) -> Unit,
    onJenisChange: (String) -> Unit,
    onTanggalChange: (String) -> Unit,
    onHargaChange: (String) -> Unit,
    onStatusChange: (String) -> Unit,
    onDone: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        OutlinedTextField(
            value = nama,
            onValueChange = onNamaChange,
            label = { Text("Nama hewan") },
            singleLine = true,
            enabled = enabled,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = jenis,
            onValueChange = onJenisChange,
            label = { Text("Jenis (contoh: Sapi, Kambing)") },
            singleLine = true,
            enabled = enabled,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = tanggalLahir,
            onValueChange = onTanggalChange,
            label = { Text("Tanggal lahir (opsional)") },
            placeholder = { Text("YYYY-MM-DD") },
            singleLine = true,
            enabled = enabled,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = harga,
            onValueChange = onHargaChange,
            label = { Text("Harga (Rp)") },
            singleLine = true,
            enabled = enabled,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Number,
                imeAction = ImeAction.Done
            ),
            keyboardActions = KeyboardActions(onDone = { onDone() }),
            modifier = Modifier.fillMaxWidth()
        )

        Text("Status", style = MaterialTheme.typography.labelLarge)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(
                selected = status == "tersedia",
                onClick = { onStatusChange("tersedia") },
                enabled = enabled,
                label = { Text("Tersedia") }
            )
            FilterChip(
                selected = status == "terjual",
                onClick = { onStatusChange("terjual") },
                enabled = enabled,
                label = { Text("Terjual") }
            )
        }
    }
}
