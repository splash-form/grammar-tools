package org.splashform.grammarUtils.antlr

class ANTLRParserMessage(
    group: String,
    message: String,
    shortMessage: String = "",
    lineNumber: Int = 1,
    columnNumber: Int = 1,
    length: Int = 0,
    offendingSymbol: String = ""
) {
    var group: String = group

    var message: String = message

    var shortMessage: String = shortMessage
        private set

    var lineNumber: Int = lineNumber
        private set
    var columnNumber: Int = columnNumber
        private set

    var length: Int = length
        private set

    var offendingSymbol: String = offendingSymbol
        private set

    fun qualifiedMessage(): String {
        return "[" + group + "] " + message
    }
}
