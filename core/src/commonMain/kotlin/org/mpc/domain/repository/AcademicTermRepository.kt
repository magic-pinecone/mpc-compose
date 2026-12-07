package org.mpc.domain.repository

import org.mpc.domain.model.AcademicTerm

public interface AcademicTermRepository {
    /** The term's class days, or null when they are not known for [semester]. */
    public suspend fun term(semester: String): AcademicTerm?
}
