/*
 * Copyright (c) <2025>, <zlingsmart technology Corporation>.
 * All rights reserved.
 * The use, copying, distribution, transmission and modification of this file
 * are allowed only with the written authorization of Zlingsmart Technology.
 */

package com.raite.crcc.systemui.ui.keyguard

import android.annotation.SuppressLint
import android.app.Presentation
import android.content.Context
import android.graphics.Color
import android.os.Bundle
import android.view.Display
import android.view.LayoutInflater
import android.view.WindowInsets
import android.view.WindowManager
import android.widget.FrameLayout
import android.widget.TextView
import com.raite.crcc.systemui.R
import com.raite.crcc.systemui.config.ServiceConfig
import com.raite.crcc.systemui.databinding.KeyguardLayoutBinding
import com.raite.crcc.systemui.utils.Dates
import com.raite.crcc.systemui.utils.Plog

/**
 * @Author lsh
 * @Date 2023/7/3 17:04
 * @Description 锁屏
 */
class KeyguardManager private constructor(context: Context) {
    private var mContext: Context = context
    private var mLastTime: String = "00:00"
    private var mPresentationList = arrayListOf<KeyguardPresentation>()
    private var mListener: OnKeyguardPresentationStatusListener? = null

    interface OnKeyguardPresentationStatusListener {
        fun onShow()
        fun onHide()
    }

    companion object {

        private const val TAG = "KeyguardManager"

        @SuppressLint("StaticFieldLeak")
        private var mInstance: KeyguardManager? = null

        @Synchronized
        fun getInstance(context: Context): KeyguardManager {
            if (mInstance == null) {
                mInstance = KeyguardManager(context)
            }
            return mInstance!!
        }
    }

    fun setListener(listener: OnKeyguardPresentationStatusListener) {
        this.mListener = listener
    }

    fun show() {
        Plog.i(TAG, "show")
        val displayManager = ServiceConfig.getDisplayManager()
        KeyguardPresentation(
            mContext, displayManager.getDisplay(Display.DEFAULT_DISPLAY),
            LayoutInflater.from(mContext)
        ).apply {
            show()
            mListener?.onShow()
            mPresentationList.add(this)
        }
    }

    fun hide() {
        if (mPresentationList.isNotEmpty()) {
            mPresentationList.forEach {
                it.dismiss()
            }
        }
    }

    inner class KeyguardPresentation(
        context: Context, display: Display,
        private val layoutInflater: LayoutInflater
    ) : Presentation(context, display, R.style.Keyguard_Presentation) {
        private val MOVE_CLOCK_TIMEOUT: Long = 10000 // 10s
        private var mUsableWidth = 0
        private var mUsableHeight = 0
        private var mTimeTv: TextView? = null
        private var mDateTv: TextView? = null
        private var mContainer: FrameLayout? = null

        private var mMoveTextRunnable: Runnable = object : Runnable {
            override fun run() {
                setupTime()
                mTimeTv!!.postDelayed(this, MOVE_CLOCK_TIMEOUT)
            }
        }

        init {
            window!!.setType(WindowManager.LayoutParams.TYPE_KEYGUARD_DIALOG)
            setCancelable(false)
        }

        // Do not allow anything to cancel KeyguardPresetation except KeyguardDisplayManager.
        override fun cancel() {
            Plog.i(TAG, "cancel")
        }

        override fun onDetachedFromWindow() {
            Plog.i(TAG, "onDetachedFromWindow")
            mPresentationList.remove(this)
            mLastTime = "00:00"
            mTimeTv?.removeCallbacks(mMoveTextRunnable)
            mListener?.onHide()
        }

        @SuppressLint("InflateParams")
        override fun onCreate(savedInstanceState: Bundle?) {
            super.onCreate(savedInstanceState)
            Plog.i(TAG, "KeyguardPresentation onCreate")
            (ServiceConfig.getWindowManagerByUiContext()).let {
                mUsableWidth = it.currentWindowMetrics.bounds.right
                mUsableHeight = it.currentWindowMetrics.bounds.bottom
            }

            setContentView(KeyguardLayoutBinding.inflate(layoutInflater).root)

            window!!.insetsController?.hide(
                WindowInsets.Type.statusBars()
                        or WindowInsets.Type.navigationBars()
            )
            window!!.attributes.fitInsetsTypes = 0
            window!!.isNavigationBarContrastEnforced = false
            window!!.navigationBarColor = Color.TRANSPARENT

            mTimeTv = findViewById(R.id.tv_keyguard_time)
            mDateTv = findViewById(R.id.tv_keyguard_date)
            mContainer = findViewById(R.id.container)
            mContainer!!.setOnClickListener {
                Plog.i(TAG, "click container")
                dismiss()
            }
            setupTime()
            // Avoid screen burn in
            mTimeTv?.post(mMoveTextRunnable)
        }

        private fun setupTime() {
            val timeNow = Dates().getTimeFormat()
            Plog.i(TAG, "setupTime $timeNow")
            mTimeTv?.post {
                if (mLastTime != timeNow) {
                    mLastTime = timeNow
                    if (mTimeTv != null && mDateTv != null) {
                        mTimeTv!!.text = timeNow
                        mDateTv!!.text = Dates().getNowDateWeek(mContext)
                    }
                }
            }
        }
    }
}
