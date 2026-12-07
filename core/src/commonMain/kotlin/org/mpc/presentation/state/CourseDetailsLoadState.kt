package org.mpc.presentation.state

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import org.mpc.domain.model.CourseDetail
import org.mpc.domain.model.CourseSerialNo
import org.mpc.domain.model.CourseSummary
import org.mpc.domain.repository.CourseRepository
import org.mpc.presentation.viewModel.rethrowIfCancellationOrFatal

public sealed interface CourseDetailsLoadState {
    public data object Loading : CourseDetailsLoadState

    /** The course isn't in this Semester's catalog, or the catalog couldn't load. */
    public data object Unavailable : CourseDetailsLoadState

    /**
     * The summary is known. [detail] (the syllabus) arrives later; [supplementalLoadFailed] means it couldn't
     * load, while the summary still shows.
     */
    public data class Content(
        val summary: CourseSummary,
        val detail: CourseDetail? = null,
        val isLoading: Boolean = true,
        val supplementalLoadFailed: Boolean = false,
    ) : CourseDetailsLoadState
}

/**
 * Loads a course for the details sheet: the summary first (from [knownSummary] when the caller has it, otherwise
 * from the catalog), then the syllabus. Collect it again to retry.
 */
public fun CourseRepository.courseDetailsLoadStates(
    semester: String,
    serialNumber: String,
    knownSummary: CourseSummary?,
): Flow<CourseDetailsLoadState> = flow {
    val summary = knownSummary ?: run {
        emit(CourseDetailsLoadState.Loading)
        runCatching { fetchCoursesBySerialNo(semester, listOf(CourseSerialNo(serialNumber))).courses.singleOrNull() }
            .onFailure { it.rethrowIfCancellationOrFatal() }
            .getOrNull()
    }
    if (summary == null) {
        emit(CourseDetailsLoadState.Unavailable)
        return@flow
    }

    emit(CourseDetailsLoadState.Content(summary))
    val loaded = runCatching { fetchCourseDetail(semester, serialNumber) }
        .onFailure { it.rethrowIfCancellationOrFatal() }
        .fold(
            onSuccess = { detail -> CourseDetailsLoadState.Content(summary, detail, isLoading = false) },
            onFailure = { CourseDetailsLoadState.Content(summary, isLoading = false, supplementalLoadFailed = true) },
        )
    emit(loaded)
}
