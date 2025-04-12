/*
 * Copyright (c) <2025>, <zlingsmart technology Corporation>.
 * All rights reserved.
 * The use, copying, distribution, transmission and modification of this file
 * are allowed only with the written authorization of Zlingsmart Technology.
 */

package com.raite.crcc.systemui.ui

import android.annotation.SuppressLint
import android.annotation.UiContext
import android.content.Context
import android.graphics.Color
import android.view.View
import android.view.ViewGroup
import android.view.ViewGroup.LayoutParams.MATCH_PARENT
import android.view.WindowManager
import com.raite.crcc.systemui.R
import com.raite.crcc.systemui.config.ServiceConfig
import com.raite.crcc.systemui.utils.Plog
import com.raite.crcc.systemui.utils.getString
import com.raite.crcc.systemui.utils.loge

/**
 * @Author lsh
 * @Date 2023/10/26 16:45
 * @Description
 */
@SuppressLint("StaticFieldLeak")
object ScreenOffManager {

    private const val TAG = "ScreenOffManager"
    private val mParams = WindowManager.LayoutParams()
    private val mWindowManagerList = arrayListOf<Pair<Context, WindowManager>>()
    private val mWindowList = arrayListOf<Pair<View, WindowManager>>()
    private var view: View? = null
    private var mPair: Pair<View, WindowManager>? = null
    private val mLock = Any()
    var mShowing = false
        private set

    fun init(@UiContext uiContext: Context) {
        initParams()
        val mDisplayManager = ServiceConfig.getDisplayManager(uiContext)
        val displays = mDisplayManager.displays
        if (displays.size > 1) {
            for (i in 0..1) {
                val context = uiContext.createDisplayContext(displays[i])
                val displayWm = ServiceConfig.getWindowManagerByDisplayContext(context)
                mWindowManagerList.add(Pair(context, displayWm))
            }
        } else {
            loge("The device does not support multi screen")
        }
    }

    @SuppressLint("WrongConstant")
    private fun initParams() {
        mParams.type = 2024
        mParams.fitInsetsTypes = 0
        mParams.isFitInsetsIgnoringVisibility = true
        mParams.width = WindowManager.LayoutParams.MATCH_PARENT
        mParams.height = WindowManager.LayoutParams.MATCH_PARENT
        mParams.verticalMargin = 0F
        mParams.flags = (WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
                or WindowManager.LayoutParams.FLAG_TOUCHABLE_WHEN_WAKING
                or WindowManager.LayoutParams.FLAG_SPLIT_TOUCH
                or WindowManager.LayoutParams.FLAG_WATCH_OUTSIDE_TOUCH
                or WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS)
    }

    fun screenOff() {
        synchronized(mLock) {
            Plog.d(TAG, "screenOff $mShowing")
            if (!mShowing) {
                mShowing = true
                mWindowList.clear()
                for (wmPair in mWindowManagerList) {
                    view = View(wmPair.first)
                    view?.setBackgroundColor(Color.BLACK)
                    view?.layoutParams = ViewGroup.LayoutParams(MATCH_PARENT, MATCH_PARENT)
                    view?.setOnClickListener { screenOn() }
                    mParams.title =
                        getString(R.string.screen_off_title) + wmPair.first.display?.displayId
                    wmPair.second.addView(view, mParams)
                    mPair = Pair(view!!, wmPair.second)
                    mWindowList.add(mPair!!)
                }
            }
        }
    }

    private fun screenOn() {
        synchronized(mLock) {
            Plog.d(TAG, "screenOn $mShowing")
            if (mShowing) {
                try {
                    for (wPair in mWindowList) {
                        wPair.second.removeView(wPair.first)
                    }
                    mWindowList.clear()
                } catch (e: Exception) {
                    Plog.w("ScreenOffManager", "screenOn err ${e.message}")
                }
            }
            mShowing = false
        }
    }
}