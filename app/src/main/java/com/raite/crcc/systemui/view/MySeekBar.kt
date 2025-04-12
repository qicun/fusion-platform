/*
 * Copyright (c) <2025>, <zlingsmart technology Corporation>.
 * All rights reserved.
 * The use, copying, distribution, transmission and modification of this file
 * are allowed only with the written authorization of Zlingsmart Technology.
 */

package com.raite.crcc.systemui.view

import android.content.Context
import android.util.AttributeSet
import android.widget.SeekBar
import com.raite.crcc.systemui.R
import com.raite.crcc.systemui.utils.loge

/**
 * @Author lsh
 * @Date 2023/7/25 17:17
 * @Description
 */
class MySeekBar @JvmOverloads constructor(
    context: Context,
    attr: AttributeSet?,
    defStyleAttr: Int = 0
) : SeekBar(context, attr, defStyleAttr), SeekBar.OnSeekBarChangeListener {

    private var mMax = 30
    private var mListener: OnProgressChangeListener? = null
    private val mBackgroundColor = context.getColor(R.color.panel_seekbar_bg)

    init {
        max = mMax
        maxWidth = context.resources.getDimension(R.dimen.panel_seekbar_width).toInt()
        maxHeight = context.resources.getDimension(R.dimen.panel_seekbar_height).toInt()
        setOnSeekBarChangeListener(this)
        setBackgroundColor(mBackgroundColor)
    }

    interface OnProgressChangeListener {
        fun onChanged(max: Int, progress: Int)
    }

    fun setListener(listener: OnProgressChangeListener) {
        mListener = listener
    }

    fun setProgress(max: Int, progress: Int) {
        this.max = max
        this.setProgress(progress, false)
        loge("${max}----${progress}")
    }

    override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
        if (fromUser) {
            mListener?.onChanged(mMax, progress)
        }
        loge("-----${progress}")
    }

    override fun onStartTrackingTouch(seekBar: SeekBar?) = Unit
    override fun onStopTrackingTouch(seekBar: SeekBar?) = Unit
}