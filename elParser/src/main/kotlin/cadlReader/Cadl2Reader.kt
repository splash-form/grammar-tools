package org.splashform.elParser.cadlReader

import org.antlr.v4.kotlinruntime.*
import org.antlr.v4.kotlinruntime.tree.ParseTreeListener
import org.antlr.v4.kotlinruntime.tree.ParseTreeWalker
import org.splashform.grammarUtils.common.SyntaxReader
import org.splashform.elParser.generated.Cadl2Lexer
import org.splashform.elParser.generated.Cadl2Parser

class Cadl2Reader  // -------------- Creation ------------------
    (logging: Boolean, keepAntlrErrors: Boolean) : SyntaxReader<Cadl2Lexer, Cadl2Parser>(logging, keepAntlrErrors) {

    // -------------- Implementation ------------------
    override fun createLexerParser(textStream: CharStream, listener: ParseTreeListener) {
        val newLexer = Cadl2Lexer(textStream)
        lexer = newLexer
        parser = Cadl2Parser(CommonTokenStream(newLexer))
    }

    override fun doParse(lineOffset: Int, listener: ParseTreeListener) {
        val ccoObjectCtx = parser!!.cRootObject()

        // traverse if artefact well-formed
        if (errors.hasNoErrors()) {
            val walker = ParseTreeWalker()
            walker.walk(listener, ccoObjectCtx)
        }
    }

}
