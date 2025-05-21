/*
 * Copyright (c) <2025>, <zlingsmart technology Corporation>.
 * All rights reserved.
 * The use, copying, distribution, transmission and modification of this file
 * are allowed only with the written authorization of Zlingsmart Technology.
 */

package com.raite.crcc.systemui.ui.subscreen

import android.annotation.DisplayContext
import android.content.Context
import android.view.LayoutInflater
import android.view.View
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProvider
import com.raite.crcc.common.util.updateVisibilityIfChanged
import com.raite.crcc.systemui.CmdQueue
import com.raite.crcc.systemui.R
import com.raite.crcc.systemui.common.BaseView
import com.raite.crcc.systemui.config.UpdateType
import com.raite.crcc.systemui.config.UserConfig
import com.raite.crcc.systemui.data.type.SubDisplayState
import com.raite.crcc.systemui.databinding.SubNavibarLayoutBinding
import com.raite.crcc.systemui.ui.navi.NaviBarInfo
import com.raite.crcc.systemui.ui.navi.NavigationBarVM
import com.raite.crcc.systemui.utils.Plog

/**
 * @Author zl
 * @Date 2023/8/21
 * @Description 副屏导航栏
 */
class SubNavigationBarView(
    @DisplayContext val mDisplayContext: Context,
    commandQueue: CmdQueue, displayId: Int
) : BaseView(), View.OnClickListener, CmdQueue.Callback {

    private val TAG = "SubNavigationBarView"
    private val mBind by lazy {
        SubNavibarLayoutBinding.inflate(LayoutInflater.from(mDisplayContext))
    }
    private var mDisplayId = displayId

    private val mViewModel by lazy { ViewModelProvider(this)[NavigationBarVM::class.java] }

    private val mSubDisplays = arrayOf(
        SubDisplayState.Camera,
        SubDisplayState.A360,
        SubDisplayState.Video,
        SubDisplayState.Disk,
        SubDisplayState.Log,
    )

    fun getRootView(): View = mBind.root

    private var observer = Observer { (type, resId, value, boolValue, value1): NaviBarInfo ->
        Plog.i(
            TAG,
            "type = $type,resId = $resId,value = $value；boolValue = $boolValue; value1 = $value1"
        )
        when (type) {
            UpdateType.UPDATE_TYPE_SUB_DISPLAY -> {
                resId?.let {
                    updateSelectItemState(SubDisplayState.fromTypeId(it))
                }
            }

            UpdateType.UPDATE_TYPE_USE_LEVEL -> {
                when (value1) {
                    UserConfig.USER_LEVEL_1 -> {
                        mBind.videoBtn.updateVisibilityIfChanged(false)
                        mBind.logBtn.updateVisibilityIfChanged(false)
                    }

                    UserConfig.USER_LEVEL_2 -> {
                        mBind.videoBtn.updateVisibilityIfChanged(true)
                        mBind.logBtn.updateVisibilityIfChanged(false)
                    }

                    UserConfig.USER_LEVEL_3 -> {
                        mBind.videoBtn.updateVisibilityIfChanged(true)
                        mBind.logBtn.updateVisibilityIfChanged(true)
                    }
                }
            }
        }
    }

    init {
        commandQueue.registerCallback(this)
        mViewModel.getLiveData().observeForever(observer)
        initView()
    }

    private fun initView() {
        for (display in mSubDisplays) {
            getRootView().findViewById<View>(display.viewId).setOnClickListener(this)
        }
        updateSelectItemState(SubDisplayState.fromTypeId(mViewModel.getSubDisplayTypeSelect()))
    }

    override fun onClick(v: View) {
        updateSelectItemState(SubDisplayState.fromViewId(v.id))
        when (v.id) {
            R.id.cameraBtn -> goCctvCamera()
            R.id.a360Btn -> goCctv360()
            R.id.videoBtn -> goCctvVideo()
            R.id.diskBtn -> goCctvDisk()
            R.id.logBtn -> goCctvLog()
        }
    }

    private fun goCctvCamera() {
        Plog.i(TAG, "onclick goCctvCamera")
        mViewModel.openCCTVDisplay(SubDisplayState.Camera)
    }

    private fun goCctv360() {
        Plog.i(TAG, "onclick goCctv360")
        mViewModel.openCCTVDisplay(SubDisplayState.A360)
    }

    private fun goCctvVideo() {
        Plog.i(TAG, "onclick goCctvVideo")
        mViewModel.openCCTVDisplay(SubDisplayState.Video)
    }

    private fun goCctvDisk() {
        Plog.i(TAG, "onclick goCctvDisk")
        mViewModel.openCCTVDisplay(SubDisplayState.Disk)
    }

    private fun goCctvLog() {
        Plog.i(TAG, "onclick goCctvLog")
        mViewModel.openCCTVDisplay(SubDisplayState.Log)
    }

    private fun updateSelectItemState(selectDisplay: SubDisplayState){
        Plog.i(TAG, "updateSelectItemState selectDisplay$selectDisplay")
        for (item in mSubDisplays) {
            getRootView().findViewById<View>(item.viewId).isSelected = selectDisplay == item
        }
    }
}