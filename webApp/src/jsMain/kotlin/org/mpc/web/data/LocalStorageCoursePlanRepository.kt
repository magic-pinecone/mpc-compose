package org.mpc.web.data

import kotlinx.browser.localStorage
import org.mpc.domain.model.CoursePlan
import org.mpc.domain.repository.CoursePlanRepository
import org.mpc.domain.repository.CourseRepository
import org.mpc.domain.share.ShareCode

/**
 * The Selection in localStorage, stored the way Lite stores it: a Share Code under Lite's key, so Selections
 * saved by Lite load here unchanged. Courses the catalog no longer has are dropped, as Lite does.
 */
internal class LocalStorageCoursePlanRepository(
    private val courseRepository: CourseRepository,
) : CoursePlanRepository {
    override suspend fun loadPlan(semester: String): CoursePlan {
        val code = localStorage.getItem(selectionKey(semester))?.trim().orEmpty()
        val serialNos = runCatching { ShareCode.decode(code) }.getOrDefault(emptyList())
        if (serialNos.isEmpty()) return CoursePlan(semester, emptyMap())

        val courses = courseRepository.fetchCoursesBySerialNo(semester, serialNos).courses
        return CoursePlan(semester, courses.associateBy { it.serialNo })
    }

    override suspend fun savePlan(plan: CoursePlan) {
        localStorage.setItem(selectionKey(plan.semester), ShareCode.encode(plan.selectedCourses.keys))
    }

    override suspend fun deletePlan(semester: String) {
        localStorage.removeItem(selectionKey(semester))
    }
}

/** Lite's key (course_selection_storage_web.dart). Serial Nos are reused across Semesters, so each has its own. */
internal fun selectionKey(semester: String): String = "magic_pinecone.course_selection.share_code.$semester"
