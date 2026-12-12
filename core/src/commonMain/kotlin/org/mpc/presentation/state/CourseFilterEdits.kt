package org.mpc.presentation.state

import org.mpc.domain.model.CourseFilter
import org.mpc.domain.model.CourseTime
import org.mpc.domain.model.SlotMatch

// Edits to a list of filters, shared by CourseSearchViewModel and UIs that edit a draft before applying it.

/** Appends [filter] unless it's already there. */
public fun List<CourseFilter>.withFilter(filter: CourseFilter): List<CourseFilter> = if (filter in this) this else this + filter

public fun List<CourseFilter>.withoutFilter(filter: CourseFilter): List<CourseFilter> = this - filter

/** Adds [filter] if it's absent, otherwise removes it. */
public fun List<CourseFilter>.toggling(filter: CourseFilter): List<CourseFilter> = if (filter in this) withoutFilter(filter) else withFilter(filter)

/** Replaces the time-slot filter in place (so its chip keeps its position), adds it at the end, or removes it when [slots] is empty. */
public fun List<CourseFilter>.withSchedule(
    slots: Set<CourseTime>,
    match: SlotMatch,
): List<CourseFilter> {
    val position = indexOfFirst { it is CourseFilter.Schedule }
    val others = filterNot { it is CourseFilter.Schedule }
    return when {
        slots.isEmpty() -> others
        position < 0 -> others + CourseFilter.Schedule(slots, match)
        else -> others.toMutableList().apply { add(position, CourseFilter.Schedule(slots, match)) }
    }
}
