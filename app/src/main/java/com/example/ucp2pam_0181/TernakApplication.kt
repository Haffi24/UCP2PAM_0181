package com.example.ucp2pam_0181

import android.app.Application
import com.example.ucp2pam_0181.repositori.ContainerApp
import com.example.ucp2pam_0181.repositori.DefaultContainerApp

class TernakApplication : Application() {
    lateinit var container: ContainerApp

    override fun onCreate() {
        super.onCreate()
        container = DefaultContainerApp(this)
    }
}