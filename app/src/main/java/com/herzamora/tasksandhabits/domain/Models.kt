package com.herzamora.tasksandhabits.domain
import java.time.Instant
import java.time.LocalDate

data class Task(
    val id: Long,
    val title: String,
    val description: String?,
    val isCompleted: Boolean,
    /** Calendar date only. */
    val dueDate: LocalDate?,
    /** Exact moment of the reminder. */
    val reminderAt: Instant?,
    val createdAt: Instant,
)

data class Habit(
    val id: Long,
    val title: String,
    val isArchived: Boolean,
    val createdAt: Instant,
)
