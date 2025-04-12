/*
 * Copyright (c) <2025>, <zlingsmart technology Corporation>.
 * All rights reserved.
 * The use, copying, distribution, transmission and modification of this file
 * are allowed only with the written authorization of Zlingsmart Technology.
 */

package com.raite.crcc.systemui.utils

import android.animation.Animator
import android.animation.ArgbEvaluator
import android.animation.ObjectAnimator
import android.animation.ValueAnimator
import android.annotation.SuppressLint
import android.content.Context
import android.graphics.drawable.AnimationDrawable
import android.view.View
import android.widget.ImageView
import androidx.core.content.ContextCompat
import com.raite.crcc.systemui.App
import com.raite.crcc.systemui.R

object Anim {

    private var animator: ValueAnimator? = null
    private var btAnimator: ValueAnimator? = null
    private var wifiAnimator: ValueAnimator? = null
    private var mObjAnim: ObjectAnimator? = null
    private val mLock = Any()

    /**
     * 最大执行时长（防止动画不终止）
     */
    const val ANIM_TIME_OUT = 60000L
    private var repeatCount = 0
    private const val CAR_LINK_ANIM_DURATION = 1000L

    fun startHotSpotAnim(view: ImageView) {
        if (animator != null && (animator!!.isStarted || animator!!.isRunning)) {
            return
        }
        animator = ValueAnimator.ofInt(
            App.mContext.resources.getColor(R.color.no_skin_txt_white),
            App.mContext.resources.getColor(R.color.color_ff187bed)
        )
        animator?.duration = 800
        animator?.setEvaluator(ArgbEvaluator())
        animator?.repeatCount = ValueAnimator.INFINITE
        animator?.repeatMode = ValueAnimator.REVERSE
        animator?.addUpdateListener {
            val value = it.animatedValue as Int
            view.setColorFilter(value)
        }
        animator?.start()
    }

    fun stopHotSpotAnim(view: ImageView, hotSpotEnabled: Boolean) {
        animator?.apply {
            view.colorFilter = null
            cancel()
        }
        animator = null
    }


    /**
     * 快捷设置面板-蓝牙图标动画
     */
    fun startBtAnim(view: ImageView) {
        if (btAnimator != null && (btAnimator!!.isStarted || btAnimator!!.isRunning)) {
            return
        }
        btAnimator = ValueAnimator.ofInt(
            App.mContext.resources.getColor(R.color.no_skin_txt_white),
            App.mContext.resources.getColor(R.color.color_ff187bed)
        )
        btAnimator?.duration = 800
        btAnimator?.setEvaluator(ArgbEvaluator())
        btAnimator?.repeatCount = ValueAnimator.INFINITE
        btAnimator?.repeatMode = ValueAnimator.REVERSE
        btAnimator?.addUpdateListener {
            val value = it.animatedValue as Int
            view.setColorFilter(value)
        }
        btAnimator?.start()
    }

    /**
     * 快捷设置面板-蓝牙图标动画
     */
    fun stopBtAnim(view: ImageView) {
        btAnimator?.apply {
            view.colorFilter = null
            cancel()
        }
        btAnimator = null
    }

    /**
     * 快捷设置面板-wifi图标动画
     */
    fun startWifiAnim(view: ImageView) {
        if (wifiAnimator != null && (wifiAnimator!!.isStarted || wifiAnimator!!.isRunning)) {
            return
        }
        wifiAnimator = ValueAnimator.ofInt(
            App.mContext.resources.getColor(R.color.no_skin_txt_white),
            App.mContext.resources.getColor(R.color.color_ff187bed)
        )
        wifiAnimator?.duration = 800
        wifiAnimator?.setEvaluator(ArgbEvaluator())
        wifiAnimator?.repeatCount = ValueAnimator.INFINITE
        wifiAnimator?.repeatMode = ValueAnimator.REVERSE
        wifiAnimator?.addUpdateListener {
            val value = it.animatedValue as Int
            view.setColorFilter(value)
        }
        wifiAnimator?.start()
    }

    /**
     * 快捷设置面板-wifi图标动画
     */
    fun stopWifiAnim(view: ImageView) {
        wifiAnimator?.apply {
            view.colorFilter = null
            cancel()
        }
        wifiAnimator = null
    }

    fun showAnimWifi(context: Context, iv: ImageView) {
        val drawable = AnimationDrawable()
        drawable.addFrame(ContextCompat.getDrawable(context, R.drawable.sb_wifi1)!!, 50)
        drawable.addFrame(ContextCompat.getDrawable(context, R.drawable.sb_wifi2)!!, 50)
        drawable.addFrame(ContextCompat.getDrawable(context, R.drawable.sb_wifi3)!!, 50)
        drawable.addFrame(ContextCompat.getDrawable(context, R.drawable.sb_wifi4)!!, 50)
        drawable.isOneShot = false
        if (drawable.isRunning) {
            drawable.stop()
        } else {
            drawable.start()
        }
    }

    @SuppressLint("Recycle")
    fun startCarLinkIconAnim(view: View) {
        synchronized(mLock) {
            if (mObjAnim == null) {
                mObjAnim = ObjectAnimator.ofFloat(view, "alpha", 0.5F, 0.1F, 0.5F)
                mObjAnim?.duration = CAR_LINK_ANIM_DURATION
                mObjAnim?.repeatMode = ValueAnimator.REVERSE
                mObjAnim?.repeatCount = ValueAnimator.INFINITE
                mObjAnim?.addListener(object : Animator.AnimatorListener {
                    override fun onAnimationStart(animation: Animator) = Unit

                    override fun onAnimationEnd(animation: Animator) {
                        view.alpha = 1F
                    }

                    override fun onAnimationCancel(animation: Animator) = Unit

                    override fun onAnimationRepeat(animation: Animator) = Unit
                })
                mObjAnim?.start()
            }
        }

    }

    fun stopCarLinkIconAnim() {
        synchronized(mLock) {
            mObjAnim?.cancel()
            mObjAnim = null
        }
    }
}
