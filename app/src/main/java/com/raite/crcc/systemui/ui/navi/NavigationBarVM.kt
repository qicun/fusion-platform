/*
 * Copyright (c) <2025>, <zlingsmart technology Corporation>.
 * All rights reserved.
 * The use, copying, distribution, transmission and modification of this file
 * are allowed only with the written authorization of Zlingsmart Technology.
 */

package com.raite.crcc.systemui.ui.navi

import android.content.Intent
import android.database.ContentObserver
import android.os.Handler
import android.os.Looper
import android.view.Display
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.raite.crcc.common.util.LogUtil
import com.raite.crcc.systemui.App
import com.raite.crcc.systemui.config.CctvConfig
import com.raite.crcc.systemui.config.DisplayType
import com.raite.crcc.systemui.config.ScreenConfig
import com.raite.crcc.systemui.config.UpdateType
import com.raite.crcc.systemui.config.UserConfig
import com.raite.crcc.systemui.data.hvac.HvacManagerService
import com.raite.crcc.systemui.data.hvac.HvacManagerService.HVAC_DEFAULT_TEMP
import com.raite.crcc.systemui.data.type.CarriageState
import com.raite.crcc.systemui.data.type.DisplayState
import com.raite.crcc.systemui.data.type.SubDisplayState
import com.raite.crcc.systemui.provider.DefaultProviderContract.KEY_CARRIAGE_TYPE
import com.raite.crcc.systemui.provider.DefaultProviderContract.KEY_DISPLAY_TYPE
import com.raite.crcc.systemui.provider.DefaultProviderContract.KEY_SUB_DISPLAY_TYPE
import com.raite.crcc.systemui.provider.DefaultProviderContract.getProviderChangeUri
import com.raite.crcc.systemui.provider.DefaultProviderManager
import com.raite.crcc.systemui.ui.subscreen.SubNaviBarInfo
import com.raite.crcc.systemui.utils.KeyEventUtil
import com.raite.crcc.systemui.utils.Plog
import com.raite.crcc.systemui.utils.SingleLiveData
import com.raite.crcc.systemui.utils.Tools
import com.raite.crcc.systemui.utils.getGlobalInt
import com.raite.crcc.systemui.utils.getUserLevelUri
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

/**
 * @Author lsh
 * @Date 2023/8/14 15:40
 * @Description
 */
class NavigationBarVM : ViewModel() {

    companion object {
        private const val TAG = "NavigationBarVM"
    }
    private var mLiveData: SingleLiveData<NaviBarInfo> = SingleLiveData()
    private var mSubLiveData: SingleLiveData<SubNaviBarInfo> = SingleLiveData()
    private val mUserLevelObserver: UserLevelObserver = UserLevelObserver()
    private var mHvacWindowShow = false
    private var mHvacSubWindowShow = false
    private var mContext = App.mContext

    private var mSelectDisplayType = DisplayType.DISPLAY_TYPE_NONE
    private var mSelectSubDisplayType = DisplayType.DISPLAY_TYPE_NONE

    fun getLiveData(): SingleLiveData<NaviBarInfo> = mLiveData
    fun getSubLiveData(): SingleLiveData<SubNaviBarInfo> = mSubLiveData

    private val mObserverMaps = mapOf(
        KEY_DISPLAY_TYPE to object : ContentObserver(Handler(Looper.getMainLooper())) {
            override fun onChange(selfChange: Boolean) = checkDisplayProvider()
        },
        KEY_SUB_DISPLAY_TYPE to object : ContentObserver(Handler(Looper.getMainLooper())) {
            override fun onChange(selfChange: Boolean) = checkSubDisplayProvider()
        },
        KEY_CARRIAGE_TYPE to object : ContentObserver(Handler(Looper.getMainLooper())) {
            override fun onChange(selfChange: Boolean) = checkCarriageProvider()
        }
    )

    fun isHvacWindowShow(): Boolean = mHvacWindowShow

    fun isHvacSubWindowShow(): Boolean = mHvacSubWindowShow

    //温度
    private var mTemperatureMC1 = HVAC_DEFAULT_TEMP
    private var mTemperatureT = HVAC_DEFAULT_TEMP
    private var mTemperatureMC2 = HVAC_DEFAULT_TEMP
    private var mTemperature = HVAC_DEFAULT_TEMP
    private val mTemperatureOffset = 0.5f

    //选中的车厢
    private var mCarriageSelect : CarriageState = CarriageState.MC1
    private var mCarriageSelIndex = mCarriageSelect.typeId - 1

