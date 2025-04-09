package com.raite.crcc.systemui.data.carservice

import android.car.Car
import android.car.hardware.CarPropertyValue
import android.car.hardware.property.CarPropertyManager
import com.raite.crcc.systemui.Constants
import com.raite.crcc.systemui.util.LogUtil

private val mDebug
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
        if (mDebug) {
            LogUtil.w(TAG, "getCarPropertyManager manager result null", Throwable("unexpected"))
        } else {
            LogUtil.w(TAG, "getCarPropertyManager manager result null")
        }
    }
    return manager
}

/**
 * 在使用 CarPropertyValue 时，必须要判断该值是否可用，如果不可用，则值无意义
 */
@Deprecated("")
fun isCarPropertyValueAvailable(propertyValue: CarPropertyValue<*>?): Boolean {
    return propertyValue?.status == CarPropertyValue.STATUS_AVAILABLE
}
