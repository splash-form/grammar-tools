package org.splashform.grammarUtils.antlr

import org.slf4j.Logger
import org.slf4j.LoggerFactory
import kotlin.collections.ArrayList
import kotlin.collections.MutableList

class ANTLRParserErrors : IANTLRParserErrors {
    private var errorList: MutableList<ANTLRParserMessage> = ArrayList<ANTLRParserMessage>()
    private var warningList: MutableList<ANTLRParserMessage> = ArrayList<ANTLRParserMessage>()

    override fun errors(): MutableList<ANTLRParserMessage> {
        return errorList
    }

    override fun warnings(): MutableList<ANTLRParserMessage> {
        return warningList
    }


    fun addError(group: String, error: String) {
        errorList.add(ANTLRParserMessage(group, error))
    }

    fun addError(group: String, error: String, shortMessage: String, line: Int, charPositionInLine: Int) {
        errorList.add(ANTLRParserMessage(group, error, shortMessage, line, charPositionInLine))
    }

    fun addError(
        group: String,
        error: String,
        shortMessage: String,
        line: Int,
        charPositionInLine: Int,
        length: Int,
        offendingSymbol: String
    ) {
        errorList.add(ANTLRParserMessage(group, error, shortMessage, line, charPositionInLine, length, offendingSymbol))
    }

    fun addWarning(group: String, error: String) {
        warningList.add(ANTLRParserMessage(group, error))
    }

    fun addWarning(group: String, error: String, shortMessage: String, line: Int, charPositionInLine: Int) {
        warningList.add(ANTLRParserMessage(group, error, shortMessage, line, charPositionInLine))
    }

    fun addWarning(
        group: String,
        error: String,
        shortMessage: String,
        line: Int,
        charPositionInLine: Int,
        length: Int,
        offendingSymbol: String
    ) {
        warningList.add(ANTLRParserMessage(group, error, shortMessage, line, charPositionInLine, length, offendingSymbol))
    }

    fun appendMessages(other: ANTLRParserErrors) {
        warningList.addAll(other.warnings())
        errorList.addAll(other.errors())
    }

    fun logToLogger() {
        for (message in warningList) {
            logger.warn(message.qualifiedMessage())
        }
        for (message in errorList) {
            logger.error(message.qualifiedMessage())
        }
    }

    fun setErrors(errors: MutableList<ANTLRParserMessage>) {
        errorList = errors
    }

    fun setWarnings(warnings: MutableList<ANTLRParserMessage>) {
        warningList = warnings
    }

    override fun hasNoMessages(): Boolean {
        return errorList.isEmpty() && warningList.isEmpty()
    }

    override fun hasNoErrors(): Boolean {
        return errorList.isEmpty()
    }

    override fun hasErrors(): Boolean {
        return !errorList.isEmpty()
    }

    override fun hasWarnings(): Boolean {
        return !warningList.isEmpty()
    }

    override fun toString(): String {
        val result = StringBuilder()
        append(result, "Warning", warningList)
        append(result, "Error", errorList)
        return result.toString()
    }

    // Append a list of messages to current String result
    private fun append(result: StringBuilder, level: String?, messages: List<ANTLRParserMessage>) {
        messages.forEach { msg ->
            result.append("$level : ${msg.qualifiedMessage()} \n")
        }
    }

    companion object {
        private val logger: Logger = LoggerFactory.getLogger(ANTLRParserErrors::class.java)
    }
}
