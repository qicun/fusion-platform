/*
 * Copyright (c) <2025>, <zlingsmart technology Corporation>.
 * All rights reserved.
 * The use, copying, distribution, transmission and modification of this file
 * are allowed only with the written authorization of Zlingsmart Technology.
 */

package com.raite.crcc.systemui.data.network

import android.hardware.automotive.vehicle.V2_0.VehicleProperty
import com.raite.crcc.common.Config
import com.raite.crcc.common.data.carprop.CarProp
import com.raite.crcc.common.data.carprop.CarVehicleArea
import com.raite.crcc.common.data.carprop.CarVehiclePropertyType
import com.raite.crcc.common.data.carprop.PropertyValue
import com.raite.crcc.common.data.type.SwitchState
import com.raite.crcc.common.util.LogUtil

object NetworkManagerService {

    private val mDebug
        get() = Config.debugData

    private const val TAG = "NetworkManagerService"

    /////////////////////////////////////////////////////////////
    /**
     * 网络配置完成
     */
    val networkConfigCompleteCarProp by lazy {
        CarProp<Int, SwitchState>(
            mPropertyName = "networkConfigCompleteCarProp",
            mInitValue = PropertyValue(value = SwitchState.Off),
            mPropertyId = VehicleProperty.HMI_NETWORK_CONFIG_COMPLETE,
            mCarVehiclePropertyType = CarVehiclePropertyType.Int32,
            mCarVehicleArea = CarVehicleArea.Global,
            mPropValueTypeClazz = Int::class.javaObjectType,
            mWriteValueParser = { networkConfigComplete2CarPropertyValue() },
        )
    }

    private fun SwitchState?.networkConfigComplete2CarPropertyValue(): Int {
        LogUtil.i(TAG, "networkConfigComplete2CarPropertyValue: $this")
        return when (this) {
            SwitchState.On -> 1
            else -> 0
        }
    }

    /**
     * 设置网络配置完成
     */
    fun setNetworkConfigComplete(state: SwitchState) {
        LogUtil.i(TAG, "setNetworkConfigComplete: status$state")
        networkConfigCompleteCarProp.propOps.writeToRemote(state)
    }


    /////////////////////////////////////////////////////////////

    init {
        LogUtil.i(TAG, "init")
    }

}
