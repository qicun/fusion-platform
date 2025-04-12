/*
 * Copyright (c) <2025>, <zlingsmart technology Corporation>.
 * All rights reserved.
 * The use, copying, distribution, transmission and modification of this file
 * are allowed only with the written authorization of Zlingsmart Technology.
 */

package com.raite.crcc.systemui.ui.allmenu.adapter

interface AppItemEventCallback {
    /**
     * app点击回调
     *
     * @param appInfo
     * @param position
     */
    fun onAppClickEvent(appInfo: Any)
}