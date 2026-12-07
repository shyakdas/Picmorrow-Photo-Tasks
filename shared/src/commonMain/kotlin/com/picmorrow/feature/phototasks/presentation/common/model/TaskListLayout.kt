package com.picmorrow.feature.phototasks.presentation.common.model

/** How a task list is drawn: roomy cards, or a dense wall of photo tiles for long lists. */
enum class TaskListLayout {
    Cards,
    Wall,
    ;

    /** The other layout, for the toggle in the header. */
    fun toggled(): TaskListLayout = if (this == Cards) Wall else Cards
}
