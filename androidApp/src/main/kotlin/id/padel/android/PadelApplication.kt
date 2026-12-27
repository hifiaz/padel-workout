package id.padel.android

import android.app.Application
import id.padel.shared.di.androidModule
import id.padel.shared.di.sharedModule
import id.padel.shared.ui.platform.initOpenUrl
import id.padel.shared.ui.platform.initReminder
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin

class PadelApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        initOpenUrl(this)
        initReminder(this)
        startKoin {
            androidContext(this@PadelApplication)
            modules(sharedModule(), androidModule(this@PadelApplication))
        }
    }
}
