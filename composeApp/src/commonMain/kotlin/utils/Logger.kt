package utils

import io.github.aakira.napier.Napier
import io.github.aakira.napier.LogLevel

object Logger {
    fun init(isDebug: Boolean = true) {
        Napier.base(isDebug)
    }

    fun d(message: String, tag: String? = null, throwable: Throwable? = null) {
        Napier.d(message, tag, throwable)
    }

    fun i(message: String, tag: String? = null, throwable: Throwable? = null) {
        Napier.i(message, tag, throwable)
    }

    fun w(message: String, tag: String? = null, throwable: Throwable? = null) {
        Napier.w(message, tag, throwable)
    }

    fun e(message: String, tag: String? = null, throwable: Throwable? = null) {
        Napier.e(message, tag, throwable)
    }

    fun v(message: String, tag: String? = null, throwable: Throwable? = null) {
        Napier.v(message, tag, throwable)
    }
}
