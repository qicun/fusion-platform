/*
 * Copyright (c) <2025>, <zlingsmart technology Corporation>.
 * All rights reserved.
 * The use, copying, distribution, transmission and modification of this file
 * are allowed only with the written authorization of Zlingsmart Technology.
 */

package com.raite.crcc.systemui.ui.panel

import android.animation.Animator
import android.animation.AnimatorSet
import android.animation.ObjectAnimator
import android.annotation.SuppressLint
import android.content.Context
import android.content.res.Configuration
import android.graphics.Color
import android.graphics.PixelFormat
import android.view.GestureDetector
import android.view.Gravity
import android.view.LayoutInflater
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.view.animation.LinearInterpolator
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProvider
import com.raite.crcc.systemui.App
import com.raite.crcc.systemui.R
import com.raite.crcc.systemui.common.BaseView
import com.raite.crcc.systemui.config.ScreenConfig
import com.raite.crcc.systemui.config.SettingsConfig
import com.raite.crcc.systemui.config.SettingsConfig.SETTINGS_FRAGMENT_BLUETOOTH
import com.raite.crcc.systemui.config.SettingsConfig.SETTINGS_FRAGMENT_FLAG
import com.raite.crcc.systemui.config.SettingsConfig.SETTINGS_FRAGMENT_HOTSPOT
import com.raite.crcc.systemui.config.SettingsConfig.SETTINGS_FRAGMENT_WIFI
import com.raite.crcc.systemui.config.UpdateType
import com.raite.crcc.systemui.databinding.PanelLayoutBinding
import com.raite.crcc.systemui.ui.ScreenOffManager
import com.raite.crcc.systemui.ui.status.StatusBarInfo
import com.raite.crcc.systemui.utils.Anim
import com.raite.crcc.systemui.utils.ClickViewLimitListener
import com.raite.crcc.systemui.utils.DisplayWindowManager
import com.raite.crcc.systemui.utils.Plog
import com.raite.crcc.systemui.utils.Tools
import com.raite.crcc.systemui.utils.UiUtil.setRaiteBackground
import com.raite.crcc.systemui.utils.UiUtil.setRaiteBackgroundColor
import com.raite.crcc.systemui.utils.UiUtil.setRaiteTextColor
import com.raite.crcc.systemui.utils.delayExecute
import com.raite.crcc.systemui.utils.getLauncherHost
import com.raite.crcc.systemui.utils.getString
import com.raite.crcc.systemui.utils.setLauncherHost
import com.raite.crcc.systemui.utils.setRaiteOnLongClickListener
import com.raite.crcc.systemui.utils.showToastShort
import com.raite.crcc.systemui.view.MySeekBar

/**
 * @Author lsh
 * @Date 2023/7/3 15:53
 * @Description 下拉/平铺面板
 */
@SuppressLint("ClickableViewAccessibility")
class QuickSetPanelManager private constructor() : BaseView() {

    private var mContext: Context = App.mContext
    private val mParams = WindowManager.LayoutParams()
    private val mHeight = ScreenConfig.PANEL_HEIGHT
    private var mStartY = 0F
    private var mCloseStartY = 0F
    private var mCloseY = 0F
    private var mStartTime = 0L
    private var mFlingExpand = false// 是否是Fling方式展开
    private var mExpanding = false // 是否正在展开
    private var mClosing = false// 是否正在关闭
    private var mTouchPanelBottomBtn = false// 是否手指按在面板下方按钮
    private var mlock = Any()
    private var mExpand = false// 是否已展开
    private val TAG = "QuickSetPanelManager"
    private val screenOffDelay = 300L
    private var isOff = true
    private var mPendingShowToast = false
    private var mPendingShowBtDisconnectToast = false

    private val mViewModel by lazy { ViewModelProvider(this)[QuickSetPanelVM::class.java] }


    private val panelBind: PanelLayoutBinding =
        PanelLayoutBinding.inflate(LayoutInflater.from(mContext))

