package com.raite.crcc.systemui.ui.main

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.raite.crcc.common.util.LogUtil
import com.raite.crcc.systemui.data.cluster.ClusterManagerService
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class MainViewModel : ViewModel() {

    private val mObjectTag by lazy {
        "${javaClass.simpleName}@${System.identityHashCode(this)}"
    }

    private val mABSState = MutableStateFlow(ClusterManagerService.mABSCarProp.propOps.read.value)
    val absState = mABSState.asStateFlow()

    init {
        viewModelScope.launch {
            launch {
                ClusterManagerService.mABSCarProp.propOps.read.collectLatest {
                    LogUtil.d(mObjectTag, "mABSCarProp:$it")
                    mABSState.value = it
                }
            }
        }
    }

}