/*
 * Copyright (c) <2025>, <zlingsmart technology Corporation>.
 * All rights reserved.
 * The use, copying, distribution, transmission and modification of this file
 * are allowed only with the written authorization of Zlingsmart Technology.
 */

package com.raite.crcc.systemui.utils

import android.annotation.SuppressLint
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothHeadsetClient
import android.bluetooth.BluetoothHeadsetClientCall
import android.bluetooth.BluetoothManager
import android.bluetooth.BluetoothProfile
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import com.raite.crcc.systemui.App
import com.raite.crcc.systemui.config.ServiceConfig
import java.lang.reflect.InvocationTargetException
import java.lang.reflect.Method

/**
 * @Author lsh
 * @Date 2023/8/8 14:22
 * @Description
 */
class BTManager private constructor() {

    private val mBtManager: BluetoothManager = ServiceConfig.getBluetoothManager()
    private val mBtAdapter = mBtManager.adapter
    private val mBTReceiver = BTReceiver()
    private var mListeners = mutableListOf<Callback>()
    private val TAG = "BTManager"
    private var mDeviceListeners = mutableListOf<DeviceCallback>()
    private var mWaitOperationResult = false
    private val mLock = Any()

    interface Callback {
        fun onBluetoothStateChange(enable: Boolean)
        fun onBluetoothConnectStateChange(connect: Boolean)
        fun onBluetoothCallStateChange(state: Int)
    }

    interface DeviceCallback {
        fun onDeviceConnectedStateChanged(connect: Boolean)
    }

    fun registerDeviceCallback(callback: DeviceCallback) {
        if (!mDeviceListeners.contains(callback)) {
            mDeviceListeners.add(callback)
        }
    }

    fun registerListener(callback: Callback) {
        if (!mListeners.contains(callback)) {
            mListeners.add(callback)
        }
    }

    fun unRegisterListener(callback: Callback) {
        mListeners.remove(callback)
    }

    companion object {
        private const val DEBUG = true
        private var mInstance: BTManager? = null

        fun getInstance(): BTManager {
            synchronized(BTManager::class.java) {
                if (mInstance == null) {
                    mInstance = BTManager()
                }
            }
            return mInstance!!
        }
    }

    init {
        registerReceiver()
    }

    private fun registerReceiver() {
        val filter = IntentFilter()
        filter.addAction(BluetoothAdapter.ACTION_STATE_CHANGED)
        filter.addAction(BluetoothAdapter.ACTION_CONNECTION_STATE_CHANGED)
        filter.addAction(BluetoothDevice.ACTION_ACL_CONNECTED)
        filter.addAction(BluetoothDevice.ACTION_ACL_DISCONNECTED)
        filter.addAction(BluetoothDevice.ACTION_ALIAS_CHANGED)
        filter.addAction(BluetoothHeadsetClient.ACTION_CALL_CHANGED)
        filter.addAction(BluetoothHeadsetClient.ACTION_AUDIO_STATE_CHANGED);
        filter.addAction(BluetoothHeadsetClient.ACTION_CONNECTION_STATE_CHANGED)
        App.mContext.registerReceiver(mBTReceiver, filter)
    }

    @SuppressLint("MissingPermission")
    fun getName(): String {
        return mBtAdapter.name
    }

    @SuppressLint("MissingPermission")
    fun switchEnable() {
        Plog.i(TAG, "switchEnable ${mBtAdapter.isEnabled} waiting=$mWaitOperationResult")
        synchronized(mLock) {
            if (!mWaitOperationResult) {
                mWaitOperationResult = true
                if (mBtAdapter.isEnabled) {
                    mBtAdapter.disable()
                } else {
                    mBtAdapter.enable()
                }
            }
        }
    }

    fun isEnable(): Boolean {
        return mBtAdapter.isEnabled
    }

    @SuppressLint("DiscouragedPrivateApi")
    fun getCurrentState() {
        mBtAdapter.run {
            if (isEnabled) {
                var isConnected = false
                try {
                    val method: Method = javaClass.getDeclaredMethod("getConnectionState")
                    method.isAccessible = true
                    val state = method.invoke(mBtAdapter) as Int
                    isConnected = state == BluetoothAdapter.STATE_CONNECTED
                } catch (e: NoSuchMethodException) {
                    e.printStackTrace()
                } catch (e: IllegalAccessException) {
                    e.printStackTrace()
                } catch (e: InvocationTargetException) {
                    e.printStackTrace()
                }
                if (DEBUG) {
                    Plog.w(TAG, "getCurrentState $isConnected")
                }
                mListeners.forEach {
                    it.onBluetoothConnectStateChange(isConnected)
                }
            } else {
                mListeners.forEach {
                    it.onBluetoothStateChange(false)
                }
            }
        }
    }

