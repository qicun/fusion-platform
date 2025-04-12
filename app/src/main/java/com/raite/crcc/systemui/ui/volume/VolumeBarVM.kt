/*
 * Copyright (c) <2025>, <zlingsmart technology Corporation>.
 * All rights reserved.
 * The use, copying, distribution, transmission and modification of this file
 * are allowed only with the written authorization of Zlingsmart Technology.
 */

package com.raite.crcc.systemui.ui.volume

import com.raite.crcc.systemui.ui.status.StatusBarVM
import com.raite.crcc.systemui.utils.Plog

/**
 * @Author zl
 * @Date 2023/10/13
 * @Description
 */
class VolumeBarVM : StatusBarVM() {

    private val TAG = "VolumeBarVM"

    fun getDefaultVolume() {

    }

    fun setMediaVolume(max: Int, progress: Int) {
        Plog.e(TAG, "音量条setMediaVolume max=$max progress=$progress")
    }
}