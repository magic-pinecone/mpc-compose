package org.mpc.web

import kotlinx.browser.document
import org.jetbrains.compose.web.css.Style
import org.jetbrains.compose.web.renderComposable
import org.mpc.presentation.state.CoursePlanDraftStore
import org.mpc.presentation.viewModel.AppSettingsViewModel
import org.mpc.presentation.viewModel.CoursePlanViewModel
import org.mpc.presentation.viewModel.CourseSearchViewModel
import org.mpc.web.data.LocalStorageCoursePlanRepository
import org.mpc.web.data.LocalStorageSettingsRepository
import org.mpc.web.data.WebCourseRepository
import org.mpc.web.ui.App
import org.mpc.web.ui.AppViewModels
import org.mpc.web.ui.WebStyles
import org.mpc.web.ui.mpc.registerM3eElements

fun main() {
    registerM3eElements()
    // Built by hand: one screen and three view models don't need Metro's graph.
    val courses = WebCourseRepository()
    val viewModels = AppViewModels(
        search = CourseSearchViewModel(courses),
        plan = CoursePlanViewModel(LocalStorageCoursePlanRepository(courses), CoursePlanDraftStore()),
        settings = AppSettingsViewModel(LocalStorageSettingsRepository()),
        courses = courses,
    )
    // renderComposable appends to #root, so the static loading skeleton has to go first.
    document.getElementById("skeleton")?.remove()
    renderComposable(rootElementId = "root") {
        Style(WebStyles)
        App(viewModels)
    }
}
