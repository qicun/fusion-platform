package com.raite.crcc.systemui.utils

import android.annotation.MainThread
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.Observer
import java.util.concurrent.atomic.AtomicBoolean

class SingleLiveData<T> : MutableLiveData<T>() {

    private val pending = AtomicBoolean(false)
    @MainThread
    fun observes(observer: Observer<in T>) {
        super.observeForever { t ->
            if (pending.compareAndSet(true, false)) {
                observer.onChanged(t)
            }
        }
    }

    override fun setValue(value: T) {
        pending.set(true)
        super.setValue(value)
    }

    /**
     * Call this method to trigger the event.
     */
    fun call() {
        super.setValue(null)
    }
}