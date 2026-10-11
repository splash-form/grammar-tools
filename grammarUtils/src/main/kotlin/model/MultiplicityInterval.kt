package org.splashform.grammarUtils.model

/**
 * Integer interval, used for representing cardinality, occurrences etc.
 *
 * Converted from Eiffel MULTIPLICITY_INTERVAL class.
 */
class MultiplicityInterval : ProperInterval<Int> {

    // ------------ Definitions ------------

    companion object {
        const val MULTIPLICITY_RANGE_MARKER: String = ".."
        const val MULTIPLICITY_UNBOUNDED_MARKER: Char = '*'

        /**
         * Make an open interval from 0 to +infinity
         */
        fun makeOpen(): MultiplicityInterval {
            val interval = MultiplicityInterval()
            interval.lower = 0
            interval.lowerIncluded = true
            interval.upperUnbounded = true

            check(interval.lower == 0) { "Lower_set" }
            check(interval.upperUnbounded) { "Upper_unbounded" }
            check(interval.isOpen) { "open" }
            return interval
        }

        /**
         * Make an interval representing optionality, i.e. 0..1
         */
        fun makeOptional(): MultiplicityInterval {
            val interval = MultiplicityInterval()
            interval.lower = 0
            interval.upper = 1
            interval.lowerIncluded = true
            interval.upperIncluded = true

            check(interval.lower == 0) { "Lower_set" }
            check(interval.upper == 1) { "Upper_set" }
            check(!interval.upperUnbounded) { "Upper_bounded" }
            check(interval.isOptional) { "optional" }
            return interval
        }

        /**
         * Make an interval representing mandatoriness, i.e. 1..1
         */
        fun makeMandatory(): MultiplicityInterval {
            val interval = MultiplicityInterval()
            interval.lower = 1
            interval.upper = 1
            interval.lowerIncluded = true
            interval.upperIncluded = true

            check(interval.lower == 1) { "Lower_set" }
            check(interval.upper == 1) { "Upper_set" }
            check(!interval.upperUnbounded) { "Upper_bounded" }
            check(interval.isMandatory) { "mandatory" }
            return interval
        }

        /**
         * Make an interval representing prohibition, i.e. 0..0
         */
        fun makeProhibited(): MultiplicityInterval {
            val interval = MultiplicityInterval()
            interval.lower = 0
            interval.upper = 0
            interval.lowerIncluded = true
            interval.upperIncluded = true

            check(interval.lower == 0) { "Lower_set" }
            check(interval.upper == 0) { "Upper_set" }
            check(!interval.upperUnbounded) { "Upper_bounded" }
            check(interval.isProhibited) { "prohibited" }
            return interval
        }

        /**
         * Make from a string of the form "n..m" or just "n", where n and m are integers, or m may be '*'
         */
        fun makeFromString(aStr: String): MultiplicityInterval {
            require(validMultiplicityString(aStr)) { "valid_multiplicity_string" }

            val multStr = aStr.replace(" ", "")

            val delimPos = multStr.indexOf(MULTIPLICITY_RANGE_MARKER)

            return when {
                // n..m case
                delimPos > 0 -> {
                    val aLower = multStr.substring(0, delimPos).toInt()
                    if (multStr.last() == MULTIPLICITY_UNBOUNDED_MARKER) {
                        makeUpperUnbounded(aLower)
                    } else {
                        val anUpper = multStr.substring(delimPos + MULTIPLICITY_RANGE_MARKER.length).toInt()
                        makeBounded(aLower, anUpper)
                    }
                }
                // * case
                multStr.first() == MULTIPLICITY_UNBOUNDED_MARKER -> {
                    makeUpperUnbounded(0)
                }
                // m (single integer) case
                else -> {
                    val aLower = multStr.toInt()
                    makeBounded(aLower, aLower)
                }
            }
        }

        /**
         * Make with both limits set
         */
        fun makeBounded(aLower: Int, anUpper: Int): MultiplicityInterval {
            require(aLower <= anUpper) { "Valid_order: lower must be <= upper" }

            val interval = MultiplicityInterval()
            interval.lower = aLower
            interval.upper = anUpper
            interval.lowerIncluded = true
            interval.upperIncluded = true

            check(interval.lower == aLower) { "Lower_set" }
            check(interval.upper == anUpper) { "Upper_set" }
            check(!interval.upperUnbounded) { "Bounded_upper" }
            return interval
        }

        /**
         * Make an interval from [aLower] to +infinity
         */
        fun makeUpperUnbounded(aLower: Int): MultiplicityInterval {
            val interval = MultiplicityInterval()
            interval.lower = aLower
            interval.lowerIncluded = true
            interval.upperUnbounded = true

            check(interval.lower == aLower) { "Lower_set" }
            check(interval.upperUnbounded) { "Upper_unbounded" }
            return interval
        }

        /**
         * Make a point interval (single value)
         */
        fun makePoint(aValue: Int): MultiplicityInterval {
            return makeBounded(aValue, aValue)
        }

        /**
         * Make from a standard Interval<Int>
         */
        fun makeFromInterval(anInt: Interval<Int>): MultiplicityInterval {
            val interval = MultiplicityInterval()
            interval.lower = anInt.lower
            interval.upper = anInt.upper
            interval.upperIncluded = anInt.upperIncluded
            interval.upperUnbounded = anInt.upperUnbounded
            interval.lowerIncluded = true
            return interval
        }

        /**
         * Check if string is in form "n..m" where n and m are integers or m may be '*'
         */
        fun validMultiplicityString(aStr: String): Boolean {
            // For the moment, just assume valid
            return true
        }
    }