    inner class BTReceiver : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            intent?.action?.let {
                when (it) {
                    BluetoothAdapter.ACTION_STATE_CHANGED -> checkBtStatus(it, intent)
                    BluetoothDevice.ACTION_ACL_CONNECTED -> checkBtStatus(it, intent)
                    BluetoothAdapter.ACTION_CONNECTION_STATE_CHANGED -> checkBtStatus(it, intent)
                    BluetoothDevice.ACTION_ACL_DISCONNECTED -> checkBtStatus(it, intent)
                    BluetoothDevice.ACTION_ALIAS_CHANGED -> checkBtStatus(it, intent)
                    BluetoothHeadsetClient.ACTION_CALL_CHANGED -> checkCallState(it, intent)
                    BluetoothHeadsetClient.ACTION_CONNECTION_STATE_CHANGED ->
                        checkHeadsetState(it, intent)
                    BluetoothHeadsetClient.ACTION_AUDIO_STATE_CHANGED -> checkCallState(it, intent)
                }
            }
        }
    }

    @SuppressLint("MissingPermission")
    private fun checkBtStatus(action: String, intent: Intent) {
        if (action == BluetoothAdapter.ACTION_STATE_CHANGED) {
            when (intent.getIntExtra(BluetoothAdapter.EXTRA_STATE, 0)) {
                BluetoothAdapter.STATE_TURNING_ON -> {
                    if (DEBUG) {
                        Plog.i(TAG, "蓝牙状态改变：STATE_TURNING_ON")
                    }
                }
                BluetoothAdapter.STATE_ON -> {
                    if (DEBUG) {
                        Plog.i(TAG, "蓝牙状态改变：STATE_ON")
                    }
                    synchronized(mLock) {
                        mBtAdapter?.apply {
                            mListeners.forEach {
                                it.onBluetoothStateChange(true)
                            }
                        }
                        mWaitOperationResult = false
                    }
                }
                BluetoothAdapter.STATE_TURNING_OFF -> {
                    if (DEBUG) {
                        Plog.i(TAG, "蓝牙状态改变：STATE_TURNING_OFF")
                    }
                }
                BluetoothAdapter.STATE_OFF -> {
                    if (DEBUG) {
                        Plog.i(TAG, "蓝牙状态改变：STATE_OFF")
                    }
                    synchronized(mLock) {
                        mListeners.forEach {
                            it.onBluetoothStateChange(false)
                        }
                        refreshCallVisibleState()
                        mWaitOperationResult = false
                    }
                }
            }
        } else {
            when (action) {
                BluetoothAdapter.ACTION_CONNECTION_STATE_CHANGED -> {
                    Plog.i(TAG, "ACTION_CONNECTION_STATE_CHANGED")
                }
                BluetoothDevice.ACTION_ACL_CONNECTED -> {
                    // 蓝牙设备已连接
                    Plog.i(TAG, "蓝牙设备已连接")
                    mListeners.forEach {
                        it.onBluetoothConnectStateChange(true)
                    }
                }
                BluetoothDevice.ACTION_ACL_DISCONNECTED -> {
                    // 蓝牙设备已断开
                    Plog.i(TAG, "蓝牙设备已断开")
                    mListeners.forEach {
                        it.onBluetoothConnectStateChange(false)
                    }
                    refreshCallVisibleState()
                }
                BluetoothDevice.ACTION_ALIAS_CHANGED -> {
                    // 蓝牙设备名称改变
                    Plog.i(TAG, "蓝牙设备名称改变: ${getName()}")
                }
            }
        }
    }

    private fun checkHeadsetState(action: String, intent: Intent) {
        val connectState = intent.getIntExtra(
            BluetoothProfile.EXTRA_STATE,
            BluetoothProfile.STATE_DISCONNECTED
        ).apply {
            when (this) {
                BluetoothProfile.STATE_CONNECTED -> {
                    loge("设备已连接=====STATE_CONNECTED")
                    mDeviceListeners.forEach {
                        it.onDeviceConnectedStateChanged(true)
                    }
                }

                BluetoothProfile.STATE_DISCONNECTED -> {
                    loge("设备已断开=====STATE_DISCONNECTED")
                    mDeviceListeners.forEach {
                        it.onDeviceConnectedStateChanged(false)
                    }
                }
            }
        }
    }

    /**
     * 蓝牙状态断开后，更新正在打的蓝牙电话显示状态
     */
    private fun refreshCallVisibleState(){
        mListeners.forEach {
            it.onBluetoothCallStateChange(BluetoothHeadsetClientCall.CALL_STATE_TERMINATED)
        }
    }

    /**
     * 校对通话状态
     */
    private fun checkCallState(action: String, intent: Intent) {
        if (action == BluetoothHeadsetClient.ACTION_CALL_CHANGED) {
            val method: Method = intent.javaClass.getMethod("getExtra", String::class.java)
            val btCall = method.invoke(
                intent, BluetoothHeadsetClient.EXTRA_CALL
            ) as BluetoothHeadsetClientCall?
            if (DEBUG) {
                Plog.i(TAG, "btCall-$btCall")
            }
            btCall?.apply {
                //state:BluetoothHeadsetClientCall.CALL_STATE_TERMINATED 挂断
                mListeners.forEach {
                    it.onBluetoothCallStateChange(state)
                }
            }
        } else if (intent.action.equals(BluetoothHeadsetClient.ACTION_AUDIO_STATE_CHANGED)) {
            //音频流接通或断开广播 BluetoothProfile.STATE_CONNECTED BluetoothProfile.STATE_DISCONNECTED
            val state = intent.getIntExtra(BluetoothProfile.EXTRA_STATE, -1)
            Plog.i(TAG, "蓝牙音频流 connect=${state == BluetoothProfile.STATE_CONNECTED}")
        }

    }
}