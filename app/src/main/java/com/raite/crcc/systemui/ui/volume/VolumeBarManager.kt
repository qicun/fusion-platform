/*
 * Copyright (c) <2025>, <zlingsmart technology Corporation>.
 * All rights reserved.
 * The use, copying, distribution, transmission and modification of this file
 * are allowed only with the written authorization of Zlingsmart Technology.
 */

package com.raite.crcc.systemui.ui.volume

import android.annotation.SuppressLint
import android.content.res.Configuration
import android.graphics.PixelFormat
import android.os.Handler
import android.os.Looper
import android.view.Gravity
import android.view.LayoutInflater
import android.view.MotionEvent
import android.view.ViewGroup
import android.view.WindowManager
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProvider
import com.raite.crcc.systemui.App
import com.raite.crcc.systemui.R
import com.raite.crcc.systemui.common.BaseView
import com.raite.crcc.systemui.config.ServiceConfig
import com.raite.crcc.systemui.config.UpdateType
import com.raite.crcc.systemui.databinding.LayoutVolumeViewBinding
import com.raite.crcc.systemui.ui.status.StatusBarInfo
import com.raite.crcc.systemui.utils.Plog
import com.raite.crcc.systemui.utils.UiUtil.setRaiteBackgroundColor
import com.raite.crcc.systemui.utils.loge
import com.raite.crcc.systemui.view.VolumeSeekBar
import com.raite.crcc.systemui.ui.volume.VolumeBarVM

/**
 * @Author zl
 * @Date 2023/10/12
 * @Description
 * 音量条-只支持媒体音量
 */
@SuppressLint("ClickableViewAccessibility")
class VolumeBarManager private constructor() : BaseView() {

    private var mContext = App.mContext
    private val mWindowManager = ServiceConfig.getWindowManagerByUiContext()
    private val mViewModel by lazy { ViewModelProvider(this)[VolumeBarVM::class.java] }
    private var binding = LayoutVolumeViewBinding.inflate(LayoutInflater.from(App.mContext))
    private val mHandler: Handler = Handler(Looper.getMainLooper())
    private val mLock = Any()
    private var mShowing = false

    companion object {
        private const val TAG = "VolumeBarManager"

        /** 延时隐藏时间 */
        private const val HIDE_IN_MILLIS = 3000L
        private var mInstance: VolumeBarManager? = null

        fun getInstance(): VolumeBarManager {
            if (mInstance == null) {
                mInstance = VolumeBarManager()
            }
            return mInstance!!
        }

    }

    private val runnable = Runnable {
        hideVolumeBar()
    }

    fun showVolumeBar() {
        synchronized(mLock) {
            try {
                if (!mShowing) {
                    mWindowManager.addView(binding.root, volumeBarLayoutParams())
                }
                mShowing = true
                mHandler.removeCallbacks(runnable)
                mHandler.postDelayed(runnable, HIDE_IN_MILLIS)
            } catch (e: IllegalArgumentException) {
                Plog.e(TAG, "showVolumeBar: ", e)
            }
        }
    }

    private fun hideVolumeBar() {
        synchronized(mLock) {
            try {
                mShowing = false
                mWindowManager.removeView(binding.root)
            } catch (e: IllegalArgumentException) {
                loge("$e")
            }
        }
    }

    private val observer =
        Observer { (updateType, id, time, value1, value2, values3, values4): StatusBarInfo ->
            when (updateType) {
                UpdateType.UPDATE_TYPE_VOLUME_MEDIA -> {
                    Plog.e(TAG, "更新-音量条-媒体")
                    if (value1) {
                        binding.mediaSb.setProgress(0, 0)// for muted
                    } else {
                        binding.mediaSb.setProgress(value2, values3)// for changed
                    }
                }
            }
        }
    init {
        mViewModel.getSingleLiveData().observes(observer)
        mViewModel.getDefaultVolume()
        // 禁止用户滑动/点击
        with(binding.mediaSb) {
            isClickable = false
            isEnabled = false
            isSelected = false
            setOnTouchListener { v, event -> return@setOnTouchListener true }
        }
        binding.mediaSb.setListener(object : VolumeSeekBar.OnProgressChangeListener {
            override fun onChanged(max: Int, progress: Int) {
                mViewModel.setMediaVolume(max, progress)
            }
        })
        // click outside area,hide volume bar
        binding.container.setOnTouchListener { v, event ->
            if (event.action == MotionEvent.ACTION_OUTSIDE) {
                hideVolumeBar()
                return@setOnTouchListener false
            }
            return@setOnTouchListener true
        }
    }

    @SuppressLint("WrongConstant")
    private fun volumeBarLayoutParams(): WindowManager.LayoutParams {
        val lp = WindowManager.LayoutParams()
        lp.title = "VolumeVar"
        lp.width = ViewGroup.LayoutParams.WRAP_CONTENT
        lp.height = ViewGroup.LayoutParams.WRAP_CONTENT
        lp.format = PixelFormat.TRANSLUCENT
        lp.gravity = Gravity.TOP
        lp.verticalMargin = 0.1f
        lp.windowAnimations = R.style.volume_bar_anim
        lp.type = 2020// WindowManager.LayoutParams.TYPE_VOLUME_OVERLAY
        lp.flags = (WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
                or WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL
                or WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED
                or WindowManager.LayoutParams.FLAG_WATCH_OUTSIDE_TOUCH)
        return lp
    }

    private fun changeSkin() {
        Plog.i(TAG, "=====修改音量条皮肤=====生效=====")
        binding.volumeBarBg.setRaiteBackgroundColor(mContext, R.color.volume_bar_bg)
        binding.mediaSb.setRaiteBackgroundColor(mContext, R.color.seekbar_bg)
    }

    fun onConfigurationChanged(newConfig: Configuration) = changeSkin()
}