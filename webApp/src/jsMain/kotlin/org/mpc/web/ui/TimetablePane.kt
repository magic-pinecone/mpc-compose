package org.mpc.web.ui

import androidx.compose.runtime.Composable
import org.jetbrains.compose.web.dom.Div
import org.jetbrains.compose.web.dom.Span
import org.jetbrains.compose.web.dom.Text
import org.mpc.domain.model.CourseDay
import org.mpc.domain.model.CoursePeriod
import org.mpc.domain.model.CourseSummary
import org.mpc.presentation.formatting.creditLabel
import org.mpc.presentation.formatting.primaryMetadataText
import org.mpc.presentation.state.CoursePlanUiState
import org.mpc.web.ui.mpc.ButtonVariant
import org.mpc.web.ui.mpc.MEDIUM_UP
import org.mpc.web.ui.mpc.MpcButton
import org.mpc.web.ui.mpc.MpcIcon
import org.mpc.web.ui.mpc.MpcIconButton
import org.mpc.web.ui.mpc.MpcList
import org.mpc.web.ui.mpc.MpcListItem
import org.mpc.web.ui.mpc.MpcProgress
import org.mpc.web.ui.mpc.rememberMedia

private const val WEEKDAY_COUNT = 5
private const val PREVIEW_HINT = "預覽中，儲存後才會覆蓋本機課表。"

/** The Timetable under one header row: Lite's 預覽 tag, 還原 and 分享, and Compose's 已選 button. */
@Composable
internal fun TimetablePane(
    draft: CoursePlanUiState.Success?,
    hidesWeekend: Boolean,
    onOpen: (CourseSummary) -> Unit,
    onShowSelected: () -> Unit,
    onDiscard: () -> Unit,
    onShare: () -> Unit,
) {
    val courses = draft?.plan?.selectedCourses?.values?.toList().orEmpty()
    if (draft == null) {
        Div({ classes("pane-header") }) { Span({ classes("title") }) { Text("我的課表") } }
        Div({ classes("status") }) { MpcProgress() }
        return
    }
    // One row: title (and Lite's 預覽 tag), then 還原, 分享 and the 已選 button. Phones get icon buttons so it fits.
    val isNarrow = !rememberMedia(MEDIUM_UP)
    Div({ classes("pane-header") }) {
        Span({ classes("title") }) { Text("我的課表") }
        if (draft.isPreview) {
            Span({
                classes("toolbar-item", "preview")
                attr("title", PREVIEW_HINT)
                attr("aria-label", PREVIEW_HINT)
            }) {
                MpcIcon("visibility")
                if (!isNarrow) Text("預覽")
            }
        }
        Span({ classes("grow") })
        if (draft.canSaveOrDiscard) HeaderAction("還原", "restore", "還原課表", isNarrow, onClick = onDiscard)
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
        Timetable(courses, hidesWeekend, onOpen)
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

@Composable
private fun Timetable(
    courses: List<CourseSummary>,
    hidesWeekend: Boolean,
    onOpen: (CourseSummary) -> Unit,
) {
    val days = CourseDay.entries.filter { it != CourseDay.UNKNOWN && (!hidesWeekend || it.order <= WEEKDAY_COUNT) }
    Div({
        classes("timetable")
        style { property("grid-template-columns", "28px repeat(${days.size}, minmax(0, 1fr))") }
    }) {
        Div({ classes("head") })
        days.forEach { day -> Div({ classes("head") }) { Text(day.description) } }
        CoursePeriod.entries.forEach { period ->
            Div({ classes("head") }) { Text(period.description) }
            days.forEach { day ->
                val course = courses.firstOrNull { c -> c.classTimes.any { it.day == day && it.period == period } }
                if (course == null) {
                    Div({ classes("cell") })
                } else {
                    Div({
                        classes("cell", "filled")
                        onClick { onOpen(course) }
                    }) { Text(course.title) }
                }
            }
        }
    }
}

/** Compose's SelectedCoursesBottomSheet. */
@Composable
internal fun SelectedCoursesContent(
    courses: List<CourseSummary>,
    onRemove: (CourseSummary) -> Unit,
) {
    Div({ classes("sheet-body") }) {
        Div({ classes("muted") }) { Text("${courses.size} 門課 · ${courses.sumOf { it.credit }.creditLabel()} 學分") }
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
