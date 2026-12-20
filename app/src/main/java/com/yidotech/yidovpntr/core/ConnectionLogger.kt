package com.yidotech.yidovpntr.core

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

enum class LogLevel {
    INFO,
    WARN,
    ERROR
}

data class LogEntry(
    val id: Long,
    val timestamp: String,
    val level: LogLevel,
    val message: String
)

object ConnectionLogger {
    private const val MAX_ENTRIES = 250
    private val formatter = SimpleDateFormat("HH:mm:ss", Locale.US)
    private var nextId = 1L

    private val _entries = MutableStateFlow<List<LogEntry>>(emptyList())
    val entries: StateFlow<List<LogEntry>> = _entries.asStateFlow()

    @Synchronized
    fun log(level: LogLevel, message: String) {
        val entry = LogEntry(
            id = nextId++,
            timestamp = formatter.format(Date()),
            level = level,
            message = message
        )
        val updated = (_entries.value + entry).takeLast(MAX_ENTRIES)
        _entries.value = updated
    }

    fun info(message: String) = log(LogLevel.INFO, message)
    fun warn(message: String) = log(LogLevel.WARN, message)
    fun error(message: String) = log(LogLevel.ERROR, message)

    @Synchronized
    fun clear() {
        _entries.value = emptyList()
    }

    fun exportText(): String = _entries.value.joinToString("\n") {
        "[${it.timestamp}] [${it.level.name}] ${it.message}"
    }
}
