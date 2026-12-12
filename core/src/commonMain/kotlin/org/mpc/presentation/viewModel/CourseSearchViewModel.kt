package org.mpc.presentation.viewModel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import co.touchlab.kermit.Logger
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesIntoMap
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.binding
import dev.zacsweers.metrox.viewmodel.ViewModelKey
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.mpc.domain.model.CURRENT_SEMESTER
import org.mpc.domain.model.CourseFilter
import org.mpc.domain.model.CourseQuery
import org.mpc.domain.model.CourseResult
import org.mpc.domain.model.CourseSummary
import org.mpc.domain.repository.CourseRepository
import org.mpc.domain.search.searchCourses
import org.mpc.domain.search.suggestCourseFilters
import org.mpc.presentation.state.CatalogRefresh
import org.mpc.presentation.state.CourseSearchError
import org.mpc.presentation.state.CourseSearchResultUiState
import org.mpc.presentation.state.CourseSearchUiState
import org.mpc.presentation.state.courseFilterOptions
import org.mpc.presentation.state.withFilter
import org.mpc.presentation.state.withoutFilter

@Inject
@ViewModelKey
@ContributesIntoMap(
    scope = AppScope::class,
    binding = binding<ViewModel>(),
)
public class CourseSearchViewModel(
    private val courseRepository: CourseRepository,
) : ViewModel() {
    private val _uiState: MutableStateFlow<CourseSearchUiState> =
        MutableStateFlow(
            CourseSearchUiState(semester = CURRENT_SEMESTER, query = ""),
        )

    public val uiState: StateFlow<CourseSearchUiState> = _uiState.asStateFlow()

    private var catalog: CourseResult? = null
    private var catalogJob: Job? = null

    init {
        onSearch()
    }

    public fun updateQuery(
        semester: String,
        query: String,
    ) {
        _uiState.update {
            it.copy(semester = semester, query = query).withSuggestions(catalog)
        }
    }

    public fun addFilter(filter: CourseFilter) {
        updateFilters { filters -> filters.withFilter(filter) }
    }

    public fun pickSuggestion(filter: CourseFilter) {
        _uiState.update { it.copy(query = "") }
        addFilter(filter)
    }

    public fun removeFilter(filter: CourseFilter) {
        updateFilters { filters -> filters.withoutFilter(filter) }
    }

    public fun clearFilters() {
        updateFilters { emptyList() }
    }

    /** Replaces every filter at once, as a UI that edits a draft applies it. */
    public fun setFilters(filters: List<CourseFilter>) {
        if (filters == uiState.value.filters) return
        updateFilters { filters }
    }

    /**
     * The courses the current keyword would match with [filters] instead of the applied ones, without searching: a
     * filter UI editing a draft shows how many it would leave. Null until the catalog has loaded.
     */
    public fun previewMatches(filters: List<CourseFilter>): List<CourseSummary>? {
        val state = uiState.value
        val loaded = catalog?.takeIf { it.semester == state.semester } ?: return null
        return searchCourses(loaded.courses, CourseQuery(semester = state.semester, keyword = state.query, filters = filters.toSet()))
    }

    public fun onSearch() {
        val state = uiState.value
        if (state.semester != CURRENT_SEMESTER) {
            _uiState.update {
                it.copy(result = CourseSearchResultUiState.Failure(CourseSearchError.INVALID_SEMESTER))
            }
            return
        }

        val query = CourseQuery(semester = state.semester, keyword = state.query, filters = state.filters.toSet())
        val loaded = catalog?.takeIf { it.semester == query.semester }
        if (loaded != null) {
            catalogJob?.cancel()
            _uiState.update { it.withResult(loaded, query) }
            return
        }

        _uiState.update {
            it.copy(result = CourseSearchResultUiState.Loading)
        }
        catalogJob?.cancel()
        catalogJob = viewModelScope.launch {
            runCatching {
                courseRepository.fetchAllCourses(query.semester)
            }.onSuccess(::acceptCatalog)
                .onFailure { cause ->
                    cause.rethrowIfCancellationOrFatal()
                    Logger.i(cause.toString())
                    _uiState.update { it.copy(result = CourseSearchResultUiState.Failure(CourseSearchError.UNKNOWN)) }
                }
        }
    }

    /**
     * Downloads the catalog again. With results shown they stay up, and a failure keeps them ([CatalogRefresh.FAILED]);
     * without (the first load failed) this retries the load.
     */
    public fun refresh() {
        val state = uiState.value
        if (catalog?.semester != state.semester) {
            onSearch()
            return
        }
        if (state.refresh == CatalogRefresh.REFRESHING) return

        _uiState.update { it.copy(refresh = CatalogRefresh.REFRESHING) }
        // Not catalogJob, which every keystroke cancels: typing mustn't abandon a refresh.
        viewModelScope.launch {
            runCatching {
                courseRepository.refreshCatalog(state.semester)
            }.onSuccess { result ->
                acceptCatalog(result)
                _uiState.update { it.copy(refresh = CatalogRefresh.IDLE) }
            }.onFailure { cause ->
                cause.rethrowIfCancellationOrFatal()
                Logger.i(cause.toString())
                _uiState.update { it.copy(refresh = CatalogRefresh.FAILED) }
            }
        }
    }

    private fun acceptCatalog(result: CourseResult) {
        catalog = result
        _uiState.update { state ->
            val query = CourseQuery(semester = state.semester, keyword = state.query, filters = state.filters.toSet())
            state.copy(filterOptions = result.courses.courseFilterOptions()).withSuggestions(result).withResult(result, query)
        }
    }

    private fun updateFilters(transform: (List<CourseFilter>) -> List<CourseFilter>) {
        _uiState.update {
            it.copy(filters = transform(it.filters)).withSuggestions(catalog)
        }
        onSearch()
    }
}

private fun CourseSearchUiState.withSuggestions(catalog: CourseResult?): CourseSearchUiState = copy(
    suggestions = suggestCourseFilters(catalog?.courses.orEmpty(), query, active = filters.toSet()),
)

private fun CourseSearchUiState.withResult(
    catalog: CourseResult,
    query: CourseQuery,
): CourseSearchUiState = copy(
    result = CourseSearchResultUiState.Success(catalog.copy(courses = searchCourses(catalog.courses, query))),
)