    private val mCarriageList = arrayListOf(
        CarriageState.MC1,
        CarriageState.T,
        CarriageState.MC2,
        CarriageState.ALL,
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
        updateCarriage()
        DefaultProviderManager.setCarriageType(mContext, mCarriageSelect.typeId)
    }

    /**
     * 设置选中的车厢和对应温度
     */
    private fun updateCarriage(){
        if (mCarriageSelIndex >= 0 && mCarriageSelIndex<= mCarriageList.size - 1) {
            mCarriageSelect = mCarriageList[mCarriageSelIndex]
        } else {
            mCarriageSelect = CarriageState.MC1
            mCarriageSelIndex = mCarriageSelect.typeId -1
        }

        mLiveData.setValue(
            NaviBarInfo(
                UpdateType.UPDATE_TYPE_CARRIAGE,
                resId = mCarriageSelect.nameRes
            )
        )
        mTemperature = when (mCarriageSelect) {
            CarriageState.MC1 -> mTemperatureMC1
            CarriageState.T -> mTemperatureT
            CarriageState.MC2 -> mTemperatureMC2
            else -> HVAC_DEFAULT_TEMP
        }
        mLiveData.setValue(NaviBarInfo(UpdateType.UPDATE_TYPE_TEMPERATURE))
    }

    /**
     * 调节温度 -
     */
    fun turnDownTemp() {
        setTemp(mTemperature - mTemperatureOffset)
    }

    /**
     * 调节温度 +
     */
    fun turnUpTemp() {
        setTemp(mTemperature + mTemperatureOffset)
    }

    /**
     * 长按自动调节温度-
     */
    fun autoTurnDownTemp() {
        autoTurnTemp(-mTemperatureOffset)
    }

    /**
     * 长按自动调节温度+
     */
    fun autoTurnUpTemp() {
        autoTurnTemp(mTemperatureOffset)
    }

    private val AUTO_INTERVAL = 200L //自旋间隔，毫秒
    private var mInterval = AUTO_INTERVAL
    private var mAutoTurnTempJob: Job? = null
    private fun autoTurnTemp(temperatureOffset: Float) {
        LogUtil.d(TAG, "autoTurnTemp: $temperatureOffset")
        mAutoTurnTempJob = viewModelScope.launch {
            while (mTemperature in getTemperatureLow()..getTemperatureHi()) {
                setTemp(mTemperature + temperatureOffset)
                //每次自旋间隔递减(加速效果)，最小间隔50毫秒
                mInterval = (mInterval * 0.9).toLong().coerceAtLeast(50L)
                delay(mInterval)
            }
        }
    }

    /**
     * 取消自动调节
     */
    fun cancelAutoTurnTemp() {
        LogUtil.d(TAG, "cancelAutoTurnTemp")
        mAutoTurnTempJob?.cancel()
        mInterval = AUTO_INTERVAL
    }

    /**
     * 设置温度
     */
    private fun setTemp(temp: Float){
        Plog.i(TAG,  "setTemp mTemperature:$mTemperature")
        val tempCheck = checkTemperature(temp)
        if (mTemperature != tempCheck) {
            mTemperature = tempCheck
            mLiveData.setValue(NaviBarInfo(UpdateType.UPDATE_TYPE_TEMPERATURE))
            HvacManagerService.setCurrentZoneTemperature(mCarriageSelect, mTemperature)
        }
    }

    private fun checkTemperature(temp: Float): Float {
        if (temp < getTemperatureLow()) {
            return getTemperatureLow()
        }
        if (temp > getTemperatureHi()) {
            return getTemperatureHi()
        }
        return temp
    }

    fun getDisplayTypeSelect() = mSelectDisplayType

    fun getSubDisplayTypeSelect() = mSelectSubDisplayType

    fun getCarriageSelect() = mCarriageSelect

    fun getTemperature() = mTemperature

    fun getTemperatureHi() = 50.0F

    fun getTemperatureLow() = 0.0f

    fun goHome(displayId: Int) {
        KeyEventUtil.backHome(displayId)
        DefaultProviderManager.setDisplayType(mContext, DisplayType.DISPLAY_TYPE_HOME)
    }

    /**
     * 打开主屏页面
     */
    fun openControllerDisplay(state: DisplayState) {
        val intent = Intent(state.classAction)
        Tools.openApp(context = mContext, intent, Display.DEFAULT_DISPLAY)
        DefaultProviderManager.setDisplayType(mContext, state.typeId)
    }

