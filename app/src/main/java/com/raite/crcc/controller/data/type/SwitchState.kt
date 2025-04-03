package com.raite.crcc.systemui.data.type

/**
 * 开关类型功能状态
 */
sealed class SwitchState {

    // 未知
    data object Unknown : SwitchState()

    // 关闭
    data object Off : SwitchState()

    // 打开
    data object On : SwitchState()

    fun toBoolean(defaultValue: Boolean = false): Boolean {
        return when (this) {
            Off -> false
            On -> true
            else -> defaultValue
        }
    }

    companion object {

        fun fromBoolean(on: Boolean): SwitchState {
            return when (on) {
                true -> On
                else -> Off
            }
        }

    }

}
