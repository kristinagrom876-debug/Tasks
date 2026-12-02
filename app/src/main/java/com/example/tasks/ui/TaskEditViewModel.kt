package com.example.tasks.ui

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.tasks.data.Task
import com.example.tasks.data.TasksRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class TaskEditUiState(
    val id: Int = 0,
    val title: String = "",
    val date: String = "",
    val time: String = "",
    val description: String = "",
    val isEditing: Boolean = false,
    val isEntryValid: Boolean = false
)

class TaskEditViewModel(
    savedStateHandle: SavedStateHandle,
    private val repository: TasksRepository
) : ViewModel() {

    private val taskId: Int = savedStateHandle["taskId"] ?: 0

    private val _uiState = MutableStateFlow(TaskEditUiState())
    val uiState: StateFlow<TaskEditUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            if (taskId == 0) {
                val date = repository.getSelectedDateStream().first()
                _uiState.value = TaskEditUiState(date = date)
            } else {
                val task = repository.getTaskStream(taskId).filterNotNull().first()
                _uiState.value = task.toTaskEditUiState(isEditing = true)
            }
        }
    }

    fun updateTitle(title: String) {
        _uiState.update { it.copy(title = title).withValidation() }
    }

    fun updateTime(time: String) {
        _uiState.update { it.copy(time = time).withValidation() }
    }

    fun updateDescription(description: String) {
        _uiState.update { it.copy(description = description).withValidation() }
    }

    suspend fun saveTask() {
        val state = _uiState.value
        if (!state.isEntryValid) {
            return
        }
        val task = Task(
            id = state.id,
            title = state.title.trim(),
            date = state.date,
            time = state.time.trim(),
            description = state.description.trim()
        )
        if (state.isEditing) {
            repository.updateTask(task)
        } else {
            repository.insertTask(task)
        }
    }

    private fun Task.toTaskEditUiState(isEditing: Boolean): TaskEditUiState =
        TaskEditUiState(
            id = id,
            title = title,
            date = date,
            time = time,
            description = description,
            isEditing = isEditing
        ).withValidation()

    private fun TaskEditUiState.withValidation(): TaskEditUiState {
        val timeIsValid = TIME_REGEX.matches(time.trim())
        return copy(
            isEntryValid = title.isNotBlank() &&
                description.isNotBlank() &&
                timeIsValid
        )
    }

    companion object {
        private val TIME_REGEX = Regex("^([01]\\d|2[0-3]):[0-5]\\d$")
    }
}
