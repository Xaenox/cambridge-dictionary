package utils

import io.github.aakira.napier.Napier
import io.github.aakira.napier.LogLevel

object Logger {
    private var currentLogLevel: LogLevel = LogLevel.DEBUG

    fun init(logLevel: LogLevel = LogLevel.DEBUG) {
        currentLogLevel = logLevel
        Napier.base(object : Napier.Base() {
            override fun performLog(
                priority: LogLevel,
                tag: String?,
                throwable: Throwable?,
                message: String?
            ) {
                if (priority >= currentLogLevel) {
                    super.performLog(priority, tag, throwable, message)
                }
            }
        })
    }

    private fun log(entry: LogEntry) {
        if (entry.level >= currentLogLevel) {
            val contextString = if (entry.context.isNotEmpty()) {
                " | Context: ${entry.context.entries.joinToString { "${it.key}=${it.value}" }}"
            } else ""
            
            val fullMessage = "${entry.message}$contextString"
            Napier.log(entry.level, entry.tag, fullMessage, entry.throwable)
        }
    }

    fun d(message: String, tag: String? = null, throwable: Throwable? = null, context: Map<String, Any> = emptyMap()) {
        log(LogEntry(LogLevel.DEBUG, message, tag, throwable, context))
    }

    fun i(message: String, tag: String? = null, throwable: Throwable? = null, context: Map<String, Any> = emptyMap()) {
        log(LogEntry(LogLevel.INFO, message, tag, throwable, context))
    }

    fun w(message: String, tag: String? = null, throwable: Throwable? = null, context: Map<String, Any> = emptyMap()) {
        log(LogEntry(LogLevel.WARNING, message, tag, throwable, context))
    }

    fun e(message: String, tag: String? = null, throwable: Throwable? = null, context: Map<String, Any> = emptyMap()) {
        log(LogEntry(LogLevel.ERROR, message, tag, throwable, context))
    }

    fun v(message: String, tag: String? = null, throwable: Throwable? = null, context: Map<String, Any> = emptyMap()) {
        log(LogEntry(LogLevel.VERBOSE, message, tag, throwable, context))
    }
}
