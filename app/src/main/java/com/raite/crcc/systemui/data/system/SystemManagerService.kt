/*
 * Copyright (c) <2025>, <zlingsmart technology Corporation>.
 * All rights reserved.
 * The use, copying, distribution, transmission and modification of this file
 * are allowed only with the written authorization of Zlingsmart Technology.
 */

package com.raite.crcc.systemui.data.system

import android.hardware.automotive.vehicle.V2_0.VehicleProperty
import com.raite.crcc.common.Config
import com.raite.crcc.common.data.carprop.CarProp
import com.raite.crcc.common.data.carprop.CarVehicleArea
import com.raite.crcc.common.data.carprop.CarVehiclePropertyType
import com.raite.crcc.common.data.carprop.PropertyValue
import com.raite.crcc.common.util.LogUtil
import com.raite.crcc.systemui.data.type.CarriageState

object SystemManagerService {

    private val mDebug
        get() = Config.debugData

    private const val TAG = "SystemManagerService"

    /////////////////////////////////////////////////////////////
    /**
     * 设置车厢
     */
    val mCarriageCarProp by lazy {
        CarProp<Int, CarriageState>(
            mPropertyName = "mABSCarProp",
            mInitValue = PropertyValue<CarriageState>(value = CarriageState.Unknown),
            mPropertyId = VehicleProperty.HMI_VCU_HAVC_Carriage,
            mCarVehiclePropertyType = CarVehiclePropertyType.Int32,
            mCarVehicleArea = CarVehicleArea.Global,
            mPropValueTypeClazz = Int::class.javaObjectType,
            mWriteValueParser = { carriage2carPropertyValue() },
        )
    }

    private fun CarriageState?.carriage2carPropertyValue(): Int {
        LogUtil.i(TAG, "carPropertyValue2ABS: $this")
        return this?.typeId ?: 0
    }

    /**
     * 选择车厢
     */
    fun setCarriageSelection(zone: CarriageState) {
        val propertyValue: PropertyValue<CarriageState> =
            mCarriageCarProp.propOps.read.value.value ?: PropertyValue()
        mCarriageCarProp.propOps.updateLocalAndRemoteWithDefault(
            propertyValue.copy(value = zone)
        )
    }
    /////////////////////////////////////////////////////////////
    init {
        LogUtil.i(TAG, "init")
    }

}
