package com.example.tasks.ui

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.tasks.data.Task
import com.example.tasks.data.TasksRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

data class TaskDetailsUiState(
    val task: Task? = null
)

class TaskDetailsViewModel(
    savedStateHandle: SavedStateHandle,
    private val repository: TasksRepository
) : ViewModel() {

    private val taskId: Int = checkNotNull(savedStateHandle["taskId"])

    val uiState: StateFlow<TaskDetailsUiState> = repository.getTaskStream(taskId)
        .map { task -> TaskDetailsUiState(task) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = TaskDetailsUiState()
        )

    suspend fun deleteTask() {
        uiState.value.task?.let { repository.deleteTask(it) }
    }
}
