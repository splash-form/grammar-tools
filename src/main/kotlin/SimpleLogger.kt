package org.splashform.bmmUtils

// import com.intellij.openapi.diagnostic.Logger


enum class LogLevel { OFF, ERROR, WARN, TRACE, DEBUG }

fun interface LoggerSink {
    fun log(level: LogLevel, message: () -> String)
}

object Logger {
    @Volatile
    var sink: LoggerSink? = null

    @Volatile
    var level: LogLevel = LogLevel.OFF

    private fun isEnabled(msgLevel: LogLevel): Boolean =
        sink != null && msgLevel.ordinal <= level.ordinal

    fun debug(block: () -> String) =
        sink?.log(LogLevel.DEBUG, block)

    fun trace(block: () -> String) =
        sink?.log(LogLevel.TRACE, block)

    fun warn(block: () -> String) =
        sink?.log(LogLevel.WARN, block)

    fun error(block: () -> String) =
        sink?.log(LogLevel.ERROR, block)
}

/**
 * Usage:
 * Tests / simple tools: LoggerConfig.toConsole(LogLevel.DEBUG) once in main.
 * IntelliJ plugin: own setupLibraryLoggerForIdea() as below and ignore LoggerConfig.
 */
object LoggerConfig {
    fun disable() {
        Logger.level = LogLevel.OFF
        Logger.sink = null
    }

    fun toConsole(level: LogLevel = LogLevel.TRACE) {
        Logger.level = level
        Logger.sink = LoggerSink { msgLevel, msg ->
            if (msgLevel.ordinal <= Logger.level.ordinal) {
                System.err.println("[${msgLevel.name}] ${msg()}")
            }
        }
    }
}

/**
 * Use the following to connect to the IntelliJ platform logger.
 */
//private val LOG = com.intellij.openapi.diagnostic.Logger.getInstance("org.splashform.mylib")
//
//fun setupLibraryLoggerForIdea() {
//    Logger.sink = LoggerSink { level, msg ->
//        when (level) {
//            LogLevel.ERROR -> LOG.error(msg())
//            LogLevel.WARN  -> LOG.warn(msg())
//            LogLevel.INFO  -> LOG.info(msg())
//            LogLevel.DEBUG -> LOG.debug(msg())
//            LogLevel.TRACE -> LOG.debug(msg()) // IDEA has no separate TRACE
//            LogLevel.OFF   -> {}               // Ignore
//        }
//    }
//
//    // Set a “desired” logical level for your library
//    Logger.level = LogLevel.DEBUG
//}