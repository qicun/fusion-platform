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
import com.raite.crcc.systemui.provider.DefaultProviderContract
import com.raite.crcc.systemui.provider.DefaultProviderManager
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

    private val mProviderObserver: ContentProviderObserver = ContentProviderObserver()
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
    private var mCarriageSelect : CarriageState = CarriageState.Unknown
    private var mCarriageSelIndex = mCarriageSelect.typeId - 1

    private val mCarriageList = arrayListOf(
        CarriageState.MC1,
        CarriageState.T,
        CarriageState.MC2,
        CarriageState.CentralizedControl,
    )

    /**
     * 调节车厢 -
     */
    fun turnDownMC() {
        if (mCarriageSelIndex <= 0) {
            mCarriageSelIndex = mCarriageList.size - 1
        } else {
            mCarriageSelIndex  -= 1
        }
        setCarriage()
    }

    /**
     * 调节车厢 +
     */
    fun turnUpMC() {
        if (mCarriageSelIndex >= mCarriageList.size - 1) {
            mCarriageSelIndex = 0
        } else {
            mCarriageSelIndex  += 1
        }
        setCarriage()
    }

    /**
     * 设置车厢
     */
    private fun setCarriage(){
        if (mCarriageSelIndex >= 0 && mCarriageSelIndex<= mCarriageList.size - 1) {
            mCarriageSelect = mCarriageList[mCarriageSelIndex]
        } else {
            mCarriageSelect = CarriageState.Unknown
            mCarriageSelIndex = mCarriageSelect.typeId -1
        }

        mLiveData.setValue(
            NaviBarInfo(
                UpdateType.UPDATE_TYPE_CARRIAGE,
                resId = mCarriageSelect.nameRes
            )
        )
        SystemManagerService.mCarriageCarProp.propOps.writeToRemote(mCarriageSelect)
        DefaultProviderManager.setCarriageType(mContext, mCarriageSelect.typeId)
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

    fun getCarriageSelect() = mCarriageSelect

    fun getTemperature() = mTemperature

    fun getTemperatureHi() = 35F

    fun getTemperatureHiDisplay() = "TOP"

    fun getTemperatureLow() = 16

    fun getTemperatureLowDisplay() = "LOW"

    fun openSettingApp() {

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
        DefaultProviderManager.setDisplayType(mContext, DisplayType.DISPLAY_TYPE_HVAC)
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
        DefaultProviderManager.setDisplayType(mContext, DisplayType.DISPLAY_TYPE_INFO)
    }

    fun openCCTVDisplay(state: SubDisplayState) {
        mSelectSubDisplayType = state.typeId
        DefaultProviderManager.setSubDisplayType(mContext, state.typeId)
        Tools.openApp(
            context = mContext,
            packageName = CctvConfig.CCTV_PACKAGE_NAME,
            className = state.className,
            displayId = ScreenConfig.SECOND_DISPLAY_ID
        )
    }

    private fun checkContentProvider() {
        val newDisplayType = DefaultProviderManager.getDisplayType(mContext)
        val newSubDisplayType = DefaultProviderManager.getSubDisplayType(mContext)
        val newCarriageTypeIndex = DefaultProviderManager.getCarriageType(mContext) - 1
        Plog.i(TAG, "checkDisplayType mSelectDisplayType:$mSelectDisplayType "
                + "newDisplayType:$newDisplayType "
                + "mSelectSubDisplayType:$mSelectSubDisplayType "
                + "newSubDisplayType:$newSubDisplayType"
                + "mCarriageSelIndex:$mCarriageSelIndex "
                + "newCarriageTypeIndex:$newCarriageTypeIndex")
        if (mSelectDisplayType != newDisplayType) {
            mSelectDisplayType = newDisplayType
            mLiveData.setValue(
                NaviBarInfo(
                    UpdateType.UPDATE_TYPE_DISPLAY,
                    resId = mSelectDisplayType
                )
            )
        }
        if (mSelectSubDisplayType != newSubDisplayType) {
            mSelectSubDisplayType = newSubDisplayType
            mLiveData.setValue(
                NaviBarInfo(
                    UpdateType.UPDATE_TYPE_SUB_DISPLAY,
                    resId = mSelectSubDisplayType
                )
            )
        }

        if (mCarriageSelIndex != newCarriageTypeIndex) {
            mCarriageSelIndex = newCarriageTypeIndex
            if (mCarriageSelIndex >= 0 && mCarriageSelIndex<= mCarriageList.size - 1) {
                mCarriageSelect = mCarriageList[mCarriageSelIndex]
            } else {
                mCarriageSelect = CarriageState.Unknown
                mCarriageSelIndex = mCarriageSelect.typeId -1
            }
            mLiveData.setValue(
                NaviBarInfo(
                    UpdateType.UPDATE_TYPE_CARRIAGE,
                    resId = mCarriageSelect.nameRes
                )
            )
        }
    }

    inner class ContentProviderObserver : ContentObserver(Handler(Looper.getMainLooper())) {
        override fun onChange(selfChange: Boolean) = checkContentProvider()
    }

    init{
        mContext.contentResolver.registerContentObserver(
            DefaultProviderContract.CONTENT_URI, false, mProviderObserver
        )
    }
}