    /**
     * 打开副屏页面
     */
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

    private fun checkDisplayProvider() {
        val newDisplayType = DefaultProviderManager.getDisplayType(mContext)
        Plog.i(TAG, "checkDisplayProvider mSelectDisplayType:$mSelectDisplayType "
                + "newDisplayType:$newDisplayType")
        if (mSelectDisplayType != newDisplayType) {
            mSelectDisplayType = newDisplayType
            mLiveData.setValue(
                NaviBarInfo(
                    UpdateType.UPDATE_TYPE_DISPLAY,
                    resId = mSelectDisplayType
                )
            )
        }
    }

    private fun checkSubDisplayProvider() {
        val newSubDisplayType = DefaultProviderManager.getSubDisplayType(mContext)
        Plog.i(TAG, "checkSubDisplayProvider mSelectSubDisplayType:$mSelectSubDisplayType "
                + "newSubDisplayType:$newSubDisplayType")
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

    private fun checkCarriageProvider() {
        val newCarriageTypeIndex = DefaultProviderManager.getCarriageType(mContext) - 1
        Plog.i(TAG, "checkCarriageProvider mCarriageSelIndex:$mCarriageSelIndex "
                + "newCarriageTypeIndex:$newCarriageTypeIndex")

        if (mCarriageSelIndex != newCarriageTypeIndex) {
            mCarriageSelIndex = newCarriageTypeIndex
            updateCarriage()
        }
    }

    init{
        mObserverMaps.forEach { (key, observer) ->
            mContext.contentResolver.registerContentObserver(
                getProviderChangeUri(key), false, observer
            )
        }
        mContext.contentResolver.registerContentObserver(
            getUserLevelUri(),
            false,
            mUserLevelObserver
        )
        checkDisplayProvider()
        checkSubDisplayProvider()
        checkCarriageProvider()
        viewModelScope.launch {
            launch {
                HvacManagerService.passengerZoneTempRow1CarProp.propOps.read.collectLatest {
                    Plog.i(TAG,  "passengerZoneTempRow1CarProp collectLatest:$it")
                    mTemperatureMC1 = it.value?.value ?: HVAC_DEFAULT_TEMP
                    if (mCarriageSelect == CarriageState.MC1 && mTemperature != mTemperatureMC1) {
                        mTemperature = mTemperatureMC1
                        mLiveData.setValue(NaviBarInfo(UpdateType.UPDATE_TYPE_TEMPERATURE))
                    }
                }
            }

            launch {
                HvacManagerService.passengerZoneTempRow2CarProp.propOps.read.collectLatest {
                    Plog.i(TAG,  "passengerZoneTempRow2CarProp collectLatest:$it")
                    mTemperatureT = it.value?.value ?: HVAC_DEFAULT_TEMP
                    if (mCarriageSelect == CarriageState.T && mTemperature != mTemperatureT) {
                        mTemperature = mTemperatureT
                        mLiveData.setValue(NaviBarInfo(UpdateType.UPDATE_TYPE_TEMPERATURE))
                    }
                }
            }

            launch {
                HvacManagerService.passengerZoneTempRow3CarProp.propOps.read.collectLatest {
                    Plog.i(TAG,  "passengerZoneTempRow3CarProp collectLatest:$it")
                    mTemperatureMC2 = it.value?.value ?: HVAC_DEFAULT_TEMP
                    if (mCarriageSelect == CarriageState.MC2 && mTemperature != mTemperatureMC2) {
                        mTemperature = mTemperatureMC2
                        mLiveData.setValue(NaviBarInfo(UpdateType.UPDATE_TYPE_TEMPERATURE))
                    }
                }
            }
        }
    }

    inner class UserLevelObserver : ContentObserver(Handler(Looper.getMainLooper())) {
        override fun onChange(selfChange: Boolean) {
            val level =
                mContext.getGlobalInt(UserConfig.SETTINGS_USER_LEVEL, UserConfig.USER_LEVEL_3)
            LogUtil.d(TAG, "User level change level=$level")
            mLiveData.setValue(
                NaviBarInfo(
                    UpdateType.UPDATE_TYPE_USER_LEVEL,
                    value1 = level
                )
            )
        }
    }

    override fun onCleared() {
        super.onCleared()
        mObserverMaps.forEach { _, observer ->
            mContext.contentResolver.unregisterContentObserver(observer)
        }
        mContext.contentResolver.unregisterContentObserver(mUserLevelObserver)
    }
}