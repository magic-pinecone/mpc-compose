package org.mpc.presentation.state

import org.mpc.domain.model.CoursePlan

public sealed interface CoursePlanUiState {
    public data object Loading : CoursePlanUiState

    public data class Success(
        val plan: CoursePlan,
    ) : CoursePlanUiState

    public data class Failure(
        val cause: Throwable,
    ) : CoursePlanUiState
}
