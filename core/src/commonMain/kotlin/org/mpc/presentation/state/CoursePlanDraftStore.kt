package org.mpc.presentation.state

import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import org.mpc.domain.model.CoursePlan
import org.mpc.domain.model.CourseSummary
import org.mpc.domain.model.addCourse
import org.mpc.domain.model.removeCourse

@Inject
@SingleIn(AppScope::class)
public class CoursePlanDraftStore {
    private val _uiState = MutableStateFlow<CoursePlanUiState>(CoursePlanUiState.Loading)

    public val uiState: StateFlow<CoursePlanUiState> = _uiState.asStateFlow()

    public fun shouldLoad(semester: String): Boolean {
        val currentState = uiState.value
        return currentState !is CoursePlanUiState.Success ||
            currentState.plan.semester != semester
    }

    public fun acceptLoadedPlan(plan: CoursePlan) {
        _uiState.update { currentState ->
            if (
                currentState is CoursePlanUiState.Success &&
                currentState.plan.semester == plan.semester
            ) {
                currentState
            } else {
                CoursePlanUiState.Success(plan)
            }
        }
    }

    public fun acceptLoadFailure(cause: Throwable) {
        _uiState.update { currentState ->
            if (currentState is CoursePlanUiState.Loading) {
                CoursePlanUiState.Failure(cause)
            } else {
                currentState
            }
        }
    }

    internal fun beginRetry(): Boolean {
        val failed = _uiState.value as? CoursePlanUiState.Failure ?: return false
        return _uiState.compareAndSet(failed, CoursePlanUiState.Loading)
    }

    public fun toggleCourse(course: CourseSummary) {
        _uiState.update { currentState ->
            if (currentState !is CoursePlanUiState.Success) {
                return@update currentState
            }

            val updatedPlan =
                if (
                    currentState.plan.selectedCourses.containsKey(course.serialNo)
                ) {
                    currentState.plan.removeCourse(course)
                } else {
                    currentState.plan.addCourse(course)
                }

            currentState.copy(plan = updatedPlan, hasUnsavedChanges = true)
        }
    }

    /** Replaces the selected courses as one unsaved change; does nothing if they're already [courses]. */
    public fun replaceCourses(courses: Collection<CourseSummary>) {
        _uiState.update { currentState ->
            if (currentState !is CoursePlanUiState.Success) return@update currentState
            val selected = courses.associateBy { it.serialNo }
            if (selected == currentState.plan.selectedCourses) return@update currentState
            currentState.copy(plan = currentState.plan.copy(selectedCourses = selected), hasUnsavedChanges = true)
        }
    }

    /** Shows a shared plan without storing it; saving keeps it and discarding brings back the stored one. */
    public fun showPreview(plan: CoursePlan) {
        _uiState.value = CoursePlanUiState.Success(plan, isPreview = true)
    }

    /** Replaces the draft with the stored plan, dropping unsaved changes and any preview. */
    public fun replaceWithStoredPlan(plan: CoursePlan) {
        _uiState.value = CoursePlanUiState.Success(plan)
    }

    /** Marks [plan] as stored, unless the draft changed again while it was being saved. */
    public fun acceptSavedPlan(plan: CoursePlan) {
        _uiState.update { currentState ->
            if (currentState is CoursePlanUiState.Success && currentState.plan == plan) {
                currentState.copy(hasUnsavedChanges = false, isPreview = false)
            } else {
                currentState
            }
        }
    }
}
