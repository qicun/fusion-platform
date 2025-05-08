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

    //监听变化uri，获取key对应的变化uri
    fun getProviderChangeUri(key: String): Uri = Uri.withAppendedPath(CONTENT_URI, key)

    const val DEFAULT_SP_NAME: String = "rail_systemui"

    //主屏显示类型
    const val KEY_DISPLAY_TYPE: String = "display_type"

    //副屏显示类似
    const val KEY_SUB_DISPLAY_TYPE: String = "sub_display_type"

    //选中车厢类型
    const val KEY_CARRIAGE_TYPE: String = "carriage_type"

    // 更新全局焦点 indicator
    const val UPDATE_GLOBAL_FOCUS_INDICATOR: String = "update_global_focus_indicator"

    // 更新全局按键
    const val UPDATE_GLOBAL_FOCUS_KEY_CODE: String = "update_global_focus_key_code"

    fun getAllKey() = listOf(
        KEY_DISPLAY_TYPE,
        KEY_SUB_DISPLAY_TYPE,
        KEY_CARRIAGE_TYPE,
    )

    fun getGetMethod(key: String): String = "get_${key}"

    fun getSetMethod(key: String): String = "set_${key}"
}