    /**
     * 回调状态
     */
    private val observer =
        Observer { (updateType, id, time, value1, value2, values3, values4): StatusBarInfo ->
            when (updateType) {
                UpdateType.UPDATE_TYPE_LINK -> {}
                UpdateType.UPDATE_TYPE_TIME -> {}
                UpdateType.UPDATE_TYPE_VOLUME_MEDIA -> {
                    Plog.e(
                        TAG,
                        "更新SeekBar-----媒体 value1 = $value1 value2 = $value2 values3 = $values3"
                    )
                    panelBind.mediaSb.setProgress(value2, values3)// for changed

                }

                UpdateType.SYNC_TYPE_VOLUME_MEDIA -> {
                    panelBind.mediaSb.setProgress(value2, values3)// for sync
                }

                UpdateType.UPDATE_TYPE_VOLUME_RING -> {
                    Plog.e(TAG, "更新SeekBar-----来电")
                    panelBind.ringSb.setProgress(value2, values3)
                }

                UpdateType.SYNC_TYPE_VOLUME_RING -> {
                    panelBind.ringSb.setProgress(value2, values3)
                }

                UpdateType.UPDATE_TYPE_VOLUME_CALL -> {
                    Plog.e(TAG, "更新SeekBar-----通话")
                    panelBind.callSb.setProgress(value2, values3)
                }

                UpdateType.SYNC_TYPE_VOLUME_CALL -> {
                    panelBind.callSb.setProgress(value2, values3)
                }

                UpdateType.UPDATE_TYPE_USB -> {}
                UpdateType.UPDATE_TYPE_HOTSPOT -> {
                    if (!mViewModel.isHotSpotEnabled() && mExpand && mPendingShowToast) {
                        showToastShort(getString(R.string.toast_hotspot_disconnected))
                    }
                    Anim.stopHotSpotAnim(panelBind.mdIv, mViewModel.isHotSpotEnabled())
                    panelBind.mdIv.setImageResource(id)
                    panelBind.mdTv.setTextColor(value2)
                    panelBind.mdBox.setBackgroundResource(values3)
                }

                UpdateType.UPDATE_TYPE_WIFI -> {
                    if (!mViewModel.isWifiEnabled() && mExpand && mPendingShowToast) {
                        showToastShort(getString(R.string.toast_wifi_disconnected))
                    }
                    Anim.stopWifiAnim(panelBind.wifiIv)
                    panelBind.wifiIv.setImageResource(id)
                    panelBind.wifiTv.setTextColor(value2)
                    panelBind.wifiBox.setBackgroundResource(values3)
                }

                UpdateType.UPDATE_TYPE_MS -> Unit
                UpdateType.UPDATE_TYPE_BT -> {
                    if (mPendingShowBtDisconnectToast && !value1) {
                        showToastShort(getString(R.string.toast_bluetooth_disconnected))
                    }
                    mPendingShowBtDisconnectToast = false
                    Anim.stopBtAnim(panelBind.btIv)
                    panelBind.btIv.setImageResource(id)
                    panelBind.btTv.setTextColor(value2)
                    panelBind.btBox.setBackgroundResource(values3)
                }

                else -> {}
            }
        }

