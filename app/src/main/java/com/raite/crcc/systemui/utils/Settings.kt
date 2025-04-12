/*
 * Copyright (c) <2025>, <zlingsmart technology Corporation>.
 * All rights reserved.
 * The use, copying, distribution, transmission and modification of this file
 * are allowed only with the written authorization of Zlingsmart Technology.
 */

package com.raite.crcc.systemui.utils

import android.content.Context
import android.net.Uri
import android.provider.Settings
import com.raite.crcc.systemui.config.LauncherConfig

/**
 * @Author zl
 * @Date 2023/9/26
 * @Description
 */

fun Context.getSystemInt(key: String, value: Int): Int {
    return Settings.System.getInt(this.contentResolver, key, value)
}

fun Context.setSystemInt(key: String, value: Int) {
    Settings.System.putInt(this.contentResolver, key, value)
}

fun Context.getGlobalInt(key: String, value: Int): Int {
    return Settings.Global.getInt(this.contentResolver, key, value)
}

fun Context.setGlobalInt(key: String, value: Int) {
    Settings.Global.putInt(this.contentResolver, key, value)
}

fun Context.setMediaVolume(value: Int) {
    Settings.Global.putInt(this.contentResolver, "volume_media_show", value)
}

fun Context.getMediaVolume(): Int {
    return Settings.Global.getInt(this.contentResolver, "volume_media_show", 1)
}

fun getLauncherHostUri(): Uri {
    return Settings.Global.getUriFor(LauncherConfig.LAUNCHER_SHOW_APPS_HOST)
}

fun Context.getLauncherHost(): Int {
    return Settings.Global.getInt(this.contentResolver, LauncherConfig.LAUNCHER_SHOW_APPS_HOST, 0)
}

fun Context.setLauncherHost(value: Int) {
    Settings.Global.putInt(this.contentResolver, LauncherConfig.LAUNCHER_SHOW_APPS_HOST, value)
}

fun getLauncherSubUri(): Uri {
    return Settings.Global.getUriFor(LauncherConfig.LAUNCHER_SHOW_APPS_SUB)
}

fun Context.getLauncherSub(): Int {
    return Settings.Global.getInt(this.contentResolver, LauncherConfig.LAUNCHER_SHOW_APPS_SUB, 0)
}

fun Context.setLauncherSub(value: Int) {
    Settings.Global.putInt(this.contentResolver, LauncherConfig.LAUNCHER_SHOW_APPS_SUB, value)
}

/**
 * 1: 导航地图
 * 0：普通地图
 */
fun Context.getLauncherMap() :Int {
    return Settings.Global.getInt(this.contentResolver,"MAP_NAVI_STATE",0)
}

fun getTimeFormatUri(): Uri {
    return Settings.System.getUriFor(Settings.System.TIME_12_24)
}

fun Context.getTimeFormatString(): String {
    return Settings.System.getString(this.contentResolver, Settings.System.TIME_12_24) ?: "12"
}