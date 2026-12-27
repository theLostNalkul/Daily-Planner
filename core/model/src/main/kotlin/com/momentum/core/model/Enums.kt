package com.momentum.core.model

import kotlinx.serialization.Serializable

@Serializable
enum class TaskCategory(val label: String) {
    ACADEMICS("Academics"),
    CODING("Coding"),
    HEALTH("Health"),
    GENERAL("General"),
}

@Serializable
enum class TaskStatus(val label: String) {
    TODO("To Do"),
    IN_PROGRESS("In Progress"),
    COMPLETED("Completed"),
}

@Serializable
enum class TaskPriority(val label: String, val sortWeight: Int) {
    LOW("Low", 1),
    MEDIUM("Medium", 2),
    HIGH("High", 3),
    URGENT("Urgent", 4),
}

@Serializable
enum class RecurrenceType(val label: String) {
    NONE("None"),
    DAILY("Daily"),
    WEEKDAYS("Weekdays"),
    WEEKLY("Weekly"),
    CUSTOM("Custom"),
}

@Serializable
enum class AssessmentKind(val label: String) {
    EXAM("Exam"),
    QUIZ("Quiz"),
    LAB("Lab"),
    PROJECT("Project"),
}

@Serializable
enum class FreezeEventType {
    INITIAL,
    EARNED,
    USED,
}

@Serializable
enum class ThemeMode(val label: String) {
    SYSTEM("System"),
    LIGHT("Light"),
    DARK("Dark"),
    DARK_NIGHT("OLED Black"),
}

@Serializable
enum class FocusModule(val label: String, val subtitle: String) {
    TASKS("Daily Tasks", "To-dos, priorities & routines"),
    HABITS("Habits & Streaks", "Wake-up, exercise & brushing"),
    HYDRATION("Hydration", "Water goals & quick logging"),
    WORKOUTS("Workouts & Study", "Session timer & time tracking"),
    ACADEMICS("Academics", "Subjects, syllabus & grades"),
    CALENDAR("Calendar & Events", "Schedule & upcoming plans"),
}

@Serializable
enum class SubjectAccent(val label: String) {
    SLATE("Blueprint Slate"),
    OCHRE("Drafting Ochre"),
    SAGE("Botanical Ink"),
    SIGNAL("Signal Vermilion"),
}
