package com.agilesouthwest.asw_portal

import android.app.Application

class AswPortalApplication: Application() {

    override fun onCreate() {
        super.onCreate()
        Dependencies.init(this)
    }
}