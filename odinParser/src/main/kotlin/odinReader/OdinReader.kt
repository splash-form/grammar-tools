package odinReader

import org.antlr.v4.kotlinruntime.*
import org.antlr.v4.kotlinruntime.tree.ParseTreeListener
import org.antlr.v4.kotlinruntime.tree.ParseTreeWalker
import org.splashform.odinParser.generated.OdinLexer
import org.splashform.odinParser.generated.OdinParser
import org.splashform.grammarUtils.common.SyntaxReader

class OdinReader  // -------------- Creation ------------------
    (logging: Boolean, keepAntlrErrors: Boolean) : SyntaxReader<OdinLexer, OdinParser>(logging, keepAntlrErrors) {

    // -------------- Implementation ------------------
    override fun createLexerParser(textStream: CharStream, listener: ParseTreeListener) {
        val newLexer = OdinLexer(textStream)
        lexer = newLexer
        parser = OdinParser(CommonTokenStream(newLexer))
    }

    override fun doParse(lineOffset: Int, listener: ParseTreeListener) {
        val odinObjectCtx = parser!!.odinObject()

        // don't bother with traversal if artefact not well-formed
        if (errors.hasNoErrors()) {
            val walker = ParseTreeWalker()
            walker.walk(listener, odinObjectCtx)
        }
    }
}
