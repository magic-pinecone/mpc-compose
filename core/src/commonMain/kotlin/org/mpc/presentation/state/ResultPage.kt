package org.mpc.presentation.state

/** Lite's page size: enough to scan, few enough cards to render quickly on a phone. */
public const val RESULT_PAGE_SIZE: Int = 50

/**
 * One page of a result list. [index] counts from 0 and is already clamped, so a page past the end (the list shrank
 * under it) shows the last page instead of an empty one.
 */
public data class ResultPage<T>(
    val items: List<T>,
    val index: Int,
    val pageCount: Int,
    val total: Int,
    /** 1-based position of the first item, or 0 when the list is empty. */
    val firstNumber: Int,
    val lastNumber: Int,
) {
    val hasPrevious: Boolean get() = index > 0
    val hasNext: Boolean get() = index < pageCount - 1
}

public fun <T> List<T>.page(
    index: Int,
    size: Int = RESULT_PAGE_SIZE,
): ResultPage<T> {
    require(size > 0) { "Page size must be positive: $size" }
    val pageCount = (this.size + size - 1) / size
    val clamped = index.coerceIn(0, maxOf(pageCount - 1, 0))
    val from = clamped * size
    val to = minOf(from + size, this.size)
    return ResultPage(
        items = subList(from, to),
        index = clamped,
        pageCount = pageCount,
        total = this.size,
        firstNumber = if (isEmpty()) 0 else from + 1,
        lastNumber = to,
    )
}
