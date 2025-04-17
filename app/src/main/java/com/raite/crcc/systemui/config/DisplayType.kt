/*
 * Copyright (c) <2025>, <zlingsmart technology Corporation>.
 * All rights reserved.
 * The use, copying, distribution, transmission and modification of this file
 * are allowed only with the written authorization of Zlingsmart Technology.
 */

package com.raite.crcc.systemui.config

/**
 * @Author lsh
 * @Date 2023/6/30 14:11
 * @Description
 */
object DisplayType {
    //contentprovide里面的主屏_id
    const val DISPLAY_DB_ID = 1
    //contentprovide里面的副屏_id
    const val SUB_DISPLAY_DB_ID= 2

    const val DISPLAY_TYPE_NONE = 0

    /** 控制屏 - 其他页面（不在底部高亮图片显示页） */
    const val DISPLAY_TYPE_OTHER = 100

    /** 控制屏 -首页 */
    const val DISPLAY_TYPE_HOME = 101

    /** 控制屏 -设置 */
    const val DISPLAY_TYPE_SETTING = 102

    /** 控制屏 -空调 */
    const val DISPLAY_TYPE_HVAC = 103

    /** 控制屏 -故障 */
    const val DISPLAY_TYPE_FAULT = 104

    /** 控制屏 -信息 */
    const val DISPLAY_TYPE_INFO = 105

    /** 监控屏 - 其他页面（不在底部高亮图片显示页） */
    const val SUB_DISPLAY_TYPE_OTHER  = 200
    /** 监控屏 -监控 */
    const val SUB_DISPLAY_TYPE_CAMERA = 201

    /** 监控屏 -360 */
    const val SUB_DISPLAY_TYPE_A360 = 202

    /** 监控屏 -监控 */
    const val SUB_DISPLAY_TYPE_VIDEO = 203

    /** 监控屏 -硬盘 */
    const val SUB_DISPLAY_TYPE_DISK = 204

    /** 监控屏 -日志 */
    const val SUB_DISPLAY_TYPE_LOG= 205

}