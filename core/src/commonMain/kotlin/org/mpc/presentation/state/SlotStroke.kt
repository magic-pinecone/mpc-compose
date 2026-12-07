package org.mpc.presentation.state

import org.mpc.domain.model.CourseDay
import org.mpc.domain.model.CourseTime

/** The days a slot picker shows by default, and with 全週. */
public val WEEKDAYS: List<CourseDay> = CourseDay.entries.filter { it != CourseDay.UNKNOWN && it.order <= CourseDay.FRIDAY.order }
public val FULL_WEEK: List<CourseDay> = CourseDay.entries.filter { it != CourseDay.UNKNOWN }

/** One tap or drag across a slot picker: the first slot touched decides whether the whole stroke adds or removes. */
public class SlotStroke(
    private val base: Set<CourseTime>,
    first: CourseTime,
) {
    private val adding = first !in base
    private val painted = mutableSetOf(first)

    public val result: Set<CourseTime> get() = if (adding) base + painted else base - painted

    /** Adds [slot] to the stroke; false if the stroke already crossed it. */
    public fun paint(slot: CourseTime): Boolean = painted.add(slot)
}
