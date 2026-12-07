package org.mpc.domain.model

public sealed interface CourseFilter {
    public data class Teacher(
        val name: String,
    ) : CourseFilter

    public data class Department(
        val name: String,
    ) : CourseFilter

    public data class College(
        val name: String,
    ) : CourseFilter

    public data class Type(
        val type: CourseType,
    ) : CourseFilter

    public data class Credits(
        val credits: Double,
    ) : CourseFilter

    public data class Seats(
        val availability: SeatAvailability,
    ) : CourseFilter

    public data class Schedule(
        val slots: Set<CourseTime>,
        val match: SlotMatch,
    ) : CourseFilter
}

public enum class SeatAvailability { OPEN, FULL }

public enum class SlotMatch { FITS_WITHIN, OVERLAPS }
