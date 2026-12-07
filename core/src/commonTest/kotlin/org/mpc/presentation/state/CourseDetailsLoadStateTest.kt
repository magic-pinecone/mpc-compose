package org.mpc.presentation.state

import de.infix.testBalloon.framework.core.testSuite
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.test.runTest
import org.mpc.domain.model.CURRENT_SEMESTER
import org.mpc.domain.model.CourseDetail
import org.mpc.domain.model.CourseQuery
import org.mpc.domain.model.CourseResult
import org.mpc.domain.model.CourseSerialNo
import org.mpc.domain.repository.CourseRepository
import org.mpc.domain.schedule.scheduleCourse
import kotlin.test.assertEquals
import kotlin.time.Instant

private val calculus = scheduleCourse("10001", "微積分")
private val syllabus = CourseDetail("10001", "目標", "內容", "課本", "講授", "期中期末", emptyList())

private class FakeCourseRepository(
    private val detailFails: Boolean = false,
) : CourseRepository {
    private val catalog = CourseResult(Instant.fromEpochSeconds(0), CURRENT_SEMESTER, listOf(calculus))

    override suspend fun fetchAllCourses(semester: String) = catalog

    override suspend fun searchCourses(query: CourseQuery) = catalog

    override suspend fun fetchCoursesBySerialNo(
        semester: String,
        serialNos: List<CourseSerialNo>,
    ) = catalog.copy(courses = catalog.courses.filter { it.serialNo in serialNos })

    override suspend fun fetchCourseDetail(
        semester: String,
        serialNo: String,
    ): CourseDetail = if (detailFails) error("offline") else syllabus

    override fun observeCatalog(semester: String): Flow<CourseResult?> = flowOf(catalog)

    override suspend fun refreshCatalog(semester: String) = catalog
}

val courseDetailsLoadStateTests by testSuite {
    test("a known summary shows at once, then the syllabus") {
        runTest {
            val states = FakeCourseRepository().courseDetailsLoadStates(CURRENT_SEMESTER, "10001", calculus).toList()
            assertEquals(
                listOf(
                    CourseDetailsLoadState.Content(calculus),
                    CourseDetailsLoadState.Content(calculus, syllabus, isLoading = false),
                ),
                states,
            )
        }
    }

    test("without a summary the course is looked up in the catalog first") {
        runTest {
            val states = FakeCourseRepository().courseDetailsLoadStates(CURRENT_SEMESTER, "10001", null).toList()
            assertEquals(CourseDetailsLoadState.Loading, states.first())
            assertEquals(CourseDetailsLoadState.Content(calculus, syllabus, isLoading = false), states.last())
        }
    }

    test("a course the catalog doesn't have is unavailable") {
        runTest {
            val states = FakeCourseRepository().courseDetailsLoadStates(CURRENT_SEMESTER, "99999", null).toList()
            assertEquals(listOf(CourseDetailsLoadState.Loading, CourseDetailsLoadState.Unavailable), states)
        }
    }

    test("a failed syllabus keeps the summary") {
        runTest {
            val last = FakeCourseRepository(detailFails = true).courseDetailsLoadStates(CURRENT_SEMESTER, "10001", calculus).toList().last()
            assertEquals(CourseDetailsLoadState.Content(calculus, isLoading = false, supplementalLoadFailed = true), last)
        }
    }
}
