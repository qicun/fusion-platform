package com.raite.crcc.systemui.ui.main

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.raite.crcc.systemui.data.systemui.systemuiManagerService
import com.raite.crcc.systemui.data.type.SwitchState
import com.raite.crcc.systemui.util.LogUtil
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class MainViewModel : ViewModel() {

    private val mObjectTag by lazy {
        "${javaClass.simpleName}@${System.identityHashCode(this)}"
    }

    private val mLowBeamState = MutableStateFlow<SwitchState>(SwitchState.Unknown)
    val lowBeamState = mLowBeamState.asStateFlow()

    init {
        mLowBeamState.value = systemuiManagerService.lowBeamCarProp.propOps.read.value

        viewModelScope.launch {
            launch {
                systemuiManagerService.lowBeamCarProp.propOps.read.collectLatest {
                    LogUtil.d(mObjectTag, "lowBeamCarProp:$it")
                    mLowBeamState.value = it
                }
            }
        }
    }

}