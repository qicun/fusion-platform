package com.raite.crcc.common.data.carprop

import androidx.annotation.IntDef

/**
 * 信号交互模式
 */
class PropMode(@PropModeRef val flag: Int = READ or WRITE or CHANGE) {

    /**
     * 检查是否包含指定的标志位
     * @param flag 要检查的标志位
     * @return 如果包含指定的标志位返回true，否则返回false
     */
    fun hasFlag(@PropModeRef flag: Int): Boolean = (this.flag and flag) == flag

    companion object {

        /**
         * 允许读取
         */
        const val READ = 1 shl 0 // 0b001

        /**
         * 允许写入
         */
        const val WRITE = 1 shl 1 // 0b010

        /**
         * 允许监听变化
         */
        const val CHANGE = 1 shl 2 // 0b100

        @IntDef(flag = true, value = [READ, WRITE, CHANGE])
        @Retention(AnnotationRetention.SOURCE)
        annotation class PropModeRef
    }

}