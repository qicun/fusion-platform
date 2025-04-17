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
object DisplayContract {

    const val AUTHORITY: String = "com.raite.crcc.systemui.displaycontentprovider"
    var CONTENT_URI: Uri = ("content://$AUTHORITY").toUri()

    const val DISPLAY_SP_NAME: String = "system_display"
    const val DISPLAY_TYPE: String = "display_type"
    const val SUB_DISPLAY_TYPE: String = "sub_display_type"

    const val METHOD_GET_DISPLAY_TYPE: String = "get_display_type"
    const val METHOD_SET_DISPLAY_TYPE: String = "set_display_type"
    const val METHOD_GET_SUB_DISPLAY_TYPE: String = "get_sub_display_type"
    const val METHOD_SET_SUB_DISPLAY_TYPE: String = "set_sub_display_type"

}