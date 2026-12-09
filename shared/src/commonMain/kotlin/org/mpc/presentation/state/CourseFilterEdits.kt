package org.mpc.presentation.state

import org.mpc.domain.model.CourseFilter
import org.mpc.domain.model.CourseTime
import org.mpc.domain.model.SlotMatch

/** Appends [filter] unless it's already there. */
fun List<CourseFilter>.withFilter(filter: CourseFilter): List<CourseFilter> = if (filter in this) this else this + filter

fun List<CourseFilter>.withoutFilter(filter: CourseFilter): List<CourseFilter> = this - filter

/** Replaces the time-slot filter in place (so its chip keeps its position), adds it at the end, or removes it when [slots] is empty. */
fun List<CourseFilter>.withSchedule(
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
