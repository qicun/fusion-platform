package com.raite.crcc.systemui.common

import android.content.res.Configuration

interface IConfigChangedListener {
    fun onConfigurationChanged(configuration: Configuration)
}