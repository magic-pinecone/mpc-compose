package org.mpc.presentation.viewModel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import co.touchlab.kermit.Logger
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesIntoMap
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.binding
import dev.zacsweers.metrox.viewmodel.ViewModelKey
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.mpc.domain.model.CURRENT_SEMESTER
import org.mpc.domain.model.CoursePlan
import org.mpc.domain.model.CourseSummary
import org.mpc.domain.repository.CoursePlanRepository
import org.mpc.presentation.state.CoursePlanDraftStore
import org.mpc.presentation.state.CoursePlanUiState

@Inject
@ViewModelKey
@ContributesIntoMap(
    scope = AppScope::class,
    binding = binding<ViewModel>(),
)
public class CoursePlanViewModel(
    private val coursePlanRepository: CoursePlanRepository,
    private val draftStore: CoursePlanDraftStore,
) : ViewModel() {
    private val semester = CURRENT_SEMESTER

    public val uiState: StateFlow<CoursePlanUiState> = draftStore.uiState

    private val saveResults = Channel<Boolean>(capacity = Channel.BUFFERED)
    public val saveResult: Flow<Boolean> = saveResults.receiveAsFlow()

    private val saveRequests = Channel<CoursePlan>(capacity = Channel.CONFLATED)

    init {
        loadPlan()
        collectSaveRequests()
    }

    public fun retryLoad() {
        if (draftStore.beginRetry()) loadPlan()
    }

    private fun loadPlan() {
        if (!draftStore.shouldLoad(semester)) {
            return
        }

        viewModelScope.launch {
            runCatching {
                coursePlanRepository.loadPlan(semester)
            }.onSuccess(draftStore::acceptLoadedPlan)
                .onFailure { cause ->
                    cause.rethrowIfCancellationOrFatal()
                    draftStore.acceptLoadFailure(cause)
                }
        }
    }

    public fun toggleCourse(course: CourseSummary) {
        draftStore.toggleCourse(course)
    }

    /** Removes every selected course; like a toggle, it stays unsaved until [savePlan]. */
    public fun clearCourses() {
        draftStore.replaceCourses(emptyList())
    }

    /** Puts back [courses], e.g. to undo [clearCourses]. */
    public fun restoreCourses(courses: Collection<CourseSummary>) {
        draftStore.replaceCourses(courses)
    }

    /** Shows [courses] from a shared link as a preview; nothing is stored until [savePlan]. */
    public fun previewSharedCourses(courses: List<CourseSummary>) {
        draftStore.showPreview(CoursePlan(semester, courses.associateBy { it.serialNo }))
    }

    /** Drops unsaved changes or a preview by reloading the stored plan. */
    public fun discardChanges() {
        viewModelScope.launch {
            runCatching {
                coursePlanRepository.loadPlan(semester)
            }.onSuccess(draftStore::replaceWithStoredPlan)
                .onFailure { cause ->
                    cause.rethrowIfCancellationOrFatal()
                    Logger.e(cause.toString())
                }
        }
    }

    public fun savePlan() {
        val plan = (uiState.value as? CoursePlanUiState.Success)?.plan
            ?: return

        saveRequests.trySend(plan)
    }

    private fun collectSaveRequests() {
        viewModelScope.launch {
            for (plan in saveRequests) {
                runCatching {
                    withContext(NonCancellable) {
                        var pendingPlan: CoursePlan = plan

                        while (true) {
                            coursePlanRepository.savePlan(pendingPlan)
                            pendingPlan = saveRequests.tryReceive().getOrNull() ?: break
                        }
                        pendingPlan
                    }
                }.onSuccess { savedPlan ->
                    draftStore.acceptSavedPlan(savedPlan)
                    saveResults.trySend(true)
                }.onFailure { cause ->
                    cause.rethrowIfCancellationOrFatal()
                    Logger.e(cause.toString())
                    saveResults.trySend(false)
                }
            }
        }
    }
}
