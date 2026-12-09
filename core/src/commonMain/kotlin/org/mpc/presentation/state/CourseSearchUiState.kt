package org.mpc.presentation.state

import org.mpc.domain.model.CourseFilter
import org.mpc.domain.model.CourseResult
import org.mpc.domain.model.CourseSummary

public data class CourseSearchUiState(
    val semester: String,
    val query: String,
    val filters: List<CourseFilter> = emptyList(),
    val suggestions: List<CourseFilter> = emptyList(),
    val filterOptions: CourseFilterOptions = CourseFilterOptions(),
    val result: CourseSearchResultUiState = CourseSearchResultUiState.Loading,
    val refresh: CatalogRefresh = CatalogRefresh.IDLE,
)

/** A re-download of a catalog that's already shown: the results stay up while it runs and if it fails. */
public enum class CatalogRefresh {
    IDLE,
    REFRESHING,
    FAILED,
}

public data class CourseFilterOptions(
    val teachers: List<String> = emptyList(),
    val departments: List<String> = emptyList(),
    val colleges: List<String> = emptyList(),
    val credits: List<Double> = emptyList(),
)

/** The choices the filter sheet offers for these courses, each sorted and listed once. */
public fun List<CourseSummary>.courseFilterOptions(): CourseFilterOptions = CourseFilterOptions(
    teachers = flatMap { it.teachers }.distinctNames(),
    departments = map { it.departmentName }.distinctNames(),
    colleges = map { it.collegeName }.distinctNames(),
    credits = map { it.credit }.distinct().sorted(),
)

private fun List<String>.distinctNames() = filter { it.isNotBlank() }.distinct().sorted()

public sealed interface CourseSearchResultUiState {
    public data object Loading : CourseSearchResultUiState

    public data class Success(
        val result: CourseResult,
    ) : CourseSearchResultUiState

    public data class Failure(
        val error: CourseSearchError,
    ) : CourseSearchResultUiState
}

public enum class CourseSearchError {
    NETWORK,
    INVALID_SEMESTER,
    UNKNOWN,
}
