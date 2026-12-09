package org.mpc.domain.search

import de.infix.testBalloon.framework.core.testSuite
import org.mpc.domain.model.CourseDay
import org.mpc.domain.model.CoursePeriod
import org.mpc.domain.model.CourseSerialNo
import org.mpc.domain.model.CourseSummary
import org.mpc.domain.model.CourseTime
import org.mpc.domain.model.CourseType
import org.mpc.domain.model.PasswordCardType
import kotlin.test.assertEquals

private fun course(
    serialNo: String,
    vararg classTimes: CourseTime,
) = CourseSummary(
    serialNo = CourseSerialNo(serialNo),
    classNo = "01",
    title = serialNo,
    credit = 3.0,
    passwordCard = PasswordCardType.NONE,
    teachers = emptyList(),
    classTimes = classTimes.toList(),
    limitCnt = 50,
    admitCnt = 0,
    waitCnt = 0,
    collegeName = "理學院",
    departmentName = "數學系",
    courseType = CourseType.REQUIRED,
    detailUrl = "",
)

private val monday1 = CourseTime(CourseDay.MONDAY, CoursePeriod.ONE)
private val monday2 = CourseTime(CourseDay.MONDAY, CoursePeriod.TWO)
private val tuesday1 = CourseTime(CourseDay.TUESDAY, CoursePeriod.ONE)
private val unknownTime = CourseTime(CourseDay.UNKNOWN, CoursePeriod.ONE)

private val calculus = course("10001", monday1, monday2)
private val algebra = course("10002", monday2)
private val physics = course("10003", tuesday1)
private val seminar = course("10004")
private val unscheduled = course("10005", unknownTime)
private val results = listOf(calculus, algebra, physics, seminar, unscheduled)

private fun List<CourseSummary>.serials() = map { it.serialNo.value }

val selectionFilterTests by testSuite {
    test("no filters keep every course") {
        assertEquals(results, results.filterBySelection(emptySet(), selected = listOf(calculus)))
    }

    test("no conflict hides courses sharing a slot with the Selection, but keeps the selected course itself") {
        val shown = results.filterBySelection(setOf(SelectionFilter.NO_CONFLICT), selected = listOf(calculus))
        assertEquals(listOf("10001", "10003", "10004", "10005"), shown.serials())
    }

    test("selected courses that clash with each other both count as conflicts") {
        val shown = results.filterBySelection(setOf(SelectionFilter.NO_CONFLICT), selected = listOf(calculus, algebra))
        assertEquals(listOf("10003", "10004", "10005"), shown.serials())
    }

    test("selected only keeps the selected courses in result order") {
        val shown = results.filterBySelection(setOf(SelectionFilter.SELECTED_ONLY), selected = listOf(physics, calculus))
        assertEquals(listOf("10001", "10003"), shown.serials())
    }

    test("both filters together keep selected courses without a clash") {
        val shown = results.filterBySelection(
            SelectionFilter.entries.toSet(),
            selected = listOf(calculus, algebra, physics),
        )
        assertEquals(listOf("10003"), shown.serials())
    }
}
