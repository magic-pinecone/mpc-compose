package org.mpc.web.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import org.jetbrains.compose.web.dom.Div
import org.jetbrains.compose.web.dom.Span
import org.jetbrains.compose.web.dom.Text
import org.mpc.domain.model.CURRENT_SEMESTER
import org.mpc.domain.model.CourseFilter
import org.mpc.domain.model.CourseSerialNo
import org.mpc.domain.model.CourseSummary
import org.mpc.domain.model.CourseType
import org.mpc.domain.model.SeatAvailability
import org.mpc.presentation.formatting.departmentText
import org.mpc.presentation.formatting.enrollmentText
import org.mpc.presentation.formatting.label
import org.mpc.presentation.formatting.primaryMetadataText
import org.mpc.presentation.formatting.scheduleDescription
import org.mpc.presentation.formatting.selectionActionDescription
import org.mpc.presentation.state.CourseFilterOptions
import org.mpc.presentation.state.CourseSearchResultUiState
import org.mpc.presentation.viewModel.CourseSearchViewModel
import org.mpc.web.ui.mpc.ButtonVariant
import org.mpc.web.ui.mpc.MpcActionList
import org.mpc.web.ui.mpc.MpcBadgedIconButton
import org.mpc.web.ui.mpc.MpcButton
import org.mpc.web.ui.mpc.MpcCard
import org.mpc.web.ui.mpc.MpcFilterChip
import org.mpc.web.ui.mpc.MpcIcon
import org.mpc.web.ui.mpc.MpcInputChip
import org.mpc.web.ui.mpc.MpcListAction
import org.mpc.web.ui.mpc.MpcProgress
import org.mpc.web.ui.mpc.MpcSearchBar
import org.mpc.web.ui.mpc.MpcSegmentedButton
import org.mpc.web.ui.mpc.MpcSheet

// Rendering the whole catalog at once is slow on phones; a search narrows it down.
private const val MAX_RESULTS = 100

/** Compose's CourseCatalogScreen: search bar with filters, filter chips, then suggestions or results. */
@Composable
internal fun CatalogPane(
    viewModel: CourseSearchViewModel,
    selected: Set<CourseSerialNo>,
    onToggle: (CourseSummary) -> Unit,
    onOpen: (CourseSummary) -> Unit,
) {
    val state by viewModel.uiState.collectAsState()
    var focused by remember { mutableStateOf(false) }
    var showsFilters by remember { mutableStateOf(false) }

    Div({ classes("search") }) {
        MpcSearchBar(
            placeholder = "搜尋課程",
            onQueryChange = { query ->
                viewModel.updateQuery(CURRENT_SEMESTER, query)
                viewModel.onSearch()
            },
            onFocusChange = { focused = it },
        ) {
            MpcBadgedIconButton(
                icon = "filter_list",
                label = "篩選條件，已套用 ${state.filters.size} 項",
                count = state.filters.size,
                onClick = { showsFilters = true },
                slot = "trailing",
            )
        }
    }

    if (state.filters.isNotEmpty()) {
        Div({ classes("chip-row") }) {
            state.filters.forEach { filter ->
                MpcInputChip(filter.label(), "移除${filter.label()}") { viewModel.removeFilter(filter) }
            }
        }
    }

    Div({ classes("scroll") }) {
        if (focused && state.suggestions.isNotEmpty()) {
            // CourseFilterSuggestionList: suggestions take over the results while typing.
            MpcActionList {
                state.suggestions.forEach { filter ->
                    MpcListAction(filter.label(), leadingIcon = filter.icon(), onClick = { viewModel.pickSuggestion(filter) })
                }
            }
        } else {
            when (val result = state.result) {
                CourseSearchResultUiState.Loading -> Div({ classes("status") }) { MpcProgress() }
                is CourseSearchResultUiState.Failure -> Div({ classes("status") }) { Text("無法載入課程，請稍後再試。") }
                is CourseSearchResultUiState.Success -> Div({ classes("cards") }) {
                    val courses = result.result.courses
                    if (courses.isEmpty()) Div({ classes("status", "muted") }) { Text("找不到符合的課程") }
                    courses.take(MAX_RESULTS).forEach { course ->
                        CourseCard(course, course.serialNo in selected, onOpen = { onOpen(course) }, onToggle = { onToggle(course) })
                    }
                    if (courses.size > MAX_RESULTS) {
                        Div({ classes("status", "muted") }) { Text("顯示前 $MAX_RESULTS 筆，共 ${courses.size} 筆，請輸入更多關鍵字") }
                    }
                }
            }
        }
    }

    MpcSheet(
        open = showsFilters,
        onClose = { showsFilters = false },
        title = "篩選課程",
        action = { MpcButton("清除", viewModel::clearFilters, enabled = state.filters.isNotEmpty()) },
    ) {
        CourseFilterContent(state.filters, state.filterOptions, viewModel)
    }
}

