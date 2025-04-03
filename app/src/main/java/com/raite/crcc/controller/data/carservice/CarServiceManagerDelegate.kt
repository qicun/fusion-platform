package com.raite.crcc.systemui.data.carservice

import android.car.Car
import android.os.Handler
import android.os.Looper
import com.raite.crcc.systemui.Constants
import com.raite.crcc.systemui.util.LogUtil
import com.raite.crcc.systemui.util.appContext
import com.raite.crcc.systemui.util.customScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

/**
 * 连接 android car service
 */
object CarServiceManagerDelegate {

    private val mDebug
        get() = Constants.DEBUG_DATA
    private const val TAG = "CarServiceManagerDelegate"

    private val mCustomScope = customScope(coroutineName = TAG)

    private val mRemoteCarService = MutableStateFlow<Car?>(null)
    val remoteCarService = mRemoteCarService.asStateFlow()

    private suspend fun autoConnectCarService() {
        if (mDebug) {
            LogUtil.d(TAG, "autoConnectCarService start")
        }

        mRemoteCarService.collectLatest {
            LogUtil.i(TAG, "autoConnectCarService mRemoteCarService.collectLatest $it")

            // 远程未连接成功时，不断重连，直到至少成功一次
            var retry = it == null
            while (retry) {
                initRemoteCarService()
                delay(500L)
                retry = mRemoteCarService.value == null
            }
        }

        if (mDebug) {
            LogUtil.d(TAG, "autoConnectCarService end")
        }
    }

    private val mCarConnectListener = Car.CarServiceLifecycleListener { car, connect ->
        LogUtil.i(TAG, "mCarConnectListener connect$connect")
        if (connect) {
            mRemoteCarService.value = car
        } else {
            mRemoteCarService.value = null
        }
    }

    private suspend fun initRemoteCarService() {
        val context = appContext()
        val car = Car.createCar(
            context,
            Handler(Looper.getMainLooper()),
            2000L,
            mCarConnectListener,
        )
        if (car.isConnected) {
            mRemoteCarService.value = car
            return
        }
        delay(4000)
        if (car.isConnected) {
            mRemoteCarService.value = car
        }
    }

    init {
        LogUtil.i(TAG, "init")
        mCustomScope.launch {
            if (mDebug) {
                LogUtil.d(TAG, "init launch start")
            }

            launch {
                autoConnectCarService()
            }

            if (mDebug) {
                LogUtil.d(TAG, "init launch end")
            }
        }
    }

}
