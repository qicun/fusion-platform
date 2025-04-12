/*
 * Copyright (c) <2025>, <zlingsmart technology Corporation>.
 * All rights reserved.
 * The use, copying, distribution, transmission and modification of this file
 * are allowed only with the written authorization of Zlingsmart Technology.
 */

package com.raite.crcc.systemui.ui.panel

import com.raite.crcc.systemui.config.UpdateType
import com.raite.crcc.systemui.ui.status.StatusBarInfo
import com.raite.crcc.systemui.ui.status.StatusBarVM
import com.raite.crcc.systemui.utils.NetworkManager
import com.raite.crcc.systemui.utils.UiUtil
import com.raite.crcc.systemui.utils.logi

/**
 * @Author lsh
 * @Date 2023/7/25 10:55
 * @Description
 */
class QuickSetPanelVM : StatusBarVM() {

    private var isHotspotEnable = false

    init {
        mNetworkManager.registerCallback(object : NetworkManager.Callback {
            override fun onWifiStateChange(enable: Boolean, connect: Boolean, level: Int) = Unit
            override fun onHotSpotStateChange(enable: Boolean, connect: Boolean) {
                isHotspotEnable = enable
                mLiveData.setValue(
                    StatusBarInfo(
                        UpdateType.UPDATE_TYPE_HOTSPOT,
                        resId = UiUtil.getMDResId(enable),
                        value1 = enable,
                        value2 = UiUtil.getPanelTextColor(enable),
                        value3 = UiUtil.getBackgroundColor(enable)
                    )
                )
            }
        })
    }

    fun getDefaultStatus() {
        mLiveData.setValue(
            StatusBarInfo(
                UpdateType.UPDATE_TYPE_BT,
                resId = UiUtil.getBtResId(mBtManager.isEnable()),
                value1 = mBtManager.isEnable(),
                value2 = UiUtil.getPanelTextColor(mBtManager.isEnable()),
                value3 = UiUtil.getBackgroundColor(mBtManager.isEnable())
            )
        )
        val wifiEnable = mNetworkManager.isWifiEnable()
        mLiveData.setValue(
            StatusBarInfo(
                UpdateType.UPDATE_TYPE_WIFI,
                resId = UiUtil.getWifiResId(wifiEnable),
                value1 = wifiEnable,
                value2 = UiUtil.getPanelTextColor(wifiEnable),
                value3 = UiUtil.getBackgroundColor(wifiEnable)
            )
        )
        val dataEnable = isHotspotEnable
        mLiveData.setValue(
            StatusBarInfo(
                UpdateType.UPDATE_TYPE_HOTSPOT,
                resId = UiUtil.getMDResId(dataEnable),
                value1 = dataEnable,
                value2 = UiUtil.getPanelTextColor(dataEnable),
                value3 = UiUtil.getBackgroundColor(dataEnable)
            )
        )
    }

    // 打开/关闭wifi
    fun switchWifiStatus() {
        mNetworkManager.switchWifiEnable()
    }

    fun isWifiEnabled(): Boolean {
        return mNetworkManager.isWifiEnable()
    }

    // 打开/关闭 wifi-热点
    fun switchHotSpot() {
        mNetworkManager.switchHotSpot()
    }

    fun isHotSpotEnabled(): Boolean {
        return mNetworkManager.isHotspotEnable()
    }

    // 打开/关闭蓝牙
    fun switchBTStatus() {
        mBtManager.switchEnable()
    }

    fun isBTEnabled(): Boolean {
        return mBtManager.isEnable()
    }

    // 打开/关闭移动数据
    fun switchMDStatus() {
        mNetworkManager.switchTelephonyNetEnable()
    }

    fun setMediaVolume(max: Int, progress: Int) {
        logi("setMediaVolume max=$max progress=$progress")
    }

    fun setRingVolume(max: Int, progress: Int) {
        logi("setRingVolume max=$max progress=$progress")
    }

    fun setCallVolume(max: Int, progress: Int) {
        logi("setCallVolume max=$max progress=$progress")
    }

    // sync volume
    fun syncVolume() {

    }

}