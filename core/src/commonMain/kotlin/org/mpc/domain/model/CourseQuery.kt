package org.mpc.domain.model

public data class CourseQuery(
    val semester: String,
    val keyword: String = "",
    val filters: Set<CourseFilter> = emptySet(),
)