    init {
        initPanelParams()
        mViewModel.getLiveData().observeForever(observer)
        mViewModel.syncVolume()
        changeSkin()

        panelBind.screenOffBox.setOnClickListener(object : ClickViewLimitListener() {
            override fun onClickView(v: View?) {
                Plog.i(TAG, "点击熄屏")
                screenOff()
            }
        })

        panelBind.btBox.setOnClickListener {
            Plog.i(TAG, "打开/关闭蓝牙")
            if (mViewModel.isBTEnabled()) {
                mPendingShowBtDisconnectToast = true
            } else {
                Anim.startBtAnim(panelBind.btIv)
            }
            mViewModel.switchBTStatus()

        }
        panelBind.btBox.setRaiteOnLongClickListener {
            Tools.openApp(
                context = mContext,
                packageName = SettingsConfig.SETTINGS_PACKAGE_NAME,
                className = SettingsConfig.SETTINGS_CLASS_NAME,
                key = SETTINGS_FRAGMENT_FLAG,
                value = SETTINGS_FRAGMENT_BLUETOOTH
            )
            fastClosePanel(true)
            hideAllMenu()
        }
        panelBind.wifiBox.setOnClickListener {
            mPendingShowToast = true
            Plog.i(TAG, "打开/关闭Wifi")
            // 热点开启时，再开启WiFi的时候提示
            if (mViewModel.isHotSpotEnabled() && mViewModel.isWifiEnabled().not()) {
                showToastShort(getString(R.string.toast_wifi_open_hotspot_close))
            }
            Anim.stopHotSpotAnim(panelBind.mdIv, mViewModel.isHotSpotEnabled())
            if (!mViewModel.isWifiEnabled()) {
                Anim.startWifiAnim(panelBind.wifiIv)
            }
            mViewModel.switchWifiStatus()
        }
        panelBind.wifiBox.setRaiteOnLongClickListener {
            Tools.openApp(
                context = mContext,
                packageName = SettingsConfig.SETTINGS_PACKAGE_NAME,
                className = SettingsConfig.SETTINGS_CLASS_NAME,
                key = SETTINGS_FRAGMENT_FLAG,
                value = SETTINGS_FRAGMENT_WIFI
            )
            fastClosePanel(true)
            hideAllMenu()
        }
        panelBind.mdBox.setOnClickListener {
            Plog.i(TAG, "打开/关闭 热点")
            mPendingShowToast = true
            if (!mViewModel.isHotSpotEnabled()) {
                Anim.startHotSpotAnim(panelBind.mdIv)
            }
            mViewModel.switchHotSpot()
            Anim.stopWifiAnim(panelBind.wifiIv)
        }
        panelBind.mdBox.setRaiteOnLongClickListener {
            Tools.openApp(
                context = mContext,
                packageName = SettingsConfig.SETTINGS_PACKAGE_NAME,
                className = SettingsConfig.SETTINGS_CLASS_NAME,
                key = SETTINGS_FRAGMENT_FLAG,
                value = SETTINGS_FRAGMENT_HOTSPOT
            )
            fastClosePanel(true)
            hideAllMenu()
        }
        panelBind.container.setOnTouchListener { _, event ->
            mTouchPanelBottomBtn = false
            return@setOnTouchListener mCloseGestureDetector.onTouchEvent(event)
        }
        panelBind.closeBtn.setOnTouchListener { _, event ->
            onCloseBtnTouchEvent(event)
            return@setOnTouchListener false
        }
        // 媒体音量
        panelBind.mediaSb.setListener(object : MySeekBar.OnProgressChangeListener {
            override fun onChanged(max: Int, progress: Int) {
                mViewModel.setMediaVolume(max, progress)
            }
        })
        // 来电音量
        panelBind.ringSb.setListener(object : MySeekBar.OnProgressChangeListener {
            override fun onChanged(max: Int, progress: Int) {
                mViewModel.setRingVolume(max, progress)
            }
        })
        // 通话音量
        panelBind.callSb.setListener(object : MySeekBar.OnProgressChangeListener {
            override fun onChanged(max: Int, progress: Int) {
                mViewModel.setCallVolume(max, progress)
            }
        })
    }

    private fun hideAllMenu() {
        if (mContext.getLauncherHost() == 1) {
            mContext.setLauncherHost(0)
        }
    }

    // 息屏背景始终不选中颜色，只在点击的时候判断当前的主题色，如：黑色-点击的时候浅蓝黑底，白色-深蓝白底
    private fun screenOff() {
        if (isOff) {
            isOff = false
            panelBind.screenOffBox.setRaiteBackground(mContext, R.drawable.panel_button_select)
            panelBind.tvScreenOff.setRaiteTextColor(mContext, R.color.no_skin_txt_black)
            panelBind.ivScreenOff.setColorFilter(Color.parseColor("#04101E"))
        } else {
            isOff = true
            panelBind.screenOffBox.setRaiteBackground(mContext, R.drawable.panel_button_select)
            panelBind.tvScreenOff.setRaiteTextColor(mContext, R.color.no_skin_txt_black)
            panelBind.ivScreenOff.setColorFilter(Color.parseColor("#04101E"))
        }
        delayExecute({
            fastClosePanel(true)
            ScreenOffManager.screenOff()
            isOff = false
            panelBind.screenOffBox.setRaiteBackground(mContext, R.drawable.panel_button_nor)
            panelBind.tvScreenOff.setRaiteTextColor(mContext, R.color.panel_box_text_color_nor)
            panelBind.ivScreenOff.setColorFilter(Color.parseColor("#959595"))
        }, screenOffDelay)
    }

