package tk.zwander.rootactivitylauncher.util

import android.util.Log

/**
 * Central debug logging for the app.
 *
 * Logs are written even in release builds so that performance issues and
 * launch failures can be diagnosed on user devices with logcat. All tags
 * are prefixed with "RAL/" so they are easy to filter:
 *
 *     adb logcat -s R/Launch R/Main R/Filter ...
 *
 * Message lambdas are only evaluated when the log is actually written,
 * so leaving logging enabled costs almost nothing.
 */
object AppLog {
    @PublishedApi
    internal const val PREFIX = "RAL/"

    @PublishedApi
    @Volatile
    internal var enabled = true

    fun d(tag: String, message: () -> String) {
        if (enabled) Log.d(PREFIX + tag, message())
    }

    fun i(tag: String, message: () -> String) {
        if (enabled) Log.i(PREFIX + tag, message())
    }

    fun w(tag: String, message: () -> String) {
        if (enabled) Log.w(PREFIX + tag, message())
    }

    fun e(tag: String, throwable: Throwable? = null, message: () -> String) {
        if (enabled) Log.e(PREFIX + tag, message(), throwable)
    }

    /**
     * Times a block of code and logs how long it took. The block's
     * result is returned normally, and exceptions are still logged
     * with their elapsed time.
     */
    inline fun <T> time(tag: String, label: String, block: () -> T): T {
        val start = System.currentTimeMillis()
        try {
            return block()
        } finally {
            val elapsed = System.currentTimeMillis() - start
            if (enabled) Log.i(PREFIX + tag, "$label took ${elapsed}ms")
        }
    }
}
