package com.example.cafe_management_app

import android.app.Application
import com.example.cafe_management_app.data.local.CafeDatabase

class CafeApplication : Application() {

    lateinit var database: CafeDatabase
        private set

    override fun onCreate() {
        super.onCreate()
        database = CafeDatabase.getInstance(this)
    }
}
