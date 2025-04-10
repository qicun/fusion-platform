package com.raite.crcc.systemui

import android.app.Application
import android.content.res.Configuration
import com.raite.crcc.systemui.utils.Tools
import com.raite.crcc.systemui.utils.logi

class App : Application() {

    companion object {
        @android.annotation.UiContext
        lateinit var mContext: Application
            private set
    }

    override fun onCreate() {
        super.onCreate()
        logi("SystemUIApplication onCreate")
        mContext = this
        Tools.logScreenInfo(this)
        // 初始化--状态栏导航栏UI
        SystemUiMain.getInstance(mContext).start()
    }

    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        SystemUiMain.getInstance(mContext).onConfigurationChanged(newConfig)
        logi("$---换肤改变回调====${newConfig}")
    }
}