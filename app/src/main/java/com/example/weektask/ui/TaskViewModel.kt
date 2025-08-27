package com.example.weektask.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.weektask.data.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.time.LocalDateTime

class TaskViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: TaskRepository
    private val _tasks = MutableStateFlow<List<Task>>(emptyList())
    val tasks: StateFlow<List<Task>> = _tasks.asStateFlow()
    
    private val _showCompletedTasks = MutableStateFlow(false)
    val showCompletedTasks: StateFlow<Boolean> = _showCompletedTasks.asStateFlow()
    
    init {
        val database = TaskDatabase.getDatabase(application)
        repository = TaskRepository(database.taskDao())
        
        viewModelScope.launch {
            repository.allTasks.collect { taskList ->
                _tasks.value = taskList
            }
        }
    }
    
    fun addTask(title: String, description: String = "", priority: Priority = Priority.MEDIUM) {
        if (title.isNotBlank()) {
            val task = Task(
                title = title.trim(),
                description = description.trim(),
                priority = priority
            )
            viewModelScope.launch {
                repository.insertTask(task)
                // Обновляем UI сразу после добавления
                val currentTasks = _tasks.value.toMutableList()
                currentTasks.add(0, task)
                _tasks.value = currentTasks
                println("DEBUG: Task added, total tasks: ${_tasks.value.size}")
            }
        }
    }
    
    fun toggleTaskCompletion(task: Task) {
        viewModelScope.launch {
            val newCompletedState = !task.isCompleted
            repository.toggleTaskCompletion(task.id, newCompletedState)
            // Обновляем UI сразу после изменения
            val currentTasks = _tasks.value.toMutableList()
            val index = currentTasks.indexOfFirst { it.id == task.id }
            if (index != -1) {
                currentTasks[index] = currentTasks[index].copy(isCompleted = newCompletedState)
                _tasks.value = currentTasks
                println("DEBUG: Task ${task.id} completion toggled to ${newCompletedState}")
            }
        }
    }
    
    fun deleteTask(task: Task) {
        viewModelScope.launch {
            repository.deleteTask(task)
            // Обновляем UI сразу после удаления
            val currentTasks = _tasks.value.toMutableList()
            currentTasks.removeAll { it.id == task.id }
            _tasks.value = currentTasks
        }
    }
    
    fun clearAllTasks() {
        viewModelScope.launch {
            // Очищаем все задачи из базы данных
            val currentTasks = _tasks.value
            currentTasks.forEach { task ->
                repository.deleteTask(task)
            }
            // Очищаем UI
            _tasks.value = emptyList()
            println("DEBUG: All tasks cleared")
        }
    }
    
    fun toggleShowCompletedTasks() {
        _showCompletedTasks.value = !_showCompletedTasks.value
    }
    
    fun getFilteredTasks(): List<Task> {
        return if (_showCompletedTasks.value) {
            _tasks.value
        } else {
            _tasks.value.filter { !it.isCompleted }
        }
    }
} 