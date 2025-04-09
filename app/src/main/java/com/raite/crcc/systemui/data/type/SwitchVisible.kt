package com.raite.crcc.systemui.data.type

/**
 * 开关类型功能可见性
 */
sealed class SwitchVisible {

    // 未知
    data object Unknown : SwitchVisible()

    // 可见
    data object Visible : SwitchVisible()

    // 不可见
    data object Invisible : SwitchVisible()

    fun toBoolean(defaultValue: Boolean = false): Boolean {
        return when (this) {
            Visible -> true
            Invisible -> false
            else -> defaultValue
        }
    }

    companion object {

        fun fromBoolean(visible: Boolean): SwitchVisible {
            return when (visible) {
                true -> Visible
                else -> Invisible
            }
        }
    }

}
