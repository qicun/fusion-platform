package com.raite.crcc.systemui.common

import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelStoreOwner

open class BaseView : ViewModelStore(), ViewModelStoreOwner {
    override val viewModelStore: ViewModelStore
        get() = this
}