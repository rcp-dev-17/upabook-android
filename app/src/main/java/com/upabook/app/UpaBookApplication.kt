package com.upabook.app

import android.app.Application
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.upabook.app.work.ReminderWorker
import java.util.concurrent.TimeUnit

class UpaBookApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        val request = PeriodicWorkRequestBuilder<ReminderWorker>(24, TimeUnit.HOURS).build()
        WorkManager.getInstance(this).enqueueUniquePeriodicWork(
            "upabook-reminders",
            ExistingPeriodicWorkPolicy.UPDATE,
            request,
        )
    }
}
