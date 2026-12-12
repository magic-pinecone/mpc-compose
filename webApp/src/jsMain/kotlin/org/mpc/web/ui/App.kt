package org.mpc.web.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import kotlinx.coroutines.launch
import org.jetbrains.compose.web.dom.Div
import org.mpc.domain.model.AppThemeMode
import org.mpc.domain.model.CURRENT_SEMESTER
import org.mpc.domain.model.CourseSummary
import org.mpc.domain.model.CourseType
import org.mpc.domain.repository.CourseRepository
import org.mpc.domain.share.ShareCode
import org.mpc.presentation.state.CatalogRefresh
import org.mpc.presentation.state.CoursePlanUiState
import org.mpc.presentation.state.CourseSearchResultUiState
import org.mpc.presentation.viewModel.AppSettingsViewModel
import org.mpc.presentation.viewModel.CoursePlanViewModel
import org.mpc.presentation.viewModel.CourseSearchViewModel
import org.mpc.web.data.BrowserShareLink
import org.mpc.web.ui.mpc.LARGE_UP
import org.mpc.web.ui.mpc.MEDIUM_UP
import org.mpc.web.ui.mpc.MpcAppBar
import org.mpc.web.ui.mpc.MpcButton
import org.mpc.web.ui.mpc.MpcButtonGroup
import org.mpc.web.ui.mpc.MpcIconButton
import org.mpc.web.ui.mpc.MpcSheet
import org.mpc.web.ui.mpc.MpcTheme
import org.mpc.web.ui.mpc.ThemeScheme
import org.mpc.web.ui.mpc.rememberMedia
import org.mpc.web.ui.mpc.showSnackbar

/** Compose's CoursePlanningView: the two tabs on narrow screens. */
internal enum class CoursePlanningView(
    val label: String,
    val icon: String,
) {
    CATALOG("搜尋", "search"),
    TIMETABLE("課表", "date_range"),
}

internal class AppViewModels(
    val search: CourseSearchViewModel,
    val plan: CoursePlanViewModel,
    val settings: AppSettingsViewModel,
    val courses: CourseRepository,
)

