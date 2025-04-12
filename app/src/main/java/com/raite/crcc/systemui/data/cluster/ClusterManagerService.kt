/*
 * Copyright (c) <2025>, <zlingsmart technology Corporation>.
 * All rights reserved.
 * The use, copying, distribution, transmission and modification of this file
 * are allowed only with the written authorization of Zlingsmart Technology.
 */

package com.raite.crcc.systemui.data.cluster

import com.raite.crcc.common.Constants
import com.raite.crcc.common.data.carprop.CarProp
import com.raite.crcc.common.data.carprop.CarVehicleArea
import com.raite.crcc.common.data.carprop.CarVehiclePropertyType
import com.raite.crcc.common.data.carprop.PropertyValue
import com.raite.crcc.common.data.type.SwitchState
import com.raite.crcc.common.util.LogUtil

object ClusterManagerService {

    private val mDebug
        get() = Constants.DEBUG_DATA

    private const val TAG = "ClusterManagerService"

    /////////////////////////////////////////////////////////////
    /**
     * ABS
     */
    val mABSCarProp by lazy {
        CarProp<Int, SwitchState>(
            mPropertyName = "mABSCarProp",
            mInitValue = PropertyValue<SwitchState>(value = SwitchState.Unknown),
            mPropertyId = 1,
            mCarVehiclePropertyType = CarVehiclePropertyType.Int32,
            mCarVehicleArea = CarVehicleArea.Global,
            mPropValueTypeClazz = Int::class.javaObjectType,
            mReadValueParser = { carPropertyValue2ABS() },
        )
    }

    private fun Int?.carPropertyValue2ABS(): SwitchState {
        LogUtil.i(TAG, "carPropertyValue2ABS: $this")
        return when (this) {
            0 -> SwitchState.Off
            1 -> SwitchState.On
            else -> SwitchState.Unknown
        }
    }

    /////////////////////////////////////////////////////////////
    /**
     * 驻车制动
     */
    val mParkingCarProp by lazy {
        CarProp<Int, SwitchState>(
            mPropertyName = "mParkingCarProp",
            mInitValue = PropertyValue<SwitchState>(value = SwitchState.Unknown),
            mPropertyId = 1,
            mCarVehiclePropertyType = CarVehiclePropertyType.Int32,
            mCarVehicleArea = CarVehicleArea.Global,
            mPropValueTypeClazz = Int::class.javaObjectType,
            mReadValueParser = { carPropertyValue2Parking() },
        )
    }

    private fun Int?.carPropertyValue2Parking(): SwitchState {
        LogUtil.i(TAG, "carPropertyValue2Parking: $this")
        return when (this) {
            0 -> SwitchState.Off
            1 -> SwitchState.On
            else -> SwitchState.Unknown
        }
    }

    /////////////////////////////////////////////////////////////
    init {
        LogUtil.i(TAG, "init")
    }

}
