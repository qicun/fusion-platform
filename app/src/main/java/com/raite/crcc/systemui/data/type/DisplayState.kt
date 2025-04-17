/*
 * Copyright (c) <2025>, <zlingsmart technology Corporation>.
 * All rights reserved.
 * The use, copying, distribution, transmission and modification of this file
 * are allowed only with the written authorization of Zlingsmart Technology.
 */

package com.raite.crcc.systemui.data.type

import androidx.annotation.StringRes
import com.raite.crcc.systemui.R
import com.raite.crcc.systemui.config.DisplayType

/**
 * 主屏显示
 */
sealed class DisplayState(val typeId :Int) {
    data object Unknown : DisplayState(DisplayType.DISPLAY_TYPE_NONE)
    data object Home : DisplayState(DisplayType.DISPLAY_TYPE_HOME)
    data object Setting : DisplayState(DisplayType.DISPLAY_TYPE_SETTING)
    data object Hvac : DisplayState(DisplayType.DISPLAY_TYPE_HVAC)
    data object Fault : DisplayState(DisplayType.DISPLAY_TYPE_FAULT)
    data object Info : DisplayState(DisplayType.DISPLAY_TYPE_INFO)

}
