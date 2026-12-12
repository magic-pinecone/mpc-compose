package org.mpc.web.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import kotlinx.browser.document
import org.jetbrains.compose.web.attributes.InputType
import org.jetbrains.compose.web.attributes.placeholder
import org.jetbrains.compose.web.dom.Div
import org.jetbrains.compose.web.dom.Input
import org.jetbrains.compose.web.dom.Span
import org.jetbrains.compose.web.dom.Text
import org.mpc.domain.model.CourseDay
import org.mpc.domain.model.CourseFilter
import org.mpc.domain.model.CoursePeriod
import org.mpc.domain.model.CourseTime
import org.mpc.domain.model.CourseType
import org.mpc.domain.model.SeatAvailability
import org.mpc.domain.model.SlotMatch
import org.mpc.domain.search.SelectionFilter
import org.mpc.presentation.formatting.label
import org.mpc.presentation.state.CourseFilterOptions
import org.mpc.presentation.state.FULL_WEEK
import org.mpc.presentation.state.SlotStroke
import org.mpc.presentation.state.WEEKDAYS
import org.mpc.presentation.state.toggling
import org.mpc.presentation.state.withSchedule
import org.mpc.web.ui.mpc.ButtonVariant
import org.mpc.web.ui.mpc.MEDIUM_UP
import org.mpc.web.ui.mpc.MpcButton
import org.mpc.web.ui.mpc.MpcButtonGroup
import org.mpc.web.ui.mpc.MpcCheckmark
import org.mpc.web.ui.mpc.MpcFilterChip
import org.mpc.web.ui.mpc.MpcIcon
import org.mpc.web.ui.mpc.MpcIconButton
import org.mpc.web.ui.mpc.MpcSegmentedButton
import org.mpc.web.ui.mpc.playExit
import org.mpc.web.ui.mpc.rememberMedia
import org.w3c.dom.Element
import org.w3c.dom.HTMLElement
import org.w3c.dom.HTMLInputElement
import org.w3c.dom.pointerevents.PointerEvent

private enum class FilterTab(
    val label: String,
    val icon: String,
) {
    FILTERS("篩選", "filter_list"),
    SCHEDULE("時段", "schedule"),
}

private enum class OptionPicker(
    val title: String,
) {
    DEPARTMENT("系所"),
    COLLEGE("學院"),
    TEACHER("老師"),
    ;

    fun toFilter(name: String): CourseFilter = when (this) {
        DEPARTMENT -> CourseFilter.Department(name)
        COLLEGE -> CourseFilter.College(name)
        TEACHER -> CourseFilter.Teacher(name)
    }

    fun choices(options: CourseFilterOptions): List<String> = when (this) {
        DEPARTMENT -> options.departments
        COLLEGE -> options.colleges
        TEACHER -> options.teachers
    }

    fun selectedNames(filters: List<CourseFilter>): Set<String> = when (this) {
        DEPARTMENT -> filters.filterIsInstance<CourseFilter.Department>().map { it.name }
        COLLEGE -> filters.filterIsInstance<CourseFilter.College>().map { it.name }
        TEACHER -> filters.filterIsInstance<CourseFilter.Teacher>().map { it.name }
    }.toSet()
}

/**
 * Compose's CourseFilterSheetContent: 篩選 and 時段 side by side from [MEDIUM_UP], otherwise as two tabs. 篩選 also
 * holds Lite's view options as [selectionFilters], which depend on the Selection. It edits a draft, which the
 * caller's [applyButton] applies; it's pinned under the panes (in the dialog's actions, or stuck to the sheet's bottom).
 */
