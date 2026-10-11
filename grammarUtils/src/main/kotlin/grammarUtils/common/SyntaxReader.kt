package org.splashform.grammarUtils.common

import org.antlr.v4.kotlinruntime.*
import org.antlr.v4.kotlinruntime.tree.ParseTreeListener
import org.splashform.grammarUtils.antlr.ANTLRParserErrors
import org.splashform.grammarUtils.antlr.CommonErrorListener

abstract class SyntaxReader<L : Lexer, P : Parser>
    (logging: Boolean, keepAntlrErrors: Boolean) {

    protected val logging: Boolean = logging
    protected val keepAntlrErrors: Boolean = keepAntlrErrors

    // ---------------------- Commands ----------------------
    /**
     * Read a file, with a locally created error listener and a line-number offset
     * @param textStream source text
     */
    fun read(textStream: CharStream, tag: String, lineOffset: Int, listener: ParseTreeListener) {
        // set up error listener
        errors = ANTLRParserErrors()
        val errorListener = CommonErrorListener(errors, tag, lineOffset)
        errorListener.isLogEnabled = logging

        // Create lexer and parser
        createLexerParser(textStream, listener)

        // hook up error listeners
        if (!keepAntlrErrors)
            lexer!!.removeErrorListeners()

        lexer!!.addErrorListener(errorListener)

        if (!keepAntlrErrors)
            parser!!.removeErrorListeners()

        parser!!.addErrorListener(errorListener)

        // do any specific processing of the parse result
        doParse(lineOffset, listener)
    }


    // ---------------------- Implementation ----------------------
    // template routine for descendants to implement
    protected abstract fun createLexerParser(textStream: CharStream, listener: ParseTreeListener)

    // template routine for Parser-specific processing
    protected abstract fun doParse(lineOffset: Int, listener: ParseTreeListener)

    var errors: ANTLRParserErrors = ANTLRParserErrors()

    var lexer: L? = null
    var parser: P? = null
}
