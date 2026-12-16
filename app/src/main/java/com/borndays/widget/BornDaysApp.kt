package com.borndays.widget

import android.app.Application
import com.borndays.widget.widget.WidgetRefreshScheduler

class BornDaysApp : Application() {
    override fun onCreate() {
        super.onCreate()
        WidgetRefreshScheduler.scheduleAll(this)
    }
}
