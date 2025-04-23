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
import com.raite.crcc.common.data.carprop.PropFrozen
import com.raite.crcc.common.data.carprop.PropMode
import com.raite.crcc.common.data.carprop.PropertyValue
import com.raite.crcc.common.util.LogUtil
import com.raite.crcc.common.util.customScope
import com.raite.crcc.systemui.data.hvac.HvacManagerService.zoneTemp2CarProperty
import com.raite.crcc.systemui.data.type.CarriageState


object HvacManagerService {

    private val mObjectTag by lazy {
        "${javaClass.simpleName}@${System.identityHashCode(this)}"
    }

    const val HVAC_DEFAULT_TEMP = 28.0F
    // 关联所有车厢的温度调节
    private val mTempFrozen = PropFrozen(
        mDebugName = "mTempFrozen",
        mScope = customScope(coroutineName = "mTempFrozen")
    )
    /////////////////////////////////////////////////////////////
    /**
     * 1车客室车内温度只读
     */
    val passengerZoneTempRow1CarProp by lazy {
        CarProp<Int, Float>(
            mPropertyName = "mPassengerZoneTempRow1CarProp",
            mInitValue = PropertyValue(value = HVAC_DEFAULT_TEMP),
            mFrozen = mTempFrozen,
            mPropertyId = VehicleProperty.VCU_HMI_Car1InnerTemp,
            mCarVehiclePropertyType = CarVehiclePropertyType.Int32,
            mCarVehicleArea = CarVehicleArea.Global,
            mPropValueTypeClazz = Int::class.javaObjectType,
            mReadValueParser = { carPropertyValue2PassengerZoneTemp() },
            mPropMode = PropMode(PropMode.READ or PropMode.CHANGE),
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
    val passengerZoneTempRow2CarProp by lazy {
        CarProp<Int, Float>(
            mPropertyName = "mPassengerZoneTempRow2CarProp",
            mInitValue = PropertyValue(value = HVAC_DEFAULT_TEMP),
            mFrozen = mTempFrozen,
            mPropertyId = VehicleProperty.VCU_HMI_Car2InnerTemp,
            mCarVehiclePropertyType = CarVehiclePropertyType.Int32,
            mCarVehicleArea = CarVehicleArea.Global,
            mPropValueTypeClazz = Int::class.javaObjectType,
            mReadValueParser = { carPropertyValue2PassengerZoneTemp2() },
            mPropMode = PropMode(PropMode.READ or PropMode.CHANGE),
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
    val passengerZoneTempRow3CarProp by lazy {
        CarProp<Int, Float>(
            mPropertyName = "mPassengerZoneTempRow3CarProp",
            mInitValue = PropertyValue(value = HVAC_DEFAULT_TEMP),
            mFrozen = mTempFrozen,
            mPropertyId = VehicleProperty.VCU_HMI_Car3InnerTemp,
            mCarVehiclePropertyType = CarVehiclePropertyType.Int32,
            mCarVehicleArea = CarVehicleArea.Global,
            mPropValueTypeClazz = Int::class.javaObjectType,
            mReadValueParser = { carPropertyValue2PassengerZoneTemp3() },
            mPropMode = PropMode(PropMode.READ or PropMode.CHANGE),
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
    val zoneTempCarProp by lazy {
        CarProp<Int, Float>(
            mPropertyName = "zoneTempCarProp",
            mInitValue = PropertyValue(value = 0F),
            mFrozen = mTempFrozen,
            mPropertyId = VehicleProperty.HMI_VCU_HAVC_Temp,
            mCarVehiclePropertyType = CarVehiclePropertyType.Int32,
            mCarVehicleArea = CarVehicleArea.Global,
            mPropValueTypeClazz = Int::class.javaObjectType,
            mWriteValueParser = { zoneTemp2CarProperty() },
            mPropMode = PropMode(PropMode.WRITE),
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
    fun setCurrentZoneTemperature(carriage: CarriageState, temp: Float) {
        LogUtil.i(mObjectTag, "setCurrentZoneTemperature: carriage$carriage temp$temp")
        hvacCarriageCarProp.propOps.writeToRemote(carriage)
        zoneTempCarProp.propOps.setFrozen(true)
        zoneTempCarProp.propOps.writeToRemote(temp)
    }

    /////////////////////////////////////////////////////////////
    /**
     * 设置车厢
     */
    val hvacCarriageCarProp by lazy {
        CarProp<Int, CarriageState>(
            mPropertyName = "mHvacCarriageCarProp",
            mInitValue = PropertyValue(value = CarriageState.Unknown),
            mFrozen = mTempFrozen,
            mPropertyId = VehicleProperty.HMI_VCU_HAVC_Carriage,
            mCarVehiclePropertyType = CarVehiclePropertyType.Int32,
            mCarVehicleArea = CarVehicleArea.Global,
            mPropValueTypeClazz = Int::class.javaObjectType,
            mWriteValueParser = { carriage2carPropertyValue() },
            mPropMode = PropMode(PropMode.WRITE),
        )
    }

    private fun CarriageState?.carriage2carPropertyValue(): Int {
        LogUtil.i(mObjectTag, "carriage2carPropertyValue: $this")
        return this?.typeId ?: 0
    }
}