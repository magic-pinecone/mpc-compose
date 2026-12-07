package org.mpc.domain.model

public data class CoursePlan(
    val semester: String,
    val selectedCourses: Map<CourseSerialNo, CourseSummary>,
)

public fun CoursePlan.addCourse(course: CourseSummary): CoursePlan = copy(
    selectedCourses = selectedCourses + (course.serialNo to course),
)

public fun CoursePlan.removeCourse(course: CourseSummary): CoursePlan = copy(
    selectedCourses = selectedCourses - course.serialNo,
)
