package io.github.achmalearning.scootercompanion.domain

import io.github.achmalearning.scootercompanion.data.content.Task

enum class TimelineState { DONE, DUE_NOW, DUE_SOON, UPCOMING }

/** One item in the post-purchase reset checklist for a scooter bought used. */
data class UsedBaselineItem(
    val task: Task,
    val checked: Boolean
)

/** One mileage node on the scooter's maintenance evolution timeline. */
data class TimelineMilestone(
    val km: Int,
    val state: TimelineState,
    val tasks: List<Task>
)

/**
 * Pure domain logic ported from v2's care features:
 * 1. Post-purchase baseline checklist when a scooter was bought used.
 * 2. Mileage-based maintenance evolution timeline derived from the scooter's actual tasks.
 */
object CareTimeline {

    /** Priority task IDs that every used-scooter buyer should verify/reset first. */
    private val baselinePriorityIds = listOf(
        "engine-oil",
        "gear-oil",
        "air-filter-clean",
        "air-filter-replace",
        "plug-replace",
        "belt",
        "brake-pads",
        "brake-fluid",
        "coolant-level",
        "tyre-condition",
        "battery"
    )

    /**
     * Builds the used-scooter reset checklist from [availableTasks] (already filtered for the
     * scooter's powertrain/cooling/fuel system). An item is checked once logged in [records]
     * at or after [purchaseKm].
     */
    fun usedBaselineChecklist(
        boughtUsed: Boolean,
        availableTasks: List<Task>,
        records: List<ServiceRecord>,
        purchaseKm: Int
    ): List<UsedBaselineItem> {
        if (!boughtUsed) return emptyList()
        val byId = availableTasks.associateBy { it.id }
        val chosen = mutableListOf<Task>()
        for (id in baselinePriorityIds) {
            // Avoid duplicating both air-filter-clean and air-filter-replace if both exist.
            if (id == "air-filter-replace" && chosen.any { it.id == "air-filter-clean" }) continue
            byId[id]?.let { chosen += it }
        }
        val loggedAfterPurchase = records
            .filter { it.km >= purchaseKm }
            .flatMap { it.tasks }
            .toSet()
        return chosen.map { task ->
            UsedBaselineItem(task = task, checked = task.id in loggedAfterPurchase)
        }
    }

    /**
     * Builds an ordered mileage evolution timeline around [currentKm] using the scooter's
     * km-based maintenance [tasks] and their current [statuses].
     */
    fun evolutionTimeline(
        currentKm: Int,
        tasks: List<Task>,
        statuses: List<TaskStatus>,
        maxNodes: Int = 8
    ): List<TimelineMilestone> {
        val kmTasks = tasks.filter { (it.intervalKm ?: 0) > 0 || it.breakInKm.isNotEmpty() }
        if (kmTasks.isEmpty()) return emptyList()

        val statusById = statuses.associateBy { it.task.id }
        val windowStart = (currentKm - 2000).coerceAtLeast(0)
        val windowEnd = currentKm + 12000

        // Collect candidate mileage points from break-in schedules and repeating intervals.
        val points = sortedSetOf<Int>()
        for (t in kmTasks) {
            t.breakInKm.forEach { b -> if (b in windowStart..windowEnd) points += b }
            val step = t.intervalKm ?: continue
            if (step <= 0) continue
            val firstMultiple = ((windowStart / step).coerceAtLeast(1)) * step
            var km = firstMultiple
            var guard = 0
            while (km <= windowEnd && guard < 24) {
                if (km > 0 && km >= windowStart) points += km
                km += step
                guard++
            }
        }

        val nodes = points.mapNotNull { milestoneKm ->
            val matching = kmTasks.filter { t ->
                val isBreakIn = milestoneKm in t.breakInKm
                val step = t.intervalKm
                val isMultiple = step != null && step > 0 && milestoneKm > 0 && milestoneKm % step == 0
                isBreakIn || isMultiple
            }
            if (matching.isEmpty()) return@mapNotNull null

            val anyOverdue = matching.any { t -> statusById[t.id]?.status == DueStatus.OVERDUE }
            val anySoon = matching.any { t -> statusById[t.id]?.status == DueStatus.SOON }
            val delta = milestoneKm - currentKm
            val state = when {
                delta < -250 -> TimelineState.DONE
                delta <= 0 -> if (anyOverdue) TimelineState.DUE_NOW else TimelineState.DONE
                delta <= 400 || anySoon -> TimelineState.DUE_SOON
                else -> TimelineState.UPCOMING
            }
            TimelineMilestone(km = milestoneKm, state = state, tasks = matching)
        }

        // Keep at most 1 completed milestone before currentKm plus upcoming ones up to maxNodes.
        val past = nodes.filter { it.km <= currentKm }.takeLast(2)
        val future = nodes.filter { it.km > currentKm }.take((maxNodes - past.size).coerceAtLeast(1))
        return past + future
    }
}
