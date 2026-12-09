package org.mpc.domain.search

import org.mpc.domain.model.CourseDay
import org.mpc.domain.model.CourseSerialNo
import org.mpc.domain.model.CourseSummary
import org.mpc.domain.model.CourseTime

/** Filters that depend on the Selection rather than on the course alone, so they apply after [searchCourses]. */
public enum class SelectionFilter {
    /** Lite's 只顯示本頁可加入課表的課程, over the whole result instead of one page. */
    NO_CONFLICT,

    /** Lite's 只顯示已加入課表的課程. */
    SELECTED_ONLY,
}

/**
 * Keeps the courses that pass every one of [filters]. A course has no conflict when none of its class times is taken
 * by another selected course, so a selected course stays unless it clashes with the rest; a course without class
 * times never conflicts.
 */
public fun List<CourseSummary>.filterBySelection(
    filters: Set<SelectionFilter>,
    selected: Collection<CourseSummary>,
): List<CourseSummary> {
    if (filters.isEmpty()) return this
    val selectedSerialNos = selected.mapTo(mutableSetOf()) { it.serialNo }
    // Who holds each slot; a slot held by two selected courses conflicts for both of them.
    val holders: Map<CourseTime, Set<CourseSerialNo>> = selected
        .flatMap { course -> course.knownSlots().map { slot -> slot to course.serialNo } }
        .groupBy({ it.first }, { it.second })
        .mapValues { (_, serialNos) -> serialNos.toSet() }

    fun CourseSummary.conflicts() = knownSlots().any { slot -> holders[slot].orEmpty().any { it != serialNo } }

    return filter { course ->
        val passesSelected = SelectionFilter.SELECTED_ONLY !in filters || course.serialNo in selectedSerialNos
        val passesConflict = SelectionFilter.NO_CONFLICT !in filters || !course.conflicts()
        passesSelected && passesConflict
    }
}

private fun CourseSummary.knownSlots(): List<CourseTime> = classTimes.filter { it.day != CourseDay.UNKNOWN }
