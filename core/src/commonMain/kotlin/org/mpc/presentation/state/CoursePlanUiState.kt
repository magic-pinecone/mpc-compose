package org.mpc.presentation.state

import org.mpc.domain.model.CoursePlan

public sealed interface CoursePlanUiState {
    public data object Loading : CoursePlanUiState

    /**
     * @property hasUnsavedChanges the draft differs from what was last loaded or saved.
     * @property isPreview the draft came from a shared link and isn't stored yet; saving keeps it.
     */
    public data class Success(
        val plan: CoursePlan,
        val hasUnsavedChanges: Boolean = false,
        val isPreview: Boolean = false,
    ) : CoursePlanUiState {
        /** Saving or discarding means something only when the draft isn't the stored plan. */
        val canSaveOrDiscard: Boolean get() = hasUnsavedChanges || isPreview
    }

    public data class Failure(
        val cause: Throwable,
    ) : CoursePlanUiState
}
