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
object UpdateType {
    const val UPDATE_TYPE_NONE = 0

    /** 时间 */
    const val UPDATE_TYPE_TIME = 1

    /** 连接设备 */
    const val UPDATE_TYPE_LINK = 2

    /** 媒体音量 */
    const val UPDATE_TYPE_VOLUME_MEDIA = 3

    /** 同步 媒体音量 **/
    const val SYNC_TYPE_VOLUME_MEDIA = 30

    /** 铃音音量音 */
    const val UPDATE_TYPE_VOLUME_RING = 4

    /** 同步 铃音音量音 **/
    const val SYNC_TYPE_VOLUME_RING = 40

    /** 通话音量 */
    const val UPDATE_TYPE_VOLUME_CALL = 5

    /** 同步 通话音量 **/
    const val SYNC_TYPE_VOLUME_CALL = 50

    /** USB */
    const val UPDATE_TYPE_USB = 6

    /** 热点 */
    const val UPDATE_TYPE_HOTSPOT = 7

    /** wifi */
    const val UPDATE_TYPE_WIFI = 8

    /** 移动信号 */
    const val UPDATE_TYPE_MS = 9

    /** 蓝牙 */
    const val UPDATE_TYPE_BT = 10

    /** 状态栏 蓝牙 */
    const val UPDATE_TYPE_BT_SB = 11

    /** 状态栏 蓝牙连接状态 **/
    const val UPDATE_TYPE_BT_CONNECT = 13

    /** 蓝牙电话 */
    const val UPDATE_TYPE_BT_CALL = 12

    /** car link**/
    const val UPDATE_TYPE_CAR_LINK = 14
}