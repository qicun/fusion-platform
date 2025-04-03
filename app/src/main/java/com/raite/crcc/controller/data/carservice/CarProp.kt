package com.raite.crcc.systemui.data.carservice

import android.car.Car
import com.raite.crcc.systemui.data.type.SwitchEnable
import com.raite.crcc.systemui.util.LogUtil
import com.raite.crcc.systemui.util.customScope
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class CarProp<PropValueType, T>(
    /**
     * 属性名，用于调试信息，一般定义为 prop 变量名
     */
    private val mPropertyName: String,
    private val mScope: CoroutineScope = customScope(coroutineName = mPropertyName),
    /**
     * prop 初始值
     */
    private val mInitValue: T,
    /**
     * 更新冻结操作，多个 PropOps 可共用同一个 Frozen
     */
    private val mFrozen: PropFrozen = PropFrozen(
        mDebugName = mPropertyName,
        mScope = mScope,
    ),
    /**
     * vendor ext property
     */
    private val mPropertyId: Int,
    private val mCarVehiclePropertyType: CarVehiclePropertyType,
    private val mCarVehicleArea: CarVehicleArea,
    /**
     * 更新频率，范围 [0.0-100.0]
     */
    private val mUpdateRateHz: Float = 1.0f,
    private val mPropValueTypeClazz: Class<PropValueType>,
    /**
     * 数据转换，从 car property 读取的数据转换为内部定义类型。参考 vhal 定义，读写转换可能不对等
     */
    private val mReadValueParser: PropValueType?.() -> T,
    /**
     * 数据转换，内部定义的类型转换为写入 car property 的数据类型。参考 vhal 定义，读写转换可能不对等
     */
    private val mWriteValueParser: T.() -> PropValueType?,
    private val mCarService: StateFlow<Car?> = CarServiceManagerDelegate.remoteCarService,
) {

    private val mObjectTag by lazy {
        "${javaClass.simpleName}@${System.identityHashCode(this)}"
    }

    private val mPropOps: PropOps<T> = PropOps(
        mDebugName = mPropertyName,
        mScope = mScope,
        mInitValue = mInitValue,
        mFrozen = mFrozen,
        mRemoteReader = { propOpsRemoteReader() },
        mRemoteWriter = { propOpsRemoteWriter(it) },
    )

    private val mCarPropOps: CarPropertyOps<PropValueType, T> = CarPropertyOps(
        mPropertyName = mPropertyName,
        mPropertyId = mPropertyId,
        mCarVehiclePropertyType = mCarVehiclePropertyType,
        mCarVehicleArea = mCarVehicleArea,
        mUpdateRateHz = mUpdateRateHz,
        mPropValueTypeClazz = mPropValueTypeClazz,
        mReadValueParser = mReadValueParser,
        mWriteValueParser = mWriteValueParser,
        mOnValueUpdate = { carPropOpsOnValueUpdate(this) },
        mSignEnableUpdater = { carPropOpsSignEnableUpdater(this) },
    )

    private fun propOpsRemoteReader(): T? {
        return mCarPropOps.readValue()
    }

    private fun propOpsRemoteWriter(value: T) {
        mCarPropOps.writeValue(value)
    }

    private fun carPropOpsOnValueUpdate(value: T) {
        mPropOps.deliverRemoteValueToLocal(value)
    }

    private fun carPropOpsSignEnableUpdater(signEnable: SwitchEnable) {
        mPropOps.updateSignEnable(signEnable)
    }

    val propOps: PropOps<T>
        get() = mPropOps

    /**
     * 更新频率，范围 [0.0-100.0]
     */
    fun updateRate(updateRateHz: Float) {
        mCarPropOps.registerCallback(updateRateHz)
    }

    init {
        LogUtil.i(mObjectTag, "init [$mPropertyName]")
        mScope.launch {
            mCarService.collectLatest {
                if (it != null) {
                    mCarPropOps.registerCallback()
                    mPropOps.requestUpdateValueFromRemote()
                }
            }
        }
    }

}