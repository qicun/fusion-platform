/*
 * Copyright (c) <2025>, <zlingsmart technology Corporation>.
 * All rights reserved.
 * The use, copying, distribution, transmission and modification of this file
 * are allowed only with the written authorization of Zlingsmart Technology.
 */

package com.raite.crcc.systemui.provider

import android.net.Uri


/**
 * @Author zl
 * @Date 2023/12/18
 * @Description
 */
object DisplayContract {

    const val AUTHORITY: String = "com.raite.crcc.systemui.displaycontentprovider"
    var BASE_CONTENT_URI: Uri? = Uri.parse("content://"+AUTHORITY)
    const val PATH_DATA: String = "display"

    object ItemEntry  {
        val CONTENT_URI: Uri = BASE_CONTENT_URI!!.buildUpon().appendPath(PATH_DATA).build()

        const val TABLE_NAME: String = "systemui_display"
        const val COLUMN_ID: String = "_id"
        const val COLUMN_DISPLAY_ID: String = "display_id"
        const val COLUMN_DISPLAY_TYPE: String = "display_type"
    }
}