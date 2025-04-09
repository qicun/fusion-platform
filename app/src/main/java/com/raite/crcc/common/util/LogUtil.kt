package com.raite.crcc.common.util

import android.util.Log
import com.raite.crcc.common.Constants

internal object LogUtil {

    private const val GROUP_TAG = Constants.LOG_GROUP_TAG
    private const val USE_GROUP_TAG = true

    fun v(tag: CharSequence, msg: CharSequence?, tr: Throwable? = null) =
        logPrint(tag, Log.VERBOSE, msg, tr)

    fun d(tag: CharSequence, msg: CharSequence?, tr: Throwable? = null) =
        logPrint(tag, Log.DEBUG, msg, tr)

    fun i(tag: CharSequence, msg: CharSequence?, tr: Throwable? = null) =
        logPrint(tag, Log.INFO, msg, tr)

    fun w(tag: CharSequence, msg: CharSequence?, tr: Throwable? = null) =
        logPrint(tag, Log.WARN, msg, tr)

    fun e(tag: CharSequence, msg: CharSequence?, tr: Throwable? = null) =
        logPrint(tag, Log.ERROR, msg, tr)

    private fun isLoggable(tag: String, level: Int) = Log.isLoggable(tag, level)

    private fun logPrint(
        tag: CharSequence,
        level: Int,
        msg: CharSequence?,
        tr: Throwable? = null,
    ) {
        val finalTag = if (USE_GROUP_TAG) GROUP_TAG else tag.toString()
        if (isLoggable(finalTag, level)) {
            val finalMessage = StringBuilder().apply {
                if (USE_GROUP_TAG) {
                    append(tag)
                    append(" ")
                }
                append(msg)
                if (tr != null) {
                    append("\n")
                    append(Log.getStackTraceString(tr))
                }
            }
            Log.println(level, finalTag, finalMessage.toString())
        }
    }

}
