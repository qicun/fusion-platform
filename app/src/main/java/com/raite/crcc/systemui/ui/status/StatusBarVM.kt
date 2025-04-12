/*
 * Copyright (c) <2025>, <zlingsmart technology Corporation>.
 * All rights reserved.
 * The use, copying, distribution, transmission and modification of this file
 * are allowed only with the written authorization of Zlingsmart Technology.
 */

package com.raite.crcc.systemui.ui.status

import android.bluetooth.BluetoothHeadsetClientCall
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.database.ContentObserver
import android.os.Handler
import android.os.Looper
import androidx.lifecycle.ViewModel
import com.raite.crcc.systemui.App
import com.raite.crcc.systemui.R
import com.raite.crcc.systemui.config.ServiceConfig
import com.raite.crcc.systemui.config.UpdateType
import com.raite.crcc.systemui.utils.BTManager
import com.raite.crcc.systemui.utils.Block
import com.raite.crcc.systemui.utils.Dates
import com.raite.crcc.systemui.utils.NetworkManager
import com.raite.crcc.systemui.utils.Plog
import com.raite.crcc.systemui.utils.SingleLiveData
import com.raite.crcc.systemui.utils.Tools
import com.raite.crcc.systemui.utils.UiUtil
import com.raite.crcc.systemui.utils.UsbUtil
import com.raite.crcc.systemui.utils.getTimeFormatUri
import com.raite.crcc.systemui.utils.logi
import org.greenrobot.eventbus.EventBus

/**
 * @Author lsh
 * @Date 2023/6/30 15:20
 * @Description
 */
open class StatusBarVM : ViewModel() {
    private var mContext = App.mContext
    private var mLastTime: String = Dates().getTimeFormat()
    protected var mLiveData: SingleLiveData<StatusBarInfo> = SingleLiveData()
    protected val sLiveData by lazy { SingleLiveData<StatusBarInfo>().apply {
        postValue(StatusBarInfo(UpdateType.UPDATE_TYPE_TIME, time = mLastTime))
    } }
    private var mUSBReceiver: USBReceiver = USBReceiver()
    private var mTimeReceiver: TimeReceiver = TimeReceiver()
    protected val mNetworkManager = NetworkManager.getInstance()
    protected val mBtManager = BTManager.getInstance()
    private val mMainHandler: Handler = Handler(Looper.getMainLooper())
    private val mObserver: DateFormatObserver = DateFormatObserver()
    private var isCarLinked = false
    private val mStorageManager = ServiceConfig.getStorageManager()

    companion object {
        private const val TAG = "StatusBarVM"
        private const val BT_CALL_APP_PACKAGE = "com.raite.btcall"
        private const val BT_CALL_APP_CLASS = "com.raite.btcall.MainActivity"
    }

    init {
        updateVolumeIcon()
        mBtManager.registerDeviceCallback(object : BTManager.DeviceCallback {
            override fun onDeviceConnectedStateChanged(connect: Boolean) {
                mLiveData.setValue(
                    StatusBarInfo(
                    UpdateType.UPDATE_TYPE_BT_CONNECT,
                    resId = UiUtil.getSbBtResId(connect),
                    value1 = connect
                )
                )
            }
        })
        mBtManager.registerListener(object : BTManager.Callback {
            override fun onBluetoothStateChange(enable: Boolean) {
                mLiveData.setValue(
                    StatusBarInfo(
                    UpdateType.UPDATE_TYPE_BT,
                    resId = UiUtil.getBtResId(enable),
                    value1 = enable,
                    value2 = UiUtil.getPanelTextColor(enable),
                    value3 = UiUtil.getBackgroundColor(enable)
                )
                )
                mLiveData.setValue(
                    StatusBarInfo(
                    UpdateType.UPDATE_TYPE_BT_SB,
                    resId = UiUtil.getSbBtResId(false),
                    value1 = enable
                )
                )
            }

            override fun onBluetoothConnectStateChange(connect: Boolean) = Unit

            override fun onBluetoothCallStateChange(state: Int) {
                mLiveData.setValue(
                    StatusBarInfo(
                    UpdateType.UPDATE_TYPE_BT_CALL,
                    resId = UiUtil.getBtCallTextResId(state),
                    value1 = state != BluetoothHeadsetClientCall.CALL_STATE_TERMINATED
                )
                )
            }
        })
        mNetworkManager.registerCallback(object : NetworkManager.Callback {
            override fun onWifiStateChange(enable: Boolean, connect: Boolean, level: Int) {
                mLiveData.setValue(
                    StatusBarInfo(
                    UpdateType.UPDATE_TYPE_WIFI,
                    resId = UiUtil.getWifiResId(enable),
                    value1 = enable,
                    value2 = UiUtil.getPanelTextColor(enable),
                    value3 = UiUtil.getBackgroundColor(enable),
                    value4 = UiUtil.getSbWifiResId(level)
                )
                )
            }

            override fun onHotSpotStateChange(enable: Boolean, connect: Boolean) {
                mLiveData.setValue(
                    StatusBarInfo(
                    UpdateType.UPDATE_TYPE_HOTSPOT,
                    if (enable) R.drawable.sb_hotspot else 0,
                    value1 = enable
                )
                )
            }
        })
        registerUSBReceiver()
        registerTimeReceiver()
        mContext.contentResolver.registerContentObserver(getTimeFormatUri(), false, mObserver)
    }