@Composable
internal fun App(viewModels: AppViewModels) {
    val settings by viewModels.settings.settings.collectAsState()
    val planState by viewModels.plan.uiState.collectAsState()
    val searchState by viewModels.search.uiState.collectAsState()
    val draft = planState as? CoursePlanUiState.Success
    val selected = draft?.plan?.selectedCourses.orEmpty()
    val isLarge = rememberMedia(LARGE_UP)
    val isNarrow = !rememberMedia(MEDIUM_UP)
    val prefersDark = rememberMedia("(prefers-color-scheme: dark)")
    val isDark = when (settings.themeMode) {
        AppThemeMode.SYSTEM -> prefersDark
        AppThemeMode.LIGHT -> false
        AppThemeMode.DARK -> true
    }
    val scope = rememberCoroutineScope()

    var view by remember { mutableStateOf(CoursePlanningView.CATALOG) }
    val catalogViewState = remember { CatalogViewState() }
    var showsSettings by remember { mutableStateOf(false) }
    var showsSelected by remember { mutableStateOf(false) }
    var detailsCourse by remember { mutableStateOf<CourseSummary?>(null) }

    LaunchedEffect(Unit) {
        if (openSharedLink(viewModels)) view = CoursePlanningView.TIMETABLE
    }
    LaunchedEffect(Unit) {
        viewModels.plan.saveResult.collect { saved -> showSnackbar(if (saved) "已儲存課表" else "課表儲存失敗，請重試") }
    }

    val toggle: (CourseSummary) -> Unit = viewModels.plan::toggleCourse
    val share: () -> Unit = {
        scope.launch {
            val link = BrowserShareLink.build(CURRENT_SEMESTER, ShareCode.encode(selected.keys))
            showSnackbar(if (BrowserShareLink.copy(link)) "已複製分享連結：$link" else "無法自動複製，請手動複製：$link")
        }
    }

    MpcTheme(settings.themeMode.scheme()) {
        Div({ classes("app") }) {
            MpcAppBar("神奇松果 Lite", logo = "icons/logo.png") {
                // Lite: 重新整理 belongs to the course list, so it shows wherever the list does.
                if (isLarge || view == CoursePlanningView.CATALOG) {
                    val isBusy = searchState.result == CourseSearchResultUiState.Loading ||
                        searchState.refresh == CatalogRefresh.REFRESHING
                    MpcIconButton("refresh", "重新整理", viewModels.search::refresh, enabled = !isBusy)
                }
                // Android's app bar: 儲存 sits next to settings, so it's reachable from both tabs.
                val canSave = draft?.canSaveOrDiscard == true
                if (isNarrow) {
                    MpcIconButton("save", "儲存課表", viewModels.plan::savePlan, enabled = canSave)
                } else {
                    MpcButton("儲存", viewModels.plan::savePlan, enabled = canSave, icon = "save", ariaLabel = "儲存課表")
                }
                MpcIconButton("settings", "設定", { showsSettings = true })
            }
            if (!isLarge) {
                Div({ classes("section-picker") }) {
                    MpcButtonGroup(CoursePlanningView.entries, view, { it.label }, { it.icon }) { view = it }
                }
                if (draft?.canSaveOrDiscard == true) UnsavedBar(draft, viewModels.plan::discardChanges, viewModels.plan::savePlan)
            }
            Div({ classes(if (isLarge) listOf("panes", "split") else listOf("panes")) }) {
                // With tabs, the pane that comes in fades in; side by side, both stay put.
                val paneClasses = if (isLarge) listOf("pane") else listOf("pane", "enter-fade")
                if (isLarge || view == CoursePlanningView.CATALOG) {
                    Div({ classes(paneClasses) }) {
                        CatalogPane(
                            viewModel = viewModels.search,
                            viewState = catalogViewState,
                            selected = selected,
                            canEditPlan = draft != null,
                            onToggle = toggle,
                            onOpen = { detailsCourse = it },
                        )
                    }
                }
                if (isLarge || view == CoursePlanningView.TIMETABLE) {
                    Div({ classes(paneClasses) }) {
                        TimetablePane(
                            planState = planState,
                            onRetry = viewModels.plan::retryLoad,
                            hidesWeekend = settings.hidesWeekend,
                            colorMode = settings.timetableColorMode,
                            isDark = isDark,
                            onOpen = { detailsCourse = it },
                            onShowSelected = { showsSelected = true },
                            showsUnsavedBar = !isLarge,
                            onDiscard = viewModels.plan::discardChanges,
                            onShare = share,
                        )
                    }
                }
            }
        }

        MpcSheet(open = showsSettings, onClose = { showsSettings = false }, title = "設定") {
            SettingsContent(settings, viewModels.settings)
        }
        MpcSheet(open = showsSelected, onClose = { showsSelected = false }, title = "已選課程") {
            SelectedCoursesContent(selected.values.toList(), onRemove = toggle, onClear = {
                val cleared = selected.values.toList()
                viewModels.plan.clearCourses()
                showSnackbar("已移除 ${cleared.size} 門課程", action = "復原") { viewModels.plan.restoreCourses(cleared) }
            })
        }
        // Keep the last course so the sheet still has content while it animates closed.
        var lastCourse by remember { mutableStateOf<CourseSummary?>(null) }
        detailsCourse?.let { lastCourse = it }
        val course = lastCourse
        MpcSheet(
            open = detailsCourse != null,
            onClose = { detailsCourse = null },
            title = course?.title.orEmpty(),
            badge = course?.courseType?.takeIf { it != CourseType.UNKNOWN }?.description,
            wide = true,
        ) {
            if (course != null) {
                CourseDetailsContent(
                    course = course,
                    courseRepository = viewModels.courses,
                    isSelected = course.serialNo in selected,
                    canEditPlan = draft != null,
                    onToggle = { toggle(course) },
                    onClose = { detailsCourse = null },
                )
            }
        }
    }
}

/**
 * Lite's share-link start-up (course_selection_page.dart): a link for this Semester opens as a preview and the
 * address loses its code; one for another Semester is refused. Returns whether a preview opened.
 */
private suspend fun openSharedLink(viewModels: AppViewModels): Boolean {
    if (BrowserShareLink.hasOtherSemesterCode(CURRENT_SEMESTER)) {
        BrowserShareLink.clearCodeFromAddress()
        showSnackbar("這個分享連結是其他學期的課表，無法載入")
        return false
    }
    val code = BrowserShareLink.codeFor(CURRENT_SEMESTER) ?: return false
    // Like Lite, a code that doesn't decode is ignored and left in the address.
    val serialNos = runCatching { ShareCode.decode(code) }.getOrNull() ?: return false
    val courses = runCatching {
        viewModels.courses.fetchCoursesBySerialNo(CURRENT_SEMESTER, serialNos).courses
    }.getOrDefault(emptyList())
    if (courses.isEmpty()) return false

    viewModels.plan.previewSharedCourses(courses)
    BrowserShareLink.clearCodeFromAddress()
    return true
}

private fun AppThemeMode.scheme(): ThemeScheme = when (this) {
    AppThemeMode.SYSTEM -> ThemeScheme.SYSTEM
    AppThemeMode.LIGHT -> ThemeScheme.LIGHT
    AppThemeMode.DARK -> ThemeScheme.DARK
}
