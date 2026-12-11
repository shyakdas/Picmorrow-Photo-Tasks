package com.picmorrow.feature.widget.domain

import com.picmorrow.feature.phototasks.domain.model.PhotoTask
import com.picmorrow.feature.phototasks.domain.model.TaskCategory

/** The open task whose reminder comes next, shown by the home screen widget. */
data class NextReminder(
    val taskId: Long,
    val title: String,
    val category: TaskCategory,
    val reminderAtMillis: Long,
)

/** The open task with the earliest reminder still ahead of [nowMillis], or null when there is none. */
fun nextReminder(tasks: List<PhotoTask>, nowMillis: Long): NextReminder? =
    tasks
        .filter { it.completedAtMillis == null && (it.reminderAtMillis ?: Long.MIN_VALUE) > nowMillis }
        .minWithOrNull(compareBy<PhotoTask> { it.reminderAtMillis }.thenBy { it.id })
        ?.let { task ->
            NextReminder(
                taskId = task.id,
                title = task.title,
                category = task.category,
                reminderAtMillis = checkNotNull(task.reminderAtMillis),
            )
        }
