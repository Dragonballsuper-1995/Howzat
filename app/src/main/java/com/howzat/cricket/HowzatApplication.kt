package com.howzat.cricket

import android.app.Application
import com.howzat.cricket.widget.WidgetRefreshWorker

class HowzatApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        WidgetRefreshWorker.schedulePeriodic(this)
    }
}
