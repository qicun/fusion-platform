/*
 * Copyright (c) <2025>, <zlingsmart technology Corporation>.
 * All rights reserved.
 * The use, copying, distribution, transmission and modification of this file
 * are allowed only with the written authorization of Zlingsmart Technology.
 */

package com.raite.crcc.systemui.provider

import android.content.Context
import android.os.Bundle
import com.raite.crcc.systemui.utils.Plog


/**
 * @Author lsh
 * @Date 2023/7/12 11:23
 * @Description
 */
object DisplayManager {

    const val TAG = "DisplayManager"

    fun updateDisplayType(context: Context, type: Int) {
        updateDisplayTypeInternal(
            context,
            DisplayContract.DISPLAY_TYPE,
            type,
            DisplayContract.METHOD_SET_DISPLAY_TYPE
        )
    }

    fun updateSubDisplayType(context: Context, type: Int) {
        updateDisplayTypeInternal(
            context,
            DisplayContract.SUB_DISPLAY_TYPE,
            type,
            DisplayContract.METHOD_SET_SUB_DISPLAY_TYPE
        )
    }

    private fun updateDisplayTypeInternal(
        context: Context, key: String, value: Int, method :String
    ) {
        Plog.i(TAG, "updateDisplayTypeInternal key:$key value$value method$method")
        val bundle = Bundle()
        bundle.putInt(key, value)
        context.contentResolver.call(
            DisplayContract.CONTENT_URI,
            method,
            null,
            bundle
        )
    }

    fun getDisplayType(context: Context): Int {
        return getDisplayTypeInt(
            context, DisplayContract.DISPLAY_TYPE, DisplayContract.METHOD_GET_DISPLAY_TYPE
        )
    }

    fun getSubDisplayType(context: Context): Int {
        return getDisplayTypeInt(
            context, DisplayContract.SUB_DISPLAY_TYPE, DisplayContract.METHOD_GET_SUB_DISPLAY_TYPE
        )
    }

    private fun getDisplayTypeInt(context: Context, key: String, method: String): Int {
        val resultBundle = context.contentResolver.call(
            DisplayContract.CONTENT_URI,
            method,
            null,
            null
        )
        Plog.i(TAG, "getDisplayTypeInt key:$key method$method resultBundle$resultBundle")
        return resultBundle?.getInt(key) ?: 0
    }
}