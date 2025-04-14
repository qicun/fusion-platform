/*
 * Copyright (c) <2025>, <zlingsmart technology Corporation>.
 * All rights reserved.
 * The use, copying, distribution, transmission and modification of this file
 * are allowed only with the written authorization of Zlingsmart Technology.
 */

package com.raite.crcc.systemui.config

/**
 * @Author zl
 * @Date 2023/12/18
 * @Description
 * 系统设置相关
 */
object SettingsConfig {
    // 跳转蓝牙
    const val SETTINGS_FRAGMENT_BLUETOOTH = 0

    // 跳转WiFi
    const val SETTINGS_FRAGMENT_WIFI = 2

    // 跳转热点
    const val SETTINGS_FRAGMENT_HOTSPOT = 3

    // 此字段与Settings一致
    const val SETTINGS_FRAGMENT_FLAG = "intentWhich"

    // package name
    const val SETTINGS_PACKAGE_NAME = "com.raite.crcc.cluster"

    // class name
    const val SETTINGS_CLASS_NAME = "com.raite.crcc.cluster.ui.MainActivity"
}