/*
 * Copyright (c) <2025>, <zlingsmart technology Corporation>.
 * All rights reserved.
 * The use, copying, distribution, transmission and modification of this file
 * are allowed only with the written authorization of Zlingsmart Technology.
 */

package com.raite.crcc.systemui.provider

import android.content.ContentValues
import android.content.Context
import com.raite.crcc.systemui.config.DisplayType


/**
 * @Author lsh
 * @Date 2023/7/12 11:23
 * @Description
 */
object DisplayUtil {

    const val TAG = "DisplayUtil"

    fun updateDisplayType(context: Context, type: Int) {
        updateDisplayTypeInternal(context, DisplayType.DISPLAY_DB_ID.toString(), type)
    }

    fun updateSubDisplayType(context: Context, type: Int) {
        updateDisplayTypeInternal(context, DisplayType.SUB_DISPLAY_DB_ID.toString(), type)
    }

    private fun updateDisplayTypeInternal(context: Context, displayDBId: String, displayType: Int) {
        val updateValues = ContentValues()
        updateValues.put(DisplayContract.ItemEntry.COLUMN_DISPLAY_TYPE, displayType)
        context.contentResolver.update(
            DisplayContract.ItemEntry.CONTENT_URI,
            updateValues,
            "_id=?",
            arrayOf<String>(displayDBId)
        )
    }

    fun getDisplayType(context: Context): Int {
        return getDisplayTypeInternal(context, DisplayType.DISPLAY_DB_ID.toString())
    }

    fun updateSubDisplayType(context: Context): Int {
        return getDisplayTypeInternal(context, DisplayType.SUB_DISPLAY_DB_ID.toString())
    }

    private fun getDisplayTypeInternal(context: Context, displayDBId: String): Int {
        val cursor = context.contentResolver.query(
            DisplayContract.ItemEntry.CONTENT_URI,
            null,
            "_id=?",
            arrayOf<String>(displayDBId),
            null
        )

        if (cursor != null && cursor.moveToFirst()) {
            val displayTypeIndex = cursor.getColumnIndex(
                DisplayContract.ItemEntry.COLUMN_DISPLAY_TYPE
            )
            val displayType = cursor.getInt(displayTypeIndex)
            cursor.close()
            return displayType
        } else {
            return DisplayType.DISPLAY_TYPE_NONE
        }
    }
}