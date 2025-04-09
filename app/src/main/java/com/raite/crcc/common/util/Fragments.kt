package com.raite.crcc.common.util

import androidx.annotation.MainThread
import androidx.fragment.app.FragmentManager
import androidx.fragment.app.FragmentTransaction

/**
 * 使用默认参数提交 fragment transaction
 *
 * 1、setReorderingAllowed(true)
 * 2、commitNowAllowingStateLoss()
 */
@MainThread
fun FragmentManager.commitWithDefault(
    body: FragmentTransaction.() -> Unit
) {
    val transaction = beginTransaction()
    transaction.body()
    transaction.setReorderingAllowed(true)
    transaction.commitNowAllowingStateLoss()
}
