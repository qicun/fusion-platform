/*
 * Copyright (c) <2025>, <zlingsmart technology Corporation>.
 * All rights reserved.
 * The use, copying, distribution, transmission and modification of this file
 * are allowed only with the written authorization of Zlingsmart Technology.
 */

package com.raite.crcc.systemui.ui.allmenu.model

open class AllMenuInfo {
    var id: Long = 0

    var name: String = ""

    var iconResource: Int = 0

    // 数值越小，排在越前面
    var sortIndex: Int = Int.MAX_VALUE

    var lastTimeUsed: Long = 0
}