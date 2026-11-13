package org.splashform.grammarUtils.logger

import org.splashform.grammarUtils.LogLevel

/**
 * One error or warning reported during a compilation pass, against a source artefact identified
 * by [sourceArtefactMetatype], e.g. 'class', 'archetype' or whatever is being compiled;
 * [sourceArtefactPath] (e.g. a file path or a grammar-rule-derived label. The [compilerContext]
 * is a string describing the context in which the error or warning was reported, usually a class/
 * function call site.
 */
data class CompileStatus(
    val level: LogLevel,
    val compilerContext: String,
    val sourceArtefactMetatype: String,
    val sourceArtefactPath: String,
    val sourceLine: Int,
    val message: String
) {
    /**
     * True once this status has been logged (see [CompileStatusReporter.logAll]), so that it is
     * not logged again. Not part of the data (equality, copy, etc.).
     */
    var isLogged: Boolean = false

    override fun toString(): String = "$sourceArtefactMetatype $sourceArtefactPath:$sourceLine $message ($compilerContext)"
}
