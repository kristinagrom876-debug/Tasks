package com.example.tasks.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.tasks.data.SortOrder
import com.example.tasks.data.Task
import com.example.tasks.data.TasksRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate

data class TasksUiState(
    val selectedDate: String = LocalDate.now().toString(),
    val sortOrder: SortOrder = SortOrder.DATE_ASC,
    val tasks: List<Task> = emptyList()
)

class TasksViewModel(private val repository: TasksRepository) : ViewModel() {

    val uiState: StateFlow<TasksUiState> = combine(
        repository.getSelectedDateStream(),
        repository.getSortOrderStream(),
        repository.getTasksStream()
    ) { selectedDate, sortOrder, tasks ->
        TasksUiState(
            selectedDate = selectedDate,
            sortOrder = sortOrder,
            tasks = tasks
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = TasksUiState()
    )

    fun showPreviousDate() {
        val previousDate = LocalDate.parse(uiState.value.selectedDate).minusDays(1)
        if (!previousDate.isBefore(LocalDate.now())) {
            saveDate(previousDate)
        }
    }

    fun showNextDate() {
        saveDate(LocalDate.parse(uiState.value.selectedDate).plusDays(1))
    }

    fun selectDate(date: LocalDate) {
        if (!date.isBefore(LocalDate.now())) {
            saveDate(date)
        }
    }

    fun selectSortOrder(sortOrder: SortOrder) {
        viewModelScope.launch {
            repository.saveSortOrder(sortOrder)
        }
    }

    private fun saveDate(date: LocalDate) {
        viewModelScope.launch {
            repository.saveSelectedDate(date.toString())
        }
    }
}
