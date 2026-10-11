package org.splashform.grammarUtils.antlr

/**
 * Created by pieter.bos on 19/10/15.
 */
interface IANTLRParserErrors {

    fun errors(): MutableList<ANTLRParserMessage>

    fun warnings(): MutableList<ANTLRParserMessage>

    fun hasNoMessages(): Boolean

    fun hasNoErrors(): Boolean

    fun hasErrors(): Boolean

    fun hasWarnings(): Boolean
}