@Composable
internal fun CourseFilterContent(
    filters: List<CourseFilter>,
    options: CourseFilterOptions,
    onFiltersChange: (List<CourseFilter>) -> Unit,
    selectionFilters: Set<SelectionFilter>,
    onSelectionFiltersChange: (Set<SelectionFilter>) -> Unit,
    applyButton: @Composable () -> Unit,
) {
    var tab by remember { mutableStateOf(FilterTab.FILTERS) }
    var picker by remember { mutableStateOf<OptionPicker?>(null) }
    // Which way the last move went: into a picker or back out; null until the first move, so opening doesn't slide.
    var navigation by remember { mutableStateOf<String?>(null) }
    val currentPage = remember { arrayOfNulls<HTMLElement>(1) }
    val filtersPane = @Composable {
        // Keyed so each move builds a new page, which plays its entrance while a copy of the old one leaves.
        key(picker) {
            Div({
                classes("nav-page")
                navigation?.let { classes(it) }
                ref { element ->
                    currentPage[0] = element
                    onDispose { if (currentPage[0] === element) currentPage[0] = null }
                }
            }) {
                FiltersPane(filters, options, onFiltersChange, picker, onPickerChange = {
                    val forward = it != null
                    currentPage[0]?.let { page -> playExit(page, towardStart = forward) }
                    navigation = if (forward) "enter-forward" else "enter-back"
                    picker = it
                }) {
                    SelectionChoices(selectionFilters, onSelectionFiltersChange)
                }
            }
        }
    }
    val schedulePane = @Composable { SchedulePane(filters, onFiltersChange) }

    val isWide = rememberMedia(MEDIUM_UP)
    Div({ classes("sheet-body") }) {
        if (isWide) {
            Div({ classes("filter-panes") }) {
                Div({ classes("filter-pane") }) { filtersPane() }
                Div({ classes("filter-pane") }) { schedulePane() }
            }
        } else {
            Div({ classes("tab-row") }) {
                MpcButtonGroup(FilterTab.entries, tab, label = { it.label }, icon = { it.icon }) { tab = it }
            }
            key(tab) {
                Div({ classes("nav-page", "enter-fade") }) {
                    when (tab) {
                        FilterTab.FILTERS -> filtersPane()
                        FilterTab.SCHEDULE -> schedulePane()
                    }
                }
            }
            Div({ classes("sheet-footer") }) { applyButton() }
        }
    }
    if (isWide) {
        Div({
            attr("slot", "actions")
            classes("dialog-footer")
        }) { applyButton() }
    }
}

@Composable
private fun FiltersPane(
    filters: List<CourseFilter>,
    options: CourseFilterOptions,
    onFiltersChange: (List<CourseFilter>) -> Unit,
    picker: OptionPicker?,
    onPickerChange: (OptionPicker?) -> Unit,
    selectionChoices: @Composable () -> Unit,
) {
    if (picker != null) {
        // Keyed so each picker starts with an empty search.
        key(picker) {
            OptionMultiSelect(
                title = picker.title,
                options = picker.choices(options),
                selected = picker.selectedNames(filters),
                onToggle = { name ->
                    onFiltersChange(filters.toggling(picker.toFilter(name)))
                },
                onBack = { onPickerChange(null) },
            )
        }
        return
    }
    selectionChoices()
    ExclusiveChoice(
        "課程類型",
        listOf(null, CourseFilter.Type(CourseType.REQUIRED), CourseFilter.Type(CourseType.ELECTIVE)),
        filters,
        onFiltersChange,
    ) { it is CourseFilter.Type }
    ExclusiveChoice(
        "名額",
        listOf(null, CourseFilter.Seats(SeatAvailability.OPEN), CourseFilter.Seats(SeatAvailability.FULL)),
        filters,
        onFiltersChange,
    ) { it is CourseFilter.Seats }
    if (options.credits.isNotEmpty()) {
        Div({ classes("section-label") }) { Text("學分") }
        Div({ classes("chip-grid") }) {
            options.credits.forEach { credits ->
                val filter = CourseFilter.Credits(credits)
                val isSelected = filter in filters
                MpcFilterChip(filter.label(), isSelected) {
                    onFiltersChange(filters.toggling(filter))
                }
            }
        }
    }
    Div({ classes("option-rows") }) {
        OptionPicker.entries.forEach { entry ->
            val count = entry.selectedNames(filters).size
            val summary = if (count == 0) "全部" else "已選 $count"
            Div({
                classes("option-row")
                attr("role", "button")
                attr("tabindex", "0")
                attr("aria-label", "${entry.title}，$summary")
                onClick { onPickerChange(entry) }
                onKeyDown { if (it.key == "Enter" || it.key == " ") onPickerChange(entry) }
            }) {
                Div({ classes("grow") }) {
                    Div { Text(entry.title) }
                    Div({ classes("muted") }) { Text(summary) }
                }
                MpcIcon("chevron_right")
            }
        }
    }
}

