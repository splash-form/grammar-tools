package org.splashform.grammarUtils.antlr

import com.strumenta.antlrkotlin.runtime.BitSet
import org.antlr.v4.kotlinruntime.*
import org.antlr.v4.kotlinruntime.atn.ATNConfigSet
import org.antlr.v4.kotlinruntime.dfa.DFA
import org.antlr.v4.kotlinruntime.misc.Interval
import org.splashform.grammarUtils.Logger

class CommonErrorListener : ANTLRErrorListener {
    var isLogEnabled: Boolean = true

    val errors: ANTLRParserErrors
    private var lineNumberOffset = 0

    private var tag: String = ""
    private var tagStr = ""

    constructor() {
        errors = ANTLRParserErrors()
    }

    constructor(errors: ANTLRParserErrors) {
        this.errors = errors
    }

    /**
     *
     * @param errors
     * @param tag A string tag to distinguish this listener from others
     * in use in the same overall parse, usually for different
     * language sections of the same top-level file
     */
    constructor(errors: ANTLRParserErrors, tag: String, lineNumberOffset: Int) {
        this.errors = errors
        this.tag = tag
        this.tagStr = "[" + tag + "] "
        this.lineNumberOffset = lineNumberOffset
    }

    fun lineNumber(l: Int): Int {
        return lineNumberOffset + l
    }

    override fun syntaxError(
        recognizer: Recognizer<*, *>,
        offendingSymbol: Any?,
        line: Int,
        charPositionInLine: Int,
        msg: String,
        e: RecognitionException?
    ) {
        val error: String = String.format(
            "syntax error at %d:%d: %s. msg: %s",
            lineNumber(line),
            charPositionInLine,
            offendingSymbol,
            msg
        )
        if (this.isLogEnabled) {
            Logger.warn{tagStr + error}
        }
        if (offendingSymbol != null) {
            val offendingSymbolString = offendingSymbol.toString()
            errors.addError(
                tag,
                error,
                msg,
                lineNumber(line),
                charPositionInLine,
                offendingSymbolString.length,
                offendingSymbolString
            )
        } else {
            errors.addError(tag, error, msg, lineNumber(line), charPositionInLine)
        }
    }

    override fun reportAmbiguity(
        recognizer: Parser,
        dfa: DFA,
        startIndex: Int,
        stopIndex: Int,
        exact: Boolean,
        ambigAlts: com.strumenta.antlrkotlin.runtime.BitSet,
        configs: ATNConfigSet
    ) {
        val input = recognizer.tokenStream.getText(Interval(startIndex, stopIndex))

        // startIndex / stopIndex are token indices, so obtain the source position from the start token
        val startToken = recognizer.tokenStream.get(startIndex)
        val line = lineNumber(startToken.line)
        val column = startToken.charPositionInLine

        val warning: String = String.format(
            "FULL AMBIGUITY at %d:%d (tokens %d-%d), exact: %b, input: %s",
            line, column, startIndex, stopIndex, exact, input
        )
        if (this.isLogEnabled) {
            Logger.debug{tagStr + warning}
        }
        errors.addWarning(tag, warning, "FULL AMBIGUITY", line, column, input.length, input)
    }

    override fun reportAttemptingFullContext(
        recognizer: Parser,
        dfa: DFA,
        startIndex: Int,
        stopIndex: Int,
        conflictingAlts: BitSet,
        configs: ATNConfigSet
    ) {
        val input = recognizer.tokenStream.getText(Interval(startIndex, stopIndex))
        if (this.isLogEnabled) {
            Logger.debug{"$tagStr FULL CONTEXT: $startIndex-$stopIndex, alts: $conflictingAlts, $input"}
        }
    }

    override fun reportContextSensitivity(
        recognizer: Parser,
        dfa: DFA,
        startIndex: Int,
        stopIndex: Int,
        prediction: Int,
        configs: ATNConfigSet
    ) {
        if (this.isLogEnabled) {
            Logger.debug{"$tagStr CONTEXT SENSITIVITY: $startIndex-$stopIndex, prediction: $prediction"}
        }
    }

}
