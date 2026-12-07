package org.mpc.web.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import org.jetbrains.compose.web.dom.A
import org.jetbrains.compose.web.dom.Div
import org.jetbrains.compose.web.dom.Span
import org.jetbrains.compose.web.dom.Text
import org.mpc.domain.model.CURRENT_SEMESTER
import org.mpc.domain.model.CourseDetail
import org.mpc.domain.model.CourseSummary
import org.mpc.domain.model.DistributionCondition
import org.mpc.domain.repository.CourseRepository
import org.mpc.presentation.formatting.creditLabel
import org.mpc.presentation.formatting.scheduleDescription
import org.mpc.presentation.state.CourseDetailsLoadState
import org.mpc.presentation.state.courseDetailsLoadStates
import org.mpc.web.ui.mpc.ButtonVariant
import org.mpc.web.ui.mpc.MpcButton
import org.mpc.web.ui.mpc.MpcProgress

/** Compose's CourseDetailsView: facts, the official page, then the syllabus, with 加入/移除 pinned at the bottom. */
@Composable
internal fun CourseDetailsContent(
    course: CourseSummary,
    courseRepository: CourseRepository,
    isSelected: Boolean,
    canEditPlan: Boolean,
    onToggle: () -> Unit,
) {
    var loadState by remember(course.serialNo) {
        mutableStateOf<CourseDetailsLoadState>(CourseDetailsLoadState.Content(course))
    }
    var retryRequest by remember(course.serialNo) { mutableIntStateOf(0) }
    LaunchedEffect(course.serialNo, retryRequest) {
        courseRepository
            .courseDetailsLoadStates(CURRENT_SEMESTER, course.serialNo.value, course)
            .collect { loadState = it }
    }
    val content = loadState as? CourseDetailsLoadState.Content

    Div({ classes("sheet-body") }) {
        Div({ classes("muted") }) { Text(course.courseType.description) }
        FactGroup(
            "基本資訊",
            listOf(
                "學分" to "${course.credit.creditLabel()} 學分",
                "類別" to course.courseType.description,
                "授課教師" to course.teachers.filter { it.isNotBlank() }.joinToString("、").ifBlank { "未提供" },
                "開課單位" to listOf(course.collegeName, course.departmentName)
                    .filter(String::isNotBlank)
                    .distinct()
                    .joinToString(" · ")
                    .ifBlank { "未提供" },
                "課號" to course.classNo,
                "課程流水號" to course.serialNo.value,
            ),
        )
        FactGroup(
            "選課資訊",
            listOf(
                "上課時間" to course.scheduleDescription(),
                "選課人數" to "${course.admitCnt} / ${course.limitCnt} 人 · 候補 ${course.waitCnt} 人",
                "選課密碼" to course.passwordCard.description,
            ),
        )
        if (course.detailUrl.isNotBlank()) {
            A(course.detailUrl, {
                classes("detail-link")
                attr("target", "_blank")
                attr("rel", "noopener")
            }) { Text("查看官方課程頁面") }
        }

        if (loadState is CourseDetailsLoadState.Loading || content?.isLoading == true) {
            Div({ classes("detail-section", "loading-row") }) {
                MpcProgress()
                Span({ classes("muted") }) { Text("正在載入課程大綱…") }
            }
        }
        val errorMessage = when {
            loadState is CourseDetailsLoadState.Unavailable -> "無法載入這門課程。"
            content?.supplementalLoadFailed == true -> "無法載入完整課程資訊。"
            else -> null
        }
        errorMessage?.let { message ->
            Div({ classes("detail-section") }) {
                Div({ classes("warning") }) { Text(message) }
                Div { MpcButton("重試", { retryRequest++ }) }
            }
        }
        content?.detail?.let { Syllabus(it) }

        Div({ classes("sheet-footer") }) {
            MpcButton(
                text = if (isSelected) "從課表移除" else "加入課表",
                onClick = onToggle,
                variant = if (isSelected) ButtonVariant.REMOVE else ButtonVariant.FILLED,
                enabled = canEditPlan,
            )
        }
    }
}

@Composable
private fun FactGroup(
    title: String,
    facts: List<Pair<String, String>>,
) {
    Div({ classes("group-title") }) { Text(title) }
    Div({ classes("fact-group") }) {
        facts.forEach { (label, value) ->
            Div({ classes("fact-row") }) {
                Span({ classes("fact-label", "muted") }) { Text(label) }
                Span({ classes("fact-value") }) { Text(value) }
            }
        }
    }
}

@Composable
private fun Syllabus(detail: CourseDetail) {
    Div({ classes("syllabus-title") }) { Text("課程大綱") }
    DetailSection("課程目標", detail.objectives)
    DetailSection("課程內容", detail.content)
    DetailSection("教科書", detail.books)
    DetailSection("教學方式", detail.teachingMethod)
    DetailSection("評量方式", detail.gradingPolicy)
    DistributionConditions(detail.distributionConditions)
    val isEmpty = listOf(detail.objectives, detail.content, detail.books, detail.teachingMethod, detail.gradingPolicy)
        .all(String::isBlank) &&
        detail.distributionConditions.isEmpty()
    if (isEmpty) Div({ classes("muted") }) { Text("目前沒有課程大綱資料。") }
}

@Composable
private fun DetailSection(
    title: String,
    content: String,
) {
    if (content.isBlank()) return
    Div({ classes("detail-section") }) {
        Div({ classes("group-title") }) { Text(title) }
        Div({ classes("muted", "multiline") }) { Text(content) }
    }
}

@Composable
private fun DistributionConditions(conditions: List<DistributionCondition>) {
    Div({ classes("detail-section") }) {
        Div({ classes("group-title") }) { Text("分發條件") }
        if (conditions.isEmpty()) Div({ classes("muted") }) { Text("無") }
        conditions.sortedBy { it.priority }.forEachIndexed { index, condition ->
            Div({ classes("condition-row", "muted") }) {
                Span({ classes("condition-index") }) { Text("${index + 1}.") }
                Span({ classes("multiline") }) { Text(condition.rule) }
            }
        }
    }
}
