/*
 * Copyright (c) <2025>, <zlingsmart technology Corporation>.
 * All rights reserved.
 * The use, copying, distribution, transmission and modification of this file
 * are allowed only with the written authorization of Zlingsmart Technology.
 */

package com.raite.crcc.systemui.utils

import android.annotation.ColorRes
import android.annotation.DisplayContext
import android.annotation.DrawableRes
import android.bluetooth.BluetoothHeadsetClientCall
import android.content.Context
import android.graphics.drawable.Drawable
import android.view.View
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import com.raite.crcc.systemui.App
import com.raite.crcc.systemui.R
import com.raite.crcc.systemui.config.WifiSignalLevel

/**
 * @Author lsh
 * @Date 2023/7/25 14:35
 * @Description
 */
object UiUtil {

    /**status bar**/

    fun getBtResId(enabled: Boolean): Int = if (enabled) R.drawable.exp_bt_black
    else R.drawable.exp_bt_white

    fun getSbBtResId(enabled: Boolean): Int = if (enabled) R.drawable.sb_bt_connect
    else R.drawable.sb_bt

    fun getWifiResId(enabled: Boolean): Int = if (enabled) R.drawable.exp_wifi_black
    else R.drawable.exp_wifi_white

    fun getMDResId(enabled: Boolean): Int = if (enabled) R.drawable.exp_md_black
    else R.drawable.exp_md_white

    fun getBtCallTextResId(state: Int): Int {
        return when (state) {
            BluetoothHeadsetClientCall.CALL_STATE_INCOMING -> R.string.sb_call_wait
            BluetoothHeadsetClientCall.CALL_STATE_DIALING -> R.string.sb_call_out
            BluetoothHeadsetClientCall.CALL_STATE_ALERTING -> R.string.sb_call_out
            else -> R.string.sb_calling
        }
    }

    fun getSbWifiResId(level: Int): Int {
        return when (level) {
            WifiSignalLevel.LEVEL_0 -> R.drawable.sb_wifi_no
            WifiSignalLevel.LEVEL_1 -> R.drawable.sb_wifi1
            WifiSignalLevel.LEVEL_2 -> R.drawable.sb_wifi2
            WifiSignalLevel.LEVEL_3 -> R.drawable.sb_wifi3
            WifiSignalLevel.LEVEL_4 -> R.drawable.sb_wifi4
            else -> R.drawable.sb_wifi_t
        }
    }

    fun getSbVolumeResId(max: Int, curr: Int): Int {
        val index = curr.toFloat() / max
        return if (index == 0F) {
            R.drawable.sb_volume_mute
        } else if (index <= 1F / 3) {
            R.drawable.sb_volume_l
        } else if (index <= 2F / 3) {
            R.drawable.sb_volume_middle
        } else {
            R.drawable.sb_volume_h
        }
    }

    /**navigation bar**/

    /**导航UI**/
    fun ImageButton.setNaviDrawable(@DisplayContext context: Context, enabled: Boolean) {
        fun navi(): Drawable? {
            return if (enabled) context.getRaiteDrawable(R.drawable.nb_navi_blue)
            else context.getRaiteDrawable(R.drawable.nb_navi)
        }
        this.setImageDrawable(navi())
    }

    /**空调UI显示**/
    fun ImageButton.setHvacDrawable(@DisplayContext context: Context, enabled: Boolean) {
        fun getDrawable(): Drawable? {
            return if (enabled) context.getRaiteDrawable(R.drawable.nb_clear_fog_blue)
            else context.getRaiteDrawable(R.drawable.nb_clear_fog)
        }
        this.setImageDrawable(getDrawable())
    }

    /**360摄像**/
    fun ImageButton.setCameraDrawable(@DisplayContext context: Context, enabled: Boolean) {
        fun camera(): Drawable? {
            return if (enabled) context.getRaiteDrawable(R.drawable.nb_av_in_blue)
            else context.getRaiteDrawable(R.drawable.nb_av_in)
        }
        this.setImageDrawable(camera())
    }

    /**应用列表 true选中,false未选**/
    fun ImageButton.setAppsDrawable(@DisplayContext context: Context, enabled: Boolean) {
        fun apps(): Drawable? {
            return if (enabled) context.getRaiteDrawable(R.drawable.nb_apps_blue)
            else context.getRaiteDrawable(R.drawable.nb_apps)
        }
        this.setImageDrawable(apps())
    }

    /**屏幕分享**/
    fun ImageButton.setSharedDrawable(@DisplayContext context: Context, enabled: Boolean) {
        fun shared(): Drawable? {
            return if (enabled) context.getRaiteDrawable(R.drawable.nb_share_blue)
            else context.getRaiteDrawable(R.drawable.nb_share)
        }
        this.setImageDrawable(shared())
    }

    fun getPanelTextColor(enabled: Boolean): Int {
        return if (enabled)
            App.mContext.resources.getColor(R.color.panel_box_text_color_select)
        else
            App.mContext.resources.getColor(R.color.panel_box_text_color_nor)
    }

    fun getBackgroundColor(enabled: Boolean): Int {
        return if (enabled) R.drawable.panel_button_select else R.drawable.panel_button_nor
    }

    fun ImageButton.setRaiteDrawable(@DisplayContext context: Context, @DrawableRes id: Int) {
        this.setImageDrawable(context.getRaiteDrawable(id))
    }

    fun ImageView.setRaiteDrawable(@DisplayContext context: Context, @DrawableRes id: Int) {
        this.setImageDrawable(context.getRaiteDrawable(id))
    }

    fun TextView.setRaiteTextColor(@DisplayContext context: Context, @ColorRes id: Int) {
        this.setTextColor(context.getRaiteColor(id))
    }

    fun View.setRaiteBackgroundColor(@DisplayContext context: Context, @ColorRes id: Int) {
        this.setBackgroundColor(context.getRaiteColor(id))
    }

    fun View.setRaiteBackground(@DisplayContext context: Context, @DrawableRes id: Int) {
        this.background = context.getRaiteDrawable(id)
    }
}