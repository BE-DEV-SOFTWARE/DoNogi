package com.bereydev.donogi.logging

import android.util.Log
import timber.log.Timber

class DebugTree : Timber.DebugTree() {

    override fun isLoggable(tag: String?, priority: Int): Boolean {
        return priority >= LOG_THRESHOLD
    }

    /**
     * Override [createStackElementTag] to include a add a "method name" to the tag.
     */
    override fun createStackElementTag(element: StackTraceElement): String {
        val methodName = if (element.methodName.length > 23) {
            element.methodName.substring(0, 23)
        } else element.methodName
        val stackElementTag = super.createStackElementTag(element) ?: ""
        val className = if (stackElementTag.length > 23) {
            stackElementTag.substring(0, 23)
        } else stackElementTag
        return String.format(
            "%s:%s",
            className,
            methodName
        )
    }

    companion object {
        private const val LOG_THRESHOLD = Log.DEBUG
    }
}
