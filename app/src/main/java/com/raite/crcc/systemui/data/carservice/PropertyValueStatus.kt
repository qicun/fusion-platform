package com.raite.crcc.systemui.data.carservice

import android.car.hardware.CarPropertyValue

/**
 * Property Value status
 */
sealed class PropertyValueStatus {

    /**
     * 未知
     */
    data object Unknown : PropertyValueStatus()

    /**
     * 可用 [CarPropertyValue.STATUS_AVAILABLE]
     */
    data object Available : PropertyValueStatus()

    /**
     * 不可用 [CarPropertyValue.STATUS_UNAVAILABLE]
     */
    data object Unavailable : PropertyValueStatus()

    /**
     * 遇到错误 [CarPropertyValue.STATUS_ERROR]
     */
    data object Error : PropertyValueStatus()

    /**
     * 通过 onErrorEvent 通知的错误事件
     */
    data object ErrorEvent : PropertyValueStatus()

    fun isAvailable(): Boolean {
        return this == Available
    }

    companion object {

        fun from(value: CarPropertyValue<*>): PropertyValueStatus {
            val status = value.status
            return when (status) {
                CarPropertyValue.STATUS_AVAILABLE -> Available
                CarPropertyValue.STATUS_UNAVAILABLE -> Unavailable
                CarPropertyValue.STATUS_ERROR -> Error
                else -> Unknown
            }
        }

        fun fromErrorEvent(): PropertyValueStatus {
            return ErrorEvent
        }

    }

}
