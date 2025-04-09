package com.raite.crcc.systemui.data.carservice

import android.os.SystemClock

data class PropertyValue<T>(
    val status: PropertyValueStatus = PropertyValueStatus.Unknown,
    val value: T? = null,
    /**
     * the timestamp in nanoseconds at which the {@code CarPropertyValue} happened. For a
     * given car property, each new {@code CarPropertyValue} should be monotonically increasing
     * using the same time base as {@link android.os.SystemClock#elapsedRealtimeNanos()}.
     *
     * Timestamp should be synchronized with other signals from the platform (e.g.
     * {@link android.location.Location} and {@link android.hardware.SensorEvent} instances).
     * Ideally, timestamp synchronization error should be below 1 millisecond.
     *
     * 在 onErrorEvent 流程中，由于原始信息缺少 timestamp 值，总是在代码逻辑处将 timestamp 设置
     * 为当前 SystemClock.elapsedRealtimeNanos() 的值
     */
    val timestamp: Long = SystemClock.elapsedRealtimeNanos(),
)
