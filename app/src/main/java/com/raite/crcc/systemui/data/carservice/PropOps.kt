package com.raite.crcc.systemui.data.carservice

import com.raite.crcc.systemui.Constants
import com.raite.crcc.systemui.util.LogUtil
import com.raite.crcc.systemui.util.defaultLog
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

/**
 * 与一个 prop 相关的一组信息定义与相关业务操作，包括读、写、变化通知、更新冻结（冻结结束后回读）。
 * 关于冻结(frozen)：在一段时间内，禁止值变化（忽略外部写入），冻结时间结束后，主动触发一次获取最新数据。
 * 多个 PropOps 可共用同一个 Frozen。
 *
 * @see [updateLocalAndRemoteWithDefault]
 * @see [requestUpdateValueFromRemote]
 * @see [deliverRemoteValueToLocal]
 * @see [updateSignEnable]
 * @see [PropFrozen]
 */
class PropOps<T>(
    /**
     * debug 调试信息，一般定义为 prop 变量名
     */
    private val mDebugName: String,
    private val mScope: CoroutineScope,
    /**
     * prop 初始值
     */
    private val mInitValue: PropertyValue<T>?,
    /**
     * 更新冻结操作，多个 PropOps 可共用同一个 Frozen
     */
    private val mFrozen: PropFrozen = PropFrozen(
        mDebugName = mDebugName,
        mScope = mScope,
    ),
    /**
     * 从远端读取数据，如果返回 null，则忽略值
     */
    private val mRemoteReader: () -> PropertyValue<T>?,
    /**
     * 向远端写入数据
     */
    private val mRemoteWriter: (T) -> Unit,
    /**
     * mWrite 值更新时使用的锁
     */
    private val mWriteValueUpdateLock: Any = Any(),
) {

    private val mDebug
        get() = Constants.DEBUG_DATA
    private val mObjectTag by lazy {
        "$mDebugName ${javaClass.simpleName}@${System.identityHashCode(this)}"
    }

    private val mWrite = MutableStateFlow(PropertyValueGroup<T>().appendNewValue(mInitValue))
    val read = mWrite.asStateFlow()

    private fun onFrozenTimeout() {
        // 冻结结束(到达超时时间)，主动从远端读取一次新值
        if (mDebug) {
            LogUtil.i(mObjectTag, "onFrozenTimeout requestUpdateValueFromRemoteInternal")
        }
        requestUpdateValueFromRemoteInternal()
    }

    /**
     * 当前是否正在冻结中。冻结中，不能更新数据。
     */
    fun isFrozen(): Boolean {
        return mFrozen.isFrozen()
    }

    /**
     * 更新值
     * @param newValue 期望更新的新值
     * @param forceUpdate 是否强制更新，强制更新将不校验冻结状态。
     * @param updateRemoteReadOnly 是否将 newValue 的值更新到 remoteReadOnlyValue。
     *      remoteReadOnlyValue 的更新不受 forceUpdate 标记或冻结状态的影响。
     * @return 更新成功返回 true, 否则返回 false
     */
    private fun updateValueInternalWithLock(
        newValue: PropertyValue<T>,
        forceUpdate: Boolean,
        updateRemoteReadOnly: Boolean,
    ): Boolean {
        var changed = false

        synchronized(mWriteValueUpdateLock) {
            var resultValue = mWrite.value

            if (forceUpdate || !isFrozen()) {
                // 强制更新时可更新数据
                // 非冻结状态可更新数据
                resultValue = resultValue.appendNewValue(newValue)
                changed = true
            }

            if (updateRemoteReadOnly) {
                // 不需要检查冻结状态，总是可以更新 remote read only 值
                resultValue = resultValue.appendRemoteReadOnlyValue(newValue)
                changed = true
            }

            if (changed) {
                mWrite.value = resultValue
            }
        }

        return changed
    }

    /**
     * 主动设置冻结或取消冻结，默认 frozen true，从此刻开始冻结至
     * SystemClock.uptimeMillis() + mFrozenTimeout
     */
    fun setFrozen(frozen: Boolean = true) {
        mFrozen.setFrozen(frozen)
    }

    /**
     * 向远端写入目标值
     */
    fun writeToRemote(value: T?, callFrom: String? = null) {
        kotlin.runCatching {
            LogUtil.i(mObjectTag, "writeToRemote value:$value, callFrom:$callFrom")
            if (value != null) {
                mRemoteWriter(value)
            }
        }.onFailure { it.defaultLog(mObjectTag) }
    }

    /**
     * 更新本地及发送到远端，流程依次为：
     * ```
     * 1、更新本地数据
     * 2、设置冻结状态
     * 3、更新远端数据
     * 4、冻结结束后读取远端数据更新到本地
     * ```
     */
    fun updateLocalAndRemoteWithDefault(newValue: PropertyValue<T>) {
        kotlin.runCatching {
            updateValueInternalWithLock(
                newValue = newValue,
                forceUpdate = true,
                updateRemoteReadOnly = false,
            )
            setFrozen()

            writeToRemote(
                value = read.value.value?.value,
                callFrom = "updateLocalAndRemoteWithDefault",
            )
        }.onFailure { it.defaultLog(mObjectTag) }
    }

    /**
     * 从远端更新值到本地
     */
    fun requestUpdateValueFromRemote() {
        requestUpdateValueFromRemoteInternal()
    }

    /**
     * 从远端更新值到本地
     */
    private fun requestUpdateValueFromRemoteInternal() {
        kotlin.runCatching {
            val newValue = mRemoteReader() ?: return

            updateValueInternalWithLock(
                newValue = newValue,
                forceUpdate = false,
                updateRemoteReadOnly = true,
            )
        }.onFailure { it.defaultLog(mObjectTag) }
    }

    /**
     * 更新远端值到本地
     */
    fun deliverRemoteValueToLocal(newValue: PropertyValue<T>) {
        updateValueInternalWithLock(
            newValue = newValue,
            forceUpdate = false,
            updateRemoteReadOnly = true,
        )
    }

    /**
     * 更新值
     * @param newValue 期望更新的新值
     * @param forceUpdate 是否强制更新，强制更新将不校验冻结状态。
     *      默认 false，即如果当前在冻结时间窗口期内，则不更新数据
     * @param updateRemoteReadOnly 是否将 newValue 的值更新到 remoteReadOnlyValue。
     *      默认为 false，即不更新 remoteReadOnlyValue 的值为 newValue。
     *      remoteReadOnlyValue 的更新不受 forceUpdate 标记或冻结状态的影响。
     */
    fun updateValue(
        newValue: PropertyValue<T>,
        forceUpdate: Boolean = false,
        updateRemoteReadOnly: Boolean = false,
    ) {
        updateValueInternalWithLock(
            newValue = newValue,
            forceUpdate = forceUpdate,
            updateRemoteReadOnly = updateRemoteReadOnly,
        )
    }

    init {
        mScope.launch {
            launch {
                mFrozen.onFrozenTimeoutFlow.collectLatest {
                    onFrozenTimeout()
                }
            }
        }
    }

}
