/*
 * Copyright (c) <2025>, <zlingsmart technology Corporation>.
 * All rights reserved.
 * The use, copying, distribution, transmission and modification of this file
 * are allowed only with the written authorization of Zlingsmart Technology.
 */

package com.raite.crcc.systemui.ui.focus.indicator

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.os.SystemProperties
import androidx.annotation.AnyThread
import androidx.annotation.UiThread
import com.raite.crcc.common.util.LogUtil
import com.raite.crcc.common.util.defaultLog

@UiThread
object GlobalDisplayFocusIndicatorManager {

    private const val TAG = "GlobalDisplayFocusIndicatorManager"

    private const val SYSTEM_PROP_FEATURE = "persist.debug.global_focus_indicator"
    private val mSystemPropFeatureLock = Any()
    private var mSystemPropFeature: Boolean = false

    private const val EXTRA_MESSENGER_BINDER = "messenger_binder"
    private const val EXTRA_ACTION = "action"
    private const val EXTRA_DISPLAY_ID = "display_id"
    private const val EXTRA_X = "x"
    private const val EXTRA_Y = "y"
    private const val EXTRA_WIDTH = "width"
    private const val EXTRA_HEIGHT = "height"

    private val mUiHandler = Handler(Looper.getMainLooper())

    /**
     * 每一个 display 对应一个 DisplayFocusIndicatorManager
     */
    private val mDisplayFocusIndicatorManagers = mutableMapOf<Int, DisplayFocusIndicatorManager>()

    /**
     * 获取目标 display 上的焦点管理器，如果没有找到则新建一个
     */
    @UiThread
    fun getOrCreateDisplayFocusIndicatorManager(displayId: Int): DisplayFocusIndicatorManager {
        var manager = mDisplayFocusIndicatorManagers[displayId]
        if (manager == null) {
            manager = DisplayFocusIndicatorManager(displayId)
            mDisplayFocusIndicatorManagers[displayId] = manager
        }
        return manager
    }

    @AnyThread
    fun updateIndicator(extras: Bundle?) {
        if (!mSystemPropFeature) {
            // 功能关闭
            return
        }

        // 触发 unparcel
        extras?.size()

        LogUtil.i(TAG, "updateIndicator extras:$extras")
        mUiHandler.post {
            updateIndicatorInternal(extras)
        }
    }

    @UiThread
    private fun updateIndicatorInternal(extras: Bundle?) {
        if (extras == null) {
            return
        }

        val messengerBinder = extras.getBinder(EXTRA_MESSENGER_BINDER)
        val focusAction = extras.getInt(EXTRA_ACTION, 0)
        val displayId = extras.getInt(EXTRA_DISPLAY_ID, 0)
        val x = extras.getFloat(EXTRA_X, 0f)
        val y = extras.getFloat(EXTRA_Y, 0f)
        val width = extras.getFloat(EXTRA_WIDTH, 0f)
        val height = extras.getFloat(EXTRA_HEIGHT, 0f)

        LogUtil.i(TAG, "updateIndicatorInternal binder:$messengerBinder action:$focusAction" +
                " displayId:$displayId x:$x y:$y width:$width height$height")

        getOrCreateDisplayFocusIndicatorManager(displayId).handleAction(
            messengerBinder = messengerBinder,
            action = focusAction,
            IndicatorLocation(x = x, y = y, width = width, height = height),
        )
    }

    private fun registerSystemPropChangedCallback() {
        kotlin.runCatching {
            SystemProperties.addChangeCallback {
                LogUtil.i(TAG, "SystemProperties changed")
                loadSystemPropFeature()
            }
        }.onFailure { it.defaultLog(TAG) }
    }

    private fun loadSystemPropFeature() {
        synchronized(mSystemPropFeatureLock) {
            kotlin.runCatching {
                val systemPropFeature = SystemProperties.get(SYSTEM_PROP_FEATURE)
                mSystemPropFeature = systemPropFeature == "1"
                // @formatter:off
                LogUtil.i(TAG, "loadSystemPropFeature" +
                        " systemPropFeature:$systemPropFeature," +
                        " mSystemPropFeature:$mSystemPropFeature")
                // @formatter:on
            }.onFailure { it.defaultLog(TAG) }
        }
    }

    init {
        registerSystemPropChangedCallback()
        loadSystemPropFeature()
    }

}