package org.mpc.presentation.model

import org.mpc.domain.model.CourseDay
import org.mpc.domain.model.CoursePlan

/**
 * Lite's 衝堂 count: how many class slots (a day and a period) hold more than one course.
 * A course listing the same slot twice still counts once.
 */
public fun CoursePlan.conflictSlotCount(): Int = selectedCourses.values
    .flatMap { course -> course.classTimes.filter { it.day != CourseDay.UNKNOWN }.distinct() }
    .groupingBy { it }
    .eachCount()
    .count { (_, courses) -> courses > 1 }

/** A block placed in one of [laneCount] side-by-side columns, because other blocks share its slots. */
public data class TimetableLane(
    val block: CourseTimetableBlock,
    val lane: Int,
    val laneCount: Int,
)

/**
 * Splits each day so overlapping blocks sit side by side. Blocks that overlap, directly or through
 * a chain, form a group; each block takes the first lane free at its start, and the group is as
 * wide as its most lanes. A block that overlaps nothing gets the whole column.
 */
public fun List<CourseTimetableBlock>.toTimetableLanes(): List<TimetableLane> = groupBy { it.time.day }
    .values
    .flatMap { dayBlocks ->
        val sorted = dayBlocks.sortedWith(compareBy({ it.time.period.order }, { it.serialNo.value }))
        val groups = mutableListOf<MutableList<CourseTimetableBlock>>()
        var groupEnd = Int.MIN_VALUE
        sorted.forEach { block ->
            if (groups.isEmpty() || block.start >= groupEnd) groups += mutableListOf<CourseTimetableBlock>()
            groups.last() += block
            groupEnd = maxOf(groupEnd, block.end)
        }
        groups.flatMap { group ->
            val laneEnds = mutableListOf<Int>()
            val lanes = group.map { block ->
                val free = laneEnds.indexOfFirst { it <= block.start }
                val lane = if (free >= 0) free else laneEnds.size.also { laneEnds += 0 }
                laneEnds[lane] = block.end
                block to lane
            }
            lanes.map { (block, lane) -> TimetableLane(block, lane, laneEnds.size) }
        }
    }

private val CourseTimetableBlock.start: Int get() = time.period.order
private val CourseTimetableBlock.end: Int get() = time.period.order + span
