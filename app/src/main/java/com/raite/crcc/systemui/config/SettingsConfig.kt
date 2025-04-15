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
    const val SETTINGS_PACKAGE_NAME = "com.raite.crcc.controller"

    // class name
    const val SETTINGS_CLASS_NAME = "com.raite.crcc.controller.ui.SystemActivity"

    // class name
    const val SETTINGS_HELP_ACTIVITY_CLASS_NAME = "com.raite.crcc.controller.ui.help.HelpActivity"

    private const val PREFIX = "controller"

    /**
     * Key值
     */
    const val KEY_ACTION = "${PREFIX}_key_action"

    /**
     * 打开系统页
     */
    const val ACTION_SYSTEM_FRAGMENT_OPEN = "${PREFIX}_action_system_fragment_open"

    /**
     * 打开系统子页
     */
    const val ACTION_SYSTEM_FRAGMENT_BRAKE_OPEN = "${PREFIX}_action_system_fragment_brake_open"
    const val ACTION_SYSTEM_FRAGMENT_DRAG_OPEN = "${PREFIX}_action_system_fragment_drag_open"
    const val ACTION_SYSTEM_FRAGMENT_TRACK_OPEN = "${PREFIX}_action_system_fragment_track_open"
    const val ACTION_SYSTEM_FRAGMENT_PIS_OPEN = "${PREFIX}_action_system_fragment_pis_open"
    const val ACTION_SYSTEM_FRAGMENT_DEVICE_OPEN = "${PREFIX}_action_system_fragment_device_open"
    const val ACTION_SYSTEM_FRAGMENT_HVAC_OPEN = "${PREFIX}_action_system_fragment_hvac_open"

    /**
     * 打开帮助页
     */
    const val ACTION_HELP_FRAGMENT_OPEN = "${PREFIX}_action_help_fragment_open"

    /**
     * 打开帮助子页
     */
    const val ACTION_HELP_FRAGMENT_RUNNING_STATE_OPEN =
        "${PREFIX}_action_help_fragment_running_state_open"
    const val ACTION_HELP_FRAGMENT_BRAKE_OPEN = "${PREFIX}_action_help_fragment_brake_open"
    const val ACTION_HELP_FRAGMENT_TRACK_OPEN = "${PREFIX}_action_help_fragment_track_open"
}