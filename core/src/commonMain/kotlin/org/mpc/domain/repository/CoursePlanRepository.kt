package org.mpc.domain.repository

import org.mpc.domain.model.CoursePlan

public interface CoursePlanRepository {
    public suspend fun loadPlan(semester: String): CoursePlan

    public suspend fun savePlan(plan: CoursePlan)

    public suspend fun deletePlan(semester: String)
}
