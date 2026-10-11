package org.splashform.grammarUtils.model

/**
 * Generic class defining the proper interval form of Interval, i.e. intervals that
 * are not degenerate, i.e. intervals that have 2 sides or else are half-open.
 *
 * Converted from Eiffel PROPER_INTERVAL class.
 */
open class ProperInterval<T : Comparable<T>> : Interval<T> {

    // ------------ Properties ------------

    override var lower: T? = null
        protected set

    override var upper: T? = null
        protected set

    override var lowerUnbounded: Boolean = false
        protected set

    override var upperUnbounded: Boolean = false
        protected set

    override var lowerIncluded: Boolean = false
        protected set

    override var upperIncluded: Boolean = false
        protected set

    // ------------ Initialisation ------------

    /**
     * Default constructor - creates unbounded interval
     */
    constructor() {
        lowerUnbounded = true
        upperUnbounded = true

        check(lowerUnbounded && upperUnbounded) { "unbounded: lower and upper must be unbounded" }
    }

    /**
     * Make with both limits set to the same value (point interval)
     */
    constructor(value: T) {
        lower = value
        upper = value
        lowerIncluded = true
        upperIncluded = true

        check(lower == value) { "Lower_set" }
        check(upper == value) { "Upper_set" }
        check(lowerIncluded) { "lower_included_set" }
        check(upperIncluded) { "upper_included_set" }
        check(isPoint) { "Is_point" }
    }

    /**
     * Make with both limits set
     */
    constructor(aLower: T, anUpper: T, lowerIncludedFlag: Boolean, upperIncludedFlag: Boolean) {
        require(aLower <= anUpper) { "Valid_order: lower must be <= upper" }

        lower = aLower
        upper = anUpper
        lowerIncluded = lowerIncludedFlag
        upperIncluded = upperIncludedFlag

        check(lower == aLower) { "Lower_set" }
        check(upper == anUpper) { "Upper_set" }
        check(lowerIncluded == lowerIncludedFlag) { "lower_included_set" }
        check(upperIncluded == upperIncludedFlag) { "upper_included_set" }
    }

    /**
     * Protected constructor for subclass use
     */
    protected constructor(
        aLower: T?,
        anUpper: T?,
        aLowerUnbounded: Boolean,
        anUpperUnbounded: Boolean,
        aLowerIncluded: Boolean,
        anUpperIncluded: Boolean
    ) {
        lower = aLower
        upper = anUpper
        lowerUnbounded = aLowerUnbounded
        upperUnbounded = anUpperUnbounded
        lowerIncluded = aLowerIncluded
        upperIncluded = anUpperIncluded
    }

    // ------------ Access ------------

    override val midpoint: T?
        get() = null  // Cannot compute midpoint generically

    // ------------ Status Report ------------

    override val isPoint: Boolean
        get() = !lowerUnbounded && !upperUnbounded &&
                lower != null && upper != null &&
                lowerIncluded && upperIncluded &&
                lower == upper

    override val unbounded: Boolean
        get() = lowerUnbounded && upperUnbounded

    // ------------ Modification ------------

    /**
     * Reset upper to unbounded
     */
    fun setUpperUnbounded() {
        upperUnbounded = true
        check(upperUnbounded) { "upper_unbounded" }
    }

    /**
     * Reset lower to unbounded
     */
    fun setLowerUnbounded() {
        lowerUnbounded = true
        check(lowerUnbounded) { "lower_unbounded" }
    }

    // ------------ Comparison ------------

    override fun has(v: T): Boolean {
        return when {
            unbounded -> true
            lowerUnbounded -> {
                val u = upper
                u != null && (if (upperIncluded) v <= u else v < u)
            }
            upperUnbounded -> {
                val l = lower
                l != null && (if (lowerIncluded) v >= l else v > l)
            }
            else -> {
                val u = upper
                val l = lower
                u != null && l != null &&
                        (if (upperIncluded) v <= u else v < u) &&
                        (if (lowerIncluded) v >= l else v > l)
            }
        }
    }

