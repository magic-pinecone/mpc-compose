package org.mpc.data.dataSource

import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.plugins.ResponseException
import io.ktor.client.request.get
import io.ktor.http.HttpStatusCode
import io.ktor.http.isSuccess
import org.mpc.data.dto.CourseDetailDto
import org.mpc.data.dto.CourseResultDto

@ContributesBinding(AppScope::class)
@Inject
public class StaticRemoteCourseDataSource(
    private val httpClient: HttpClient,
) : CourseDataSource {
    override suspend fun getAllCourses(semester: String): CourseResultDto {
        // TODO: verify semester
        return httpClient
            .get("https://raw.githubusercontent.com/magic-pinecone/magic-pinecone-lite/refs/heads/$semester/courses.json")
            .body<CourseResultDto>()
    }

    override suspend fun getCourseDetails(
        semester: String,
        serialNo: String,
    ): CourseDetailDto {
        // TODO: verify semester and serialNo
        val response = httpClient.get(
            "https://raw.githubusercontent.com/magic-pinecone/magic-pinecone-lite/refs/heads/$semester/detail/$serialNo.json",
        )
        return when {
            // The pipeline writes no file when the course page has no syllabus (about one course in eight), so a
            // missing file is a course without one, as Lite treats it, not a failure.
            response.status == HttpStatusCode.NotFound -> CourseDetailDto(serialNo = serialNo)

            // Otherwise an error page would reach the JSON decoder and fail there with a confusing message.
            !response.status.isSuccess() -> throw ResponseException(response, "Course detail request failed: ${response.status}")

            else -> response.body<CourseDetailDto>()
        }
    }
}
