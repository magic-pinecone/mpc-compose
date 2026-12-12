package org.mpc.web.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import org.jetbrains.compose.web.css.StyleScope
import org.jetbrains.compose.web.dom.Div
import org.jetbrains.compose.web.dom.Span
import org.jetbrains.compose.web.dom.Text
import org.mpc.domain.model.CourseDay
import org.mpc.domain.model.CoursePeriod
import org.mpc.domain.model.CoursePlan
import org.mpc.domain.model.CourseSummary
import org.mpc.domain.model.TimetableColorMode
import org.mpc.presentation.formatting.creditLabel
import org.mpc.presentation.formatting.primaryMetadataText
import org.mpc.presentation.model.TimetableCourseCategory
import org.mpc.presentation.model.assignTimetableColorSlots
import org.mpc.presentation.model.conflictSlotCount
import org.mpc.presentation.model.shuffledTimetablePaletteIndices
import org.mpc.presentation.model.timetableCategory
import org.mpc.presentation.model.toTimetableBlocks
import org.mpc.presentation.model.toTimetableLanes
import org.mpc.presentation.state.CoursePlanUiState
import org.mpc.presentation.theme.MaterialTimetableSwatches
import org.mpc.presentation.theme.TimetableSwatch
import org.mpc.web.ui.mpc.ButtonVariant
import org.mpc.web.ui.mpc.MEDIUM_UP
import org.mpc.web.ui.mpc.MpcButton
import org.mpc.web.ui.mpc.MpcIcon
import org.mpc.web.ui.mpc.MpcIconButton
import org.mpc.web.ui.mpc.MpcList
import org.mpc.web.ui.mpc.MpcListItem
import org.mpc.web.ui.mpc.MpcProgress
import org.mpc.web.ui.mpc.arrivalClasses
import org.mpc.web.ui.mpc.rememberHasComposed
import org.mpc.web.ui.mpc.rememberMedia

private const val WEEKDAY_COUNT = 5
private const val PREVIEW_HINT = "預覽中，儲存後才會覆蓋本機課表。"

/** The Timetable under one header row: Lite's 預覽 tag, 還原 and 分享, and Compose's 已選 button. */
@Composable
internal fun TimetablePane(
    planState: CoursePlanUiState,
    onRetry: () -> Unit,
    hidesWeekend: Boolean,
    colorMode: TimetableColorMode,
    isDark: Boolean,
    onOpen: (CourseSummary) -> Unit,
    onShowSelected: () -> Unit,
    showsUnsavedBar: Boolean,
    onDiscard: () -> Unit,
    onShare: () -> Unit,
) {
    val draft = planState as? CoursePlanUiState.Success
    if (draft == null) {
        Div({ classes("pane-header") }) { Span({ classes("title") }) { Text("我的課表") } }
        if (planState is CoursePlanUiState.Failure) {
            Div({ classes("status", "column") }) {
                Div { Text("無法載入課表，請稍後再試。") }
                MpcButton("重試", onRetry, variant = ButtonVariant.TONAL, icon = "refresh")
            }
        } else {
            Div({ classes("status") }) { MpcProgress() }
        }
        return
    }
    val courses = draft.plan.selectedCourses.values.toList()
    // One row: title (and Lite's 預覽 tag), then 還原, 分享 and the 已選 button. With tabs, the preview
    // and 還原 live in the app's UnsavedBar instead, so they stay in reach from 搜尋 too.
    val isNarrow = !rememberMedia(MEDIUM_UP)
    Div({ classes("pane-header") }) {
        Span({ classes("title") }) { Text("我的課表") }
        if (draft.isPreview && !showsUnsavedBar) {
            Span({
                classes("toolbar-item", "preview")
                attr("title", PREVIEW_HINT)
                attr("aria-label", PREVIEW_HINT)
            }) {
                MpcIcon("visibility")
                Text("預覽")
            }
        }
        ConflictChip(draft.plan.conflictSlotCount(), isNarrow)
        Span({ classes("grow") })
        if (draft.canSaveOrDiscard && !showsUnsavedBar) HeaderAction("還原", "restore", "還原課表", isNarrow, onClick = onDiscard)
        // Lite: a share link only carries what's saved, so unsaved edits must be saved first.
        HeaderAction(
            text = "分享",
            icon = "share",
            label = if (draft.hasUnsavedChanges) "請先儲存後再分享" else "複製分享連結",
            isNarrow = isNarrow,
            enabled = !draft.hasUnsavedChanges,
            onClick = onShare,
        )
        val summary = "${courses.size} 門 · ${courses.sumOf { it.credit }.creditLabel()} 學分"
        MpcButton(
            text = if (isNarrow) summary else "已選 $summary",
            onClick = onShowSelected,
            variant = ButtonVariant.TONAL,
            icon = "list",
            ariaLabel = "查看已選課程，$summary",
        )
    }
    Div({ classes("scroll") }) {
        Timetable(draft.plan, hidesWeekend, colorMode, isDark, onOpen)
    }
}

