package com.raite.crcc.systemui.data.type

/**
 * boolean 类型定义
 */
sealed class SwitchBoolean {

    // 未知
    data object Unknown : SwitchBoolean()

    // true
    data object True : SwitchBoolean()

    // false
    data object False : SwitchBoolean()

    fun toBoolean(defaultValue: Boolean = false): Boolean {
        return when (this) {
            True -> true
            False -> false
            else -> defaultValue
        }
    }

    companion object {

        fun fromBoolean(boolean: Boolean): SwitchBoolean {
            return when (boolean) {
                true -> True
                else -> False
            }
        }

    }

}