    @SuppressLint("WrongConstant")
    private fun initPanelParams() {
        mParams.title = getString(R.string.panel_title)
        // WindowManager.LayoutParams.TYPE_NOTIFICATION_SHADE = 2040
        mParams.type = 2017
        mParams.gravity = Gravity.TOP
        mParams.fitInsetsTypes = 0
        mParams.isFitInsetsIgnoringVisibility = true
        mParams.width = WindowManager.LayoutParams.MATCH_PARENT
        mParams.height = mHeight
        mParams.verticalMargin = 0F
        mParams.windowAnimations = R.style.panel_pop_in
        mParams.flags = (WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
                or WindowManager.LayoutParams.FLAG_TOUCHABLE_WHEN_WAKING
                or WindowManager.LayoutParams.FLAG_SPLIT_TOUCH
                or WindowManager.LayoutParams.FLAG_WATCH_OUTSIDE_TOUCH
                or WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS)
        mParams.format = PixelFormat.TRANSLUCENT
    }

    private val mCloseGestureDetector =
        GestureDetector(mContext, object : GestureDetector.OnGestureListener {
            override fun onDown(e: MotionEvent): Boolean = false
            override fun onSingleTapUp(e: MotionEvent): Boolean = false
            override fun onLongPress(e: MotionEvent) = Unit
            override fun onShowPress(e: MotionEvent) = Unit

            override fun onScroll(
                e1: MotionEvent?, e2: MotionEvent, distanceX: Float, distanceY: Float
            ): Boolean = false

            override fun onFling(
                e1: MotionEvent?, e2: MotionEvent, velocityX: Float, velocityY: Float
            ): Boolean {
                if (velocityY < -20) {
                    fastClosePanel()
                }
                return false
            }
        })

    companion object {
        private const val DEBUG = false

        @SuppressLint("StaticFieldLeak")
        private var mInstance: QuickSetPanelManager? = null

        @Synchronized
        fun getInstance(): QuickSetPanelManager {
            if (mInstance == null) {
                mInstance = QuickSetPanelManager()
            }
            return mInstance!!
        }
    }

    private val mStatusBarGestureDetector =
        GestureDetector(mContext, object : GestureDetector.OnGestureListener {
            override fun onDown(e: MotionEvent): Boolean = false
            override fun onShowPress(e: MotionEvent) = Unit
            override fun onSingleTapUp(e: MotionEvent): Boolean = false
            override fun onScroll(
                e1: MotionEvent?,
                e2: MotionEvent,
                distanceX: Float,
                distanceY: Float
            ): Boolean = false

            override fun onLongPress(e: MotionEvent) = Unit
            override fun onFling(
                e1: MotionEvent?,
                e2: MotionEvent,
                velocityX: Float,
                velocityY: Float
            ): Boolean {
                Plog.w(TAG, "onFling: ${e1?.y} ${e2.y} velocityY=$velocityY")
                if (velocityY > 10) {
                    mFlingExpand = true
                    fastOpenPanel(true, e2.y)
                }
                return false
            }
        })

    fun onOpenTouchEvent(event: MotionEvent) {
        // 熄屏时不滑出快捷设置面板
        if (ScreenOffManager.mShowing) {
            Plog.i(TAG, "onOpenTouchEvent return by ScreenOffView is showing")
            return
        }
        mStatusBarGestureDetector.onTouchEvent(event)
        when (event.action) {
            MotionEvent.ACTION_DOWN -> {
                mStartTime = System.currentTimeMillis()
            }

            MotionEvent.ACTION_UP -> {
                if (mStartY == mHeight.toFloat()) {
                    mExpand = true
                } else if (mStartY >= ScreenConfig.STATUS_BAR_HEIGHT) {
                    fastOpenPanel(true, mStartY)
                    mExpand = true
                } else if (!mFlingExpand) {
                    fastClosePanel(close = true, startY = mStartY)
                }
                mFlingExpand = false
                mExpanding = false
            }

            MotionEvent.ACTION_MOVE -> {
                followFingerOpenPanel(event.y)
            }
        }
    }

