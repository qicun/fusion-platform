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
import androidx.lifecycle.ViewModelProvider
import com.raite.crcc.systemui.CmdQueue
import com.raite.crcc.systemui.R
import com.raite.crcc.systemui.common.BaseView
import com.raite.crcc.systemui.databinding.SubNavibarLayoutBinding
import com.raite.crcc.systemui.ui.navi.NavigationBarVM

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
    private var mRootView: View
    private var mDisplayId = displayId
    private var mBind: SubNavibarLayoutBinding
    private val mViewModel by lazy { ViewModelProvider(this)[NavigationBarVM::class.java] }

    private val ids = intArrayOf(
        R.id.cameraaBtn,
        R.id.camerarBtn,
        R.id.a360Btn,
        R.id.boxBtn,
        R.id.devBtn,
    )

    fun getRootView(): View = mRootView

    init {
        commandQueue.registerCallback(this)
        mBind = SubNavibarLayoutBinding.inflate(LayoutInflater.from(mDisplayContext))
        mRootView = mBind.root
        initView()
    }

    private fun initView() {
        for (id in ids) {
            mRootView.findViewById<View>(id).setOnClickListener(this)
        }
    }

    override fun onClick(v: View) {
        updateSelectItemState(v.id)
        when (v.id) {
            R.id.cameraaBtn -> {}
            R.id.camerarBtn -> {}
            R.id.a360Btn -> {}
            R.id.boxBtn -> {}
            R.id.devBtn -> {}
        }
    }

    private fun updateSelectItemState(selId: Int){
        if (ids.contains(selId)) {
            for (id in ids) {
                mRootView.findViewById<View>(id).isSelected = selId == id
            }
        }
    }
}