package com.raite.crcc.common.data.carprop

import android.car.Car
import android.car.hardware.property.CarPropertyManager
import com.raite.crcc.common.Constants
import com.raite.crcc.common.util.LogUtil

private val sDebug
    get() = Constants.DEBUG_DATA
const val TAG = "ExtFuns"

/**
 * 从 CarServiceManagerDelegate 中获取 android car CarPropertyManager 实例，
 * 如果获取失败返回 null。在与 android car service 的同一个连接周期内，该对象总是复用.
 */
fun getCarPropertyManager(): CarPropertyManager? {
    // @formatter:off
    val manager = CarServiceManagerDelegate.remoteCarService
        .value?.getCarManager(Car.PROPERTY_SERVICE) as CarPropertyManager?
    // @formatter:on
    if (manager == null) {
        if (sDebug) {
            LogUtil.w(TAG, "getCarPropertyManager manager is null", Throwable("unexpected"))
        } else {
            LogUtil.w(TAG, "getCarPropertyManager manager is null")
        }
    }
    return manager
}
