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
        when (method) {
            DefaultProviderContract.METHOD_GET_DISPLAY_TYPE -> {
                cBundle.putInt(DefaultProviderContract.KEY_DISPLAY_TYPE,
                    mSharedPreferences.getInt(DefaultProviderContract.KEY_DISPLAY_TYPE, 0)
                )
            }
            DefaultProviderContract.METHOD_SET_DISPLAY_TYPE -> {
                val type = extras?.getInt(DefaultProviderContract.KEY_DISPLAY_TYPE) ?: 0
                mSharedPreferences.edit { putInt(DefaultProviderContract.KEY_DISPLAY_TYPE, type) }
                context?.contentResolver?.notifyChange(DefaultProviderContract.CONTENT_URI, null)
            }
            DefaultProviderContract.METHOD_GET_SUB_DISPLAY_TYPE -> {
                cBundle.putInt(DefaultProviderContract.KEY_SUB_DISPLAY_TYPE,
                    mSharedPreferences.getInt(DefaultProviderContract.KEY_SUB_DISPLAY_TYPE, 0)
                )
            }
            DefaultProviderContract.METHOD_SET_SUB_DISPLAY_TYPE -> {
                val type = extras?.getInt(DefaultProviderContract.KEY_SUB_DISPLAY_TYPE) ?: 0
                mSharedPreferences.edit {
                    putInt(DefaultProviderContract.KEY_SUB_DISPLAY_TYPE, type)
                }
                context?.contentResolver?.notifyChange(DefaultProviderContract.CONTENT_URI, null)
            }
            DefaultProviderContract.METHOD_GET_CARRIAGE_TYPE -> {
                cBundle.putInt(DefaultProviderContract.KEY_CARRIAGE_TYPE,
                    mSharedPreferences.getInt(DefaultProviderContract.KEY_CARRIAGE_TYPE, 0)
                )
            }
            DefaultProviderContract.METHOD_SET_CARRIAGE_TYPE -> {
                val type = extras?.getInt(DefaultProviderContract.KEY_CARRIAGE_TYPE) ?: 0
                mSharedPreferences.edit { putInt(DefaultProviderContract.KEY_CARRIAGE_TYPE, type) }
                context?.contentResolver?.notifyChange(DefaultProviderContract.CONTENT_URI, null)
            }
        }
        return cBundle
    }

    override fun query(
        uri: Uri,
        projection: Array<String>?,
        selection: String?,
        selectionArgs: Array<String>?,
        sortOrder: String?
    ): Cursor? = null

    override fun insert(uri: Uri, values: ContentValues?): Uri? = null

    override fun update(uri: Uri,
         values: ContentValues?,
         selection: String?,
         selectionArgs: Array<out String>?
     ): Int = 0

    override fun delete(uri: Uri, selection: String?, selectionArgs: Array<String>?): Int = 0

    override fun getType(uri: Uri): String? = null
}