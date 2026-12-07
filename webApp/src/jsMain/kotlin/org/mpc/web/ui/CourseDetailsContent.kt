package org.mpc.web.ui

import androidx.compose.runtime.Composable
import org.jetbrains.compose.web.dom.Div
import org.jetbrains.compose.web.dom.Text
import org.mpc.domain.model.CourseSummary
import org.mpc.presentation.formatting.departmentText
import org.mpc.presentation.formatting.enrollmentText
import org.mpc.presentation.formatting.primaryMetadataText
import org.mpc.presentation.formatting.scheduleDescription
import org.mpc.web.ui.mpc.ButtonVariant
import org.mpc.web.ui.mpc.MpcButton
import org.mpc.web.ui.mpc.MpcList
import org.mpc.web.ui.mpc.MpcListItem

/** Compose's CourseDetailsBottomSheet, summary part. */
@Composable
internal fun CourseDetailsContent(
    course: CourseSummary,
    isSelected: Boolean,
    onToggle: () -> Unit,
) {
    Div({ classes("sheet-body") }) {
        Div({ classes("muted") }) { Text(course.primaryMetadataText()) }
        MpcList {
            MpcListItem(course.departmentText(), leadingIcon = "school")
            MpcListItem(course.scheduleDescription(), leadingIcon = "schedule")
            MpcListItem("修課人數 ${course.enrollmentText()}", leadingIcon = "group")
            MpcListItem("密碼卡 ${course.passwordCard.description}", leadingIcon = "key")
        }
        MpcButton(
            text = if (isSelected) "從課表移除" else "加入課表",
            onClick = onToggle,
            variant = if (isSelected) ButtonVariant.TONAL else ButtonVariant.FILLED,
        )
    }
}
