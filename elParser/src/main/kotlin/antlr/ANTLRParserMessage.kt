package org.splashform.antlr

class ANTLRParserMessage {
    val group: String
    var message: String = ""
    var shortMessage: String = ""
        private set
    private var lineNumber: Int = 1
    private var columnNumber: Int = 1
    var length: Int = 0
        private set
    var offendingSymbol: String = ""
        private set

    constructor(group: String, message: String) {
        this.group = group
        this.message = message
    }

    constructor(group: String, message: String, shortMessage: String, lineNumber: Int, columnNumber: Int) {
        this.group = group
        this.message = message
        this.shortMessage = shortMessage
        this.lineNumber = lineNumber
        this.columnNumber = columnNumber
    }

    constructor(
        group: String,
        message: String,
        shortMessage: String,
        lineNumber: Int,
        columnNumber: Int,
        length: Int,
        offendingSymbol: String
    ) {
        this.group = group
        this.message = message
        this.shortMessage = shortMessage
        this.lineNumber = lineNumber
        this.columnNumber = columnNumber
        this.length = length
        this.offendingSymbol = offendingSymbol
    }


    fun qualifiedMessage(): String {
        return "[" + group + "] " + message
    }

    fun getLineNumber(): Int {
        return lineNumber!!
    }

    fun getColumnNumber(): Int {
        return columnNumber!!
    }
}
