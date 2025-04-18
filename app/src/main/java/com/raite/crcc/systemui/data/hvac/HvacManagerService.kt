/*
 * Copyright (c) <2025>, <zlingsmart technology Corporation>.
 * All rights reserved.
 * The use, copying, distribution, transmission and modification of this file
 * are allowed only with the written authorization of Zlingsmart Technology.
 */

package com.raite.crcc.systemui.data.hvac

import android.hardware.automotive.vehicle.V2_0.VehicleProperty
import com.raite.crcc.common.data.carprop.CarProp
import com.raite.crcc.common.data.carprop.CarVehicleArea
import com.raite.crcc.common.data.carprop.CarVehiclePropertyType
import com.raite.crcc.common.data.carprop.PropertyValue
import com.raite.crcc.common.util.LogUtil


object HvacManagerService {

    private val mObjectTag by lazy {
        "${javaClass.simpleName}@${System.identityHashCode(this)}"
    }

    const val HVAC_DEFAULT_TEMP = 28.0F
    /////////////////////////////////////////////////////////////
    /**
     * 1车客室车内温度只读
     */
    val mPassengerZoneTempRow1CarProp by lazy {
        CarProp<Int, Float>(
            mPropertyName = "mPassengerZoneTempRow1CarProp",
            mInitValue = PropertyValue(value = HVAC_DEFAULT_TEMP),
            mPropertyId = VehicleProperty.VCU_HMI_Car1InnerTemp,
            mCarVehiclePropertyType = CarVehiclePropertyType.Int32,
            mCarVehicleArea = CarVehicleArea.Global,
            mPropValueTypeClazz = Int::class.javaObjectType,
            mReadValueParser = { carPropertyValue2PassengerZoneTemp() },
        )
    }

    /**
     * 偏移量 80，即（数值-80）*0.5℃，Temp=(val-80)*0.5
     */
    private fun Int?.carPropertyValue2PassengerZoneTemp(): Float {
        LogUtil.i(mObjectTag, "carPropertyValue2PassengerZoneTemp: $this")
        if (this == null) {
            return 0F
        }
        return (this - 80) * 0.5F
    }

    /////////////////////////////////////////////////////////////
    /**
     * 2车客室车内温度只读
     */
    val mPassengerZoneTempRow2CarProp by lazy {
        CarProp<Int, Float>(
            mPropertyName = "mPassengerZoneTempRow2CarProp",
            mInitValue = PropertyValue(value = HVAC_DEFAULT_TEMP),
            mPropertyId = VehicleProperty.VCU_HMI_Car2InnerTemp,
            mCarVehiclePropertyType = CarVehiclePropertyType.Int32,
            mCarVehicleArea = CarVehicleArea.Global,
            mPropValueTypeClazz = Int::class.javaObjectType,
            mReadValueParser = { carPropertyValue2PassengerZoneTemp2() },
        )
    }

    private fun Int?.carPropertyValue2PassengerZoneTemp2(): Float {
        LogUtil.i(mObjectTag, "carPropertyValue2PassengerZoneTemp2: $this")
        if (this == null) {
            return 0F
        }
        return (this - 80) * 0.5F
    }
    /////////////////////////////////////////////////////////////
    /**
     * 3车客室车内温度只读
     */
    val mPassengerZoneTempRow3CarProp by lazy {
        CarProp<Int, Float>(
            mPropertyName = "mPassengerZoneTempRow3CarProp",
            mInitValue = PropertyValue(value = HVAC_DEFAULT_TEMP),
            mPropertyId = VehicleProperty.VCU_HMI_Car3InnerTemp,
            mCarVehiclePropertyType = CarVehiclePropertyType.Int32,
            mCarVehicleArea = CarVehicleArea.Global,
            mPropValueTypeClazz = Int::class.javaObjectType,
            mReadValueParser = { carPropertyValue2PassengerZoneTemp3() },
        )
    }

    private fun Int?.carPropertyValue2PassengerZoneTemp3(): Float {
        LogUtil.i(mObjectTag, "carPropertyValue2PassengerZoneTemp3: $this")
        if (this == null) {
            return 0F
        }
        return (this - 80) * 0.5F
    }
    /////////////////////////////////////////////////////////////
    /**
     * 车内温度只写
     */
    val mZoneTempCarProp by lazy {
        CarProp<Int, Float>(
            mPropertyName = "mZoneTempCarProp",
            mInitValue = PropertyValue<Float>(value = 0F),
            mPropertyId = VehicleProperty.HMI_VCU_HAVC_Temp,
            mCarVehiclePropertyType = CarVehiclePropertyType.Int32,
            mCarVehicleArea = CarVehicleArea.Global,
            mPropValueTypeClazz = Int::class.javaObjectType,
            mWriteValueParser = { zoneTemp2CarProperty() },
        )
    }

    /**
     * 温度=数值*0.5℃
     */
    private fun Float.zoneTemp2CarProperty(): Int {
        LogUtil.i(mObjectTag, "zoneTemp2CarProperty: $this")
        return (this * 2).toInt()
    }

    /**
     * 设置车厢温度
     */
    fun setCurrentZoneTemperature(temp: Float) {
        val propertyValue: PropertyValue<Float> =
            mZoneTempCarProp.propOps.read.value.value ?: PropertyValue()
        mZoneTempCarProp.propOps.updateLocalAndRemoteWithDefault(
            propertyValue.copy(value = temp)
        )
    }

    /////////////////////////////////////////////////////////////
}