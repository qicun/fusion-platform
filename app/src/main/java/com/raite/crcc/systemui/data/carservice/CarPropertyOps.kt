package com.raite.crcc.systemui.data.carservice

import android.car.hardware.CarPropertyValue
import android.car.hardware.property.CarPropertyManager.CarPropertyEventCallback
import android.os.SystemClock
import com.raite.crcc.systemui.Constants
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
    private val mReadValueParser: (PropValueType?.() -> T?)?,
    /**
     * 数据转换，内部定义的类型转换为写入 car property 的数据类型。参考 vhal 定义，读写转换可能不对等
     */
    private val mWriteValueParser: (T.() -> PropValueType?)?,
    /**
     * 转换后的 car property 最新数据（来自被动更新通知）
     */
    private val mOnValueUpdate: PropertyValue<T>.() -> Unit,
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
        val resultValue = parsePropertyValue("onChangeEvent", propertyValue)
        resultValue?.run {
            kotlin.runCatching {
                mOnValueUpdate.invoke(this)
            }.onFailure {
                it.defaultLog(
                    mObjectTag, "onChangeEvent prop[$mPropertyName/$mPropertyId]"
                )
            }
        }
    }

    override fun onErrorEvent(propId: Int, areaId: Int) {
        if (propId != mPropertyId) {
            // @formatter:off
            LogUtil.e(mObjectTag, "onErrorEvent" +
                    " unexpected propertyId ${propId}," +
                    " want prop[$mPropertyName/$mPropertyId]")
            // @formatter:on
            return
        }

        // 检查 areaId 是否正确
        // 同一个 property 会上报不同 area id 的数据更新通知，此处仅需要过滤匹配的 area id 数据
        if (!mCarVehicleArea.matchAreaId(areaId)) {
            // @formatter:off
            LogUtil.i(mObjectTag, "onErrorEvent" +
                    " ignore areaId ${areaId}," +
                    " want area[$mPropertyName/$mCarVehicleArea" +
                    ", ${mCarVehicleArea.toCarPropertyAreaId()}]")
            // @formatter:on
            return
        }

        kotlin.runCatching {
            val status = PropertyValueStatus.fromErrorEvent()
            val timestamp = SystemClock.elapsedRealtimeNanos()
            val value: T? = null
            val resultValue: PropertyValue<T> = PropertyValue(
                status = status,
                value = value,
                timestamp = timestamp,
            )
            mOnValueUpdate.invoke(resultValue)
        }.onFailure { it.defaultLog(mObjectTag, "onErrorEvent prop[$mPropertyName/$mPropertyId]") }
    }

    private fun parsePropertyValue(
        logMethodName: String, propertyValue: CarPropertyValue<*>?
    ): PropertyValue<T>? {
        if (mReadValueParser == null) {
            // @formatter:off
            LogUtil.i(mObjectTag, "$logMethodName parsePropertyValue" +
                    " mReadValueParser is null, may not support read" +
                    " prop[$mPropertyName/$mPropertyId]")
            // @formatter:on
            return null
        }

        if (propertyValue == null) {
            // @formatter:off
            LogUtil.w(mObjectTag, "$logMethodName parsePropertyValue" +
                    " propertyValue is null" +
                    " prop[$mPropertyName/$mPropertyId]")
            // @formatter:on
            return null
        }

        if (propertyValue.propertyId != mPropertyId) {
            // @formatter:off
            LogUtil.e(mObjectTag, "$logMethodName parsePropertyValue" +
                    " unexpected propertyId ${propertyValue.propertyId}," +
                    " want prop[$mPropertyName/$mPropertyId]")
            // @formatter:on
            return null
        }

        // 检查 areaId 是否正确
        // 同一个 property 会上报不同 area id 的数据更新通知，此处仅需要过滤匹配的 area id 数据
        if (!mCarVehicleArea.matchAreaId(propertyValue.areaId)) {
            // @formatter:off
            LogUtil.i(mObjectTag, "$logMethodName parsePropertyValue" +
                    " ignore areaId ${propertyValue.areaId}," +
                    " want area[$mPropertyName/$mCarVehicleArea" +
                    ", ${mCarVehicleArea.toCarPropertyAreaId()}]")
            // @formatter:on
            return null
        }

        kotlin.runCatching {
            val status = PropertyValueStatus.from(propertyValue)
            val timestamp = propertyValue.timestamp
            val value: T? = if (status.isAvailable().not()) {
                // 信号不可用
                // @formatter:off
                LogUtil.w(mObjectTag, "$logMethodName parsePropertyValue" +
                        " propertyValue status is not available" +
                        " prop[$mPropertyName/$mPropertyId] status:$status" +
                        ", timestamp:$timestamp")
                // @formatter:on
                // 信号不可用时，不解析 value 值，固定 null
                null
            } else {
                if (mPropValueTypeClazz.isInstance(propertyValue.value).not()) {
                    // @formatter:off
                    throw IllegalStateException("$logMethodName parsePropertyValue" +
                            " unexpected propertyValue type" +
                            " ${propertyValue.value}" +
                            " want type:$mPropValueTypeClazz" +
                            ", timestamp:$timestamp")
                    // @formatter:on
                }
                val parserValue = mReadValueParser.invoke(
                    mPropValueTypeClazz.cast(propertyValue.value)
                )
                requireNotNull(parserValue) {
                    """
                       $logMethodName parsePropertyValue unexpected parserValue is null
                       , ${propertyValue.value}, timestamp:$timestamp, status:$status"
                    """
                }
                parserValue
            }
            return PropertyValue(
                status = status,
                value = value,
                timestamp = timestamp,
            )
        }.onFailure {
            // @formatter:off
            it.defaultLog(mObjectTag, "$logMethodName parsePropertyValue" +
                    " prop[$mPropertyName/$mPropertyId]")
            // @formatter:on
        }
        return null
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

    fun readValue(): PropertyValue<T>? {
        var resultValue: PropertyValue<T>? = null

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
                resultValue = parsePropertyValue("readValue", propertyValue)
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

        if (mWriteValueParser == null) {
            // @formatter:off
            LogUtil.i(mObjectTag, "writeValue" +
                    " mWriteValueParser is null, may not support write" +
                    " prop[$mPropertyName/$mPropertyId]")
            // @formatter:on
            return
        }

        kotlin.runCatching {
            getCarPropertyManager()?.run {
                val propertyValue = mWriteValueParser.invoke(value)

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
