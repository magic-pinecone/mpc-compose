package org.mpc.web.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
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
import org.mpc.domain.search.SelectionFilter
import org.mpc.domain.search.filterBySelection
import org.mpc.presentation.formatting.departmentText
import org.mpc.presentation.formatting.enrollmentText
import org.mpc.presentation.formatting.label
import org.mpc.presentation.formatting.primaryMetadataText
import org.mpc.presentation.formatting.scheduleDescription
import org.mpc.presentation.formatting.selectionActionDescription
import org.mpc.presentation.state.CatalogRefresh
import org.mpc.presentation.state.CourseSearchResultUiState
import org.mpc.presentation.state.ResultPage
import org.mpc.presentation.state.page
import org.mpc.presentation.viewModel.CourseSearchViewModel
import org.mpc.web.ui.mpc.ButtonVariant
import org.mpc.web.ui.mpc.MpcActionList
import org.mpc.web.ui.mpc.MpcBadgedIconButton
import org.mpc.web.ui.mpc.MpcButton
import org.mpc.web.ui.mpc.MpcCard
import org.mpc.web.ui.mpc.MpcConfirmDialog
import org.mpc.web.ui.mpc.MpcIcon
import org.mpc.web.ui.mpc.MpcInputChip
import org.mpc.web.ui.mpc.MpcListAction
import org.mpc.web.ui.mpc.MpcProgress
import org.mpc.web.ui.mpc.MpcSearchBar
import org.mpc.web.ui.mpc.MpcSheet
import org.mpc.web.ui.mpc.arrivalClasses
import org.mpc.web.ui.mpc.rememberHasComposed
import org.w3c.dom.HTMLElement
import kotlin.js.Date
import kotlin.time.Instant

/**
 * What the catalog shows beyond the view model's search: the Selection filters and the page. It lives in [App] so
 * both survive switching to the 課表 tab and back.
 */
@Stable
internal class CatalogViewState {
    var selectionFilters by mutableStateOf(emptySet<SelectionFilter>())

    // The page belongs to the question it was picked for: a new keyword or filter starts again at the first page
    // (and going back to an earlier question doesn't bring its page back), while a new answer to the same question
    // (a refresh, an edit to the Selection) keeps it.
    private var page by mutableStateOf(PagePosition(question = null, index = 0))

    fun pageIndex(question: Any): Int = if (page.question == question) page.index else 0

    fun showPage(question: Any, index: Int) {
        page = PagePosition(question, index)
    }

    /** Forgets the page of an earlier question; call it after composing [question]. */
    fun settle(question: Any) {
        if (page.question != question) page = PagePosition(question, 0)
    }

    private data class PagePosition(val question: Any?, val index: Int)
}

