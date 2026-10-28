package org.splashform.grammarUtils.logger

import org.splashform.grammarUtils.Logger

data class CallSite(val className: String, val methodName: String)

/** Thrown by [CompileStatusReporter.reportError] to abort the current compilation unit after recording the error. */
class CompileException(message: String) : Exception(message)

/**
 * Error reporter for one compilation unit, named [unitName]. A copy of
 * [org.splashform.bmmParser.BmmStatusReporter], generalised to a plain [sourceContextPath]
 * instead of a `BmmClass`, so it can live in shared `grammarUtils` infrastructure rather than
 * depending on `bmmModel`. Intended, for now, to sit alongside `BmmStatusReporter` — a future
 * pass will replace the Bmm-specific reporter/status pair with this one.
 */
class CompileStatusReporter(unitName: String) {

    /**
     * Name of the compilation unit whose errors are reported here; the same source location may
     * be included in, and therefore reported by, more than one unit.
     */
    val unitName: String = unitName

    /**
     * Status table, keyed by source context path. This sorts the statuses on a per-location basis.
     */
    val statuses: MutableMap<String, MutableList<CompileStatus>> = mutableMapOf()

    /**
     * True if there are any messages that are not warnings.
     */
    fun hasErrors(): Boolean = statuses.values.any { errList -> errList.any { it -> !it.isWarning } }

    private fun addStatus(status: CompileStatus) {
        val path = status.sourceContextPath
        if (statuses.containsKey(path)) statuses[path]?.add(status) else statuses[path] = mutableListOf(status)
    }

    fun clear() {
        statuses.clear()
    }

    /**
     * Report an error for [sourceContextPath] - it will be added to the statuses for that path,
     * then abort the current compilation unit by throwing [CompileException].
     */
    fun reportError(sourceContextPath: String, contextLine: Int, msg: String) {
        reportStatus(false, sourceContextPath, contextLine, msg)
        throw CompileException("Fatal error")
    }

    /**
     * Report a warning for [sourceContextPath] - it will be added to the statuses for that path.
     */
    fun reportWarning(sourceContextPath: String, contextLine: Int, msg: String) {
        reportStatus(true, sourceContextPath, contextLine, msg)
    }

    /**
     * Create the status object.
     */
    fun reportStatus(isWarning: Boolean, sourceContextPath: String, contextLine: Int, msg: String) {
        val callSite = StackWalker.getInstance(StackWalker.Option.RETAIN_CLASS_REFERENCE).walk { frames ->
            frames.skip(2).limit(1).findFirst().map { frame ->
                CallSite(
                    className = frame.declaringClass.simpleName,
                    methodName = frame.methodName
                )
            }.orElse(CallSite("unknown", "unknown"))
        }
        addStatus(CompileStatus(isWarning, "${callSite.className}.${callSite.methodName}", sourceContextPath, contextLine, msg))
    }

    /**
     * Log all statuses, grouped by source context path, with each group headed by the unit name and path.
     */
    fun logAll() {
        statuses.forEach { (path, statusList) ->
            Logger.error { "---------- unit: $unitName / $path ----------" }
            statusList.forEach { status ->
                if (status.isWarning) Logger.warn { "  $status" } else Logger.error { "  $status" }
            }
        }
    }
}