    private fun onCloseBtnTouchEvent(event: MotionEvent) {
        mTouchPanelBottomBtn = true
        when (event.action) {
            MotionEvent.ACTION_DOWN -> {
                mCloseStartY = event.rawY
            }

            MotionEvent.ACTION_UP -> {
                if (mCloseY == 0F) {
                    mExpand = false
                    panelBind.root.visibility = View.GONE
                } else if (mCloseY != mHeight.toFloat()) {
                    fastClosePanel(close = true, startY = mCloseY + mHeight)
                }
                mTouchPanelBottomBtn = false
                mClosing = false
            }

            MotionEvent.ACTION_MOVE -> {
                followFingerClosePanel(mCloseStartY, event.rawY)
            }
        }
    }

    /**
     * 添加临时占用的面板
     */
    fun addOccupyPanel(@DisplayWindowManager windowManager: WindowManager?) {
        windowManager?.addView(panelBind.root, mParams)
        panelBind.root.visibility = View.GONE
        mViewModel.getDefaultStatus()
        mExpand = true
    }

    /**
     * 跟随手指打开面板
     */
    private fun followFingerOpenPanel(scrollY: Float) {
        if (DEBUG) {
            Plog.i(TAG, "scrollY=$scrollY")
        }
        panelBind.root.visibility = View.VISIBLE
        val startY = if (!mExpanding) 0F else mStartY
        val endY = if (scrollY >= mHeight.toFloat()) {
            mHeight.toFloat()
        } else {
            scrollY
        }
        val anim = ObjectAnimator.ofFloat(
            panelBind.root, "translationY",
            startY - mHeight.toFloat(), endY - mHeight.toFloat()
        )
        val animatorSet = AnimatorSet()
        animatorSet.duration = 20
        animatorSet.play(anim)
        animatorSet.interpolator = LinearInterpolator()
        animatorSet.start()
        mStartY = endY
        mExpanding = true
    }

    /**
     * 跟随手指关闭面板
     */
    private fun followFingerClosePanel(startY: Float, endY: Float = 0F) {
        // 下边按钮与面板下边距离
        val bottomBtnAndPanelDistance = mHeight - startY
        val startYTemp = if (mClosing) {
            mCloseY
        } else {
            0F
        }
        val scrollToY = if (endY + bottomBtnAndPanelDistance >= mHeight) {
            0F
        } else {
            endY + bottomBtnAndPanelDistance - mHeight.toFloat()
        }
        if (DEBUG) {
            Plog.i(
                TAG,
                "$startY $endY startYTemp=$startYTemp scrollToY=$scrollToY " +
                        "bottomBtnAndPanelDistance=$bottomBtnAndPanelDistance"
            )
        }
        val anim = ObjectAnimator.ofFloat(
            panelBind.root, "translationY", startYTemp, scrollToY
        )
        val animatorSet = AnimatorSet()
        animatorSet.duration = 20
        animatorSet.play(anim)
        animatorSet.interpolator = LinearInterpolator()
        animatorSet.start()
        mCloseY = scrollToY
        mClosing = true
    }

    private fun fastOpenPanel(open: Boolean = false, startY: Float = 0F) {
        Plog.i(TAG, "fastOpenPanel $mExpand $open")
        if (!mExpand || open) {
            val anim = ObjectAnimator.ofFloat(
                panelBind.root, "translationY",
                startY - mHeight.toFloat(), 0F
            )
            val animatorSet = AnimatorSet()
            animatorSet.duration = 500
            animatorSet.play(anim)
            animatorSet.interpolator = LinearInterpolator()
            animatorSet.addListener(object : Animator.AnimatorListener {
                override fun onAnimationStart(animation: Animator) = Unit
                override fun onAnimationCancel(animation: Animator) = Unit
                override fun onAnimationRepeat(animation: Animator) = Unit

                override fun onAnimationEnd(animation: Animator) {
                    mExpand = true
                }
            })
            animatorSet.start()
        }
    }

