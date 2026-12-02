package com.example.tasks.data

import kotlinx.coroutines.flow.Flow

enum class SortOrder(val value: Int, val label: String) {
    DATE_ASC(0, "Дата ↑"),
    DATE_DESC(1, "Дата ↓"),
    TITLE_ASC(2, "А–Я");

    companion object {
        fun fromValue(value: Int): SortOrder =
            values().firstOrNull { it.value == value } ?: DATE_ASC
    }
}

interface TasksRepository {

    fun getTasksStream(): Flow<List<Task>>

    fun getTaskStream(id: Int): Flow<Task?>

    fun getSelectedDateStream(): Flow<String>

    fun getSortOrderStream(): Flow<SortOrder>

    suspend fun insertTask(task: Task)

    suspend fun deleteTask(task: Task)

    suspend fun updateTask(task: Task)

    suspend fun saveSelectedDate(date: String)

    suspend fun saveSortOrder(sortOrder: SortOrder)
}
