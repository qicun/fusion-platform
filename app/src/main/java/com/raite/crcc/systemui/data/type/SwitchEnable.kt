package com.raite.crcc.systemui.data.type

/**
 * 开关类型功能可操作性
 */
sealed class SwitchEnable {

    // 未知
    data object Unknown : SwitchEnable()

    // 可用
    data object Enable : SwitchEnable()

    // 置灰，不可用
    data object Disable : SwitchEnable()

    fun toBoolean(defaultValue: Boolean = false): Boolean {
        return when (this) {
            Enable -> true
            Disable -> false
            else -> defaultValue
        }
    }

    companion object {

        fun fromBoolean(enable: Boolean): SwitchEnable {
            return when (enable) {
                true -> Enable
                else -> Disable
            }
        }

    }

}
