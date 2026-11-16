package org.splashform.grammarUtils.logger

import org.splashform.grammarUtils.LogLevel
import org.splashform.grammarUtils.Logger

data class CallSite(val className: String, val methodName: String)

/**
 * Error accumulator for one compilation unit, named [unitName]. A copy of
 * [org.splashform.bmmParser.BmmStatusReporter], generalised to a plain [sourceArtefactPath]
 * instead of a `BmmClass`, so it can live in shared `grammarUtils` infrastructure rather than
 * depending on `bmmModel`. Intended, for now, to sit alongside `BmmStatusReporter` — a future
 * pass will replace the Bmm-specific reporter/status pair with this one.
 *
 * Reporting never throws: errors and warnings from every compilation phase (parsing, model
 * construction, validation) are accumulated here, and callers decide whether to continue to the
 * next phase by checking [hasStatuses] (or [errorCount] before/after a phase). This is the
 * accumulate-and-continue model of the Eiffel `ANY_VALIDATOR`.
 */
class CompileStatusReporter(artefactName: String) {

    /**
     * Name of the compilation unit whose errors are reported here; the same source location may
     * be included in, and therefore reported by, more than one unit.
     */
    val artefactName: String = artefactName

    /**
     * Status table, keyed by source context path. This sorts the statuses on a per-location basis.
     */
    val statuses: MutableMap<String, MutableList<CompileStatus>> = mutableMapOf()

    /**
     * Get the errors / warnings for one compilation item.
     */
    val statusListForPath: (String) -> List<CompileStatus> = { statuses[it] ?: emptyList() }

    /**
     * True if there are any messages that are not warnings.
     */
    fun hasStatuses(level: LogLevel): Boolean = statuses.values.any { errList -> errList.any { it -> it.level == level } }

    /** True if there are any messages at all. */
    fun isNotEmpty(): Boolean = statuses.isNotEmpty()

    /** Number of messages that are not warnings. */
    val errorCount: Int
        get() = statuses.values.sumOf { errList -> errList.count { it -> it.level != LogLevel.WARN } }

    /** Number of warnings. */
    val warningCount: Int
        get() = statuses.values.sumOf { errList -> errList.count { it -> it.level == LogLevel.WARN } }

    private fun addStatus(status: CompileStatus) {
        val path = status.sourceArtefactPath
        if (statuses.containsKey(path)) statuses[path]?.add(status) else statuses[path] = mutableListOf(status)
    }

    fun clear() {
        statuses.clear()
    }

    /**
     * Report an error for [sourceArtefactPath] - it will be added to the statuses for that path.
     */
    fun reportError(sourceArtefactMetatype: String, sourceArtefactPath: String, contextLine: Int, msg: String) {
        reportStatus(LogLevel.ERROR, sourceArtefactMetatype, sourceArtefactPath, contextLine, msg)
    }

    /**
     * Report a warning for [sourceArtefactPath] - it will be added to the statuses for that path.
     */
    fun reportWarning(sourceArtefactMetatype: String, sourceArtefactPath: String, contextLine: Int, msg: String) {
        reportStatus(LogLevel.WARN, sourceArtefactMetatype, sourceArtefactPath, contextLine, msg)
    }

    /**
     * Create the status object.
     */
    fun reportStatus(level: LogLevel, sourceArtefactMetatype: String, sourceArtefactPath: String, contextLine: Int, msg: String) {
        val callSite = StackWalker.getInstance(StackWalker.Option.RETAIN_CLASS_REFERENCE).walk { frames ->
            frames.skip(2).limit(1).findFirst().map { frame ->
                CallSite(
                    className = frame.declaringClass.simpleName,
                    methodName = frame.methodName
                )
            }.orElse(CallSite("unknown", "unknown"))
        }
        addStatus(CompileStatus(level, "${callSite.className}.${callSite.methodName}", sourceArtefactMetatype, sourceArtefactPath, contextLine, msg))
    }

    /**
     * Copy all statuses of [other] into this reporter, e.g. to include a failed supplier's
     * errors in the reporter of the unit that depends on it.
     */
    fun mergeFrom(other: CompileStatusReporter) {
        other.statuses.values.forEach { statusList -> statusList.forEach { it -> addStatus(it) } }
    }

    /**
     * Log the statuses not logged already, grouped by source context path, with each group headed
     * by the unit name and path, and mark them logged. Statuses accumulate across compilation
     * phases, so calling this at the end of each phase logs just the statuses of that phase.
     *
     * If [level] is WARN, log warnings and errors; if it is ERROR, log only errors (warnings are
     * left unlogged). Each status is logged at its own level; the heading of a group, at the most
     * severe level in it. The statuses are logged to [logger]: by default the process-wide one.
     */
    fun logAll(level: LogLevel, topHeader: String = "", logger: Logger = Logger) {
        statuses.forEach { (path, statusList) ->
            val toLog = statusList.filter { it -> !it.isLogged && it.level != LogLevel.OFF && it.level.ordinal <= level.ordinal }
            // only output the heading if there is something to report
            if (toLog.isNotEmpty()) {
                val headingLevel = toLog.minBy { it -> it.level.ordinal }.level
                logger.post(headingLevel) { if (topHeader.isNotEmpty()) topHeader else "---------- element: $artefactName / $path ----------" }
                toLog.forEach { status ->
                    logger.post(status.level) { "  $status" }
                    status.isLogged = true
                }
            }
        }
    }
}
