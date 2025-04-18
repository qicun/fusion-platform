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
object DefaultProviderManager {

    const val TAG = "DisplayManager"

    /////////////////////////////////////////////////////////////
    //主屏显示类型
    fun setDisplayType(context: Context, type: Int) {
        setDisplayTypeInt(
            context,
            DefaultProviderContract.KEY_DISPLAY_TYPE,
            type,
            DefaultProviderContract.METHOD_SET_DISPLAY_TYPE
        )
    }

    fun getDisplayType(context: Context): Int {
        return getDisplayTypeInt(
            context,
            DefaultProviderContract.KEY_DISPLAY_TYPE,
            DefaultProviderContract.METHOD_GET_DISPLAY_TYPE
        )
    }

    /////////////////////////////////////////////////////////////
    //副屏显示类型
    fun setSubDisplayType(context: Context, type: Int) {
        setDisplayTypeInt(
            context,
            DefaultProviderContract.KEY_SUB_DISPLAY_TYPE,
            type,
            DefaultProviderContract.METHOD_SET_SUB_DISPLAY_TYPE
        )
    }

    fun getSubDisplayType(context: Context): Int {
        return getDisplayTypeInt(
            context,
            DefaultProviderContract.KEY_SUB_DISPLAY_TYPE,
            DefaultProviderContract.METHOD_GET_SUB_DISPLAY_TYPE
        )
    }

    /////////////////////////////////////////////////////////////
    //车厢类型
    fun setCarriageType(context: Context, type: Int) {
        setDisplayTypeInt(
            context,
            DefaultProviderContract.KEY_CARRIAGE_TYPE,
            type,
            DefaultProviderContract.METHOD_SET_CARRIAGE_TYPE
        )
    }

    fun getCarriageType(context: Context): Int {
        return getDisplayTypeInt(
            context,
            DefaultProviderContract.KEY_CARRIAGE_TYPE,
            DefaultProviderContract.METHOD_GET_CARRIAGE_TYPE
        )
    }
    /////////////////////////////////////////////////////////////

    private fun setDisplayTypeInt(
        context: Context, key: String, value: Int, method :String
    ) {
        Plog.i(TAG, "setDisplayTypeInternal key:$key value$value method$method")
        val bundle = Bundle()
        bundle.putInt(key, value)
        context.contentResolver.call(
            DefaultProviderContract.CONTENT_URI,
            method,
            null,
            bundle
        )
    }

    private fun getDisplayTypeInt(context: Context, key: String, method: String): Int {
        val resultBundle = context.contentResolver.call(
            DefaultProviderContract.CONTENT_URI,
            method,
            null,
            null
        )
        Plog.i(TAG, "getDisplayTypeInt key:$key method$method resultBundle$resultBundle")
        return resultBundle?.getInt(key) ?: 0
    }
}