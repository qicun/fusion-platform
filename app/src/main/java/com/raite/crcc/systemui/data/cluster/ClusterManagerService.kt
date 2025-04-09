package com.raite.crcc.systemui.data.systemui

import com.raite.crcc.systemui.Constants
import com.raite.crcc.systemui.data.carservice.CarProp
import com.raite.crcc.systemui.data.carservice.CarVehicleArea
import com.raite.crcc.systemui.data.carservice.CarVehiclePropertyType
import com.raite.crcc.systemui.data.carservice.PropertyValue
import com.raite.crcc.systemui.data.type.SwitchState
import com.raite.crcc.systemui.util.LogUtil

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
