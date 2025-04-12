/*
 * Copyright (c) <2025>, <zlingsmart technology Corporation>.
 * All rights reserved.
 * The use, copying, distribution, transmission and modification of this file
 * are allowed only with the written authorization of Zlingsmart Technology.
 */

package com.raite.crcc.systemui.ui.allmenu.model

class AppInfo : AllMenuInfo() {
    companion object {
        const val TABLE_NAME = "app_info"
    }

    var activity: String = ""

    var packageName: String = ""

    var isRecentUse = false

    override fun toString(): String {
        return "AppInfo(activity='$activity', packageName='$packageName', isRecentUse=$isRecentUse)"
    }

    override fun equals(other: Any?): Boolean {
        return if (this === other) {
            true
        } else if (other == null || this::class.java != other::class.java) {
            false
        } else if (this.packageName == (other as AppInfo).packageName) {
            true
        } else {
            false
        }
    }

    override fun hashCode(): Int {
        return packageName.hashCode()
    }
}