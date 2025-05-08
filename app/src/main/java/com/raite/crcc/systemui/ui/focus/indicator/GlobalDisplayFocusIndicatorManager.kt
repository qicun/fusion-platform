/*
 * Copyright (c) <2025>, <zlingsmart technology Corporation>.
 * All rights reserved.
 * The use, copying, distribution, transmission and modification of this file
 * are allowed only with the written authorization of Zlingsmart Technology.
 */

package com.raite.crcc.systemui.ui.focus.indicator

import android.os.Bundle
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.os.Message
import android.os.Messenger
import android.os.SystemProperties
import android.view.Display
import android.view.KeyEvent
import androidx.annotation.AnyThread
import androidx.annotation.UiThread
import com.raite.crcc.common.util.LogUtil
import com.raite.crcc.common.util.appContext
import com.raite.crcc.common.util.defaultLog
import com.raite.crcc.systemui.config.DisplayType.DISPLAY_TYPE_FAULT
import com.raite.crcc.systemui.config.DisplayType.DISPLAY_TYPE_HOME
import com.raite.crcc.systemui.config.DisplayType.DISPLAY_TYPE_HVAC
import com.raite.crcc.systemui.config.DisplayType.DISPLAY_TYPE_INFO
import com.raite.crcc.systemui.config.DisplayType.DISPLAY_TYPE_NONE
import com.raite.crcc.systemui.config.DisplayType.DISPLAY_TYPE_OTHER
import com.raite.crcc.systemui.config.DisplayType.DISPLAY_TYPE_SETTING
import com.raite.crcc.systemui.config.DisplayType.DISPLAY_TYPE_SYSTEM
import com.raite.crcc.systemui.config.DisplayType.SUB_DISPLAY_TYPE_A360
import com.raite.crcc.systemui.config.DisplayType.SUB_DISPLAY_TYPE_CAMERA
import com.raite.crcc.systemui.config.DisplayType.SUB_DISPLAY_TYPE_DISK
import com.raite.crcc.systemui.config.DisplayType.SUB_DISPLAY_TYPE_LOG
import com.raite.crcc.systemui.config.DisplayType.SUB_DISPLAY_TYPE_VIDEO
import com.raite.crcc.systemui.config.ScreenConfig
import com.raite.crcc.systemui.provider.DefaultProviderManager
import com.raite.crcc.systemui.ui.subscreen.ScreenController

@UiThread
object GlobalDisplayFocusIndicatorManager {

    private const val TAG = "GlobalDisplayFocusIndicatorManager"

    private const val SYSTEM_PROP_FEATURE = "persist.debug.global_focus_indicator"
    private val mSystemPropFeatureLock = Any()
    private var mSystemPropFeature: Boolean = false

    private const val EXTRA_MESSENGER_BINDER = "messenger_binder"
    private const val EXTRA_VIEW_TYPE = "view_type"
    private const val EXTRA_ACTION = "action"
    private const val EXTRA_DISPLAY_ID = "display_id"
    private const val EXTRA_X = "x"
    private const val EXTRA_Y = "y"
    private const val EXTRA_WIDTH = "width"
    private const val EXTRA_HEIGHT = "height"
    private const val EXTRA_AT_TOP = "at_top"
    private const val EXTRA_AT_BOTTOM = "at_bottom"

    private const val EXTRA_KEY_CODE = "key_code"

    private val mUiHandler = Handler(Looper.getMainLooper())

    private var lastDisplayAtBottom: Boolean = false

    private var lastSubDisplayAtBottom: Boolean = false
    private var lastSubDisplayAtTop: Boolean = false

    private val mDisplayMessengerMap: MutableMap<Int, IBinder?> = mutableMapOf(
        DISPLAY_TYPE_OTHER to null,
        DISPLAY_TYPE_HOME to null,
        DISPLAY_TYPE_SETTING to null,
        DISPLAY_TYPE_HVAC to null,
        DISPLAY_TYPE_FAULT to null,
        DISPLAY_TYPE_INFO to null,
        DISPLAY_TYPE_SYSTEM to null,
    )

