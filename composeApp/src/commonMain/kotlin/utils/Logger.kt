package utils

import io.github.aakira.napier.Antilog
import io.github.aakira.napier.LogLevel
import io.github.aakira.napier.Napier

object Logger {
    fun init(isDebug: Boolean) {
        val logLevel = if (isDebug) LogLevel.DEBUG else LogLevel.INFO
        Napier.takeLogarithm()  // Initialize Napier
        Napier.base(object : Antilog() {
            override fun performLog(
                priority: LogLevel,
                tag: String?,
                throwable: Throwable?,
                message: String?
            ) {
                // Only log if priority is >= configured level
                if (priority.ordinal >= logLevel.ordinal) {
                    println("${priority.name} $tag: $message")
                    throwable?.printStackTrace()
                }
            }
        })
    }

    fun d(message: String, tag: String? = null, throwable: Throwable? = null, context: Map<String, Any> = emptyMap()) {
        val contextMessage = if (context.isNotEmpty()) {
            " | Context: ${context.entries.joinToString { "${it.key}=${it.value}" }}"
        } else ""
        Napier.d(message + contextMessage, tag = tag, throwable = throwable)
    }

    fun i(message: String, tag: String? = null, throwable: Throwable? = null, context: Map<String, Any> = emptyMap()) {
        val contextMessage = if (context.isNotEmpty()) {
            " | Context: ${context.entries.joinToString { "${it.key}=${it.value}" }}"
        } else ""
        Napier.i(message + contextMessage, tag = tag, throwable = throwable)
    }

    fun w(message: String, tag: String? = null, throwable: Throwable? = null, context: Map<String, Any> = emptyMap()) {
        val contextMessage = if (context.isNotEmpty()) {
            " | Context: ${context.entries.joinToString { "${it.key}=${it.value}" }}"
        } else ""
        Napier.w(message + contextMessage, tag = tag, throwable = throwable)
    }

    fun e(message: String, tag: String? = null, throwable: Throwable? = null, context: Map<String, Any> = emptyMap()) {
        val contextMessage = if (context.isNotEmpty()) {
            " | Context: ${context.entries.joinToString { "${it.key}=${it.value}" }}"
        } else ""
        Napier.e(message + contextMessage, tag = tag, throwable = throwable)
    }

    fun v(message: String, tag: String? = null, throwable: Throwable? = null, context: Map<String, Any> = emptyMap()) {
        val contextMessage = if (context.isNotEmpty()) {
            " | Context: ${context.entries.joinToString { "${it.key}=${it.value}" }}"
        } else ""
        Napier.v(message + contextMessage, tag = tag, throwable = throwable)
    }
}
