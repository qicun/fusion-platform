/*
 * Copyright (c) <2025>, <zlingsmart technology Corporation>.
 * All rights reserved.
 * The use, copying, distribution, transmission and modification of this file
 * are allowed only with the written authorization of Zlingsmart Technology.
 */

package com.raite.crcc.systemui.ui.status

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.database.ContentObserver
import android.os.Handler
import android.os.Looper
import androidx.lifecycle.ViewModel
import com.raite.crcc.systemui.App
import com.raite.crcc.systemui.config.CctvConfig
import com.raite.crcc.systemui.config.DisplayType
import com.raite.crcc.systemui.config.ScreenConfig
import com.raite.crcc.systemui.config.UpdateType
import com.raite.crcc.systemui.config.UseConfig
import com.raite.crcc.systemui.provider.DefaultProviderManager
import com.raite.crcc.systemui.utils.Block
import com.raite.crcc.systemui.utils.Dates
import com.raite.crcc.systemui.utils.Plog
import com.raite.crcc.systemui.utils.SingleLiveData
import com.raite.crcc.systemui.utils.Tools
import com.raite.crcc.systemui.utils.getTimeFormatUri
import com.raite.crcc.systemui.utils.getUseLogin
import com.raite.crcc.systemui.utils.getUseLoginUri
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
    private var mTimeReceiver: TimeReceiver = TimeReceiver()
    private val mMainHandler: Handler = Handler(Looper.getMainLooper())
    private val mUseLoginObserver: UseLoginObserver = UseLoginObserver()
    private val mDateFormatObserver: DateFormatObserver = DateFormatObserver()
    private var isCarLinked = false
    private var mIsLogin = false

    companion object {
        private const val TAG = "StatusBarVM"
    }

    init {
        registerTimeReceiver()
        checkUseLogin()
        mContext.contentResolver.registerContentObserver(getUseLoginUri(), false, mUseLoginObserver)
        mContext.contentResolver.registerContentObserver(getTimeFormatUri(), false, mDateFormatObserver)
    }

    fun getLiveData(): SingleLiveData<StatusBarInfo> = mLiveData
    fun getSingleLiveData(): SingleLiveData<StatusBarInfo> = sLiveData

    private fun registerTimeReceiver() {
        Plog.i(TAG, "registerReceiver $mLastTime")
        val filter = IntentFilter()
        filter.addAction(Intent.ACTION_TIME_TICK)
        filter.addAction(Intent.ACTION_TIME_CHANGED)
        mContext.registerReceiver(mTimeReceiver, filter)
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

    private fun checkUseLogin() {
        mIsLogin = mContext.getUseLogin() == UseConfig.USE_LOGIN_ALREADY_ID
        Plog.i(TAG, "checkUseLogin $mIsLogin")
        mLiveData.setValue(
            StatusBarInfo(
                UpdateType.UPDATE_TYPE_USE_LOGIN,
                value1 = mIsLogin
            )
        )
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

    inner class UseLoginObserver : ContentObserver(Handler(Looper.getMainLooper())) {
        override fun onChange(selfChange: Boolean) = checkUseLogin()
    }

    inner class DateFormatObserver : ContentObserver(Handler(Looper.getMainLooper())) {
        override fun onChange(selfChange: Boolean) = checkTime()
    }

    private var callback: Block? = null

    fun showVolumeBar(callback: Block) {
        this.callback = callback
    }

    private fun updateData(data: StatusBarInfo) {
        EventBus.getDefault().post(data)
    }

    override fun onCleared() {
        super.onCleared()
        mContext.unregisterReceiver(mTimeReceiver)
        mContext.contentResolver.unregisterContentObserver(mUseLoginObserver)
        mContext.contentResolver.unregisterContentObserver(mDateFormatObserver)
    }

    fun openCCTVUse() {
        Plog.i(TAG, "openCCTVUse $mIsLogin")
        if (mIsLogin) {
            Tools.openService(
                context = mContext,
                packageName = CctvConfig.CCTV_PACKAGE_NAME,
                className = CctvConfig.CCTV_SERVICE_CLASS_NAME,
                key = CctvConfig.CCTV_KEY_USE_LOGIN_TYPE,
                value = CctvConfig.CCTV_VALUE_USE_LOGIN_TYPE
            )
        } else {
            DefaultProviderManager.setSubDisplayType(mContext, DisplayType.SUB_DISPLAY_TYPE_OTHER)
            Tools.openApp(
                context = mContext,
                packageName = CctvConfig.CCTV_PACKAGE_NAME,
                className = CctvConfig.CCTV_USE_LOGIN_CLASS_NAME,
                displayId = ScreenConfig.SECOND_DISPLAY_ID
            )
        }
    }
}