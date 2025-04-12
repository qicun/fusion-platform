/*
 * Copyright (c) <2025>, <zlingsmart technology Corporation>.
 * All rights reserved.
 * The use, copying, distribution, transmission and modification of this file
 * are allowed only with the written authorization of Zlingsmart Technology.
 */

package com.raite.crcc.systemui.utils

import android.Manifest
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.net.ConnectivityManager
import android.net.NetworkInfo
import android.net.TetheringInterface
import android.net.TetheringManager.StartTetheringCallback
import android.net.TetheringManager.TETHERING_WIFI
import android.net.TetheringManager.TetheringEventCallback
import android.net.TetheringManager.TetheringRequest
import android.net.wifi.WifiManager
import android.os.Handler
import android.os.HandlerExecutor
import android.os.HandlerThread
import android.telephony.PhoneStateListener
import android.telephony.SignalStrength
import android.telephony.TelephonyManager
import androidx.core.app.ActivityCompat
import com.android.internal.util.ConcurrentUtils
import com.raite.crcc.systemui.App
import com.raite.crcc.systemui.config.ServiceConfig
import com.raite.crcc.systemui.config.WifiSignalLevel
import java.lang.reflect.Field
import java.lang.reflect.InvocationTargetException

/**
 * @Author lsh
 * @Date 2023/7/31 13:59
 * @Description
 */
class NetworkManager private constructor() {
    private val mContext = App.mContext
    private var mNetManager: ConnectivityManager = ServiceConfig.getConnectivityManager()
    private var mWifiManager: WifiManager = ServiceConfig.getWifiManager()
    private var mTelephonyManager: TelephonyManager = ServiceConfig.getTelephonyManager()
    private var mTetheringManager = ServiceConfig.getTetherManager()
    private var mWifiEnable = false
    private var mWifiConnected = false
    private var mTelephonyDataEnable = false
    private var mTelephonyDataLevel = 0
    private var mConnectedWifiLevel = 0
    private var mHotSpotEnable = false
    private var mListeners = mutableListOf<Callback>()
    private val mLock = Any()
    private val TAG = "NetworkManager"
    private var mWaitingForTerminalState = false

    private val mTetheringCallback: TetheringEventCallback = object : TetheringEventCallback {
        override fun onTetheringSupported(supported: Boolean) {
            Plog.w(TAG, "onTetheringSupported $supported")
        }

        override fun onError(ifName: String?, error: Int) {
            super.onError(ifName, error)
            Plog.w(TAG, "onError $ifName")
        }

        override fun onError(iface: TetheringInterface?, error: Int) {
            Plog.w(TAG, "onError iface:${iface?.`interface`}")
        }

        override fun onTetherableInterfacesChanged(interfaces: MutableList<String>?) {
            Plog.i(TAG, "onTetherableInterfacesChanged $interfaces")
        }
    }

    fun registerCallback(callback: Callback) {
        if (!mListeners.contains(callback)) {
            mListeners.add(callback)
        }
    }

    fun unRegisterCallback(callback: Callback) {
        mListeners.remove(callback)
    }

    interface Callback {
        fun onWifiStateChange(enable: Boolean, connect: Boolean, level: Int)
        fun onHotSpotStateChange(enable: Boolean, connect: Boolean)
        fun onTelephonyDataStateChange(enable: Boolean, level: Int) {}
    }

    companion object {
        private const val DEBUG = true
        private const val TAG = "NetworkManager"
        private const val ACTION_WIFI_AP_STATE_CHANGE = "android.net.wifi.WIFI_AP_STATE_CHANGED"
        private const val ACTION_TELEPHONY_ENABLE_CHANGE = "android.intent.action.ANY_DATA_STATE"
        const val NETWORK_TYPE_WIFI = 1
        const val NETWORK_TYPE_MOBILE = 2
        const val NETWORK_TYPE_UNKNOWN = 3
        private var mInstance: NetworkManager? = null

        fun getInstance(): NetworkManager {
            synchronized(NetworkManager::class.java) {
                if (mInstance == null) {
                    mInstance = NetworkManager()
                }
            }
            return mInstance!!
        }
    }

    init {
        val handlerThread = HandlerThread("NetworkManager_background")
        handlerThread.start()
        val handler = Handler(handlerThread.looper)
        mTetheringManager.registerTetheringEventCallback(
            HandlerExecutor(handler), mTetheringCallback
        )
        registerReceiver()
        listenTelephonyDataChange()
        mWifiEnable = mWifiManager.isWifiEnabled
        mWifiConnected = isWifiConnected()
        if (mWifiConnected) {
            mConnectedWifiLevel = WifiSignalLevel.getLevel(mWifiManager.connectionInfo!!.rssi)
        }
        mTelephonyDataEnable = isTelephonyNetEnable()
        getHotSpotState()
    }

