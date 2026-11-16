package org.splashform.grammarUtils

enum class LogLevel { OFF, ERROR, WARN, TRACE, DEBUG }

fun interface LoggerSink {
    fun log(level: LogLevel, message: () -> String)
}

/**
 * A logger, posting messages to its [sink] (which filters them by level, e.g. by [level]); none
 * if no sink. The companion object, used as `Logger`, is the process-wide logger, for software
 * errors, problems with configuration and the like; other instances route messages elsewhere,
 * e.g. the compiler messages of a repository to the console of the window showing it.
 */
open class Logger(sink: LoggerSink? = null) {
    @Volatile
    var sink: LoggerSink? = sink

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

    fun post(level: LogLevel, block: () -> String) =
        sink?.log(level, block)

    /** The process-wide logger. */
    companion object : Logger()
}

/**
 * Usage:
 * Tests / simple tools: LoggerConfig.toConsole(LogLevel.DEBUG) once in main.
 * IntelliJ plugin or mixed contexts: LoggerConfig.autoDetect(level) — routes to
 * IntelliJ's diagnostic logger when running inside the IDE, otherwise to console.
 */
object LoggerConfig {
    fun disable() {
        Logger.level = LogLevel.OFF
        Logger.sink = null
    }

    /** Routes to IntelliJ's diagnostic logger if available, otherwise to console. */
    fun autoDetect(level: LogLevel = LogLevel.TRACE) {
        Logger.level = level
        Logger.sink = tryBuildIdeaSink() ?: LoggerSink { msgLevel, msg ->
            if (msgLevel.ordinal <= Logger.level.ordinal) {
                System.err.println("[${msgLevel.name}] ${msg()}")
            }
        }
    }

    private fun tryBuildIdeaSink(): LoggerSink? = try {
        val cls         = Class.forName("com.intellij.openapi.diagnostic.Logger")
        val getInstance = cls.getMethod("getInstance", String::class.java)
        val log         = getInstance.invoke(null, "org.splashform.bmm")
        val warn        = cls.getMethod("warn",  String::class.java)
        val info        = cls.getMethod("info",  String::class.java)
        val debug       = cls.getMethod("debug", String::class.java)
        // All levels map to warn or below: IntelliJ's Logger.error() throws in
        // development mode and is reserved for programming assertions, not domain errors.
        LoggerSink { msgLevel, msg ->
            when (msgLevel) {
                LogLevel.ERROR -> warn.invoke(log, msg())
                LogLevel.WARN  -> warn.invoke(log, msg())
                LogLevel.TRACE -> info.invoke(log, msg())
                LogLevel.DEBUG -> debug.invoke(log, msg())
                LogLevel.OFF   -> {}
            }
        }
    } catch (_: Exception) { null }
}
