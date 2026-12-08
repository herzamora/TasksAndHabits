package com.herzamora.tasksandhabits.data
import com.herzamora.tasksandhabits.data.entity.HabitEntity
import com.herzamora.tasksandhabits.data.entity.HabitLogEntity
import com.herzamora.tasksandhabits.data.entity.TaskEntity
import com.herzamora.tasksandhabits.domain.Habit
import com.herzamora.tasksandhabits.domain.Task
import java.time.Instant
import java.time.LocalDate

fun TaskEntity.toDomain(): Task = Task(
    id = id,
    title = title,
    description = description,
    isCompleted = isCompleted,
    dueDate = dueDate?.let(LocalDate::parse),
    reminderAt = reminderAt?.let(Instant::ofEpochMilli),
    createdAt = Instant.ofEpochMilli(createdAt),
)

fun Task.toEntity(): TaskEntity = TaskEntity(
    id = id,
    title = title,
    description = description,
    isCompleted = isCompleted,
    dueDate = dueDate?.toString(), // ISO-8601: "2026-11-05"
    reminderAt = reminderAt?.toEpochMilli(),
    createdAt = createdAt.toEpochMilli(),
)

fun HabitEntity.toDomain(): Habit = Habit(
    id = id,
    title = title,
    isArchived = isArchived,
    createdAt = Instant.ofEpochMilli(createdAt),
)

fun Habit.toEntity(): HabitEntity = HabitEntity(
    id = id,
    title = title,
    isArchived = isArchived,
    createdAt = createdAt.toEpochMilli(),
)

/** Groups the logs into "set of completed dates" per habit id. */
fun List<HabitLogEntity>.toCompletedDates(): Map<Long, Set<LocalDate>> =
    groupBy(keySelector = { it.habitId }, valueTransform = { LocalDate.parse(it.date) })
        .mapValues { (_, dates) -> dates.toSet() }