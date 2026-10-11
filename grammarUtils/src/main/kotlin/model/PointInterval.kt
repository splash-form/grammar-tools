package org.splashform.grammarUtils.model

/**
 * Form of Interval that represents point (i.e. 'degenerate') intervals.
 *
 * Converted from Eiffel POINT_INTERVAL class.
 */
class PointInterval<T : Comparable<T>> : Interval<T> {

    // ------------ Properties ------------

    private val value: T

    // ------------ Initialisation ------------

    /**
     * Make with both limits set to the same value
     */
    constructor(aValue: T) {
        value = aValue

        check(lower == aValue) { "Lower_set" }
        check(upper == aValue) { "Upper_set" }
        check(lowerIncluded) { "lower_included_set" }
        check(upperIncluded) { "upper_included_set" }
        check(isPoint) { "Is_point" }
    }

    // ------------ Access ------------

    override val lower: T
        get() = value

    override val upper: T
        get() = value

    override val midpoint: T
        get() = value

    // ------------ Status Report ------------

    override val lowerUnbounded: Boolean
        get() = false

    override val upperUnbounded: Boolean
        get() = false

    override val lowerIncluded: Boolean
        get() = true

    override val upperIncluded: Boolean
        get() = true

    override val isPoint: Boolean
        get() = true

    override val unbounded: Boolean
        get() = false

    // ------------ Comparison ------------

    override fun has(v: T): Boolean {
        return value == v
    }

    override fun intersects(other: Interval<T>): Boolean {
        return other.has(value)
    }

    override fun contains(other: Interval<T>): Boolean {
        return this == other
    }

    // ------------ Output ------------

    override fun asString(): String {
        return value.toString()
    }
}
