package com.raite.crcc.common

interface Constants {

    companion object {
        /**
         * log 日志输出的统一 tag
         */
        const val LOG_GROUP_TAG = "CrccSystemUI"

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