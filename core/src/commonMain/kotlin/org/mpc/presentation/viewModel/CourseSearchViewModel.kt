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
import org.mpc.domain.model.CourseTime
import org.mpc.domain.model.SlotMatch
import org.mpc.domain.repository.CourseRepository
import org.mpc.domain.search.searchCourses
import org.mpc.domain.search.suggestCourseFilters
import org.mpc.presentation.state.CatalogRefresh
import org.mpc.presentation.state.CourseSearchError
import org.mpc.presentation.state.CourseSearchResultUiState
import org.mpc.presentation.state.CourseSearchUiState
import org.mpc.presentation.state.courseFilterOptions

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
            it.copy(semester = semester, query = query).withSuggestions()
        }
    }

    public fun addFilter(filter: CourseFilter) {
        updateFilters { filters -> if (filter in filters) filters else filters + filter }
    }

    public fun pickSuggestion(filter: CourseFilter) {
        _uiState.update { it.copy(query = "") }
        addFilter(filter)
    }

    public fun removeFilter(filter: CourseFilter) {
        updateFilters { filters -> filters - filter }
    }

    public fun clearFilters() {
        updateFilters { emptyList() }
    }

    public fun setSchedule(
        slots: Set<CourseTime>,
        match: SlotMatch,
    ) {
        updateFilters { filters ->
            val position = filters.indexOfFirst { it is CourseFilter.Schedule }
            val others = filters.filterNot { it is CourseFilter.Schedule }
            when {
                slots.isEmpty() -> others
                position < 0 -> others + CourseFilter.Schedule(slots, match)
                else -> others.toMutableList().apply { add(position, CourseFilter.Schedule(slots, match)) }
            }
        }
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
            showResult(loaded, query)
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
                .onFailure(::acceptSearchFailure)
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
        _uiState.update {
            it.copy(filterOptions = result.courses.courseFilterOptions()).withSuggestions()
        }
        val state = uiState.value
        showResult(result, CourseQuery(semester = state.semester, keyword = state.query, filters = state.filters.toSet()))
    }

    private fun updateFilters(transform: (List<CourseFilter>) -> List<CourseFilter>) {
        _uiState.update {
            it.copy(filters = transform(it.filters)).withSuggestions()
        }
        onSearch()
    }

    private fun CourseSearchUiState.withSuggestions(): CourseSearchUiState = copy(
        suggestions = suggestCourseFilters(catalog?.courses.orEmpty(), query, active = filters.toSet()),
    )

    private fun showResult(
        catalog: CourseResult,
        query: CourseQuery,
    ) {
        val matches = catalog.copy(courses = searchCourses(catalog.courses, query))
        _uiState.update {
            it.copy(result = CourseSearchResultUiState.Success(matches))
        }
    }

    private fun acceptSearchFailure(cause: Throwable) {
        cause.rethrowIfCancellationOrFatal()
        Logger.i(cause.toString())
        _uiState.update {
            it.copy(
                result = CourseSearchResultUiState.Failure(CourseSearchError.UNKNOWN),
            )
        }
    }
}
