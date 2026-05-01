package com.example.navalbattle

import android.app.Application
import com.example.navalbattle.di.appModule
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin

class NavalBattleApp : Application() {
    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidContext(this@NavalBattleApp)
            modules(appModule)
        }
    }
}