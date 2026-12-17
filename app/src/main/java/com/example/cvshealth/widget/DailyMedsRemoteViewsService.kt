package com.example.cvshealth.widget

import android.content.Intent
import android.widget.RemoteViewsService

/** Günlük ilaçlar widget'ı liste servisi. */
class DailyMedsRemoteViewsService : RemoteViewsService() {

    override fun onGetViewFactory(intent: Intent): RemoteViewsService.RemoteViewsFactory =
        DailyMedsWidgetFactory(applicationContext)
}
