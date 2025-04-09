package com.raite.crcc.common.data.carprop

import com.raite.crcc.common.util.LogUtil
import com.raite.crcc.common.util.customScope
import kotlinx.coroutines.CoroutineScope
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
    private val mInitValue: PropertyValue<T>,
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
    private val mReadValueParser: (PropValueType?.() -> T?)? = null,
    /**
     * 数据转换，内部定义的类型转换为写入 car property 的数据类型。参考 vhal 定义，读写转换可能不对等
     */
    private val mWriteValueParser: (T.() -> PropValueType?)? = null,
    /**
     * 信号交互模式
     */
    private val mPropMode: PropMode = PropMode(),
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
    )

    private fun propOpsRemoteReader(): PropertyValue<T>? {
        return if (mPropMode.hasFlag(PropMode.READ)) {
            mCarPropOps.readValue()
        } else {
            LogUtil.i(mObjectTag, "mPropMode not support read")
            null
        }
    }

    private fun propOpsRemoteWriter(value: T) {
        if (mPropMode.hasFlag(PropMode.WRITE)) {
            mCarPropOps.writeValue(value)
        } else {
            LogUtil.i(mObjectTag, "mPropMode not support write")
        }
    }

    private fun carPropOpsOnValueUpdate(value: PropertyValue<T>) {
        mPropOps.deliverRemoteValueToLocal(value)
    }

    val propOps: PropOps<T>
        get() = mPropOps

    /**
     * 更新频率，范围 [0.0-100.0]
     */
    fun updateRate(updateRateHz: Float) {
        if (mPropMode.hasFlag(PropMode.CHANGE)) {
            mCarPropOps.registerCallback(updateRateHz)
        } else {
            LogUtil.i(mObjectTag, "mPropMode not support change")
        }
    }

    init {
        LogUtil.i(mObjectTag, "init [$mPropertyName]")
        mScope.launch {
            CarServiceManagerDelegate.remoteCarService.collectLatest {
                if (it != null) {
                    if (mPropMode.hasFlag(PropMode.CHANGE)) {
                        mCarPropOps.registerCallback()
                    }
                    if (mPropMode.hasFlag(PropMode.READ)) {
                        mPropOps.requestUpdateValueFromRemote()
                    }
                }
            }
        }
    }

}