    private val mSubDisplayMessengerMap: MutableMap<Int, IBinder?> = mutableMapOf(
        SUB_DISPLAY_TYPE_CAMERA to null,
        SUB_DISPLAY_TYPE_A360 to null,
        SUB_DISPLAY_TYPE_VIDEO to null,
        SUB_DISPLAY_TYPE_DISK to null,
        SUB_DISPLAY_TYPE_LOG to null,
    )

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

    fun updateAppKeyCode(extras: Bundle?) {
        if (!mSystemPropFeature) {
            // 功能关闭
            return
        }

        extras?.let {
            val keyCode = extras.getInt(EXTRA_KEY_CODE, 0)
            val displayId = extras.getInt(EXTRA_DISPLAY_ID, 0)
            // @formatter:off
            LogUtil.i(TAG, "updateIndicatorInternal updateAppKeyCode keyCode:$keyCode " +
                    "displayId:$displayId AtBottom:$lastDisplayAtBottom")
            // @formatter:on
            if (displayId == Display.DEFAULT_DISPLAY) {
                if (lastDisplayAtBottom && keyCode == KeyEvent.KEYCODE_DPAD_DOWN) {
                    mUiHandler.post {
                        ScreenController.updateDisplayNaviFocus(true, true)
                    }
                }
            } else if (displayId == ScreenConfig.SECOND_DISPLAY_ID) {

            }

        }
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
        val viewType = extras.getInt(EXTRA_VIEW_TYPE, DISPLAY_TYPE_NONE)
        val focusAction = extras.getInt(EXTRA_ACTION, 0)
        val displayId = extras.getInt(EXTRA_DISPLAY_ID, 0)
        val x = extras.getFloat(EXTRA_X, 0f)
        val y = extras.getFloat(EXTRA_Y, 0f)
        val width = extras.getFloat(EXTRA_WIDTH, 0f)
        val height = extras.getFloat(EXTRA_HEIGHT, 0f)
        val atTop = extras.getBoolean(EXTRA_AT_TOP, false)
        val atBottom = extras.getBoolean(EXTRA_AT_BOTTOM, false)

        LogUtil.i(TAG, "updateIndicatorInternal viewType:$viewType action:$focusAction" +
                " displayId:$displayId x:$x y:$y width:$width height$height" +
                " atTop:$atTop atBottom:$atBottom binder:$messengerBinder")

        if (displayId == Display.DEFAULT_DISPLAY){
            lastDisplayAtBottom = if (width != 0f && height != 0f) {
                atBottom
            } else {
                false
            }

            if (viewType != DISPLAY_TYPE_NONE) {
                if (mDisplayMessengerMap[viewType] == null){
                    mDisplayMessengerMap[viewType] = messengerBinder
                }
            }

        } else if (displayId == ScreenConfig.SECOND_DISPLAY_ID) {
            lastSubDisplayAtBottom = if (width != 0f && height != 0f) {
                atBottom
            } else {
                false
            }

            lastSubDisplayAtTop = if (width != 0f && height != 0f) {
                atBottom
            } else {
                false
            }

            if (viewType != DISPLAY_TYPE_NONE) {
                if (mSubDisplayMessengerMap[viewType] == null){
                    mSubDisplayMessengerMap[viewType] = messengerBinder
                }
            }
        }

        getOrCreateDisplayFocusIndicatorManager(displayId).handleAction(
            messengerBinder = messengerBinder,
            action = focusAction,
            IndicatorLocation(x = x, y = y, width = width, height = height),
        )
    }

    fun sendMessenger(displayId: Int, msg: Int){
        LogUtil.i(TAG, "sendMessenger displayId:$displayId msg:$msg")
        if (displayId == Display.DEFAULT_DISPLAY) {
            var displayType = DefaultProviderManager.getDisplayType(appContext())
            LogUtil.i(TAG, "sendMessenger displayType:$displayType")
            if (displayType == DISPLAY_TYPE_HVAC) {
                displayType = DISPLAY_TYPE_SYSTEM
            }
            mDisplayMessengerMap[displayType]?.let {
                val targetMessenger = Messenger(it)
                val message = Message.obtain()
                message.what = msg
                kotlin.runCatching {
                    targetMessenger.send(message)
                }.onFailure { it.defaultLog(TAG) }
            }
        } else if (displayId == ScreenConfig.SECOND_DISPLAY_ID) {

        }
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