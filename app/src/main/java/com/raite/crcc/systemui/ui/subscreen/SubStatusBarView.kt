/*
 * Copyright (c) <2025>, <zlingsmart technology Corporation>.
 * All rights reserved.
 * The use, copying, distribution, transmission and modification of this file
 * are allowed only with the written authorization of Zlingsmart Technology.
 */

package com.raite.crcc.systemui.ui.subscreen

import android.annotation.DisplayContext
import android.content.Context
import android.content.res.Configuration
import android.view.LayoutInflater
import android.view.View
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProvider
import com.raite.crcc.systemui.CmdQueue
import com.raite.crcc.systemui.R
import com.raite.crcc.systemui.common.BaseView
import com.raite.crcc.systemui.common.IConfigChangedListener
import com.raite.crcc.systemui.config.UpdateType
import com.raite.crcc.systemui.databinding.SubStatusbarLayoutBinding
import com.raite.crcc.systemui.ui.status.StatusBarInfo
import com.raite.crcc.systemui.ui.status.StatusBarVM
import com.raite.crcc.systemui.utils.Dates
import com.raite.crcc.systemui.utils.Plog
import com.raite.crcc.systemui.utils.UiUtil.setRaiteBackgroundColor
import com.raite.crcc.systemui.utils.UiUtil.setRaiteDrawable
import com.raite.crcc.systemui.utils.UiUtil.setRaiteTextColor
import com.raite.crcc.systemui.utils.loge

/**
 * @Author zl
 * @Date 2023/8/21
 * @Description 副屏状态栏
 */
class SubStatusBarView(
    @DisplayContext val mDisplayContext: Context,
    commandQueue: CmdQueue?, displayId: Int,
) : BaseView(), View.OnClickListener, CmdQueue.Callback, IConfigChangedListener {

    private var mDisplayId = displayId
    private val mViewModel by lazy { ViewModelProvider(this)[StatusBarVM::class.java] }
    private var mRootView: View
    private lateinit var mBind: SubStatusbarLayoutBinding
    private val TAG = "SubStatusBarView"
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
                UpdateType.UPDATE_TYPE_TIME -> updateTimeUi(time)
                UpdateType.UPDATE_TYPE_VOLUME_MEDIA -> {
                    Plog.i(TAG, "UPDATE_TYPE_VOLUME_MEDIA")
                    if (v1) {
                        mBind.vlBtn.setImageResource(R.drawable.sb_volume_mute)
                    } else {
                        volumeRes = resId
                        mBind.vlBtn.setImageResource(resId)
                        loge("副屏--图标 = $volumeRes；max = $v2；current = $v3")
                    }
                }

                UpdateType.UPDATE_TYPE_VOLUME_RING -> {}
                UpdateType.UPDATE_TYPE_VOLUME_CALL -> {}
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
        commandQueue?.registerCallback(this)
        mBind = SubStatusbarLayoutBinding.inflate(LayoutInflater.from(mDisplayContext))
        mRootView = mBind.root
        initView()
        mViewModel.getLiveData().observeForever(observer)
        mViewModel.getSingleLiveData().observes(observer)
        mViewModel.getCurrStatus()
        mBind.tvTime.text = Dates().getTimeFormat()
        changeStatusBarSkin()
    }

    private fun changeStatusBarSkin() {
        Plog.i(TAG, "副屏=====修改状态栏皮肤=====生效=====")
        // change status bar background
        mBind.statusView.setRaiteBackgroundColor(mDisplayContext, R.color.status_bar_bg)
        // change status bar icon
        mBind.tvTime.setRaiteTextColor(mDisplayContext, R.color.white)
        mBind.vlBtn.setImageResource(volumeRes)
        mBind.btBtn.setRaiteDrawable(mDisplayContext, R.drawable.sb_bt)

        mViewModel.changeTime()
    }

    private fun initView() {
        for (id in ids) {
            mRootView.findViewById<View>(id).setOnClickListener(this)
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