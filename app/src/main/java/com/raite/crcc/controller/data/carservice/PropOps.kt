package com.raite.crcc.systemui.data.carservice

import com.raite.crcc.systemui.data.type.SwitchEnable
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
    private val mInitValue: T,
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
    private val mRemoteReader: () -> T?,
    /**
     * 向远端写入数据
     */
    private val mRemoteWriter: (T) -> Unit,
) {

    private val mObjectTag by lazy {
        "$mDebugName ${javaClass.simpleName}@${System.identityHashCode(this)}"
    }

    private val mWrite = MutableStateFlow(mInitValue)
    val read = mWrite.asStateFlow()

    /**
     * 信号可用状态
     */
    private val mSignEnable = MutableStateFlow<SwitchEnable>(SwitchEnable.Unknown)
    val signEnable = mSignEnable.asStateFlow()

    /**
     * 远端的最新状态（只读）
     */
    private val mRemoteReadOnly = MutableStateFlow(mInitValue)
    val remoteReadOnly = mRemoteReadOnly.asStateFlow()

    private fun onFrozenTimeout() {
        // 冻结结束(到达超时时间)，主动从远端读取一次新值
        LogUtil.i(mObjectTag, "onFrozenTimeout try requestUpdateValueFromRemoteInternal")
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
     *      默认 false，即如果当前在冻结时间窗口期内，则不更新数据
     * @return 更新成功返回 true, 否则返回 false
     */
    private fun updateValue(newValue: T, forceUpdate: Boolean = false): Boolean {
        if (!forceUpdate && isFrozen()) {
            // 冻结中，不更新数据
            return false
        }

        mWrite.value = newValue
        return true
    }

    /**
     * 强制更新数据，并从此刻开始冻结至 SystemClock.uptimeMillis() + mFrozenTimeout
     */
    private fun forceUpdateAndSetFrozen(newValue: T) {
        updateValue(newValue, true)
        setFrozen()
    }

    /**
     * 强制更新本地数据，忽略冻结状态，不更新远端数据
     */
    fun forceUpdate(newValue: T) {
        updateValue(newValue, true)
    }

    /**
     * 将远端的真实数据（主动读取或者被动通知更新）记录到本地，read only。
     * 主要用途：业务用此值判定操作是否成功（远端值是否更新成功）
     */
    private fun deliverRemoteReadOnly(newValue: T?) {
        if (newValue != null) {
            mRemoteReadOnly.value = newValue
        }
    }

    /**
     * 更新本地数据，并从此刻开始冻结至 SystemClock.uptimeMillis() + mFrozenTimeout
     */
    fun forceUpdateLocalAndSetFrozen(newValue: T) {
        forceUpdateAndSetFrozen(newValue)
    }

    /**
     * 主动设置冻结或取消冻结，默认 frozen true，从此刻开始冻结至
     * SystemClock.uptimeMillis() + mFrozenTimeout
     */
    fun setFrozen(frozen: Boolean = true) {
        mFrozen.setFrozen(frozen)
    }

    /**
     * 向远端写入最新值
     */
    private fun writeToRemote(newValue: T) {
        kotlin.runCatching {
            // 向远端写入最新值
            LogUtil.i(mObjectTag, "only writeToRemote $newValue")
            mRemoteWriter(newValue)
        }.onFailure { it.defaultLog(mObjectTag) }
    }

    /**
     * 向远端写入目标值
     */
    private fun writeToRemote() {
        kotlin.runCatching {
            // 向远端写入最新值
            val currentValue = read.value
            LogUtil.i(mObjectTag, "writeToRemote $currentValue")
            mRemoteWriter(currentValue)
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
    fun updateLocalAndRemoteWithDefault(newValue: T) {
        kotlin.runCatching {
            forceUpdateAndSetFrozen(newValue)
            writeToRemote()
        }.onFailure { it.defaultLog(mObjectTag) }
    }

    /**
     * 更新本地，流程依次为：
     * ```
     * 1、更新本地数据
     * 2、设置冻结状态
     * 3、冻结结束后读取远端数据更新到本地
     * ```
     */
    fun updateLocalWithDefault(newValue: T) {
        kotlin.runCatching {
            forceUpdateAndSetFrozen(newValue)
        }.onFailure { it.defaultLog(mObjectTag) }
    }

    /**
     * 只发送到远端 不更新本地数据
     * ```
     * 更新远端数据
     * ```
     */
    fun updateRemoteWithDefault(newValue: T) {
        kotlin.runCatching {
            writeToRemote(newValue)
        }.onFailure { it.defaultLog(mObjectTag) }
    }

    /**
     * 设置冻结
     * 只发送到远端 不更新本地数据
     * ```
     * 更新远端数据
     * ```
     */
    fun updateRemoteWithDefaultAndSetFrozen(newValue: T) {
        kotlin.runCatching {
            setFrozen()
            writeToRemote(newValue)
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
            val newValue = mRemoteReader()
            deliverRemoteReadOnly(newValue)
            deliverRemoteValueToLocalInternal(newValue)
        }.onFailure { it.defaultLog(mObjectTag) }
    }

    /**
     * 已经在其它地方获取到最新的远端数据，手动更新到本地。如果 newValue 为 null 或者当前处于冻结期，则忽略
     */
    fun deliverRemoteValueToLocal(newValue: T?) {
        deliverRemoteReadOnly(newValue)
        deliverRemoteValueToLocalInternal(newValue)
    }

    /**
     * 已经在其它地方获取到最新的远端数据，手动更新到本地。如果 newValue 为 null 或者当前处于冻结期，则忽略
     */
    private fun deliverRemoteValueToLocalInternal(newValue: T?) {
        kotlin.runCatching {
            val oldValue = read.value
            val isFrozen = isFrozen()
            LogUtil.i(mObjectTag, "deliver $oldValue -> $newValue, isFrozen: $isFrozen")
            newValue?.run {
                val result = updateValue(newValue)
                LogUtil.i(mObjectTag, "deliver update result:$result")
            }
        }.onFailure { it.defaultLog(mObjectTag) }
    }

    /**
     * 更新信号可用状态
     */
    fun updateSignEnable(signEnable: SwitchEnable) {
        mSignEnable.value = signEnable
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