@Composable
private fun HeaderAction(
    text: String,
    icon: String,
    label: String,
    isNarrow: Boolean,
    enabled: Boolean = true,
    onClick: () -> Unit,
) {
    if (isNarrow) {
        MpcIconButton(icon, label, onClick, enabled = enabled)
    } else {
        MpcButton(text, onClick, enabled = enabled, icon = icon, ariaLabel = label)
    }
}

/** Lite's 衝堂 chip: the number of class slots holding more than one course. */
@Composable
private fun ConflictChip(conflicts: Int, isNarrow: Boolean) {
    val label = if (conflicts > 0) "衝堂 $conflicts 節" else "無衝堂"
    Span({
        classes("toolbar-item", if (conflicts > 0) "conflict" else "no-conflict")
        attr("title", label)
        attr("aria-label", label)
        attr("role", "status")
    }) {
        MpcIcon(if (conflicts > 0) "warning" else "check_circle")
        // Phones keep the count so a conflict is still visible next to the icon.
        if (!isNarrow) {
            Text(label)
        } else if (conflicts > 0) {
            Text("$conflicts")
        }
    }
}

/**
 * Compose's CoursePlanningTimetableSuccessView on a CSS grid: blocks span their periods, overlapping
 * courses share the column side by side, and colours follow [colorMode] like the native apps.
 */
@Composable
private fun Timetable(
    plan: CoursePlan,
    hidesWeekend: Boolean,
    colorMode: TimetableColorMode,
    isDark: Boolean,
    onOpen: (CourseSummary) -> Unit,
) {
    val days = CourseDay.entries.filter { it != CourseDay.UNKNOWN && (!hidesWeekend || it.order <= WEEKDAY_COUNT) }
    val periods = CoursePeriod.entries
    val swatches = MaterialTimetableSwatches
    // Keep shuffle colours stable while courses come and go, as native does with rememberSaveable.
    var savedSlots by remember(plan.semester) { mutableStateOf<Map<String, Int>>(emptyMap()) }
    val slots = assignTimetableColorSlots(savedSlots, plan.selectedCourses.keys.map { it.value }, swatches.size)
    val hasComposed = rememberHasComposed()
    SideEffect { if (savedSlots != slots) savedSlots = slots }
    val shuffled = remember(plan.semester) { shuffledTimetablePaletteIndices(plan.semester, swatches.size) }

    fun swatchOf(course: CourseSummary): TimetableSwatch? = when (colorMode) {
        TimetableColorMode.CATEGORY -> course.timetableCategory()
            .takeIf { it != TimetableCourseCategory.UNKNOWN }
            ?.let { swatches[it.ordinal % swatches.size] }
        TimetableColorMode.SHUFFLED -> swatches[shuffled[(slots[course.serialNo.value] ?: 0) % swatches.size]]
    }

    val courses = plan.selectedCourses.values
    val withoutTime = courses.count { course -> course.classTimes.none { it.day != CourseDay.UNKNOWN } }
    if (withoutTime > 0) {
        Div({ classes("muted", "timetable-note") }) { Text("$withoutTime 門課程尚無上課時間，可在已選課程中查看。") }
    }
    if (colorMode == TimetableColorMode.CATEGORY && courses.isNotEmpty()) {
        Div({ classes("timetable-legend") }) {
            courses.map { it.timetableCategory() }.distinct().sortedBy { it.ordinal }.forEach { category ->
                Span {
                    Span({
                        classes("swatch")
                        val swatch = category.takeIf { it != TimetableCourseCategory.UNKNOWN }
                            ?.let { swatches[it.ordinal % swatches.size] }
                        swatch?.let { style { property("background", it.fill(isDark).css()) } }
                    })
                    Text(category.label)
                }
            }
        }
    }

    Div({
        classes("timetable")
        style {
            property("grid-template-columns", "28px repeat(${days.size}, minmax(0, 1fr))")
            property("grid-template-rows", "auto repeat(${periods.size}, 42px)")
        }
    }) {
        Div({
            classes("head")
            style { gridArea(1, 1) }
        })
        days.forEachIndexed { column, day ->
            Div({
                classes("head")
                style { gridArea(1, column + 2) }
            }) { Text(day.description) }
        }
        periods.forEachIndexed { row, period ->
            Div({
                classes("head")
                style { gridArea(row + 2, 1) }
            }) { Text(period.description) }
            days.forEachIndexed { column, _ ->
                Div({
                    classes("cell")
                    style { gridArea(row + 2, column + 2) }
                })
            }
        }
        plan.toTimetableBlocks().filter { it.time.day in days }.toTimetableLanes().forEach { placed ->
            val block = placed.block
            val course = plan.selectedCourses[block.serialNo] ?: return@forEach
            val swatch = swatchOf(course)
            val category = course.timetableCategory().label
            // Keyed by course and slot so an added course, not whichever block took its place, pops in; blocks
            // already there when the timetable appears (a load, a tab switch) don't.
            key(block.serialNo, block.time) {
                val arrival = remember { arrivalClasses(hasComposed()) }
                Div({
                    classes(listOf("block") + arrival)
                    if (placed.laneCount > 1) classes("overlap")
                    attr("role", "button")
                    attr("tabindex", "0")
                    attr("aria-label", "${block.title}，$category，查看課程詳細資訊")
                    attr("title", block.title)
                    style {
                        property("grid-row", "${periods.indexOf(block.time.period) + 2} / span ${block.span}")
                        property("grid-column", "${days.indexOf(block.time.day) + 2}")
                        if (placed.laneCount > 1) {
                            property("width", "calc(100% / ${placed.laneCount})")
                            property("margin-left", "calc(100% * ${placed.lane} / ${placed.laneCount})")
                        }
                        swatch?.let {
                            property("background", it.fill(isDark).css())
                            property("color", it.content(isDark).css())
                        }
                    }
                    onClick { onOpen(course) }
                    onKeyDown {
                        if (it.key == "Enter" || it.key == " ") {
                            it.preventDefault()
                            onOpen(course)
                        }
                    }
                }) { Text(block.title) }
            }
        }
        if (courses.isEmpty()) {
            Div({
                classes("timetable-empty", "muted")
                style {
                    property("grid-row", "2 / span ${periods.size}")
                    property("grid-column", "2 / span ${days.size}")
                }
            }) { Text("搜尋課程並加入，開始安排課表") }
        }
    }
}

