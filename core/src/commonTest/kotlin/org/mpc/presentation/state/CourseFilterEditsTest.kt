package org.mpc.presentation.state

import de.infix.testBalloon.framework.core.testSuite
import org.mpc.domain.model.CourseDay
import org.mpc.domain.model.CourseFilter
import org.mpc.domain.model.CoursePeriod
import org.mpc.domain.model.CourseTime
import org.mpc.domain.model.SlotMatch
import kotlin.test.assertEquals

private val math = CourseFilter.Department("數學系")
private val three = CourseFilter.Credits(3.0)
private val monday1 = CourseTime(CourseDay.MONDAY, CoursePeriod.ONE)
private val tuesday2 = CourseTime(CourseDay.TUESDAY, CoursePeriod.TWO)

val courseFilterEditsTests by testSuite {
    test("adding keeps one copy and toggling flips presence") {
        assertEquals(listOf(math), listOf(math).withFilter(math))
        assertEquals(listOf(math, three), listOf(math).toggling(three))
        assertEquals(listOf(three), listOf(math, three).toggling(math))
    }

    test("the time-slot filter is replaced in place, appended when new, and dropped when empty") {
        val first = CourseFilter.Schedule(setOf(monday1), SlotMatch.FITS_WITHIN)
        val second = CourseFilter.Schedule(setOf(tuesday2), SlotMatch.FITS_WITHIN)
        assertEquals(listOf(math, first), listOf(math).withSchedule(setOf(monday1), SlotMatch.FITS_WITHIN))
        assertEquals(listOf(second, math), listOf(first, math).withSchedule(setOf(tuesday2), SlotMatch.FITS_WITHIN))
        assertEquals(listOf(math), listOf(first, math).withSchedule(emptySet(), SlotMatch.FITS_WITHIN))
    }
}
