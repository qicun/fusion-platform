/*
 * Copyright (c) <2025>, <zlingsmart technology Corporation>.
 * All rights reserved.
 * The use, copying, distribution, transmission and modification of this file
 * are allowed only with the written authorization of Zlingsmart Technology.
 */

package com.raite.crcc.systemui

import android.app.Application
import android.content.res.Configuration
import com.raite.crcc.cluster.ui.emergency.EmergencyViewWindow
import com.raite.crcc.common.data.type.SwitchState
import com.raite.crcc.systemui.data.network.NetworkManagerService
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

        BuildInfo.run {
            // ignore
        }

        Tools.logScreenInfo(this)
        // 初始化--状态栏导航栏UI
        SystemUiMain.getInstance(mContext).start()
        //紧急仪表
        EmergencyViewWindow.run {
            logi("preload EmergencyViewWindow")
        }
        //暂时设置网络配置完成
        NetworkManagerService.setNetworkConfigComplete(SwitchState.On)
    }

    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        SystemUiMain.getInstance(mContext).onConfigurationChanged(newConfig)
        logi("$---换肤改变回调====${newConfig}")
    }
}