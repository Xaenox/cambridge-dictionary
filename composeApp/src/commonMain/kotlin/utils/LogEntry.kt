package utils

import io.github.aakira.napier.LogLevel

data class LogEntry(
    val level: LogLevel,
    val message: String,
    val tag: String? = null,
    val throwable: Throwable? = null,
    val context: Map<String, Any> = emptyMap()
)
package utils

import io.github.aakira.napier.LogLevel

data class LogEntry(
    val level: LogLevel,
    val message: String,
    val tag: String? = null,
    val throwable: Throwable? = null,
    val context: Map<String, Any> = emptyMap()
)
