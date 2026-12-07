package org.mpc.domain.model

import kotlin.time.Instant

public data class CourseResult(
    val lastUpdated: Instant,
    val semester: String,
    val courses: List<CourseSummary>,
)

public data class CourseDetail(
    val serialNo: String,
    val objectives: String,
    val content: String,
    val books: String,
    val teachingMethod: String,
    val gradingPolicy: String,
    val distributionConditions: List<DistributionCondition>,
)

public data class DistributionCondition(
    val priority: Int,
    val rule: String,
)
