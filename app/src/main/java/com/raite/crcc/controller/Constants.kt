package com.raite.crcc.systemui

interface Constants {

    companion object {
        /**
         * 全局 debug 开关
         */
        const val DEBUG: Boolean = true

        /**
         * data 层的 debug 开关
         */
        const val DEBUG_DATA: Boolean = DEBUG and true

        /**
         * ui 层的 debug 开关
         */
        const val DEBUG_UI: Boolean = DEBUG and true
    }

}