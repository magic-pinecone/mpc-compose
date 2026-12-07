package org.mpc.data.mapper.dto

import co.touchlab.kermit.Logger
import org.mpc.data.dto.CourseDetailDto
import org.mpc.data.dto.CourseDto
import org.mpc.data.dto.CourseResultDto
import org.mpc.data.dto.CourseTypeDto
import org.mpc.data.dto.DistributionConditionDto
import org.mpc.data.dto.PasswordCardTypeDto
import org.mpc.domain.model.CourseDay
import org.mpc.domain.model.CourseDetail
import org.mpc.domain.model.CoursePeriod
import org.mpc.domain.model.CourseResult
import org.mpc.domain.model.CourseSerialNo
import org.mpc.domain.model.CourseSummary
import org.mpc.domain.model.CourseTime
import org.mpc.domain.model.CourseType
import org.mpc.domain.model.DistributionCondition
import org.mpc.domain.model.PasswordCardType

public fun CourseResultDto.toDomain(): CourseResult = CourseResult(
    lastUpdated = lastUpdated,
    semester = "$academicYear-$semester",
    courses = courses.map { it.toDomain() },
)

public fun CourseDto.toDomain(): CourseSummary = CourseSummary(
    serialNo = CourseSerialNo(serialNo),
    classNo = classNo,
    title = title,
    credit = credit,
    passwordCard = passwordCard.toDomain(),
    teachers = teachers,
    classTimes =
    classTimes.mapNotNull { rawTime ->
        rawTime.toCourseTimeOrNull().also { parsed ->
            if (parsed == null) {
                Logger.w { "Ignoring invalid course time $parsed" }
            }
        }
    },
    limitCnt = limitCnt,
    admitCnt = admitCnt,
    waitCnt = waitCnt,
    collegeName = collegeName,
    departmentName = departmentName,
    courseType = courseType.toDomain(),
    detailUrl = detailUrl,
)

private fun String.toCourseTimeOrNull(): CourseTime? {
    val parts = split("-", limit = 2)
    return if (parts.size == 2) {
        val day = CourseDay.entries.firstOrNull { it.code == parts[0] }
        val period = CoursePeriod.entries.firstOrNull { it.description == parts[1] }

        if (day != null && period != null) {
            CourseTime(day = day, period = period)
        } else {
            null
        }
    } else {
        null
    }
}

public fun PasswordCardTypeDto.toDomain(): PasswordCardType = when (this) {
    PasswordCardTypeDto.ALL -> PasswordCardType.ALL
    PasswordCardTypeDto.OPTIONAL -> PasswordCardType.OPTIONAL
    PasswordCardTypeDto.NONE -> PasswordCardType.NONE
}

public fun CourseTypeDto.toDomain(): CourseType = when (this) {
    CourseTypeDto.REQUIRED -> CourseType.REQUIRED
    CourseTypeDto.ELECTIVE -> CourseType.ELECTIVE
    CourseTypeDto.UNKNOWN -> CourseType.UNKNOWN
}

public fun CourseDetailDto.toDomain(): CourseDetail = CourseDetail(
    serialNo = serialNo,
    objectives = objectives.orEmpty(),
    content = content.orEmpty(),
    books = books.orEmpty(),
    teachingMethod = teachingMethod.orEmpty(),
    gradingPolicy = gradingPolicy.orEmpty(),
    distributionConditions = distributionConditions.orEmpty()
        .map { it.toDomain() }
        .filter { it.rule.isNotBlank() },
)

// A condition without a priority sorts after the numbered ones.
public fun DistributionConditionDto.toDomain(): DistributionCondition = DistributionCondition(
    priority = priority ?: Int.MAX_VALUE,
    rule = rule.orEmpty().trim(),
)
