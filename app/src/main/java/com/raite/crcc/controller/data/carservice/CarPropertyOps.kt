package com.raite.crcc.systemui.data.carservice

import android.car.hardware.CarPropertyValue
import android.car.hardware.property.CarPropertyManager.CarPropertyEventCallback
import com.raite.crcc.systemui.Constants
import com.raite.crcc.systemui.data.type.SwitchEnable
import com.raite.crcc.systemui.util.LogUtil
import com.raite.crcc.systemui.util.defaultLog

/**
 * 处理单个 android car property 的读写，监听变化与更新
 */
class CarPropertyOps<PropValueType, T>(
    /**
     * property name, used for debug human read
     */
    private val mPropertyName: String,
    /**
     * vendor ext property
     */
    private val mPropertyId: Int,
    private val mCarVehiclePropertyType: CarVehiclePropertyType,
    private val mCarVehicleArea: CarVehicleArea,
    /**
     * 更新频率，范围 [0.0-100.0]
     */
    private var mUpdateRateHz: Float = 1.0f,
    private val mPropValueTypeClazz: Class<PropValueType>,
    /**
     * 数据转换，从 car property 读取的数据转换为内部定义类型。参考 vhal 定义，读写转换可能不对等
     */
    private val mReadValueParser: PropValueType?.() -> T,
    /**
     * 数据转换，内部定义的类型转换为写入 car property 的数据类型。参考 vhal 定义，读写转换可能不对等
     */
    private val mWriteValueParser: T.() -> PropValueType?,
    /**
     * 转换后的 car property 最新数据（来自被动更新通知）
     */
    private val mOnValueUpdate: T.() -> Unit,
    /**
     * 更新当前信号可用状态
     */
    private val mSignEnableUpdater: SwitchEnable.() -> Unit,
) : CarPropertyEventCallback {

    private val mDebug
        get() = Constants.DEBUG_DATA
    private val mObjectTag by lazy {
        "${javaClass.simpleName}@${System.identityHashCode(this)}"
    }

    /**
     * 检查 updateRateHz 是否正确
     */
    private fun checkUpdateRateHz(updateRateHz: Float) {
        require(mUpdateRateHz in 0.0f..100.0f) {
            "prop[$mPropertyName/$mPropertyId, invalid updateRateHz:$updateRateHz]"
        }
    }

    override fun onChangeEvent(propertyValue: CarPropertyValue<*>?) {
        if (propertyValue == null) {
            // @formatter:off
            LogUtil.w(mObjectTag, "onChangeEvent propertyValue is null" +
                    " prop[$mPropertyName/$mPropertyId]")
            // @formatter:on
            return
        }

        // 检查 areaId 是否正确
        // 同一个 property 会上报不同 area id 的数据更新通知，此处仅需要过滤匹配的 area id 数据
        if (!mCarVehicleArea.matchAreaId(propertyValue.areaId)) {
            // @formatter:off
            LogUtil.i(mObjectTag, "onChangeEvent" +
                    " ignore areaId ${propertyValue.areaId}," +
                    " want area[$mPropertyName/$mCarVehicleArea]")
            // @formatter:on
            return
        }

        if (propertyValue.propertyId != mPropertyId) {
            // @formatter:off
            LogUtil.e(mObjectTag, "onChangeEvent" +
                    " unexpected propertyId ${propertyValue.propertyId}," +
                    " want prop[$mPropertyName/$mPropertyId]")
            // @formatter:on
            return
        }

        if (!isCarPropertyValueAvailable(propertyValue)) {
            // @formatter:off
            LogUtil.w(mObjectTag, "onChangeEvent propertyValue is not available" +
                    " prop[$mPropertyName/$mPropertyId]")
            // @formatter:on
            // 信号丢失
            mSignEnableUpdater(SwitchEnable.Disable)
            return
        }

        // 信号正常
        mSignEnableUpdater(SwitchEnable.Enable)

        kotlin.runCatching {
            // @formatter:off
            if (mPropValueTypeClazz.isInstance(propertyValue.value).not()) {
                throw IllegalStateException("unexpected propertyValue type ${propertyValue.value}" +
                        " want type:$mPropValueTypeClazz")
            }
            // @formatter:on
            val parserValue = mReadValueParser(mPropValueTypeClazz.cast(propertyValue.value))
            mOnValueUpdate(parserValue)
        }.onFailure { it.defaultLog(mObjectTag, "onChangeEvent prop[$mPropertyName/$mPropertyId]") }
    }

    override fun onErrorEvent(propId: Int, areaId: Int) {
        // 检查 areaId 是否正确
        // 同一个 property 会上报不同 area id 的数据更新通知，此处仅需要过滤匹配的 area id 数据
        if (!mCarVehicleArea.matchAreaId(areaId)) {
            // @formatter:off
            LogUtil.i(mObjectTag, "onErrorEvent" +
                    " ignore areaId ${areaId}," +
                    " want area[$mPropertyName/$mCarVehicleArea]")
            // @formatter:on
            return
        }

        if (propId != mPropertyId) {
            // @formatter:off
            LogUtil.e(mObjectTag, "onErrorEvent" +
                    " unexpected propertyId ${propId}," +
                    " want prop[$mPropertyName/$mPropertyId]")
            // @formatter:on
            return
        }

        // 信号丢失
        mSignEnableUpdater(SwitchEnable.Disable)
    }

    fun registerCallback(updateRateHz: Float = mUpdateRateHz) {
        kotlin.runCatching {
            checkUpdateRateHz(updateRateHz)
            mUpdateRateHz = updateRateHz
            getCarPropertyManager()?.registerCallback(
                this,
                mPropertyId,
                mUpdateRateHz,
            )
        }.onFailure {
            it.defaultLog(mObjectTag, "registerCallback prop[$mPropertyName/$mPropertyId]")
        }
    }

    fun unregisterCallback() {
        kotlin.runCatching {
            getCarPropertyManager()?.unregisterCallback(this, mPropertyId)
        }.onFailure {
            it.defaultLog(mObjectTag, "unregisterCallback prop[$mPropertyName/$mPropertyId]")
        }
    }

    fun readValue(): T? {
        var resultValue: T? = null

        if (mDebug) {
            LogUtil.i(mObjectTag, "readValue start")
        }

        kotlin.runCatching {
            getCarPropertyManager()?.run {
                val propertyValue = getProperty(
                    mPropValueTypeClazz,
                    mPropertyId,
                    mCarVehicleArea.toCarPropertyAreaId(),
                )
                if (!isCarPropertyValueAvailable(propertyValue)) {
                    // @formatter:off
                    LogUtil.i(mObjectTag, "readValue sign disable," +
                            " propertyValue: $propertyValue," +
                            " prop[$mPropertyName/$mPropertyId]")
                    // @formatter:on
                    // 信号丢失
                    mSignEnableUpdater(SwitchEnable.Disable)
                } else {
                    // 信号正常
                    mSignEnableUpdater(SwitchEnable.Enable)

                    val parserValue = mReadValueParser(propertyValue?.value)
                    // @formatter:off
                    LogUtil.i(mObjectTag, "readValue propertyValue: $propertyValue," +
                            " parserValue: $parserValue" +
                            " prop[$mPropertyName/$mPropertyId]")
                    // @formatter:on

                    resultValue = parserValue
                }
            }
        }.onFailure {
            it.defaultLog(mObjectTag, "readValue prop[$mPropertyName/$mPropertyId]")
        }

        if (mDebug) {
            LogUtil.i(mObjectTag, "readValue end")
        }
        return resultValue
    }

    fun writeValue(value: T) {
        if (mDebug) {
            LogUtil.i(mObjectTag, "writeValue start")
        }

        kotlin.runCatching {
            getCarPropertyManager()?.run {
                val propertyValue = mWriteValueParser(value)

                if (propertyValue == null) {
                    // @formatter:off
                    LogUtil.w(mObjectTag, "writeValue value: $value," +
                            " propertyValue is null, prop write may not support." +
                            " prop[$mPropertyName/$mPropertyId]")
                    // @formatter:on
                } else {
                    setProperty(
                        mPropValueTypeClazz,
                        mPropertyId,
                        mCarVehicleArea.toCarPropertyAreaId(),
                        propertyValue,
                    )
                }

                // @formatter:off
                LogUtil.i(mObjectTag, "writeValue value: $value," +
                        " propertyValue: $propertyValue" +
                        " prop[$mPropertyName/$mPropertyId]")
                // @formatter:on
            }
        }.onFailure {
            it.defaultLog(mObjectTag, "writeValue value:$value prop[$mPropertyName/$mPropertyId]")
        }

        if (mDebug) {
            LogUtil.i(mObjectTag, "writeValue end")
        }
    }

    init {
        // 检查 mCarVehiclePropertyType 是否正确
        if (!mCarVehiclePropertyType.matchPropertyId(mPropertyId)) {
            // @formatter:off
            LogUtil.w(mObjectTag, "prop[$mPropertyName/$mPropertyId," +
                    " invalid mCarVehiclePropertyType:$mCarVehiclePropertyType]")
            // @formatter:on
        }

        checkUpdateRateHz(mUpdateRateHz)
    }

}
