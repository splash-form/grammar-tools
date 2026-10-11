package org.splashform.grammarUtils.antlr

import java.util.stream.Collectors
import kotlin.collections.HashMap
import kotlin.collections.MutableList

open class MultiSyntaxErrorCollector : IANTLRParserErrors {
    // ------------------ Access ------------------

    override fun errors(): MutableList<ANTLRParserMessage> {
        return errorTable.values
            .stream()
            .flatMap<ANTLRParserMessage?> { x: IANTLRParserErrors? -> x!!.errors().stream() }
            .collect(Collectors.toList())
    }

    override fun warnings(): MutableList<ANTLRParserMessage> {
        return errorTable.values
            .stream()
            .flatMap<ANTLRParserMessage?> { x: IANTLRParserErrors? -> x!!.warnings().stream() }
            .collect(Collectors.toList())
    }

    override fun hasNoErrors(): Boolean {
        return errorTable.values.stream().allMatch { obj: IANTLRParserErrors? -> obj!!.hasNoErrors() }
    }

    override fun hasErrors(): Boolean {
        return errorTable.values.stream().anyMatch { obj: IANTLRParserErrors? -> obj!!.hasErrors() }
    }

    override fun hasWarnings(): Boolean {
        return errorTable.values.stream().anyMatch { obj: IANTLRParserErrors? -> obj!!.hasWarnings() }
    }

    override fun hasNoMessages(): Boolean {
        return errorTable.values.stream().allMatch { obj: IANTLRParserErrors? -> obj!!.hasNoMessages() }
    }

    // ------------------ Implementation ------------------
    protected val errorTable: HashMap<String?, IANTLRParserErrors?> = HashMap<String?, IANTLRParserErrors?>()
}
