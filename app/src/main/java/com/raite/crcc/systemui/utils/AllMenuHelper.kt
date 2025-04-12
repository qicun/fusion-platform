/*
 * Copyright (c) <2025>, <zlingsmart technology Corporation>.
 * All rights reserved.
 * The use, copying, distribution, transmission and modification of this file
 * are allowed only with the written authorization of Zlingsmart Technology.
 */

package com.raite.crcc.systemui.utils

import android.app.ActivityOptions
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.AdaptiveIconDrawable
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import android.view.Display
import com.raite.crcc.systemui.ui.allmenu.model.AppInfo

object AllMenuHelper {
    private val TAG = "AllMenuHelper"
    private const val CAR_LINK_APP = "com.zlingsmart.carlinkui"

    /**
     * 获取应用的图标
     *
     * @param context
     * @param app
     * @return
     */
    fun getDrawable(
        context: Context,
        app: AppInfo
    ): Drawable? {
        val drawable: Drawable? = app.iconResource.let {
            app.packageName.let { it1 ->
                context.packageManager.getDrawable(
                    it1, app.iconResource, null
                )
            }
        }
        return drawable?.let { getMenuCircleDrawable(context, it) }
    }

    /**
     * 生成应用菜单圆形图标
     *
     * @param context
     * @param drawable
     * @return
     */
    fun getMenuCircleDrawable(context: Context, drawable: Drawable): Drawable? {
        var bitmap: Bitmap? = null
        when (drawable) {
            is BitmapDrawable -> bitmap = drawable.bitmap
            is AdaptiveIconDrawable -> {
                val temp = Bitmap.createBitmap(
                    drawable.getIntrinsicWidth(),
                    drawable.getIntrinsicHeight(),
                    Bitmap.Config.ARGB_8888
                )
                val canvas = Canvas(temp)
                drawable.setBounds(0, 0, canvas.width, canvas.height)
                drawable.draw(canvas)
                bitmap = temp
            }
        }
        return drawable
    }

    /**
     * 启动app
     *
     * @param app app info
     */
    fun startApp(mContext: Context, app: AppInfo) {
        app.apply {
            Plog.i(TAG, "startApp app: $packageName---$name ---$activity")
            startActivity(mContext, app.packageName, app.activity)
        }
    }

    /**
     * 启动应用，针对 Android10 启动不了做了处理
     *
     * @param mContext
     * @param packageName
     * @param targetActivity
     */
    private fun startActivity(mContext: Context, packageName: String, targetActivity: String) {
        val componentName = ComponentName(packageName, targetActivity)
        val intent = Intent()
        intent.component = componentName
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK
        val displayId = mContext.display.displayId
        if (displayId != Display.INVALID_DISPLAY) {
            val ap = ActivityOptions.makeBasic()
            ap.launchDisplayId = displayId
            mContext.startActivity(intent, ap.toBundle())
        } else {
            mContext.startActivity(intent)
        }
    }

}