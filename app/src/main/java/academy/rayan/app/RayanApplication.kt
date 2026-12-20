package academy.rayan.app

import academy.rayan.app.work.Notifications
import academy.rayan.app.work.Scheduler
import android.app.Application

class RayanApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        Notifications.createChannel(this)
        Scheduler.schedule(this)
    }
}