    fun initCurrNetworkStatus() {
        Plog.w(TAG, "initCurrNetworkStatus")
        mListeners.forEach {
            it.onWifiStateChange(mWifiEnable, mWifiConnected, mConnectedWifiLevel)
        }
        mListeners.forEach {
            it.onHotSpotStateChange(mHotSpotEnable, false)
        }
    }

    fun isWifiEnable(): Boolean {
        return mWifiEnable
    }

    fun isHotspotEnable(): Boolean {
        return mHotSpotEnable
    }

    fun isTelephonyNetEnable(): Boolean {
        return if (!hasSimCard()) {
            Plog.w(TAG, "isTelephonyNetEnable 没有sim卡")
            false
        } else if (ActivityCompat.checkSelfPermission(
                mContext, Manifest.permission.READ_PHONE_STATE
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            Plog.w(TAG, "isTelephonyNetEnable error: need READ_PHONE_STATE permission")
            false
        } else {
            mTelephonyManager.isDataEnabled
        }
    }

    fun switchTelephonyNetEnable() {
        if (ActivityCompat.checkSelfPermission(
                mContext, Manifest.permission.READ_PHONE_STATE
            ) != PackageManager.PERMISSION_GRANTED || ActivityCompat.checkSelfPermission(
                mContext, Manifest.permission.MODIFY_PHONE_STATE
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            Plog.w(
                TAG, "switchTelephonyNetEnable failed by need READ_PHONE_STATE" +
                        " or MODIFY_PHONE_STATE permission"
            )
        } else {
            Plog.w(TAG, "switchTelephonyNetEnable: ${mTelephonyManager.isDataEnabled}")
            mTelephonyManager.isDataEnabled = !mTelephonyManager.isDataEnabled
            Plog.w(TAG, "switchTelephonyNetEnable: ${mTelephonyManager.isDataEnabled}")
        }
    }

    /**
     * 切换WIFI开关
     */
    fun switchWifiEnable() {
        mWifiManager.isWifiEnabled = !mWifiManager.isWifiEnabled
    }

    /**
     * wifi-热点
     */
    fun switchHotSpot() {
        Plog.w(TAG, "switchHotSpot:$mHotSpotEnable")
        if(mWaitingForTerminalState){
            return
        }
        if (!mHotSpotEnable) {
            mWaitingForTerminalState = true
            mTetheringManager.startTethering(TetheringRequest.Builder(TETHERING_WIFI)
                .setShouldShowEntitlementUi(false).build(),
                ConcurrentUtils.DIRECT_EXECUTOR,
                object : StartTetheringCallback {
                    override fun onTetheringFailed(result: Int) {
                        Plog.w(TAG, "onTetheringFailed")
                        mWaitingForTerminalState = false
                    }

                    override fun onTetheringStarted() {
                        Plog.w(TAG, "onTetheringStarted")
                        mWaitingForTerminalState = false
                    }
                })
        } else {
            mTetheringManager.stopTethering(TETHERING_WIFI)
        }
    }

    fun isWifiConnected(): Boolean {
        var isWifiConn = false
        mWifiManager.connectionInfo?.apply {
            isWifiConn = (ssid != WifiManager.UNKNOWN_SSID || bssid != null)
        }
        return isWifiConn
    }

    fun isTelephonyDataConnected(): Boolean {
        var isMobileConn = false
        mNetManager.allNetworkInfo.forEach {
            if (it.type == ConnectivityManager.TYPE_MOBILE) {
                isMobileConn = it.isConnected
            }
        }
        return isMobileConn
    }

    private fun listenTelephonyDataChange() {
        mTelephonyManager.listen(object : PhoneStateListener() {
            override fun onSignalStrengthsChanged(signalStrength: SignalStrength) {
                signalStrength.cellSignalStrengths.forEach {
                    mTelephonyDataLevel = it.level
                }
            }
        }, PhoneStateListener.LISTEN_SIGNAL_STRENGTHS)
    }

    fun getNetWorkType(): Int {
        val networkInfo: NetworkInfo? = mNetManager.activeNetworkInfo
        if (networkInfo != null && networkInfo.isConnected) {
            val type: String = networkInfo.typeName
            if (type.equals("WIFI", ignoreCase = true)) {
                return NETWORK_TYPE_WIFI
            } else if (type.equals("MOBILE", ignoreCase = true)) {
                return NETWORK_TYPE_MOBILE
            }
        }
        return NETWORK_TYPE_UNKNOWN
    }

    private fun registerReceiver() {
        val filter = IntentFilter()
        filter.addAction(WifiManager.WIFI_STATE_CHANGED_ACTION)
        filter.addAction(WifiManager.NETWORK_STATE_CHANGED_ACTION)
        filter.addAction(ACTION_WIFI_AP_STATE_CHANGE)
        filter.addAction(ACTION_TELEPHONY_ENABLE_CHANGE)
        mContext.registerReceiver(ConnectionReceiver(), filter)
    }

    inner class ConnectionReceiver : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            intent?.action?.let {
                when (it) {
                    WifiManager.NETWORK_STATE_CHANGED_ACTION -> checkWifiStatus()
                    WifiManager.WIFI_STATE_CHANGED_ACTION -> checkWifiStatus()
                    ACTION_WIFI_AP_STATE_CHANGE -> checkHotSpotState(it, intent)
                    ACTION_TELEPHONY_ENABLE_CHANGE -> checkTelephonyDataState()
                }
            }
        }
    }

