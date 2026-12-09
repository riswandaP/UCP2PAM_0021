package com.example.ucp2pam_0021

import android.app.Application
import com.example.ucp2pam_0021.data.ContainerApp
import com.example.ucp2pam_0021.data.ContainerDataApp

class TernakApp : Application() {
    lateinit var container: ContainerApp

    override fun onCreate() {
        super.onCreate()
        container = ContainerDataApp(this)
    }
}