/** Lite's 檢視選項, as chips that filter the whole result against the Selection, unsaved changes included. */
@Composable
private fun SelectionChoices(
    selected: Set<SelectionFilter>,
    onSelectedChange: (Set<SelectionFilter>) -> Unit,
) {
    Div({ classes("section-label") }) { Text("課表") }
    Div({ classes("chip-grid", "two") }) {
        SelectionFilter.entries.forEach { filter ->
            val isSelected = filter in selected
            MpcFilterChip(filter.label(), isSelected) {
                onSelectedChange(if (isSelected) selected - filter else selected + filter)
            }
        }
    }
    Div({ classes("muted", "note") }) { Text("不衝堂：上課時間不與已加入課表的課程重疊。") }
}

/** A single-choice row where 全部 (null) means no filter of that kind ([isKind]). */
@Composable
private fun ExclusiveChoice(
    title: String,
    choices: List<CourseFilter?>,
    filters: List<CourseFilter>,
    onFiltersChange: (List<CourseFilter>) -> Unit,
    isKind: (CourseFilter) -> Boolean,
) {
    Div({ classes("section-label") }) { Text(title) }
    MpcSegmentedButton(
        choices = choices,
        selected = filters.singleOrNull(isKind),
        label = { it?.label() ?: "全部" },
    ) { choice ->
        onFiltersChange(filters.filterNot(isKind) + listOfNotNull(choice))
    }
}

/** Compose's CourseFilterMultiSelect: a searchable checklist where each toggle applies immediately. */
@Composable
private fun OptionMultiSelect(
    title: String,
    options: List<String>,
    selected: Set<String>,
    onToggle: (String) -> Unit,
    onBack: () -> Unit,
) {
    var search by remember { mutableStateOf("") }
    val visible = remember(options, search) { options.filter { it.contains(search.trim(), ignoreCase = true) } }

    Div({ classes("picker-header") }) {
        MpcIconButton("arrow_back", "返回篩選", onBack)
        Span({ classes("picker-title") }) { Text(title) }
        if (selected.isNotEmpty()) Span({ classes("muted") }) { Text("已選 ${selected.size}") }
    }
    Div({ classes("picker-search") }) {
        MpcIcon("search")
        // Uncontrolled like the search bar, so Chinese IME composition isn't interrupted.
        Input(InputType.Search) {
            classes("native-input")
            placeholder("搜尋$title")
            attr("aria-label", "搜尋$title")
            onInput { event -> search = (event.target as HTMLInputElement).value }
        }
    }
    if (visible.isEmpty()) {
        Div({ classes("muted") }) { Text("沒有符合的項目") }
        return
    }
    Div({ classes("check-list") }) {
        visible.forEach { name ->
            val isSelected = name in selected
            Div({
                classes("check-row")
                attr("role", "checkbox")
                attr("aria-checked", "$isSelected")
                attr("tabindex", "0")
                onClick { onToggle(name) }
                onKeyDown {
                    if (it.key == " " || it.key == "Enter") {
                        it.preventDefault()
                        onToggle(name)
                    }
                }
            }) {
                Span({ classes("grow") }) { Text(name) }
                MpcCheckmark(isSelected)
            }
        }
    }
}

@Composable
private fun SchedulePane(
    filters: List<CourseFilter>,
    onFiltersChange: (List<CourseFilter>) -> Unit,
) {
    val slots = filters.filterIsInstance<CourseFilter.Schedule>().firstOrNull()?.slots.orEmpty()
    SlotPicker(slots) { onFiltersChange(filters.withSchedule(it, SlotMatch.FITS_WITHIN)) }
    Div({ classes("muted", "note") }) { Text("只顯示上課時間完全落在所選時段內的課程。") }
}

private val PERIODS = CoursePeriod.entries.sortedBy { it.order }

