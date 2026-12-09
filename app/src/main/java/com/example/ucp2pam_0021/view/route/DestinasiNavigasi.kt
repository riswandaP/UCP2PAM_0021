package com.example.ucp2pam_0021.view.route

interface DestinasiNavigasi {
    val route: String
    val title: String
}

object DestinasiLogin : DestinasiNavigasi {
    override val route = "login"
    override val title = "Login"
}

object DestinasiHome : DestinasiNavigasi {
    override val route = "home"
    override val title = "Daftar Hewan"
}

object DestinasiEntry : DestinasiNavigasi {
    override val route = "entry"
    override val title = "Tambah Hewan"
}