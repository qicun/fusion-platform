/*
 * Copyright (c) <2025>, <zlingsmart technology Corporation>.
 * All rights reserved.
 * The use, copying, distribution, transmission and modification of this file
 * are allowed only with the written authorization of Zlingsmart Technology.
 */

package com.raite.crcc.systemui.ui.navi

import android.content.ComponentName
import android.content.Intent
import android.view.Display
import androidx.lifecycle.ViewModel
import com.raite.crcc.systemui.App
import com.raite.crcc.systemui.config.SettingsConfig
import com.raite.crcc.systemui.ui.subscreen.SubNaviBarInfo
import com.raite.crcc.systemui.utils.SingleLiveData
import com.raite.crcc.systemui.utils.Tools

/**
 * @Author lsh
 * @Date 2023/8/14 15:40
 * @Description
 */
class NavigationBarVM : ViewModel() {

    private val TAG = "NavigationBarVM"
    private var mLiveData: SingleLiveData<NaviBarInfo> = SingleLiveData()
    private var mSubLiveData: SingleLiveData<SubNaviBarInfo> = SingleLiveData()
    private var mHvacWindowShow = false
    private var mHvacSubWindowShow = false
    private var mContext = App.mContext

    fun getLiveData(): SingleLiveData<NaviBarInfo> = mLiveData
    fun getSubLiveData(): SingleLiveData<SubNaviBarInfo> = mSubLiveData

    fun isHvacWindowShow(): Boolean = mHvacWindowShow

    fun isHvacSubWindowShow(): Boolean = mHvacSubWindowShow


    /**
     * 调节温度 -
     */
    fun turnDownTemp() {
    }

    /**
     * 调节温度 +
     */
    fun turnUpTemp() {
    }

    fun getTemperature() = 22.5F

    fun getTemperatureHi() = 35F

    fun getTemperatureHiDisplay() = "TOP"

    fun getTemperatureLow() = 16

    fun getTemperatureLowDisplay() = "LOW"

    fun openSettingApp() {
        val intent = Intent(SettingsConfig.ACTION_SYSTEM_FRAGMENT_OPEN)
        intent.component = ComponentName(
            SettingsConfig.SETTINGS_PACKAGE_NAME, SettingsConfig.SETTINGS_CLASS_NAME,
        )
        Tools.openApp(context = mContext, intent, Display.DEFAULT_DISPLAY)
    }

    /**
     * 打开系统帮助页面
     */
    fun openSettingHelp() {
        val intent = Intent(SettingsConfig.ACTION_HELP_FRAGMENT_OPEN)
        intent.component = ComponentName(
            SettingsConfig.SETTINGS_PACKAGE_NAME, SettingsConfig.SETTINGS_HELP_ACTIVITY_CLASS_NAME,
        )
        Tools.openApp(context = mContext, intent, Display.DEFAULT_DISPLAY)
    }
}