/** Compose's CourseSlotPicker: a day-by-period grid where tapping toggles a slot and dragging paints across slots. */
@Composable
private fun SlotPicker(
    selected: Set<CourseTime>,
    onSelectedChange: (Set<CourseTime>) -> Unit,
) {
    val hasWeekend = selected.any { it.day !in WEEKDAYS }
    var prefersFullWeek by remember { mutableStateOf(false) }
    val showsFullWeek = prefersFullWeek || hasWeekend
    val days = if (showsFullWeek) FULL_WEEK else WEEKDAYS

    Div({ classes("slot-toolbar") }) {
        Div({ classes("grow", "week-span") }) {
            MpcSegmentedButton(listOf(false, true), showsFullWeek, label = { if (it) "全週" else "平日" }) { fullWeek ->
                prefersFullWeek = fullWeek
                // Weekend slots hidden by the weekday view would still filter results.
                if (!fullWeek && hasWeekend) onSelectedChange(selected.filterTo(mutableSetOf()) { it.day in WEEKDAYS })
            }
        }
        MpcButton("清除時段", { onSelectedChange(emptySet()) }, variant = ButtonVariant.TEXT, enabled = selected.isNotEmpty())
    }
    SlotGrid(days, selected, onSelectedChange)
}

@Composable
private fun SlotGrid(
    days: List<CourseDay>,
    selected: Set<CourseTime>,
    onSelectedChange: (Set<CourseTime>) -> Unit,
) {
    val currentSelected by rememberUpdatedState(selected)
    val currentOnSelectedChange by rememberUpdatedState(onSelectedChange)
    // The stroke in progress; it isn't drawn, so it needn't be state.
    val stroke = remember { arrayOfNulls<SlotStroke>(1) }

    Div({
        classes("slot-grid")
        style { property("grid-template-columns", "20px repeat(${days.size}, minmax(0, 1fr))") }
        addEventListener("pointerdown") { event ->
            val pointer = event.nativeEvent as PointerEvent
            val slot = slotAt(pointer) ?: return@addEventListener
            pointer.preventDefault()
            stroke[0] = SlotStroke(currentSelected, slot).also { currentOnSelectedChange(it.result) }
        }
        addEventListener("pointermove") { event ->
            val active = stroke[0] ?: return@addEventListener
            val slot = slotAt(event.nativeEvent as PointerEvent) ?: return@addEventListener
            if (active.paint(slot)) currentOnSelectedChange(active.result)
        }
        addEventListener("pointerup") { stroke[0] = null }
        addEventListener("pointercancel") { stroke[0] = null }
    }) {
        Div()
        days.forEach { day -> Div({ classes("slot-head") }) { Text(day.description) } }
        PERIODS.forEach { period ->
            Div({ classes("slot-head") }) { Text(period.description) }
            days.forEach { day ->
                val slot = CourseTime(day, period)
                val isSelected = slot in selected
                Div({
                    classes("slot")
                    if (isSelected) classes("on")
                    attr(SLOT_ATTRIBUTE, "${day.name}:${period.name}")
                    attr("role", "checkbox")
                    attr("aria-checked", "$isSelected")
                    attr("aria-label", "星期${day.description} 第 ${period.description} 節")
                    attr("tabindex", "0")
                    onKeyDown {
                        if (it.key == " " || it.key == "Enter") {
                            it.preventDefault()
                            onSelectedChange(SlotStroke(selected, slot).result)
                        }
                    }
                })
            }
        }
    }
}

private const val SLOT_ATTRIBUTE = "data-slot"

/** The slot under a pointer; a touch keeps targeting where it started, so this asks the document instead. */
private fun slotAt(pointer: PointerEvent): CourseTime? {
    val cell: Element = document.elementFromPoint(pointer.clientX.toDouble(), pointer.clientY.toDouble())?.closest("[$SLOT_ATTRIBUTE]") ?: return null
    val (day, period) = cell.getAttribute(SLOT_ATTRIBUTE)?.split(":") ?: return null
    return CourseTime(CourseDay.valueOf(day), CoursePeriod.valueOf(period))
}