    fun fastClosePanel(close: Boolean = false, startY: Float = 0F) {
        Plog.i(TAG, "fastClosePanel mExpand=$mExpand close=$close")
        if (mExpand || close) {
            val tempY = if (startY > 0) {
                startY - mHeight.toFloat()
            } else {
                0F
            }
            val anim = ObjectAnimator.ofFloat(
                panelBind.root, "translationY", tempY, -mHeight.toFloat()
            )
            val animatorSet = AnimatorSet()
            animatorSet.duration = 500
            animatorSet.play(anim)
            animatorSet.interpolator = LinearInterpolator()//自定义插值器
            animatorSet.addListener(object : Animator.AnimatorListener {
                override fun onAnimationStart(animation: Animator) = Unit
                override fun onAnimationCancel(animation: Animator) = Unit
                override fun onAnimationRepeat(animation: Animator) = Unit

                override fun onAnimationEnd(animation: Animator) {
                    mExpand = false
                    panelBind.root.visibility = View.GONE
                }
            })
            animatorSet.start()
        }
    }

    private fun changeSkin() {
        panelBind.container.setRaiteBackgroundColor(mContext, R.color.panel_bg)
        // 息屏背景始终不选中颜色，只在点击的时候判断当前的主题色，如：黑色-点击的时候浅蓝黑底，白色-深蓝白底
        panelBind.screenOffBox.setRaiteBackground(mContext, R.drawable.panel_button_nor)
        panelBind.ivScreenOff.setColorFilter(Color.parseColor("#959595"))
        panelBind.tvScreenOff.setRaiteTextColor(mContext, R.color.panel_box_text_color_nor)

        panelBind.mediaSb.setRaiteBackgroundColor(mContext, R.color.seekbar_bg)
        panelBind.ringSb.setRaiteBackgroundColor(mContext, R.color.seekbar_bg)
        panelBind.callSb.setRaiteBackgroundColor(mContext, R.color.seekbar_bg)

        panelBind.ivMediaVolume.setImageResource(R.drawable.exp_volume_media)
        panelBind.ivRingVolume.setImageResource(R.drawable.exp_volume_ring)
        panelBind.ivCallVolume.setImageResource(R.drawable.exp_volume_call)

        panelBind.tvMediaVolume.setRaiteTextColor(mContext, R.color.white)
        panelBind.tvRingVolume.setRaiteTextColor(mContext, R.color.white)
        panelBind.tvCallVolume.setRaiteTextColor(mContext, R.color.white)

        if (mViewModel.isBTEnabled()) {
            // 黑夜模式：浅底黑字
            panelBind.btBox.setRaiteBackground(mContext, R.drawable.panel_button_select)
            panelBind.btIv.setImageResource(R.drawable.exp_bt)
            panelBind.btTv.setRaiteTextColor(mContext, R.color.no_skin_txt_black)
        } else {
            // 默认灰
            panelBind.btBox.setRaiteBackground(mContext, R.drawable.panel_button_nor)
            panelBind.btIv.setImageResource(R.drawable.exp_bt_white)
            panelBind.btTv.setRaiteTextColor(mContext, R.color.panel_box_text_color_nor)
        }

        if (mViewModel.isWifiEnabled()) {
            panelBind.wifiBox.setRaiteBackground(mContext, R.drawable.panel_button_select)
            panelBind.wifiIv.setImageResource(R.drawable.exp_wifi)
            panelBind.wifiTv.setRaiteTextColor(mContext, R.color.no_skin_txt_black)
        } else {
            panelBind.wifiBox.setRaiteBackground(mContext, R.drawable.panel_button_nor)
            panelBind.wifiIv.setImageResource(R.drawable.exp_wifi_white)
            panelBind.wifiTv.setRaiteTextColor(mContext, R.color.panel_box_text_color_nor)
        }

        if (mViewModel.isHotSpotEnabled()) {
            panelBind.mdBox.setRaiteBackground(mContext, R.drawable.panel_button_select)
            panelBind.mdIv.setImageResource(R.drawable.exp_md)
            panelBind.mdTv.setRaiteTextColor(mContext, R.color.no_skin_txt_black)
        } else {
            panelBind.mdBox.setRaiteBackground(mContext, R.drawable.panel_button_nor)
            panelBind.mdIv.setImageResource(R.drawable.exp_md_white)
            panelBind.mdTv.setRaiteTextColor(mContext, R.color.panel_box_text_color_nor)
        }
    }

    fun onConfigurationChanged(newConfig: Configuration) = changeSkin()
}
