package com.listenai.describe

import android.app.Application
import android.content.Context
import com.listenai.describe.engine.LlamaEngineController

/**
 * App-level singleton holder. Owns the one warm [LlamaEngineController]
 * instance shared across the share-target Activity and the
 * accessibility service, so neither has to reload weights on its own
 * and both serialize through the same native handle.
 */
class DescribeApplication : Application() {

    lateinit var engineController: LlamaEngineController
        private set

    override fun onCreate() {
        super.onCreate()
        engineController = LlamaEngineController()
        // In-app updates (RatingKit-Android :update): Play's update dialog at a calm moment (a finished description, then the
        // home screen idle again), behind the remote flag kreativekoala.llc/app-flags/<pkg>.json (missing = off), and the WhatsNew
        // card (:whatsnew, started here). The app has no analytics: events go to the device log only (adb logcat -s UpdateEvents).
        com.kreativekoala.update.InAppUpdate.init(this, com.kreativekoala.update.InAppUpdate.Config(
            analytics = { name, params -> android.util.Log.i("UpdateEvents", "$name $params") },
        ))
        // "Enjoying ReadAloud Describe?" (RatingKit-Android :enjoy): EmailSink, nothing is sent unless the person emails it. See EnjoyPrompt.
        com.kreativekoala.enjoy.Enjoy.init(this, com.kreativekoala.enjoy.Enjoy.Config(appName = getString(R.string.app_name), sink = com.kreativekoala.enjoy.EmailSink(EnjoyPrompt.SUPPORT_EMAIL)))
    }

    companion object {
        fun engineController(context: Context): LlamaEngineController =
            (context.applicationContext as DescribeApplication).engineController
    }
}
