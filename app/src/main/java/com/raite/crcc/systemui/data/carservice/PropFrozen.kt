package com.raite.crcc.systemui.data.carservice

import android.os.SystemClock
import com.raite.crcc.systemui.util.LogUtil
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.launch
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

/**
 * 处理 prop ops 操作冻结
 * @see [PropOps]
 */
class PropFrozen(
    /**
     * debug 调试信息，一般定义为变量名
     */
    private val mDebugName: String,
    private val mScope: CoroutineScope,
    /**
     * 冻结超时时间，默认 2s
     */
    private val mFrozenTimeout: Duration = 2.seconds,
) {

    private val mObjectTag by lazy {
        "$mDebugName ${javaClass.simpleName}@${System.identityHashCode(this)}"
    }

    /**
     * 冻结至目标时间，时间为当前累计开机时间 [SystemClock.uptimeMillis()]
     */
    private val mFrozenFlow = MutableStateFlow(0L)

    @OptIn(FlowPreview::class)
    private val mFrozenDebounceFlow = mFrozenFlow.debounce(mFrozenTimeout)

    /**
     * 冻结结束时触发
     */
    private val mOnFrozenTimeoutFlow = MutableSharedFlow<PropFrozen>()
    val onFrozenTimeoutFlow = mOnFrozenTimeoutFlow.asSharedFlow()

    /**
     * 当前是否正在冻结中。冻结中，不能更新数据。
     */
    fun isFrozen(): Boolean {
        val frozenUptimeMillis = mFrozenFlow.value
        return frozenUptimeMillis > 0 && frozenUptimeMillis > SystemClock.uptimeMillis()
    }

    private suspend fun onFrozenTimeout() {
        mOnFrozenTimeoutFlow.emit(this)
    }

    /**
     * 主动设置冻结或取消冻结，默认 frozen true，从此刻开始冻结至
     * SystemClock.uptimeMillis() + mFrozenTimeout
     */
    fun setFrozen(frozen: Boolean = true) {
        if (frozen) {
            mFrozenFlow.value = SystemClock.uptimeMillis() + mFrozenTimeout.inWholeMilliseconds
        } else {
            mFrozenFlow.value = 0L
        }
    }

    init {
        mScope.launch {
            launch {
                mFrozenDebounceFlow.collectLatest {
                    if (isFrozen()) {
                        val uptimeMillis = SystemClock.uptimeMillis()
                        // @formatter:off
                        LogUtil.w(mObjectTag, "unexpected mFrozenDebounceFlow.collectLatest" +
                                " is frozen true, value:$it, mFrozenTimeout:$mFrozenTimeout," +
                                " SystemClock.uptimeMillis:$uptimeMillis")
                        // @formatter:on
                    }

                    if (it > 0) {
                        onFrozenTimeout()
                    }
                }
            }
        }
    }

}
