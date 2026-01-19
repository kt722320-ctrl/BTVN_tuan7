package com.example.btvn_tuan7
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed class TaskUiState {
    object Loading : TaskUiState()
    data class Success(val tasks: List<Task>) : TaskUiState()
    object Empty : TaskUiState()
    data class Error(val message: String) : TaskUiState()
}

class TaskViewModel : ViewModel() {
    private val _uiState = MutableStateFlow<TaskUiState>(TaskUiState.Loading)
    val uiState = _uiState.asStateFlow()
    private val _selectedTask = MutableStateFlow<Task?>(null)
    val selectedTask = _selectedTask.asStateFlow()
    init {
        fetchTasks()
    }
    fun fetchTasks() {
        viewModelScope.launch {
            _uiState.value = TaskUiState.Loading
            try {
                val tasks = RetrofitClient.api.getTasks()

                if (tasks.isEmpty()) {
                    _uiState.value = TaskUiState.Empty
                } else {
                    _uiState.value = TaskUiState.Success(tasks)
                }
            } catch (e: Exception) {
                _uiState.value = TaskUiState.Error("Lỗi tải danh sách: ${e.message}")
                e.printStackTrace()
            }
        }
    }
    fun getTaskDetail(id: String) {
        viewModelScope.launch {
            _selectedTask.value = null
            try {
                val task = RetrofitClient.api.getTaskDetail(id)
                _selectedTask.value = task
            } catch (e: Exception) {
                val currentList = (_uiState.value as? TaskUiState.Success)?.tasks
                val localTask = currentList?.find { it.id == id }

                if (localTask != null) {
                    _selectedTask.value = localTask
                } else {
                    e.printStackTrace()
                }
            }
        }
    }
    fun deleteTask(id: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            try {
                RetrofitClient.api.deleteTask(id)
                fetchTasks()
                onSuccess()
            } catch (e: Exception) {
                e.printStackTrace()
                onSuccess()
            }
        }
    }
}