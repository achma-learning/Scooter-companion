package io.github.achmalearning.scootercompanion.domain

import io.github.achmalearning.scootercompanion.data.content.Task
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CareTimelineTest {

    private fun task(id: String, km: Int? = null, breakIn: List<Int> = emptyList()) = Task(
        id = id,
        cat = "engine",
        name = id,
        fr = id,
        intervalKm = km,
        breakInKm = breakIn,
        label = "",
        factory = "",
        severity = "normal"
    )

    @Test
    fun usedChecklistIsEmptyForNewScooter() {
        val tasks = listOf(task("engine-oil", 2000), task("brake-pads", 5000))
        val items = CareTimeline.usedBaselineChecklist(
            boughtUsed = false,
            availableTasks = tasks,
            records = emptyList(),
            purchaseKm = 0
        )
        assertTrue(items.isEmpty())
    }

    @Test
    fun usedChecklistMarksTasksLoggedAtOrAfterPurchaseKm() {
        val tasks = listOf(
            task("engine-oil", 2000),
            task("gear-oil", 5000),
            task("air-filter-clean", 3000),
            task("air-filter-replace", 6000),
            task("brake-pads", 5000)
        )
        val records = listOf(
            // Logged before purchase — should NOT mark checked.
            ServiceRecord(date = 1L, km = 4000, tasks = setOf("gear-oil")),
            // Logged at purchase — should mark checked.
            ServiceRecord(date = 2L, km = 5000, tasks = setOf("engine-oil"))
        )
        val items = CareTimeline.usedBaselineChecklist(
            boughtUsed = true,
            availableTasks = tasks,
            records = records,
            purchaseKm = 5000
        )
        // air-filter-replace is deduplicated when air-filter-clean is present.
        assertEquals(listOf("engine-oil", "gear-oil", "air-filter-clean", "brake-pads"), items.map { it.task.id })
        assertTrue(items.first { it.task.id == "engine-oil" }.checked)
        assertFalse(items.first { it.task.id == "gear-oil" }.checked)
    }

    @Test
    fun evolutionTimelineGroupsMilestonesAndMarksStates() {
        val oil = task("engine-oil", km = 2000, breakIn = listOf(500))
        val belt = task("belt", km = 6000)
        val statuses = listOf(
            TaskStatus(oil, lastKm = 0, lastDate = null, doneBefore = false, dueKm = 2000, dueDate = null, kmLeft = 200, daysLeft = null, progress = 0.9f, status = DueStatus.SOON),
            TaskStatus(belt, lastKm = 0, lastDate = null, doneBefore = false, dueKm = 6000, dueDate = null, kmLeft = 4200, daysLeft = null, progress = 0.3f, status = DueStatus.OK)
        )
        val timeline = CareTimeline.evolutionTimeline(
            currentKm = 1800,
            tasks = listOf(oil, belt),
            statuses = statuses
        )
        assertTrue(timeline.isNotEmpty())
        val at500 = timeline.firstOrNull { it.km == 500 }
        assertEquals(TimelineState.DONE, at500?.state)
        val at2000 = timeline.first { it.km == 2000 }
        assertEquals(TimelineState.DUE_SOON, at2000.state)
        val at6000 = timeline.first { it.km == 6000 }
        assertEquals(listOf("engine-oil", "belt"), at6000.tasks.map { it.id })
    }
}
