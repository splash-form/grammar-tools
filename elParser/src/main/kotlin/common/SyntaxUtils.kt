package org.splashform.elParser.common

import org.antlr.v4.kotlinruntime.*
import org.antlr.v4.kotlinruntime.tree.TerminalNode

object SyntaxUtils {
    var TEXT_SECTION_SIZE: Int = 10000

    /**
     * Efficiently crunch a List<TerminalNode> containing lines of text
     * into a single string
    </TerminalNode> */
    fun textToCharStream(nodeList: MutableList<TerminalNode>): CharStream {
        val sb = StringBuilder(TEXT_SECTION_SIZE)
        for (node in nodeList) sb.append(node.text)
        return CharStreams.fromString(sb.toString())
    }
}
