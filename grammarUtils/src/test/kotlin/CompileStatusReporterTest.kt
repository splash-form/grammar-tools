package org.splashform.grammarUtils

import org.splashform.grammarUtils.logger.CompileStatusReporter
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

internal class CompileStatusReporterTest {

    /** Run [block] with the output of [Logger] (at WARN) recorded; the lines logged. */
    private fun logged(block: () -> Unit): List<String> {
        val savedSink = Logger.sink
        val savedLevel = Logger.level
        val lines = mutableListOf<String>()
        try {
            Logger.level = LogLevel.WARN
            Logger.sink = LoggerSink { level, message -> lines.add("$level ${message().trim()}") }
            block()
        } finally {
            Logger.sink = savedSink
            Logger.level = savedLevel
        }
        return lines
    }

    @Test
    fun logAllLogsEachStatusOnceAtItsOwnLevel() {
        val reporter = CompileStatusReporter("unit")
        reporter.reportWarning("class", "A", 1, "parse warning")

        val phase1 = logged { reporter.logAll(LogLevel.WARN) }
        assertEquals(listOf("WARN ---------- element: unit / A ----------", "WARN class A:1 parse warning"), phase1.map { it -> it.substringBefore(" (") })

        reporter.reportError("class", "A", 2, "validation error")
        reporter.reportWarning("class", "B", 3, "validation warning")
        val phase2 = logged { reporter.logAll(LogLevel.WARN) }
        assertEquals(
            listOf(
                "ERROR ---------- element: unit / A ----------", "ERROR class A:2 validation error",
                "WARN ---------- element: unit / B ----------", "WARN class B:3 validation warning"
            ),
            phase2.map { it -> it.substringBefore(" (") }
        )

        // nothing new: nothing logged; all statuses are still there
        assertTrue(logged { reporter.logAll(LogLevel.WARN) }.isEmpty())
        assertEquals(2, reporter.statusListForPath("A").size)
    }

    @Test
    fun warningsNotLoggedAtErrorLevelStayUnlogged() {
        val reporter = CompileStatusReporter("unit")
        reporter.reportWarning("class", "A", 1, "a warning")
        reporter.reportError("class", "A", 2, "an error")

        assertEquals(listOf("ERROR ---------- element: unit / A ----------", "ERROR class A:2 an error"),
            logged { reporter.logAll(LogLevel.ERROR) }.map { it -> it.substringBefore(" (") })
        assertEquals(listOf("WARN ---------- element: unit / A ----------", "WARN class A:1 a warning"),
            logged { reporter.logAll(LogLevel.WARN) }.map { it -> it.substringBefore(" (") })
    }

    @Test
    fun logAllLogsToTheLoggerGivenOnly() {
        val reporter = CompileStatusReporter("unit")
        reporter.reportError("class", "A", 2, "an error")
        val lines = mutableListOf<String>()
        val logger = Logger(LoggerSink { level, message -> lines.add("$level ${message().trim()}") })

        // nothing goes to the process-wide logger
        assertTrue(logged { reporter.logAll(LogLevel.WARN, logger = logger) }.isEmpty())
        assertEquals(listOf("ERROR ---------- element: unit / A ----------", "ERROR class A:2 an error"), lines.map { it -> it.substringBefore(" (") })
    }
}
