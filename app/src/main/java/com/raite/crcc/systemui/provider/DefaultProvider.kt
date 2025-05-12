/*
 * Copyright (c) <2025>, <zlingsmart technology Corporation>.
 * All rights reserved.
 * The use, copying, distribution, transmission and modification of this file
 * are allowed only with the written authorization of Zlingsmart Technology.
 */
package com.raite.crcc.systemui.provider

import android.content.ContentProvider
import android.content.ContentValues
import android.content.Context
import android.content.SharedPreferences
import android.database.Cursor
import android.net.Uri
import android.os.Bundle
import androidx.core.content.edit
import com.raite.crcc.systemui.provider.DefaultProviderContract.UPDATE_GLOBAL_FOCUS_INDICATOR
import com.raite.crcc.systemui.provider.DefaultProviderContract.UPDATE_GLOBAL_FOCUS_KEY_CODE
import com.raite.crcc.systemui.ui.focus.indicator.GlobalDisplayFocusIndicatorManager
import com.raite.crcc.systemui.utils.Plog


class DefaultProvider : ContentProvider() {
    private val TAG = "DefaultProvider"
    private lateinit var mSharedPreferences: SharedPreferences


    override fun onCreate(): Boolean {
        Plog.i(TAG, "onCreate")
        context?.let {
            mSharedPreferences = it.getSharedPreferences(
                DefaultProviderContract.DEFAULT_SP_NAME, Context.MODE_PRIVATE
            )
        }
        return true
    }

    override fun call(method: String, arg: String?, extras: Bundle?): Bundle? {
        val cBundle = Bundle()

        if (method == UPDATE_GLOBAL_FOCUS_INDICATOR) {
            // 更新全局焦点 indicator
            GlobalDisplayFocusIndicatorManager.updateIndicator(extras)
            return cBundle
        }

        if (method == UPDATE_GLOBAL_FOCUS_KEY_CODE) {
            // 更新应用按键
            GlobalDisplayFocusIndicatorManager.updateAppKeyCode(extras)
            return cBundle
        }

        DefaultProviderContract.getAllIntKey().forEach { key ->
            if (method == DefaultProviderContract.getGetMethod(key)) {
                getSpKey(cBundle, key)
            } else if (method == DefaultProviderContract.getSetMethod(key)) {
                setSpKey(extras, key)
            }
        }
        return cBundle
    }

    private fun getSpKey(bun: Bundle, key: String) {
        bun.putInt(key, mSharedPreferences.getInt(key, 0))
    }

    private fun setSpKey(bun: Bundle?, key: String) {
        val type = bun?.getInt(key) ?: 0
        mSharedPreferences.edit { putInt(key, type) }
        context?.contentResolver?.notifyChange(
            DefaultProviderContract.getProviderChangeUri(key), null
        )
    }

    override fun query(
        uri: Uri,
        projection: Array<String>?,
        selection: String?,
        selectionArgs: Array<String>?,
        sortOrder: String?
    ): Cursor? = null

    override fun insert(uri: Uri, values: ContentValues?): Uri? = null

    override fun update(
        uri: Uri,
        values: ContentValues?,
        selection: String?,
        selectionArgs: Array<out String>?
    ): Int = 0

    override fun delete(uri: Uri, selection: String?, selectionArgs: Array<String>?): Int = 0

    override fun getType(uri: Uri): String? = null
}