    // ------------ Initialisation ------------

    /**
     * Private constructor - use companion object factory methods
     */
    private constructor() : super() {
        // Reset to default bounded state
        lowerUnbounded = false
        upperUnbounded = false
        lowerIncluded = true
    }

    // ------------ Status Report ------------

    /**
     * True if this interval imposes no constraints, i.e. is set to 0..*
     */
    val isOpen: Boolean
        get() = lower == 0 && upperUnbounded

    /**
     * True if this interval has an upper bound greater than 1
     */
    val isMultiple: Boolean
        get() = upperUnbounded || (upper ?: 0) > 1

    /**
     * True if this interval expresses optionality, i.e. 0..1
     */
    val isOptional: Boolean
        get() = lower == 0 && upper == 1

    /**
     * True if this interval expresses mandation, i.e. 1..1
     */
    val isMandatory: Boolean
        get() = lower == 1 && upper == 1

    /**
     * True if this interval is set to 0..0
     */
    val isProhibited: Boolean
        get() = lower == 0 && upper == 0 && !lowerUnbounded && !upperUnbounded

    // ------------ Modification ------------

    /**
     * Reset lower to [aLower]
     */
    fun setLower(aLower: Int) {
        require(aLower >= 0) { "Lower_valid: lower must be >= 0" }
        lower = aLower
        lowerUnbounded = false
    }

    /**
     * Reset upper to [anUpper]
     */
    fun setUpper(anUpper: Int) {
        require(anUpper >= 0) { "Upper_valid: upper must be >= 0" }
        upper = anUpper
        upperUnbounded = false
    }

    // ------------ Operations ------------

    /**
     * Generate the outer interval of Current and [other]
     */
    fun union(other: MultiplicityInterval) {
        if (upperUnbounded || other.upperUnbounded) {
            upperUnbounded = true
        } else {
            upper = maxOf(upper ?: 0, other.upper ?: 0)
        }
        lower = minOf(lower ?: 0, other.lower ?: 0)
    }

    /**
     * Generate the interval resulting from sum(lower, other.lower)..sum(upper, other.upper)
     */
    fun add(other: MultiplicityInterval) {
        if (upperUnbounded || other.upperUnbounded) {
            upperUnbounded = true
        } else {
            upper = (upper ?: 0) + (other.upper ?: 0)
        }
        lower = (lower ?: 0) + (other.lower ?: 0)
    }

    // ------------ Output ------------

    /**
     * Output a UML-style string of the form 0..1, 0..*, 1..3 etc
     */
    override fun asString(): String {
        return when {
            upperUnbounded -> "${lower}$MULTIPLICITY_RANGE_MARKER$MULTIPLICITY_UNBOUNDED_MARKER"
            !isPoint -> "${lower}$MULTIPLICITY_RANGE_MARKER${upper}"
            else -> "$lower"
        }
    }

    /**
     * Output a simplified PERL regex style quantifier of the form:
     * - 1..1 -> (nothing)
     * - 0..1 -> ?
     * - 0..* -> *
     * - 1..* -> +
     * - n..m -> +
     */
    fun asRegexQuantifier(): String {
        return when {
            isMandatory -> ""
            isOptional -> "?"
            lower == 0 -> "*"
            else -> "+"
        }
    }

    /**
     * Output a simplified quantifier text of the form:
     * - 1..1 -> single_mandatory
     * - 0..1 -> single_optional
     * - 0..* -> multiple_optional
     * - 1..* -> multiple_mandatory
     * - n..m -> multiple_mandatory
     */
    fun asQuantifierText(): String {
        return when {
            isMandatory -> "single_mandatory"
            isOptional -> "single_optional"
            lower == 0 -> "multiple_optional"
            else -> "multiple_mandatory"
        }
    }

    /**
     * Create a copy of this interval
     */
    fun copy(): MultiplicityInterval {
        return if (upperUnbounded) {
            makeUpperUnbounded(lower ?: 0)
        } else {
            makeBounded(lower ?: 0, upper ?: 0)
        }
    }

    init {
        // Invariant checks would go here if we wanted runtime validation
        // Lower_valid: lower >= 0
        // Lower_bounded: not lower_unbounded
        // Lower_included: lower_included
    }
}
