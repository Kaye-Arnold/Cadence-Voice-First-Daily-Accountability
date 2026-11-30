package com.cadence.accountability

import android.app.Application
import com.cadence.accountability.notify.NotificationHelper

class CadenceApp : Application() {
    override fun onCreate() { super.onCreate(); NotificationHelper.ensureChannel(this) }
}
