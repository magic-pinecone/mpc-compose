package org.mpc.presentation.viewModel

import de.infix.testBalloon.framework.core.testSuite
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.mpc.domain.model.CURRENT_SEMESTER
import org.mpc.domain.model.CoursePlan
import org.mpc.domain.repository.CoursePlanRepository
import org.mpc.domain.schedule.scheduleCourse
import org.mpc.presentation.state.CoursePlanDraftStore
import org.mpc.presentation.state.CoursePlanUiState
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertTrue

private class FakePlanRepository : CoursePlanRepository {
    var stored = CoursePlan(CURRENT_SEMESTER, emptyMap())
    var loadFailure: Throwable? = null
    var saveCount = 0

    override suspend fun loadPlan(semester: String): CoursePlan {
        loadFailure?.let { throw it }
        return stored
    }

    override suspend fun savePlan(plan: CoursePlan) {
        saveCount++
        stored = plan
    }

    override suspend fun deletePlan(semester: String) {
        stored = CoursePlan(semester, emptyMap())
    }
}

private val calculus = scheduleCourse("10001", "微積分")
private val physics = scheduleCourse("10002", "普通物理")

private fun planTest(
    repository: FakePlanRepository = FakePlanRepository(),
    body: suspend TestScope.(CoursePlanViewModel, FakePlanRepository) -> Unit,
) = runTest {
    Dispatchers.setMain(StandardTestDispatcher(testScheduler))
    try {
        val viewModel = CoursePlanViewModel(repository, CoursePlanDraftStore())
        testScheduler.advanceUntilIdle()
        body(viewModel, repository)
    } finally {
        Dispatchers.resetMain()
    }
}

private val CoursePlanViewModel.success get() = uiState.value as CoursePlanUiState.Success

val coursePlanViewModelTests by testSuite {
    test("retry reloads the stored timetable after a load failure") {
        val repository = FakePlanRepository().apply {
            stored = CoursePlan(CURRENT_SEMESTER, mapOf(calculus.serialNo to calculus))
            loadFailure = IllegalStateException("Catalog unavailable")
        }
        planTest(repository) { viewModel, _ ->
            assertIs<CoursePlanUiState.Failure>(viewModel.uiState.value)
            viewModel.retryLoad()
            assertEquals(CoursePlanUiState.Loading, viewModel.uiState.value)
            testScheduler.advanceUntilIdle()
            assertIs<CoursePlanUiState.Failure>(viewModel.uiState.value)

            repository.loadFailure = null
            viewModel.retryLoad()
            testScheduler.advanceUntilIdle()
            assertEquals(repository.stored, viewModel.success.plan)
            assertFalse(viewModel.success.canSaveOrDiscard)
        }
    }

    test("a toggle is unsaved until the plan is saved") {
        planTest { viewModel, repository ->
            viewModel.toggleCourse(calculus)
            assertTrue(viewModel.success.hasUnsavedChanges)
            assertEquals(0, repository.saveCount)

            viewModel.savePlan()
            testScheduler.advanceUntilIdle()
            assertFalse(viewModel.success.canSaveOrDiscard)
            assertEquals(setOf(calculus.serialNo), repository.stored.selectedCourses.keys)
        }
    }

    test("a shared plan is a preview that only saving stores") {
        planTest { viewModel, repository ->
            viewModel.previewSharedCourses(listOf(calculus, physics))
            assertTrue(viewModel.success.isPreview)
            assertFalse(viewModel.success.hasUnsavedChanges)
            assertTrue(repository.stored.selectedCourses.isEmpty())

            viewModel.savePlan()
            testScheduler.advanceUntilIdle()
            assertFalse(viewModel.success.isPreview)
            assertEquals(setOf(calculus.serialNo, physics.serialNo), repository.stored.selectedCourses.keys)
        }
    }

    test("clearing removes every course as one unsaved change that restoring undoes") {
        planTest { viewModel, repository ->
            viewModel.toggleCourse(calculus)
            viewModel.toggleCourse(physics)
            viewModel.savePlan()
            testScheduler.advanceUntilIdle()
            val selected = viewModel.success.plan.selectedCourses.values.toList()

            viewModel.clearCourses()
            assertTrue(viewModel.success.plan.selectedCourses.isEmpty())
            assertTrue(viewModel.success.hasUnsavedChanges)
            assertEquals(2, repository.stored.selectedCourses.size)

            viewModel.restoreCourses(selected)
            assertEquals(setOf(calculus.serialNo, physics.serialNo), viewModel.success.plan.selectedCourses.keys)
        }
    }

    test("clearing an empty plan changes nothing") {
        planTest { viewModel, _ ->
            viewModel.clearCourses()
            assertFalse(viewModel.success.hasUnsavedChanges)
        }
    }

    test("discarding brings back the stored plan") {
        planTest { viewModel, repository ->
            repository.stored = CoursePlan(CURRENT_SEMESTER, mapOf(physics.serialNo to physics))
            viewModel.previewSharedCourses(listOf(calculus))
            viewModel.toggleCourse(physics)

            viewModel.discardChanges()
            testScheduler.advanceUntilIdle()
            assertEquals(setOf(physics.serialNo), viewModel.success.plan.selectedCourses.keys)
            assertFalse(viewModel.success.canSaveOrDiscard)
        }
    }

    test("a change made while saving stays unsaved") {
        planTest { viewModel, _ ->
            viewModel.toggleCourse(calculus)
            viewModel.savePlan()
            viewModel.toggleCourse(physics)
            testScheduler.advanceUntilIdle()
            assertTrue(viewModel.success.hasUnsavedChanges)
        }
    }
}
