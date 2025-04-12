/*
 * Copyright (c) <2025>, <zlingsmart technology Corporation>.
 * All rights reserved.
 * The use, copying, distribution, transmission and modification of this file
 * are allowed only with the written authorization of Zlingsmart Technology.
 */

package com.raite.crcc.systemui.ui.status

import android.annotation.DisplayContext
import android.annotation.SuppressLint
import android.content.Context
import android.content.res.Configuration
import android.view.LayoutInflater
import android.view.View
import android.view.WindowManager
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProvider
import com.raite.crcc.systemui.CmdQueue
import com.raite.crcc.systemui.R
import com.raite.crcc.systemui.common.BaseView
import com.raite.crcc.systemui.common.IConfigChangedListener
import com.raite.crcc.systemui.config.UpdateType
import com.raite.crcc.systemui.databinding.StatusbarLayoutBinding
import com.raite.crcc.systemui.ui.volume.VolumeBarManager
import com.raite.crcc.systemui.utils.Dates
import com.raite.crcc.systemui.utils.DisplayWindowManager
import com.raite.crcc.systemui.utils.Plog
import com.raite.crcc.systemui.utils.UiUtil
import com.raite.crcc.systemui.utils.UiUtil.setRaiteBackgroundColor
import com.raite.crcc.systemui.utils.UiUtil.setRaiteDrawable
import com.raite.crcc.systemui.utils.UiUtil.setRaiteTextColor
import com.raite.crcc.systemui.utils.gone
import com.raite.crcc.systemui.utils.loge
import org.greenrobot.eventbus.EventBus
import org.greenrobot.eventbus.Subscribe
import org.greenrobot.eventbus.ThreadMode

/**
 * @Author lsh
 * @Date 2023/7/11 15:32
 * @Description
 */
class StatusBarView(
    @DisplayContext val mDisplayContext: Context,
    commandQueue: CmdQueue, displayId: Int,
    @DisplayWindowManager private val mDisplayWindowManager: WindowManager?
) : BaseView(), View.OnClickListener, CmdQueue.Callback,
    IConfigChangedListener {

    private var mDisplayId = displayId
    private val mViewModel by lazy { ViewModelProvider(this)[StatusBarVM::class.java] }
    private var mRootView: View
    private lateinit var mBind: StatusbarLayoutBinding
    private val TAG = "StatusBarView"
    private var volumeRes = R.drawable.sb_volume_middle
    private val ids = intArrayOf(
        R.id.callContainer
    )

    /**
     * 回调状态
     */
    private val observer =
        Observer { (updateType, resId, time, v1, v2, v3, v4): StatusBarInfo ->
            Plog.i(TAG, "updateType = $updateType,resid = $resId,v1 = $v1；max = $v2；current = $v3")
            when (updateType) {
                UpdateType.UPDATE_TYPE_LINK -> {}
                UpdateType.UPDATE_TYPE_TIME -> updateTimeUi(time)
                UpdateType.UPDATE_TYPE_VOLUME_MEDIA -> {
                    Plog.i(TAG, "UPDATE_TYPE_VOLUME_MEDIA")
                    if (v1) {
                        mBind.vlBtn.setImageResource(R.drawable.sb_volume_mute)
                    } else {
                        volumeRes = resId
                        mBind.vlBtn.setImageResource(resId)
                        loge("主屏--图标 = $volumeRes；max = $v2；current = $v3")
                    }
                }

                UpdateType.UPDATE_TYPE_VOLUME_RING -> {}
                UpdateType.UPDATE_TYPE_VOLUME_CALL -> {}
                UpdateType.UPDATE_TYPE_USB -> {
                    Plog.i(TAG, "UPDATE_TYPE_USB")
                    mBind.usbBtn.visibility = if (v1) View.VISIBLE else View.GONE
                    mBind.usbBtn.setBackgroundResource(resId)
                }

                UpdateType.UPDATE_TYPE_HOTSPOT -> {
                    Plog.i(TAG, "UPDATE_TYPE_HOTSPOT")
                    mBind.hsBtn.visibility = if (v1) View.VISIBLE else View.GONE
                    mBind.hsBtn.setBackgroundResource(resId)
                }

                UpdateType.UPDATE_TYPE_WIFI -> {
                    Plog.i(TAG, "UPDATE_TYPE_WIFI")
                    mBind.wifiBtn.visibility = if (v1) View.VISIBLE else View.GONE
                    mBind.wifiBtn.setBackgroundResource(v4)
                }

                UpdateType.UPDATE_TYPE_MS -> {}
                UpdateType.UPDATE_TYPE_BT_CONNECT -> {
                    mBind.btBtn.setBackgroundResource(resId)
                }

                UpdateType.UPDATE_TYPE_BT_SB -> {
                    mBind.btBtn.visibility = if (v1) View.VISIBLE else View.GONE
                    mBind.btBtn.setBackgroundResource(resId)
                }

                UpdateType.UPDATE_TYPE_BT_CALL -> {
                    mBind.callContainer.visibility = if (v1) View.VISIBLE else View.GONE
                    mBind.tvCall.setText(resId)
                }
            }
        }

    fun getRootView(): View = mRootView

    init {
        commandQueue.registerCallback(this)
        mBind = StatusbarLayoutBinding.inflate(LayoutInflater.from(mDisplayContext))
        mRootView = mBind.root
        initView()
        EventBus.getDefault().register(this);
        mViewModel.getLiveData().observeForever(observer)
        mViewModel.getSingleLiveData().observes(observer)
        mViewModel.getCurrStatus()
        mBind.tvTime.text = Dates().getTimeFormat()
        changeStatusBarSkin()
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    fun onMessageEvent(event: StatusBarInfo?) {

    }


    private fun changeStatusBarSkin() {
        Plog.i(TAG, "=====修改状态栏皮肤=====生效=====")
        // change status bar background
        mBind.statusView.setRaiteBackgroundColor(mDisplayContext, R.color.status_bar_bg)
        // change status bar icon
        mBind.tvTime.setRaiteTextColor(mDisplayContext, R.color.white)
        mBind.vlBtn.setImageResource(volumeRes)
        mBind.usbBtn.setRaiteDrawable(mDisplayContext, R.drawable.sb_usb)
        mBind.hsBtn.setRaiteDrawable(mDisplayContext, R.drawable.sb_hotspot)
        mBind.btBtn.setRaiteDrawable(mDisplayContext, R.drawable.sb_bt)
        mBind.wifiBtn.setRaiteDrawable(mDisplayContext, R.drawable.sb_wifi_no)

        mBind.linkBtn.gone()
        loge("carLinkView: gone")

        mViewModel.changeTime()
    }

    @SuppressLint("ClickableViewAccessibility")
    private fun initView() {
        for (id in ids) {
            mRootView.findViewById<View>(id).setOnClickListener(this)
        }
        // todo 下拉面板
        // QuickSetPanelManager.getInstance().addOccupyPanel(mDisplayWindowManager)
        mViewModel.showVolumeBar {
            loge("first call show volume---0---")
            VolumeBarManager.getInstance().showVolumeBar()
        }
        mBind.statusView.setOnTouchListener { _, event ->
            // todo 控制下拉面板是否显示隐藏
            //QuickSetPanelManager.getInstance().onOpenTouchEvent(event)
            return@setOnTouchListener false
        }
    }

    override fun onClick(v: View) {
        if (v.id == R.id.callContainer) {
            mViewModel.openBtCallApp()
        }
    }

    private fun updateTimeUi(time: String) {
        mBind.tvTime.text = time
    }

    override fun onConfigurationChanged(configuration: Configuration) = changeStatusBarSkin()
}
