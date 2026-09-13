package org.splashform.elParser.elReader

import org.antlr.v4.kotlinruntime.*
import org.antlr.v4.kotlinruntime.tree.ParseTreeListener
import org.antlr.v4.kotlinruntime.tree.ParseTreeWalker
import org.splashform.bmmUtils.model.MultiplicityInterval
import org.splashform.elParser.common.SyntaxReader
import org.splashform.elParser.generated.ElLexer
import org.splashform.elParser.generated.ElParser
import org.splashform.elParser.generated.ElParserBaseListener

class ElReader  // ---------------------- Creation ----------------------
    (logging: Boolean, keepAntlrErrors: Boolean) : SyntaxReader<ElLexer, ElParser>(logging, keepAntlrErrors) {

    // ---------------------- Implementation ----------------------
    override fun createLexerParser(textStream: CharStream, listener: ParseTreeListener) {
        val newLexer = ElLexer(textStream)
        lexer = newLexer
        parser = ElParser(CommonTokenStream(newLexer))
    }

    override fun doParse(lineOffset: Int, listener: ParseTreeListener) {
        val elExpr = parser!!.elExpression()

        // don't bother with traversal if artefact not well-formed
        if (errors.hasNoErrors()) {
            val walker = ParseTreeWalker()
            walker.walk(listener, elExpr)
        }
    }
}
