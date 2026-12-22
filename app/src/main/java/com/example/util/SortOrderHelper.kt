package com.example.util

import kotlin.math.abs

/**
 * Double-precision fractional ordering with automatic gap rebalancing to prevent
 * floating-point collapse after repeated drag/reorder operations.
 */
object SortOrderHelper {
    const val STEP = 1000.0
    const val MIN_GAP = 1e-6

    /**
     * Computes a new sortOrder between [before] and [after].
     * Returns null when the gap collapsed below [MIN_GAP] and a full rebalance is required.
     */
    fun between(before: Double?, after: Double?): Double? = when {
        before == null && after == null -> STEP
        before == null -> (after ?: STEP) - STEP
        after == null -> before + STEP
        abs(after - before) < MIN_GAP -> null
        else -> before + (after - before) / 2.0
    }

    /**
     * Reassigns evenly spaced sortOrder values preserving current list order.
     */
    fun <T> rebalance(items: List<T>, updateOrder: (T, Double) -> T): List<T> {
        return items.mapIndexed { index, item ->
            updateOrder(item, (index + 1) * STEP)
        }
    }

    /**
     * Computes updated (item, newSortOrder) assignments after moving [fromIndex] to [toIndex].
     * Returns either a single-item fractional update or a full rebalanced list if gap collapsed.
     */
    fun <T> computeMove(
        items: List<T>,
        fromIndex: Int,
        toIndex: Int,
        orderOf: (T) -> Double,
    ): List<Pair<T, Double>> {
        if (items.size <= 1 || fromIndex == toIndex) return emptyList()
        if (fromIndex !in items.indices || toIndex !in items.indices) return emptyList()

        val reordered = items.toMutableList()
        val moved = reordered.removeAt(fromIndex)
        reordered.add(toIndex, moved)

        val before = reordered.getOrNull(toIndex - 1)?.let(orderOf)
        val after = reordered.getOrNull(toIndex + 1)?.let(orderOf)
        val candidate = between(before, after)

        return if (candidate != null) {
            listOf(moved to candidate)
        } else {
            reordered.mapIndexed { index, item -> item to (index + 1) * STEP }
        }
    }
}
