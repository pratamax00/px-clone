package com.pratamax.pxclone.core.engine

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object DiagnosticLogger {
    private val entries = ArrayDeque<String>(60)
    private val timeFmt = SimpleDateFormat("HH:mm:ss", Locale.US)

    @Synchronized
    fun log(tag: String, message: String) {
        if (entries.size >= 60) entries.removeFirst()
        entries.addLast("[${timeFmt.format(Date())}] [$tag] $message")
    }

    @Synchronized
    fun dump(): String = if (entries.isEmpty()) {
        "Belum ada log diagnostik."
    } else {
        entries.joinToString("\n")
    }

    @Synchronized
    fun clear() = entries.clear()
}
