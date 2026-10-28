package org.splashform.grammarUtils.logger

/**
 * One error or warning reported during a compilation pass, against a source location identified
 * by [sourceContextPath] (e.g. a file path or a grammar-rule-derived label — generic across
 * compilers, unlike [org.splashform.bmmParser.BmmStatus], which this is a copy of, keyed against
 * [org.splashform.bmmModel.metaModel.metaClass.BmmClass] specifically).
 */
data class CompileStatus(
    val isWarning: Boolean,
    val compilerContext: String,
    val sourceContextPath: String,
    val sourceLine: Int,
    val message: String
) {
    override fun toString(): String = "$sourceContextPath:$sourceLine $message ($compilerContext)"
}
