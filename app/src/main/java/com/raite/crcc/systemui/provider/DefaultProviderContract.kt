/*
 * Copyright (c) <2025>, <zlingsmart technology Corporation>.
 * All rights reserved.
 * The use, copying, distribution, transmission and modification of this file
 * are allowed only with the written authorization of Zlingsmart Technology.
 */

package com.raite.crcc.systemui.provider

import android.net.Uri
import androidx.core.net.toUri


/**
 * @Author zl
 * @Date 2023/12/18
 * @Description
 */
object DefaultProviderContract {

    const val AUTHORITY: String = "com.raite.crcc.systemui.defaultprovider"
    var CONTENT_URI: Uri = ("content://$AUTHORITY").toUri()

    const val DEFAULT_SP_NAME: String = "rail_systemui"

    //主屏显示类型
    const val KEY_DISPLAY_TYPE: String = "display_type"
    //副屏显示类似
    const val KEY_SUB_DISPLAY_TYPE: String = "sub_display_type"
    //选中车厢类型
    const val KEY_CARRIAGE_TYPE: String = "carriage_type"

    const val METHOD_GET_DISPLAY_TYPE: String = "get_display_type"
    const val METHOD_SET_DISPLAY_TYPE: String = "set_display_type"
    const val METHOD_GET_SUB_DISPLAY_TYPE: String = "get_sub_display_type"
    const val METHOD_SET_SUB_DISPLAY_TYPE: String = "set_sub_display_type"
    const val METHOD_GET_CARRIAGE_TYPE: String = "get_carriage_type"
    const val METHOD_SET_CARRIAGE_TYPE: String = "set_carriage_type"
}