    private fun checkTelephonyDataState() {
        synchronized(mLock) {
            if (mTelephonyDataEnable != isTelephonyNetEnable()) {
                mTelephonyDataEnable = isTelephonyNetEnable()
                mListeners.forEach {
                    it.onTelephonyDataStateChange(mTelephonyDataEnable, mTelephonyDataLevel)
                }
            }
        }
    }

    /**
     * 判断是否包含SIM卡
     *
     * @return 状态
     */
    private fun hasSimCard(): Boolean {
        val simState = mTelephonyManager.simState
        return (simState != TelephonyManager.SIM_STATE_ABSENT
                && simState != TelephonyManager.SIM_STATE_UNKNOWN)
    }

    private fun checkHotSpotState(action: String, intent: Intent) {
        val state = intent.getIntExtra("wifi_state", 0)
        /**
         * WIFI_AP_STATE_DISABLING  10
         * WIFI_AP_STATE_DISABLED   11
         * WIFI_AP_STATE_ENABLING   12
         * WIFI_AP_STATE_ENABLED    13
         */
        if (DEBUG) {
            Plog.i(TAG, "Wifi热点状态：$state")
        }
        if (state == 11) {
            mHotSpotEnable = false
            mWaitingForTerminalState = false
            mListeners.forEach {
                it.onHotSpotStateChange(enable = false, connect = false)
            }
        } else if (state == 13) {
            mHotSpotEnable = true
            mWaitingForTerminalState = false
            mListeners.forEach {
                it.onHotSpotStateChange(enable = true, connect = false)
            }
        }
    }

    private fun checkWifiStatus() {
        synchronized(mLock) {
            var enableChange = false
            var connectChange = false
            var connectLevelChange = false
            if (mWifiEnable != mWifiManager.isWifiEnabled) {
                mWifiEnable = mWifiManager.isWifiEnabled
                enableChange = true
            }
            val conn = isWifiConnected()
            if (mWifiConnected != conn) {
                mWifiConnected = conn
                connectChange = true
            }
            val level = if (mWifiConnected) {
                WifiSignalLevel.getLevel(mWifiManager.connectionInfo!!.rssi)
            } else {
                WifiSignalLevel.LEVEL_0
            }
            if (mConnectedWifiLevel != level) {
                mConnectedWifiLevel = level
                connectLevelChange = true
            }
            if (enableChange || connectChange || connectLevelChange) {
                mListeners.forEach {
                    it.onWifiStateChange(mWifiEnable, mWifiConnected, mConnectedWifiLevel)
                }
            }
            if (DEBUG) {
                Plog.i(
                    TAG, "checkWifiStatus: enable=$mWifiEnable connect=$mWifiConnected" +
                            " connectLevel=$mConnectedWifiLevel ${mWifiManager.connectionInfo}"
                )
            }
        }
    }

    /**
     * 获取热点开启状态
     */
    private fun getHotSpotState() {
        var isHotSpotOpen = false
        try {
            //通过放射获取 getWifiApState()方法
            val method = mWifiManager.javaClass.getDeclaredMethod("getWifiApState")
            //调用getWifiApState() ，获取返回值
            val state = method.invoke(mWifiManager) as Int
            //通过放射获取 WIFI_AP的开启状态属性
            val field: Field = mWifiManager.javaClass.getDeclaredField("WIFI_AP_STATE_ENABLED")
            //获取属性值
            val value = field.get(mWifiManager) as Int
            // WIFI_AP_STATE_ENABLED = 13,WIFI_AP_STATE_DISABLED=11
            //判断是否开启
            isHotSpotOpen = state == value
            if (DEBUG) {
                Plog.w(TAG, "getHotSpotState: enable=$isHotSpotOpen state=$state")
            }
        } catch (e: NoSuchMethodException) {
            e.printStackTrace()
        } catch (e: IllegalAccessException) {
            e.printStackTrace()
        } catch (e: InvocationTargetException) {
            e.printStackTrace()
        } catch (e: NoSuchFieldException) {
            e.printStackTrace()
        }
        mHotSpotEnable = isHotSpotOpen
    }
}