    override fun intersects(other: Interval<T>): Boolean {
        // Either unbounded
        if (unbounded || other.unbounded) {
            return true
        }

        // At least one interval with lower unbounded
        if (lowerUnbounded) {
            return other.lowerUnbounded || (other.lower?.let { has(it) } ?: false)
        }

        // At least one interval with upper unbounded
        if (upperUnbounded) {
            return other.upperUnbounded || (other.upper?.let { has(it) } ?: false)
        }

        // Both intervals bounded
        return (other.lowerIncluded && other.lower?.let { has(it) } ?: false) ||
                (other.upperIncluded && other.upper?.let { has(it) } ?: false) ||
                (lowerIncluded && lower?.let { other.has(it) } ?: false) ||
                (upperIncluded && upper?.let { other.has(it) } ?: false)
    }

    override fun contains(other: Interval<T>): Boolean {
        // Unbounded contains any interval other than unbounded
        if (unbounded) {
            return !other.unbounded
        }

        // If lower unbounded, then other's upper has to be inside Current
        if (lowerUnbounded) {
            return !other.upperUnbounded && other.upper?.let { has(it) } ?: false
        }

        // If upper unbounded, then other's lower has to fit inside Current
        if (upperUnbounded) {
            return !other.lowerUnbounded && other.lower?.let { has(it) } ?: false
        }

        // If other.lower unbounded, then upper has to be inside other
        if (other.lowerUnbounded) {
            return !upperUnbounded && upper?.let { other.has(it) } ?: false
        }

        // If other.upper unbounded, then lower has to fit inside other
        if (other.upperUnbounded) {
            return !lowerUnbounded && lower?.let { other.has(it) } ?: false
        }

        // Both intervals are bounded
        val l = lower
        val u = upper
        val otherL = other.lower
        val otherU = other.upper

        return (l != null && u != null && other.has(l) && other.has(u)) ||
                (otherL != null && otherU != null && has(otherL) && has(otherU))
    }

    // ------------ Output ------------

    override fun asString(): String {
        val l = lower
        val u = upper

        return when {
            lowerUnbounded && u != null -> {
                if (upperIncluded) "<=$u" else "<$u"
            }
            upperUnbounded && l != null -> {
                if (lowerIncluded) ">=$l" else ">$l"
            }
            !isPoint && l != null && u != null -> {
                when {
                    lowerIncluded && upperIncluded -> "$l..$u"
                    lowerIncluded -> "$l..<$u"
                    upperIncluded -> ">$l..$u"
                    else -> ">$l..<$u"
                }
            }
            l != null -> "$l"
            else -> ""
        }
    }

    companion object {
        /**
         * Make with both limits set and included (most typical situation)
         */
        fun <T : Comparable<T>> makeBoundedIncluded(aLower: T, anUpper: T): ProperInterval<T> {
            require(aLower <= anUpper) { "Valid_order: lower must be <= upper" }
            return ProperInterval(aLower, anUpper, lowerIncludedFlag = true, upperIncludedFlag = true)
        }

        /**
         * Make an interval from -infinity to [anUpper]
         */
        fun <T : Comparable<T>> makeLowerUnbounded(anUpper: T, upperIncludedFlag: Boolean): ProperInterval<T> {
            return ProperInterval<T>(
                aLower = null,
                anUpper = anUpper,
                aLowerUnbounded = true,
                anUpperUnbounded = false,
                aLowerIncluded = false,
                anUpperIncluded = upperIncludedFlag
            )
        }

        /**
         * Make an interval from [aLower] to +infinity
         */
        fun <T : Comparable<T>> makeUpperUnbounded(aLower: T, lowerIncludedFlag: Boolean): ProperInterval<T> {
            return ProperInterval<T>(
                aLower = aLower,
                anUpper = null,
                aLowerUnbounded = false,
                anUpperUnbounded = true,
                aLowerIncluded = lowerIncludedFlag,
                anUpperIncluded = false
            )
        }

        /**
         * Make an unbounded interval from -infinity to +infinity
         */
        fun <T : Comparable<T>> makeUnbounded(): ProperInterval<T> {
            return ProperInterval()
        }
    }
}