private fun StyleScope.gridArea(row: Int, column: Int) {
    property("grid-row", "$row")
    property("grid-column", "$column")
}

/** 0xAARRGGBB as a CSS `#rrggbb` colour; the swatches are opaque. */
private fun Long.css(): String = "#" + (this and 0xFFFFFF).toString(16).padStart(6, '0')

/**
 * What's unsaved (edits, or a shared preview) with labelled 還原 and 儲存. Shown under the tabs, so it stays
 * on both 搜尋 and 課表 instead of being a bare icon in the Timetable header.
 */
@Composable
internal fun UnsavedBar(
    draft: CoursePlanUiState.Success,
    onDiscard: () -> Unit,
    onSave: () -> Unit,
) {
    Div({
        classes("unsaved-bar")
        attr("role", "status")
    }) {
        MpcIcon(if (draft.isPreview) "visibility" else "edit")
        Span({ classes("grow") }) { Text(if (draft.isPreview) "預覽分享的課表，儲存後才會覆蓋本機課表" else "課表有未儲存的變更") }
        MpcButton("還原", onDiscard, ariaLabel = if (draft.isPreview) "離開預覽，還原本機課表" else "放棄變更，還原上次儲存的課表")
        MpcButton("儲存", onSave, variant = ButtonVariant.TONAL, icon = "save", ariaLabel = "儲存課表")
    }
}

/** Compose's SelectedCoursesBottomSheet. */
@Composable
internal fun SelectedCoursesContent(
    courses: List<CourseSummary>,
    onRemove: (CourseSummary) -> Unit,
    onClear: () -> Unit,
) {
    Div({ classes("sheet-body") }) {
        Div({ classes("sheet-summary") }) {
            Span({ classes("muted", "grow") }) { Text("${courses.size} 門課 · ${courses.sumOf { it.credit }.creditLabel()} 學分") }
            // Clearing is undoable: it's an unsaved change, and the snackbar offers 復原.
            if (courses.isNotEmpty()) MpcButton("全部移除", onClear, icon = "delete_sweep", ariaLabel = "移除全部 ${courses.size} 門已選課程")
        }
        if (courses.isEmpty()) {
            Div { Text("還沒有已選課程") }
            Div({ classes("muted") }) { Text("加入的課程會顯示於此。") }
        }
        MpcList {
            courses.forEach { course ->
                MpcListItem(course.title, supporting = course.primaryMetadataText()) {
                    MpcButton("移除", { onRemove(course) }, slot = "trailing", ariaLabel = "從已選課程移除 ${course.title}")
                }
            }
        }
    }
}
