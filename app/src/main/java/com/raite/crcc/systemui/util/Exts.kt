package com.raite.crcc.systemui.util

import android.content.Context
import android.os.SystemClock
import android.view.View
import io.github.idonans.appcontext.AppContext
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineName
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.asCoroutineDispatcher
import kotlinx.coroutines.plus
import java.util.concurrent.ExecutorService
import kotlin.contracts.ExperimentalContracts
import kotlin.contracts.InvocationKind
import kotlin.contracts.contract
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds

fun customScope(
    executor: ExecutorService,
    coroutineName: String,
): CoroutineScope = customScope(executor.asCoroutineDispatcher(), coroutineName)

fun customScope(
    dispatcher: CoroutineDispatcher = Dispatchers.Default,
    coroutineName: String,
): CoroutineScope = CoroutineScope(SupervisorJob() + dispatcher) + CoroutineName(coroutineName)

fun appContext(): Context {
    return AppContext.getContext().applicationContext
}

fun setContextInEditMode(view: View) {
    AppContext.setContextInEditMode(view)
}

fun Throwable.defaultLog(tag: String, message: String = "unexpected") {
    this.printStackTrace()
    LogUtil.e(tag, message, this)
}

/**
 * 计算 block 的耗时时间
 */
@OptIn(ExperimentalContracts::class)
inline fun measureTimeCompat(block: () -> Unit): Duration {
    contract {
        callsInPlace(block, InvocationKind.EXACTLY_ONCE)
    }

    val mark = SystemClock.uptimeMillis()
    block()
    return (SystemClock.uptimeMillis() - mark).milliseconds
}
