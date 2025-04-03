package com.raite.crcc.systemui.data.systemui

import com.raite.crcc.systemui.Constants
import com.raite.crcc.systemui.data.carservice.CarProp
import com.raite.crcc.systemui.data.carservice.CarVehicleArea
import com.raite.crcc.systemui.data.carservice.CarVehiclePropertyType
import com.raite.crcc.systemui.data.type.SwitchState
import com.raite.crcc.systemui.util.LogUtil

object systemuiManagerService {

    private val mDebug
        get() = Constants.DEBUG_DATA

    private val mObjectTag by lazy {
        "${javaClass.simpleName}@${System.identityHashCode(this)}"
    }

    private const val TAG = "systemuiManagerService"

    /////////////////////////////////////////////////////////////
    /**
     * 近光灯
     */
    val lowBeamCarProp by lazy {
        CarProp<Int, SwitchState>(
            mPropertyName = "lowBeamCarPropertyOps",
            mInitValue = SwitchState.Unknown,
            mPropertyId = 1,
            mCarVehiclePropertyType = CarVehiclePropertyType.Int32,
            mCarVehicleArea = CarVehicleArea.Global,
            mPropValueTypeClazz = Int::class.javaObjectType,
            mReadValueParser = { carPropertyValue2lowBeam() },
            mWriteValueParser = { lowBeam2CarPropertyValue() },
        )
    }

    private fun Int?.carPropertyValue2lowBeam(): SwitchState {
        LogUtil.i(TAG, "carPropertyValue2lowBeam: $this")
        return when (this) {
            0 -> SwitchState.Off
            1 -> SwitchState.On
            else -> SwitchState.Unknown
        }
    }

    private fun SwitchState.lowBeam2CarPropertyValue(): Int {
        LogUtil.i(TAG, "lowBeam2CarPropertyValue: $this")
        return when (this) {
            SwitchState.On -> 0
            SwitchState.Off -> 1
            else -> 2
        }
    }
    /////////////////////////////////////////////////////////////

    init {
        LogUtil.i(mObjectTag, "init")
    }

}
