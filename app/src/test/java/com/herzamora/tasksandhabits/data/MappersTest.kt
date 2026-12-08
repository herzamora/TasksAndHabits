package com.herzamora.tasksandhabits.data
import com.herzamora.tasksandhabits.data.entity.HabitEntity
import com.herzamora.tasksandhabits.data.entity.HabitLogEntity
import com.herzamora.tasksandhabits.data.entity.TaskEntity
import com.herzamora.tasksandhabits.domain.Habit
import com.herzamora.tasksandhabits.domain.Task
import java.time.Instant
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Test

class MappersTest {
    private val created = Instant.parse("2026-11-01T12:00:00Z")
    private fun task(dueDate: LocalDate? = null, reminderAt: Instant? = null) = Task(
        id = 1,
        title = "t",
        description = null,
        isCompleted = false,
        dueDate = dueDate,
        reminderAt = reminderAt,
        createdAt = created,
    )
    @Test
    fun `task survives a round trip through the entity`() {
        val task = Task(
            id = 7,
            title = "Pay rent",
            description = "Before noon",
            isCompleted = true,
            dueDate = LocalDate.of(2026, 11, 5),
            reminderAt = Instant.parse("2026-11-05T09:30:00Z"),
            createdAt = created,
        )

        assertEquals(task, task.toEntity().toDomain())
    }
    @Test
    fun `task without optional fields survives a round trip`() {
        val task = task()

        assertEquals(task, task.toEntity().toDomain())
    }
    @Test
    fun `due date is stored as zero-padded ISO text`() {
        val entity = task(dueDate = LocalDate.of(2026, 1, 5)).toEntity()

        assertEquals("2026-01-05", entity.dueDate)
    }
    @Test
    fun `reminder and creation instants are stored as epoch millis`() {
        val reminder = Instant.parse("2026-11-05T09:30:00Z")

        val entity = task(reminderAt = reminder).toEntity()

        assertEquals(reminder.toEpochMilli(), entity.reminderAt)
        assertEquals(created.toEpochMilli(), entity.createdAt)
    }
    @Test
    fun `entity text and millis are read back as dates and instants`() {
        val entity = TaskEntity(
            id = 3,
            title = "x",
            dueDate = "2026-11-12",
            reminderAt = 1_000L,
            createdAt = 2_000L,
        )

        val task = entity.toDomain()

        assertEquals(LocalDate.of(2026, 11, 12), task.dueDate)
        assertEquals(Instant.ofEpochMilli(1_000L), task.reminderAt)
        assertEquals(Instant.ofEpochMilli(2_000L), task.createdAt)
    }
    @Test
    fun `habit survives a round trip through the entity`() {
        val habit = Habit(id = 4, title = "Read", isArchived = true, createdAt = created)

        assertEquals(habit, habit.toEntity().toDomain())
    }
    @Test
    fun `habit entity is mapped field by field`() {
        val entity = HabitEntity(id = 9, title = "Run", isArchived = false, createdAt = 5_000L)

        assertEquals(
            Habit(id = 9, title = "Run", isArchived = false, createdAt = Instant.ofEpochMilli(5_000L)),
            entity.toDomain(),
        )
    }
    @Test
    fun `logs are grouped into completed dates per habit`() {
        val logs = listOf(
            HabitLogEntity(habitId = 1, date = "2026-11-02"),
            HabitLogEntity(habitId = 1, date = "2026-11-01"),
            HabitLogEntity(habitId = 2, date = "2026-11-02"),
        )

        assertEquals(
            mapOf(
                1L to setOf(LocalDate.of(2026, 11, 1), LocalDate.of(2026, 11, 2)),
                2L to setOf(LocalDate.of(2026, 11, 2)),
            ),
            logs.toCompletedDates(),
        )
    }
    @Test
    fun `no logs gives an empty map`() {
        assertEquals(emptyMap<Long, Set<LocalDate>>(), emptyList<HabitLogEntity>().toCompletedDates())
    }
}