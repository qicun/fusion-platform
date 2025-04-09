package com.raite.crcc.common.util

import android.view.View
import android.widget.TextView
import com.raite.crcc.common.data.type.SwitchEnable

const val ALPHA_ENABLE = 1f
const val ALPHA_DISABLE = 0.5f
const val ALPHA_HIDE = 0f

/**
 * 仅有差异时变更
 */
fun View.updateVisibilityIfChanged(visible: Boolean, useGone: Boolean = true) {
    if (visible) {
        if (this.visibility != View.VISIBLE) {
            this.visibility = View.VISIBLE
        }
    } else {
        val targetVisibility = if (useGone) {
            View.GONE
        } else {
            View.INVISIBLE
        }
        if (this.visibility != targetVisibility) {
            this.visibility = targetVisibility
        }
    }
}


/**
 * 仅有差异时变更
 */
fun View.updateEnableIfChanged(enable: Boolean) {
    if (this.isEnabled != enable) {
        this.isEnabled = enable
    }
}

/**
 * 设置透明度，仅有差异时变更
 */
fun View.updateAlphaIfChanged(alpha: Float) {
    if (this.alpha != alpha) {
        this.alpha = alpha
    }
}

/**
 * 设置透明度，仅有差异时变更
 */
fun View.updateAlphaIfChanged(enable: SwitchEnable) {
    val alpha = when (enable) {
        SwitchEnable.Disable -> ALPHA_DISABLE
        SwitchEnable.Enable -> ALPHA_ENABLE
        else -> ALPHA_ENABLE
    }
    updateAlphaIfChanged(alpha)
}

/**
 * 设置透明度和使能性，仅有差异时变更
 */
fun View.updateAlphaAndEnableIfChanged(enable: SwitchEnable) {
    val alpha = when (enable) {
        SwitchEnable.Disable -> ALPHA_DISABLE
        SwitchEnable.Enable -> ALPHA_ENABLE
        else -> ALPHA_ENABLE
    }
    updateAlphaIfChanged(alpha)
    updateEnableIfChanged(enable == SwitchEnable.Enable)
}

/**
 * 设置透明度，仅有差异时变更
 */
fun View.updateAlphaIfChanged(enable: Boolean) {
    val alpha = when (enable) {
        true -> ALPHA_ENABLE
        else -> ALPHA_DISABLE
    }
    updateAlphaIfChanged(alpha)
}

/**
 * 仅有差异时变更
 */
fun TextView.updateTextIfChanged(value: String) {
    if (this.text != value) {
        this.text = value
    }
}

/**
 * 是否显示
 */
fun View.isVisible(): Boolean {
    return when (this.visibility) {
        View.VISIBLE -> true
        else -> false
    }
}
