package org.mpc.data.dataSource

import org.mpc.data.dto.CourseDetailDto
import org.mpc.data.dto.CourseResultDto

public interface CourseDataSource {
    public suspend fun getAllCourses(semester: String): CourseResultDto

    public suspend fun getCourseDetails(
        semester: String,
        serialNo: String,
    ): CourseDetailDto
}