    fun getLiveData(): SingleLiveData<StatusBarInfo> = mLiveData
    fun getSingleLiveData(): SingleLiveData<StatusBarInfo> = sLiveData

    /**
     * 初始化的时候调用，获取当前状态
     */
    fun getCurrStatus() {
        getCurrMediaVolume()
        getUsbMountStatus()
        mBtManager.getCurrentState()
        mNetworkManager.initCurrNetworkStatus()
    }

    private fun registerTimeReceiver() {
        Plog.i(TAG, "registerReceiver $mLastTime")
        val filter = IntentFilter()
        filter.addAction(Intent.ACTION_TIME_TICK)
        filter.addAction(Intent.ACTION_TIME_CHANGED)
        mContext.registerReceiver(mTimeReceiver, filter)
    }

    private fun registerUSBReceiver() {
        val filter = IntentFilter()
        filter.addDataScheme("file")
        filter.addAction(Intent.ACTION_MEDIA_MOUNTED)
        filter.addAction(Intent.ACTION_MEDIA_UNMOUNTED)
        mContext.registerReceiver(mUSBReceiver, filter)
    }

    private inner class TimeReceiver : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            intent?.action?.let {
                when (it) {
                    Intent.ACTION_TIME_TICK -> checkTime()
                    Intent.ACTION_TIME_CHANGED -> checkTime()
                }
            }
        }
    }

    private inner class USBReceiver : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            intent?.action?.let {
                when (it) {
                    Intent.ACTION_MEDIA_MOUNTED -> getUsbMountStatus()
                    Intent.ACTION_MEDIA_UNMOUNTED -> getUsbMountStatus()
                }
            }
        }
    }

    private fun checkTime() {
        val timeNow = Dates().getTimeFormat()
        if (mLastTime != timeNow) {
            mLastTime = timeNow
            sLiveData.postValue(
                StatusBarInfo(UpdateType.UPDATE_TYPE_TIME, time = timeNow)
            )
        }
    }

    fun changeTime() {
        val timeNow = Dates().getTimeFormat()
        logi("更新时间---${timeNow}")
        sLiveData.postValue(
            StatusBarInfo(UpdateType.UPDATE_TYPE_TIME, time = timeNow)
        )
    }

    inner class DateFormatObserver : ContentObserver(Handler(Looper.getMainLooper())) {
        override fun onChange(selfChange: Boolean) = checkTime()
    }

    private var callback: Block? = null

    fun showVolumeBar(callback: Block) {
        this.callback = callback
    }

    private fun updateVolumeIcon() {

    }

    private fun getCurrMediaVolume(it: Boolean = false) {
        
    }

    private fun updateData(data: StatusBarInfo) {
        EventBus.getDefault().post(data)
    }

    private fun getUsbMountStatus() {
        // 初始化-获取插入 存储设备 数量
        val volumeList = UsbUtil.getVolumeList(mStorageManager)
        val mounted = volumeList.size - 1 >= 1//内部默认有一个存储
        logi("多少个存储设备：---StorageManager---${volumeList.size - 1}")
        mLiveData.setValue(
            StatusBarInfo(
            UpdateType.UPDATE_TYPE_USB,
            resId = if (mounted) R.drawable.sb_usb else 0,
            value1 = mounted
        )
        )
    }

    /**
     * 打开蓝牙电话页
     */
    fun openBtCallApp() {
        Plog.i(TAG, "openBtCallApp")
        Tools.openApp(mContext, BT_CALL_APP_PACKAGE, BT_CALL_APP_CLASS)
    }

    override fun onCleared() {
        super.onCleared()
        mContext.unregisterReceiver(mUSBReceiver)
        mContext.unregisterReceiver(mTimeReceiver)
        mContext.contentResolver.unregisterContentObserver(mObserver)
    }
}