/** Compose's CourseCatalogScreen: search bar with filters, filter chips, then suggestions or a page of results. */
@Composable
internal fun CatalogPane(
    viewModel: CourseSearchViewModel,
    viewState: CatalogViewState,
    selected: Map<CourseSerialNo, CourseSummary>,
    canEditPlan: Boolean,
    onToggle: (CourseSummary) -> Unit,
    onOpen: (CourseSummary) -> Unit,
) {
    val state by viewModel.uiState.collectAsState()
    // Here, not in the chip row, which comes and goes: the first chip added is new, but chips there on arrival aren't.
    val hasComposed = rememberHasComposed()
    var focused by remember { mutableStateOf(false) }
    var showsFilters by remember { mutableStateOf(false) }
    // The sheet edits these; they reach the search only through its apply button, so the results don't re-render under it.
    var draftFilters by remember { mutableStateOf(state.filters) }
    var draftSelectionFilters by remember { mutableStateOf(viewState.selectionFilters) }
    var confirmsDiscard by remember { mutableStateOf(false) }
    val selectionFilters = viewState.selectionFilters
    val filterCount = state.filters.size + selectionFilters.size
    val scroller = remember { arrayOfNulls<HTMLElement>(1) }

    Div({ classes("search") }) {
        MpcSearchBar(
            placeholder = "搜尋課程",
            query = state.query,
            latestQuery = { viewModel.uiState.value.query },
            onQueryChange = { query ->
                viewModel.updateQuery(CURRENT_SEMESTER, query)
                viewModel.onSearch()
            },
            onFocusChange = { focused = it },
        ) {
            MpcBadgedIconButton(
                icon = "filter_list",
                label = "篩選條件，已套用 $filterCount 項",
                count = filterCount,
                onClick = {
                    draftFilters = state.filters
                    draftSelectionFilters = viewState.selectionFilters
                    showsFilters = true
                },
                slot = "trailing",
            )
        }
    }

    if (filterCount > 0) {
        Div({ classes("chip-row") }) {
            // Keyed so a new chip, not whichever chip took its position, plays the entrance.
            state.filters.forEach { filter ->
                key(filter) {
                    val classes = remember { arrivalClasses(hasComposed()) }
                    MpcInputChip(filter.label(), "移除${filter.label()}", classes) { viewModel.removeFilter(filter) }
                }
            }
            selectionFilters.forEach { filter ->
                key(filter) {
                    val classes = remember { arrivalClasses(hasComposed()) }
                    MpcInputChip(filter.label(), "移除${filter.label()}", classes) { viewState.selectionFilters -= filter }
                }
            }
        }
    }

    val showsSuggestions = focused && state.suggestions.isNotEmpty()
    val success = state.result as? CourseSearchResultUiState.Success
    // Selection filters run over the whole result, then the result is paged.
    val shown = remember(success, selectionFilters, selected) {
        success?.result?.courses?.filterBySelection(selectionFilters, selected.values)
    }
    val question = listOf(state.query, state.filters, selectionFilters)
    val page = shown?.page(viewState.pageIndex(question))

    if (!showsSuggestions && success != null && page != null) {
        ResultSummary(page, success.result.lastUpdated, state.refresh)
    }

    SideEffect { viewState.settle(question) }
    // A new page or a new question starts at the top of the list.
    LaunchedEffect(question, page?.index) { scroller[0]?.scrollTop = 0.0 }

    Div({
        classes("scroll")
        ref { element ->
            scroller[0] = element
            onDispose { scroller[0] = null }
        }
    }) {
        if (showsSuggestions) {
            // CourseFilterSuggestionList: suggestions take over the results while typing.
            Div({ classes("enter-fade") }) {
                MpcActionList {
                    state.suggestions.forEach { filter ->
                        MpcListAction(filter.label(), leadingIcon = filter.icon(), onClick = { viewModel.pickSuggestion(filter) })
                    }
                }
            }
        } else {
            when (state.result) {
                CourseSearchResultUiState.Loading -> Div({ classes("status") }) { MpcProgress() }

                is CourseSearchResultUiState.Failure -> Div({ classes("status", "column", "enter-rise") }) {
                    Div { Text("無法載入課程，請稍後再試。") }
                    MpcButton("重試", viewModel::refresh, variant = ButtonVariant.TONAL, icon = "refresh")
                }

                // Keyed by page so a page change, but not every keystroke, rebuilds the list and plays its entrance.
                is CourseSearchResultUiState.Success -> if (page != null) {
                    key(page.index) {
                        Div({ classes("cards", "enter-rise") }) {
                            if (page.items.isEmpty()) Div({ classes("status", "muted") }) { Text("找不到符合的課程") }
                            page.items.forEach { course ->
                                key(course.serialNo) {
                                    CourseCard(course, course.serialNo in selected, canEditPlan, onOpen = { onOpen(course) }, onToggle = { onToggle(course) })
                                }
                            }
                        }
                        if (page.pageCount > 1) Pager(page) { viewState.showPage(question, it) }
                    }
                }
            }
        }
    }

    val draftCount = draftFilters.size + draftSelectionFilters.size
    // Reads the view model, not the collected state, which lags a moment behind an apply.
    val draftChanged = { draftFilters != viewModel.uiState.value.filters || draftSelectionFilters != viewState.selectionFilters }
    // What applying the draft would show; null until the catalog loads.
    val draftMatches = remember(showsFilters, draftFilters, draftSelectionFilters, state.result, state.query, selected) {
        if (!showsFilters) return@remember null
        viewModel.previewMatches(draftFilters)?.filterBySelection(draftSelectionFilters, selected.values)?.size
    }
    MpcSheet(
        open = showsFilters,
        wide = true,
        // Closing other than by applying keeps the draft only when there's nothing to lose; otherwise ask first.
        onCloseRequest = {
            when {
                // Esc on a phone reaches the sheet, not the confirmation: take it as 繼續編輯.
                confirmsDiscard -> {
                    confirmsDiscard = false
                    false
                }
                !draftChanged() -> true
                else -> {
                    confirmsDiscard = true
                    false
                }
            }
        },
        onClose = { showsFilters = false },
        title = "篩選課程",
        action = {
            MpcButton("清除", {
                draftFilters = emptyList()
                draftSelectionFilters = emptySet()
            }, enabled = draftCount > 0)
        },
    ) {
        CourseFilterContent(
            filters = draftFilters,
            options = state.filterOptions,
            onFiltersChange = { draftFilters = it },
            selectionFilters = draftSelectionFilters,
            onSelectionFiltersChange = { draftSelectionFilters = it },
        ) {
            MpcButton(
                text = draftMatches?.let { "顯示 $it 門課程" } ?: "套用",
                onClick = {
                    viewModel.setFilters(draftFilters)
                    viewState.selectionFilters = draftSelectionFilters
                    showsFilters = false
                },
                variant = ButtonVariant.FILLED,
            )
        }
        MpcConfirmDialog(
            open = confirmsDiscard,
            title = "捨棄篩選變更？",
            message = "尚未套用的篩選條件將不會保留。",
            confirmLabel = "捨棄",
            dismissLabel = "繼續編輯",
            onConfirm = {
                draftFilters = viewModel.uiState.value.filters
                draftSelectionFilters = viewState.selectionFilters
                confirmsDiscard = false
                showsFilters = false
            },
            onDismiss = { confirmsDiscard = false },
        )
    }
}

