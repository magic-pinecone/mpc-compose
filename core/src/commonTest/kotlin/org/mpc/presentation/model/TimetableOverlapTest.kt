package org.mpc.presentation.model

import de.infix.testBalloon.framework.core.testSuite
import org.mpc.domain.model.CourseDay.MONDAY
import org.mpc.domain.model.CourseDay.TUESDAY
import org.mpc.domain.model.CourseDay.UNKNOWN
import org.mpc.domain.model.CoursePeriod.FOUR
import org.mpc.domain.model.CoursePeriod.ONE
import org.mpc.domain.model.CoursePeriod.THREE
import org.mpc.domain.model.CoursePeriod.TWO
import org.mpc.domain.schedule.at
import org.mpc.domain.schedule.scheduleCourse
import org.mpc.domain.schedule.schedulePlan
import kotlin.test.assertEquals

val timetableOverlapTests by testSuite {
    test("no shared slots means no conflict") {
        val plan = schedulePlan(
            scheduleCourse("10001", "微積分", *at(MONDAY, ONE, TWO)),
            scheduleCourse("10002", "物理", *at(MONDAY, THREE), *at(TUESDAY, ONE)),
        )
        assertEquals(0, plan.conflictSlotCount())
    }

    test("counts each shared slot once, as Lite does") {
        val plan = schedulePlan(
            scheduleCourse("10001", "微積分", *at(MONDAY, ONE, TWO, THREE)),
            scheduleCourse("10002", "物理", *at(MONDAY, TWO, THREE)),
            // A third course on an already shared slot doesn't add another.
            scheduleCourse("10003", "化學", *at(MONDAY, THREE)),
        )
        assertEquals(2, plan.conflictSlotCount())
    }

    test("a course repeating its own slot or one without a time is not a conflict") {
        val plan = schedulePlan(
            scheduleCourse("10001", "微積分", *at(MONDAY, ONE), *at(MONDAY, ONE)),
            scheduleCourse("10002", "專題", *at(UNKNOWN, ONE)),
            scheduleCourse("10003", "實習", *at(UNKNOWN, ONE)),
        )
        assertEquals(0, plan.conflictSlotCount())
    }

    test("a block that overlaps nothing takes the whole column") {
        val lanes = schedulePlan(
            scheduleCourse("10001", "微積分", *at(MONDAY, ONE, TWO)),
            scheduleCourse("10002", "物理", *at(MONDAY, THREE)),
        ).toTimetableBlocks().toTimetableLanes()
        assertEquals(listOf(0 to 1, 0 to 1), lanes.map { it.lane to it.laneCount })
    }

    test("overlapping blocks sit side by side and a later block reuses a freed lane") {
        val lanes = schedulePlan(
            scheduleCourse("10001", "微積分", *at(MONDAY, ONE, TWO)),
            scheduleCourse("10002", "物理", *at(MONDAY, TWO, THREE)),
            // Overlaps 物理 only; 微積分's lane is free again by period 3.
            scheduleCourse("10003", "化學", *at(MONDAY, THREE, FOUR)),
            scheduleCourse("10004", "英文", *at(TUESDAY, ONE)),
        ).toTimetableBlocks().toTimetableLanes().associate { it.block.title to (it.lane to it.laneCount) }
        assertEquals(
            mapOf("微積分" to (0 to 2), "物理" to (1 to 2), "化學" to (0 to 2), "英文" to (0 to 1)),
            lanes,
        )
    }
}
