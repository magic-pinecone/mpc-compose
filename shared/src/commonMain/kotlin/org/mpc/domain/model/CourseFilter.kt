package org.mpc.domain.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
sealed interface CourseFilter {
    @Serializable
    data class Teacher(
        val name: String,
    ) : CourseFilter

    @Serializable
    data class Department(
        val name: String,
    ) : CourseFilter

    @Serializable
    data class College(
        val name: String,
    ) : CourseFilter

    @Serializable
    data class Type(
        @SerialName("courseType")
        val type: CourseType,
    ) : CourseFilter

    @Serializable
    data class Credits(
        val credits: Double,
    ) : CourseFilter

    @Serializable
    data class Seats(
        val availability: SeatAvailability,
    ) : CourseFilter

    @Serializable
    data class Schedule(
        val slots: Set<CourseTime>,
        val match: SlotMatch,
    ) : CourseFilter
}

enum class SeatAvailability { OPEN, FULL }

enum class SlotMatch { FITS_WITHIN, OVERLAPS }