/** Compose's CourseCard: title and type badge, metadata, Lite's fact chips, then schedule with 加入/移除. */
@Composable
private fun CourseCard(
    course: CourseSummary,
    isSelected: Boolean,
    onOpen: () -> Unit,
    onToggle: () -> Unit,
) {
    MpcCard(filled = isSelected, onClick = onOpen, classes = if (isSelected) listOf("selected") else emptyList()) {
        Div({ classes("card-body") }) {
            Div({ classes("card-title") }) {
                Span { Text(course.title) }
                if (course.courseType != CourseType.UNKNOWN) Span({ classes("type-badge") }) { Text(course.courseType.description) }
            }
            Div({ classes("muted") }) { Text(course.primaryMetadataText()) }
            Div({ classes("rail", "muted") }) {
                Span {
                    MpcIcon("school")
                    Text(course.departmentText())
                }
                Span {
                    MpcIcon("group")
                    Text(course.enrollmentText())
                }
                Span {
                    MpcIcon("key")
                    Text(course.passwordCard.description)
                }
            }
            Div({ classes("schedule-row") }) {
                Span({ classes("accent") }) { MpcIcon("schedule") }
                Span({ classes("text") }) { Text(course.scheduleDescription()) }
                MpcButton(
                    text = if (isSelected) "移除" else "加入",
                    onClick = onToggle,
                    variant = if (isSelected) ButtonVariant.REMOVE else ButtonVariant.FILLED,
                    ariaLabel = course.selectionActionDescription(isSelected),
                    stopPropagation = true,
                )
            }
        }
    }
}

/** Compose's CourseFilterSheet. */
@Composable
private fun CourseFilterContent(
    filters: List<CourseFilter>,
    options: CourseFilterOptions,
    viewModel: CourseSearchViewModel,
) {
    Div({ classes("sheet-body") }) {
        ExclusiveChoice(
            "課程類型",
            listOf(null, CourseFilter.Type(CourseType.REQUIRED), CourseFilter.Type(CourseType.ELECTIVE)),
            filters.filterIsInstance<CourseFilter.Type>(),
            viewModel,
        )
        ExclusiveChoice(
            "名額",
            listOf(null, CourseFilter.Seats(SeatAvailability.OPEN), CourseFilter.Seats(SeatAvailability.FULL)),
            filters.filterIsInstance<CourseFilter.Seats>(),
            viewModel,
        )
        if (options.credits.isNotEmpty()) {
            Div({ classes("section-label") }) { Text("學分") }
            Div({ classes("chip-grid") }) {
                options.credits.forEach { credits ->
                    val filter = CourseFilter.Credits(credits)
                    val isSelected = filter in filters
                    MpcFilterChip(filter.label(), isSelected) {
                        if (isSelected) viewModel.removeFilter(filter) else viewModel.addFilter(filter)
                    }
                }
            }
        }
    }
}

/** A single-choice row where 全部 (null) means no filter of that kind. */
@Composable
private fun ExclusiveChoice(
    title: String,
    choices: List<CourseFilter?>,
    active: List<CourseFilter>,
    viewModel: CourseSearchViewModel,
) {
    Div({ classes("section-label") }) { Text(title) }
    MpcSegmentedButton(
        choices = choices,
        selected = active.singleOrNull(),
        label = { it?.label() ?: "全部" },
    ) { choice ->
        active.forEach(viewModel::removeFilter)
        choice?.let(viewModel::addFilter)
    }
}

private fun CourseFilter.icon(): String = when (this) {
    is CourseFilter.Teacher -> "person"
    is CourseFilter.Department -> "school"
    is CourseFilter.College -> "account_balance"
    is CourseFilter.Type -> "category"
    is CourseFilter.Credits -> "grade"
    is CourseFilter.Seats -> "event_seat"
    is CourseFilter.Schedule -> "schedule"
}
