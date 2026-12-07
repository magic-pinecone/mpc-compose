package org.mpc.presentation.formatting

import de.infix.testBalloon.framework.core.testSuite
import org.mpc.domain.schedule.scheduleCourse
import kotlin.test.assertEquals

val courseCardTextTests by testSuite {
    test("metadata joins class number, credits and teachers") {
        val course = scheduleCourse("10001", "微積分").copy(classNo = "MA1013-A", teachers = listOf("蔡昇甫", " "))
        assertEquals("MA1013-A · 3 學分 · 蔡昇甫", course.primaryMetadataText())
    }

    test("a course without teachers says so") {
        assertEquals("01 · 3 學分 · 未提供授課教師", scheduleCourse("10001", "微積分").primaryMetadataText())
    }

    test("enrollment shows the waitlist only when there is one") {
        val course = scheduleCourse("10001", "微積分").copy(admitCnt = 50, limitCnt = 50)
        assertEquals("50 / 50", course.enrollmentText())
        assertEquals("50 / 50 · 候補 3", course.copy(waitCnt = 3).enrollmentText())
    }
}