/** Lite's CourseResultSummary: which courses this page shows, and how fresh the catalog is. */
@Composable
private fun ResultSummary(
    page: ResultPage<CourseSummary>,
    lastUpdated: Instant,
    refresh: CatalogRefresh,
) {
    Div({ classes("result-summary", "muted") }) {
        Span {
            if (page.total > 0) Text("顯示 ${page.firstNumber}–${page.lastNumber} / ${page.total} 門課程")
        }
        when (refresh) {
            CatalogRefresh.REFRESHING -> Span { Text("更新中…") }
            CatalogRefresh.FAILED -> Span({ classes("warning") }) { Text("更新失敗，保留目前結果") }
            CatalogRefresh.IDLE -> Span { Text("更新於 ${lastUpdated.toLocalMinute()}") }
        }
    }
}

/** Lite's CoursePaginationControls. */
@Composable
private fun Pager(
    page: ResultPage<CourseSummary>,
    onPageChange: (Int) -> Unit,
) {
    Div({ classes("pager") }) {
        MpcButton("上一頁", { onPageChange(page.index - 1) }, enabled = page.hasPrevious, icon = "chevron_left")
        Span({ classes("muted") }) { Text("第 ${page.index + 1} / ${page.pageCount} 頁") }
        MpcButton("下一頁", { onPageChange(page.index + 1) }, enabled = page.hasNext, trailingIcon = "chevron_right")
    }
}

/** Lite's format, yyyy-MM-dd HH:mm, in the browser's time zone. */
private fun Instant.toLocalMinute(): String {
    val date = Date(toEpochMilliseconds().toDouble())
    fun Int.twoDigits() = toString().padStart(2, '0')
    return "${date.getFullYear()}-${(date.getMonth() + 1).twoDigits()}-${date.getDate().twoDigits()} " +
        "${date.getHours().twoDigits()}:${date.getMinutes().twoDigits()}"
}

/** Compose's CourseCard: title and type badge, metadata, Lite's fact chips, then schedule with 加入/移除. */
@Composable
private fun CourseCard(
    course: CourseSummary,
    isSelected: Boolean,
    canEditPlan: Boolean,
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
                    // Until the plan loads (or after it failed to) there's no plan to add to.
                    enabled = canEditPlan,
                    ariaLabel = course.selectionActionDescription(isSelected),
                    stopPropagation = true,
                )
            }
        }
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
