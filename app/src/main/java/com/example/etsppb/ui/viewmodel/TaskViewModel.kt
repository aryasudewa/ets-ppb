package com.example.etsppb.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.etsppb.data.model.Task
import com.example.etsppb.data.repository.TaskRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime

sealed class SortOption {
    data object ByDeadline : SortOption()
    data object ByStatus : SortOption()
}

data class TaskUiState(
    val tasks: List<Task> = emptyList(),
    val isAddTaskDialogOpen: Boolean = false,
    val formTitle: String = "",
    val formDescription: String = "",
    val formDeadlineDate: LocalDate = LocalDate.now(),
    val formDeadlineTime: LocalTime = LocalTime.of(9, 0),
    val sortOption: SortOption = SortOption.ByDeadline,
    val showCompletedOnly: Boolean = false,
    val errorMessage: String? = null,
    val isLoading: Boolean = false
)

class TaskViewModel(private val repository: TaskRepository) : ViewModel() {
    private val _uiState = MutableStateFlow(TaskUiState())
    val uiState: StateFlow<TaskUiState> = _uiState.asStateFlow()

    init {
        loadTasks()
    }

    private fun loadTasks() {
        viewModelScope.launch {
            when (val sort = _uiState.value.sortOption) {
                is SortOption.ByDeadline -> {
                    repository.getAllTasksSortedByDeadline().collect { tasks ->
                        val filtered = if (_uiState.value.showCompletedOnly) {
                            tasks.filter { it.isCompleted }
                        } else {
                            tasks
                        }
                        _uiState.update { it.copy(tasks = filtered) }
                    }
                }
                is SortOption.ByStatus -> {
                    repository.getAllTasksSortedByStatusThenDeadline().collect { tasks ->
                        val filtered = if (_uiState.value.showCompletedOnly) {
                            tasks.filter { it.isCompleted }
                        } else {
                            tasks
                        }
                        _uiState.update { it.copy(tasks = filtered) }
                    }
                }
            }
        }
    }

    fun openAddTaskDialog() {
        _uiState.update {
            it.copy(
                isAddTaskDialogOpen = true,
                formTitle = "",
                formDescription = "",
                formDeadlineDate = LocalDate.now(),
                formDeadlineTime = LocalTime.of(9, 0),
                errorMessage = null
            )
        }
    }

    fun closeAddTaskDialog() {
        _uiState.update { it.copy(isAddTaskDialogOpen = false, errorMessage = null) }
    }

    fun updateFormTitle(title: String) {
        _uiState.update { it.copy(formTitle = title) }
    }

    fun updateFormDescription(description: String) {
        _uiState.update { it.copy(formDescription = description) }
    }

    fun updateFormDeadlineDate(date: LocalDate) {
        _uiState.update { it.copy(formDeadlineDate = date) }
    }

    fun updateFormDeadlineTime(time: LocalTime) {
        _uiState.update { it.copy(formDeadlineTime = time) }
    }

    fun setSortOption(sortOption: SortOption) {
        _uiState.update { it.copy(sortOption = sortOption) }
        loadTasks()
    }

    fun setShowCompletedOnly(showCompleted: Boolean) {
        _uiState.update { it.copy(showCompletedOnly = showCompleted) }
        loadTasks()
    }

    fun addTask() {
        val title = _uiState.value.formTitle.trim()
        if (title.isEmpty()) {
            _uiState.update { it.copy(errorMessage = "Judul tugas tidak boleh kosong") }
            return
        }

        val deadline = LocalDateTime.of(
            _uiState.value.formDeadlineDate,
            _uiState.value.formDeadlineTime
        )

        val task = Task(
            title = title,
            description = _uiState.value.formDescription.trim(),
            deadlineDateTime = deadline
        )

        viewModelScope.launch {
            try {
                repository.insertTask(task)
                closeAddTaskDialog()
            } catch (e: Exception) {
                _uiState.update { it.copy(errorMessage = "Gagal menambahkan tugas: ${e.message}") }
            }
        }
    }

    fun toggleTaskCompletion(task: Task) {
        viewModelScope.launch {
            try {
                repository.updateTask(task.copy(isCompleted = !task.isCompleted))
            } catch (e: Exception) {
                _uiState.update { it.copy(errorMessage = "Gagal memperbarui tugas: ${e.message}") }
            }
        }
    }

    fun deleteTask(task: Task) {
        viewModelScope.launch {
            try {
                repository.deleteTask(task)
            } catch (e: Exception) {
                _uiState.update { it.copy(errorMessage = "Gagal menghapus tugas: ${e.message}") }
            }
        }
    }

    class Factory(private val repository: TaskRepository) : ViewModelProvider.Factory {
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return TaskViewModel(repository) as T
        }
    }
}
