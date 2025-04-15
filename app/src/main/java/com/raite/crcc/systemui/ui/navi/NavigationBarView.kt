/*
 * Copyright (c) <2025>, <zlingsmart technology Corporation>.
 * All rights reserved.
 * The use, copying, distribution, transmission and modification of this file
 * are allowed only with the written authorization of Zlingsmart Technology.
 */

package com.raite.crcc.systemui.ui.navi

import android.annotation.DisplayContext
import android.annotation.SuppressLint
import android.content.Context
import android.content.res.Configuration
import android.os.Handler
import android.os.Looper
import android.view.LayoutInflater
import android.view.MotionEvent
import android.view.View
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProvider
import com.raite.crcc.systemui.CmdQueue
import com.raite.crcc.systemui.R
import com.raite.crcc.systemui.common.BaseView
import com.raite.crcc.systemui.common.IConfigChangedListener
import com.raite.crcc.systemui.databinding.NavigationbarLayoutBinding
import com.raite.crcc.systemui.ui.allmenu.AllMenuManager
import com.raite.crcc.systemui.ui.panel.QuickSetPanelManager
import com.raite.crcc.systemui.utils.KeyEventUtil
import com.raite.crcc.systemui.utils.Plog
import com.raite.crcc.systemui.utils.getString
import com.raite.crcc.systemui.utils.setGreyView
import com.raite.crcc.systemui.utils.setRaiteOnLongClickListener

/**
 * @Author lsh
 * @Date 2023/7/11 15:13
 * @Description
 */
class NavigationBarView(
    @DisplayContext val mDisplayContext: Context, commandQueue: CmdQueue, displayId: Int,
) : BaseView(), View.OnClickListener, CmdQueue.Callback,
    IConfigChangedListener {

    private val TAG = "NavigationBarView"
    private var mRootView: View
    private var mDisplayId = displayId
    private var mBind: NavigationbarLayoutBinding
    private val mViewModel by lazy { ViewModelProvider(this)[NavigationBarVM::class.java] }
    private val mHandler = Handler(Looper.getMainLooper())
    private var mAllMenuManager: AllMenuManager? = null
    private var mAllMenuShow = false

    private val ids = intArrayOf(
        R.id.homeBtn,
        R.id.setBtn,
        R.id.mcDownBtn,
        R.id.mcUpBtn,
        R.id.tempDownBtn,
        R.id.tempUpBtn,
        R.id.airBtn,
        R.id.warnBtn,
        R.id.quesBtn,
    )

    private val tabIds = intArrayOf(
        R.id.homeBtn,
        R.id.setBtn,
        R.id.warnBtn,
        R.id.quesBtn,
    )

    fun getRootView(): View = mRootView

    private var observer = Observer { (type, resId, value, boolValue): NaviBarInfo ->

    }

    init {
        commandQueue.registerCallback(this)
        mBind = NavigationbarLayoutBinding.inflate(LayoutInflater.from(mDisplayContext))
        mRootView = mBind.root
        mViewModel.getLiveData().observeForever(observer)
        initView()
        mAllMenuManager = AllMenuManager(mDisplayContext, mRootView)
        mAllMenuManager?.setDismissListener(object : AllMenuManager.PopWindowDismissListener {
            override fun onDismiss() {
                //todo all-menu dismiss
            }
        })
    }

    private fun initView() {
        for (id in ids) {
            mRootView.findViewById<View>(id).setOnClickListener(this)
        }
        initAcTempLongClick()
    }

    private fun updateTemp() {
        val temperature = mViewModel.getTemperature()
        if (temperature <= mViewModel.getTemperatureLow()) {
            mBind.tempDownBtn.setGreyView(true)
            mBind.tempUpBtn.setGreyView(false)
            mBind.tempTv.text = mViewModel.getTemperatureLowDisplay()
        } else if (temperature >= mViewModel.getTemperatureHi()) {
            mBind.tempTv.text = mViewModel.getTemperatureHiDisplay()
            mBind.tempUpBtn.setGreyView(true)
            mBind.tempDownBtn.setGreyView(false)
        } else {
            mBind.tempUpBtn.setGreyView(false)
            mBind.tempDownBtn.setGreyView(false)
            mBind.tempTv.text =
                String.format(
                    getString(R.string.ac_temperature),
                    mViewModel.getTemperature()
                )
        }
    }

    private fun updateWindSpeedState() {

    }

    @SuppressLint("ClickableViewAccessibility")
    private fun initAcTempLongClick() {
        mBind.tempUpBtn.setRaiteOnLongClickListener {

        }
        mBind.tempUpBtn.setOnTouchListener { _, event ->
            if (event.action == MotionEvent.ACTION_UP || event.action == MotionEvent.ACTION_CANCEL) {

            }
            false
        }
        mBind.tempDownBtn.setRaiteOnLongClickListener {

        }
        mBind.tempDownBtn.setOnTouchListener { _, event ->
            if (event.action == MotionEvent.ACTION_UP || event.action == MotionEvent.ACTION_CANCEL) {

            }
            false
        }
    }

    override fun onClick(v: View) {
        QuickSetPanelManager.getInstance().fastClosePanel()
        updateSelectItemState(v.id)
        when (v.id) {
            R.id.homeBtn -> goHome()
            R.id.setBtn -> goSetting()
            R.id.mcDownBtn -> {}
            R.id.mcUpBtn -> {}
            R.id.tempDownBtn -> turnDownTemp()
            R.id.tempUpBtn -> turnUpTemp()
            R.id.airBtn -> {}
            R.id.warnBtn -> {}
            R.id.quesBtn -> {
                goSettingHelp()
            }
        }
    }

    private fun updateSelectItemState(selId: Int){
        if (tabIds.contains(selId)) {
            for (id in tabIds) {
                mRootView.findViewById<View>(id).isSelected = selId == id
            }
        }
    }

    private fun turnUpTemp() {
        mViewModel.turnUpTemp()
    }

    private fun turnDownTemp() {
        mViewModel.turnDownTemp()
    }

    private fun goHome() {
        Plog.i(TAG, "onclick goHome")
        mAllMenuManager?.dismissPopupWindow()
        KeyEventUtil.backHome(mDisplayId)
    }

    private fun goSetting() {
        Plog.i(TAG, "onclick goSetting")
        mViewModel.openSettingApp()
    }

    private fun goSettingHelp() {
        Plog.i(TAG, "onclick goSettingHelp")
        mViewModel.openSettingHelp()
    }

    private fun showOrHideAllMenu() {
        Plog.i(TAG, "onclick showAllMenu")
        mAllMenuShow = !mAllMenuShow
        if (mAllMenuShow) {
            mAllMenuManager?.showPopUpWindow(false)
        } else {
            mAllMenuManager?.dismissPopupWindow()
        }
    }

    override fun onConfigurationChanged(configuration: Configuration) {
        mAllMenuManager?.onConfigurationChanged()
    }
}