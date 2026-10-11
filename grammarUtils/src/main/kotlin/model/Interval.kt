package org.splashform.grammarUtils.model

/**
 * Abstract generic class defining an interval (i.e. range) of a comparable type,
 * allowing half-ranges, i.e. with -infinity as lower limit or +infinity as upper limit.
 *
 * Converted from Eiffel INTERVAL class.
 */
abstract class Interval<T : Comparable<T>> {

    // ------------ Access ------------

    /**
     * Lower limit of interval
     */
    abstract val lower: T?

    /**
     * Upper limit of interval
     */
    abstract val upper: T?

    /**
     * Generate midpoint of limits
     */
    abstract val midpoint: T?

    // ------------ Status Report ------------

    /**
     * True if lower limit open, i.e. -infinity
     */
    abstract val lowerUnbounded: Boolean

    /**
     * True if upper limit open, i.e. +infinity
     */
    abstract val upperUnbounded: Boolean

    /**
     * True if lower limit point included in interval
     */
    abstract val lowerIncluded: Boolean

    /**
     * True if upper limit point included in interval
     */
    abstract val upperIncluded: Boolean

    /**
     * Is current interval a point (width = 0)?
     */
    abstract val isPoint: Boolean

    /**
     * True if interval is completely open
     */
    abstract val unbounded: Boolean

    // ------------ Comparison ------------

    /**
     * Does current interval have [v] between its bounds?
     */
    abstract fun has(v: T): Boolean

    /**
     * True if there is any overlap between intervals represented by Current and [other]
     */
    abstract fun intersects(other: Interval<T>): Boolean

    /**
     * Does current interval properly contain [other]? True if at least one limit of other
     * is strictly inside the limits of this interval
     */
    abstract fun contains(other: Interval<T>): Boolean

    /**
     * True if current object's interval is semantically same as [other]
     * even if the concrete types are different
     */
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is Interval<*>) return false

        @Suppress("UNCHECKED_CAST")
        val otherInterval = other as Interval<T>

        return lower == otherInterval.lower &&
                upper == otherInterval.upper &&
                upperIncluded == otherInterval.upperIncluded &&
                upperUnbounded == otherInterval.upperUnbounded &&
                lowerIncluded == otherInterval.lowerIncluded &&
                lowerUnbounded == otherInterval.lowerUnbounded
    }

    override fun hashCode(): Int {
        var result = lower?.hashCode() ?: 0
        result = 31 * result + (upper?.hashCode() ?: 0)
        result = 31 * result + upperIncluded.hashCode()
        result = 31 * result + upperUnbounded.hashCode()
        result = 31 * result + lowerIncluded.hashCode()
        result = 31 * result + lowerUnbounded.hashCode()
        return result
    }

    // ------------ Output ------------

    /**
     * String representation of the interval
     */
    abstract fun asString(): String

    override fun toString(): String = asString()
}
