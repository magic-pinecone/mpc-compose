package org.mpc.presentation.formatting

import org.mpc.domain.model.CourseDay
import org.mpc.domain.model.CourseSummary
import org.mpc.domain.model.CourseTime

public fun Double.creditLabel(): String = toString().removeSuffix(".0")

public fun CourseSummary.scheduleDescription(): String {
    val scheduleSlots = classTimes
        .filter { time -> time.day != CourseDay.UNKNOWN }
        .distinct()
        .sortedWith(compareBy<CourseTime> { time -> time.day.order }.thenBy { time -> time.period.order })
    if (scheduleSlots.isEmpty()) return "未提供上課時間"

    return scheduleSlots.joinToString("、") { time ->
        "${time.day.code}-${time.period.description}"
    }
}

/** The course card's second line: class number, credits and teachers. */
public fun CourseSummary.primaryMetadataText(): String {
    val instructorText = teachers.filter { it.isNotBlank() }.joinToString("、").ifBlank { "未提供授課教師" }
    return listOf(classNo, "${credit.creditLabel()} 學分", instructorText)
        .filter { it.isNotBlank() }
        .joinToString(" · ")
}

public fun CourseSummary.departmentText(): String = "$collegeName / $departmentName"

public fun CourseSummary.enrollmentText(): String = if (waitCnt > 0) {
    "$admitCnt / $limitCnt · 候補 $waitCnt"
} else {
    "$admitCnt / $limitCnt"
}

public fun CourseSummary.selectionActionDescription(isSelected: Boolean): String = if (isSelected) {
    "從課表移除 $title"
} else {
    "加入課表 $title"
}
