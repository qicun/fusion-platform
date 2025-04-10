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