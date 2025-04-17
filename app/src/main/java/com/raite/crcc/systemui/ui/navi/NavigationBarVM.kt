/*
 * Copyright (c) <2025>, <zlingsmart technology Corporation>.
 * All rights reserved.
 * The use, copying, distribution, transmission and modification of this file
 * are allowed only with the written authorization of Zlingsmart Technology.
 */

package com.raite.crcc.systemui.ui.navi

import android.content.ComponentName
import android.content.Intent
import android.database.ContentObserver
import android.os.Handler
import android.os.Looper
import android.view.Display
import androidx.lifecycle.ViewModel
import com.raite.crcc.systemui.App
import com.raite.crcc.systemui.config.CctvConfig
import com.raite.crcc.systemui.config.DisplayType
import com.raite.crcc.systemui.config.ScreenConfig
import com.raite.crcc.systemui.config.SettingsConfig
import com.raite.crcc.systemui.config.UpdateType
import com.raite.crcc.systemui.data.system.SystemManagerService
import com.raite.crcc.systemui.data.type.CarriageState
import com.raite.crcc.systemui.data.type.SubDisplayState
import com.raite.crcc.systemui.provider.DisplayContract
import com.raite.crcc.systemui.provider.DisplayUtil
import com.raite.crcc.systemui.ui.subscreen.SubNaviBarInfo
import com.raite.crcc.systemui.utils.Plog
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

    private val mDisplayTypeObserver: DisplayTypeObserver = DisplayTypeObserver()
    private var mSelectDisplayType = DisplayType.DISPLAY_TYPE_NONE
    private var mSelectSubDisplayType = DisplayType.DISPLAY_TYPE_NONE

    fun getLiveData(): SingleLiveData<NaviBarInfo> = mLiveData
    fun getSubLiveData(): SingleLiveData<SubNaviBarInfo> = mSubLiveData

    fun isHvacWindowShow(): Boolean = mHvacWindowShow

    fun isHvacSubWindowShow(): Boolean = mHvacSubWindowShow

    //温度
    private var mTemperature = 28.0f
    private var mTemperatureOffset = 0.5f

    //选中的车厢
    private var mCarriageIndex = 1
    private var mCarriageSelect : CarriageState = CarriageState.MC1
    private val mCarriageList = arrayListOf(
        CarriageState.CentralizedControl,
        CarriageState.MC1,
        CarriageState.T,
        CarriageState.MC2
    )

    /**
     * 调节车厢 -
     */
    fun turnDownMC() {
        if (mCarriageIndex == 0) {
            mCarriageIndex = mCarriageList.size - 1
        } else {
            mCarriageIndex  -= 1
        }
        setCarriage()
    }

    /**
     * 调节车厢 +
     */
    fun turnUpMC() {
        if (mCarriageIndex == mCarriageList.size - 1) {
            mCarriageIndex = 0
        } else {
            mCarriageIndex  += 1
        }
        setCarriage()
    }

    /**
     * 设置车厢
     */
    private fun setCarriage(){
        mCarriageSelect = mCarriageList[mCarriageIndex]
        mLiveData.setValue(
            NaviBarInfo(
                UpdateType.UPDATE_TYPE_CARRIAGE,
                resId = mCarriageSelect.nameRes
            )
        )
        SystemManagerService.mCarriageCarProp.propOps.writeToRemote(mCarriageSelect)
    }

    /**
     * 调节温度 -
     */
    fun turnDownTemp() {
        if (mTemperature > getTemperatureLow()) {
            mTemperature -= mTemperatureOffset
            mLiveData.setValue(
                NaviBarInfo(
                    UpdateType.UPDATE_TYPE_TEMPERATURE,
                )
            )
        }
    }

    /**
     * 调节温度 +
     */
    fun turnUpTemp() {
        if (mTemperature < getTemperatureHi()) {
            mTemperature += mTemperatureOffset
            mLiveData.setValue(
                NaviBarInfo(
                    UpdateType.UPDATE_TYPE_TEMPERATURE,
                )
            )
        }
    }

    fun getTemperature() = mTemperature

    fun getTemperatureHi() = 35F

    fun getTemperatureHiDisplay() = "TOP"

    fun getTemperatureLow() = 16

    fun getTemperatureLowDisplay() = "LOW"

    fun openSettingApp() {
        val intent = Intent(SettingsConfig.ACTION_SYSTEM_FRAGMENT_BRAKE_OPEN)
        intent.component = ComponentName(
            SettingsConfig.SETTINGS_PACKAGE_NAME, SettingsConfig.SETTINGS_CLASS_NAME,
        )
        Tools.openApp(context = mContext, intent, Display.DEFAULT_DISPLAY)
    }

    /**
     * 打开空调页面
     */
    fun openHVAC() {
        val intent = Intent(SettingsConfig.ACTION_SYSTEM_FRAGMENT_HVAC_OPEN)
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

    fun openCCTVDisplay(state: SubDisplayState) {
        mSelectSubDisplayType = state.typeId
        DisplayUtil.updateSubDisplayType(mContext, state.typeId)
        Tools.openApp(
            context = mContext,
            packageName = CctvConfig.CCTV_PACKAGE_NAME,
            className = state.className,
            displayId = ScreenConfig.SECOND_DISPLAY_ID
        )
    }

    private fun checkDisplayType() {
        val newDisplayType = DisplayUtil.getDisplayType(mContext)
        val newSubDisplayType = DisplayUtil.updateSubDisplayType(mContext)
        Plog.i(TAG, "checkDisplayType mSelectDisplayType$mSelectDisplayType "
                + "newDisplayType:$newDisplayType mSelectSubDisplayType$mSelectSubDisplayType "
                + "newSubDisplayType$newSubDisplayType")
        /*if (mSelectDisplayType != newDisplayType) {
            mSelectDisplayType = newDisplayType
            mLiveData.setValue(
                NaviBarInfo(
                    UpdateType.UPDATE_TYPE_DISPLAY,
                    resId = mSelectDisplayType
                )
            )
        }*/
        if (mSelectSubDisplayType != newSubDisplayType) {
            mSelectSubDisplayType = newSubDisplayType
            mLiveData.setValue(
                NaviBarInfo(
                    UpdateType.UPDATE_TYPE_SUB_DISPLAY,
                    resId = mSelectSubDisplayType
                )
            )
        }
    }

    inner class DisplayTypeObserver : ContentObserver(Handler(Looper.getMainLooper())) {
        override fun onChange(selfChange: Boolean) = checkDisplayType()
    }

    init{
        mContext.contentResolver.registerContentObserver(
            DisplayContract.ItemEntry.CONTENT_URI, false, mDisplayTypeObserver
        )
    }
}