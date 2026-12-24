package com.bereydev.donogi.logging

import android.util.Log
import com.google.firebase.crashlytics.FirebaseCrashlytics
import timber.log.Timber

class CrashlyticsTree(private val firebaseCrashlytics: FirebaseCrashlytics) :  Timber.DebugTree() {
    private val CRASHLYTICS_KEY_PRIORITY = "priority"
    private val CRASHLYTICS_KEY_TAG = "tag"
    private val CRASHLYTICS_KEY_MESSAGE = "message"

    override fun isLoggable(tag: String?, priority: Int): Boolean {
        return priority >= LOG_THRESHOLD
    }

    override fun log(priority: Int, tag: String?, message: String, t: Throwable?) {
        firebaseCrashlytics.setCustomKey(CRASHLYTICS_KEY_PRIORITY, priority)
        tag?.let {
            firebaseCrashlytics.setCustomKey(CRASHLYTICS_KEY_TAG, it)
        }
        firebaseCrashlytics.setCustomKey(CRASHLYTICS_KEY_MESSAGE, message)
        firebaseCrashlytics.log("$priority/$tag: $message")
        if(t != null && priority >= EXCEPTION_THRESHOLD){
            firebaseCrashlytics.recordException(CrashlyticsNonFatalError("$tag : $message", t))
        }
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
        private const val EXCEPTION_THRESHOLD = Log.ERROR
    }

    class CrashlyticsNonFatalError constructor(message: String, cause: Throwable) :
        RuntimeException(message, cause)
}
