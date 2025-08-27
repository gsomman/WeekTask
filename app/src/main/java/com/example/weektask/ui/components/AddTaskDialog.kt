package com.example.weektask.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.weektask.data.Priority

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddTaskDialog(
    onDismiss: () -> Unit,
    onConfirm: (String, String, Priority) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var selectedPriority by remember { mutableStateOf(Priority.MEDIUM) }
    
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Добавить новую задачу") },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Название задачи") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Описание (необязательно)") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 2,
                    maxLines = 4
                )
                
                Column {
                    Text(
                        text = "Приоритет",
                        style = MaterialTheme.typography.labelMedium,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                    
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Priority.values().forEach { priority ->
                            val priorityText = when (priority) {
                                Priority.HIGH -> "ВЫСОКИЙ"
                                Priority.MEDIUM -> "СРЕДНИЙ"
                                Priority.LOW -> "НИЗКИЙ"
                            }
                            
                            FilterChip(
                                selected = selectedPriority == priority,
                                onClick = { selectedPriority = priority },
                                label = { 
                                    Text(
                                        text = priorityText,
                                        style = MaterialTheme.typography.labelSmall
                                    ) 
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = when (priority) {
                                        Priority.HIGH -> MaterialTheme.colorScheme.error
                                        Priority.MEDIUM -> MaterialTheme.colorScheme.primary
                                        Priority.LOW -> MaterialTheme.colorScheme.secondary
                                    },
                                    selectedLabelColor = when (priority) {
                                        Priority.HIGH -> MaterialTheme.colorScheme.onError
                                        Priority.MEDIUM -> MaterialTheme.colorScheme.onPrimary
                                        Priority.LOW -> MaterialTheme.colorScheme.onSecondary
                                    }
                                )
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    if (title.isNotBlank()) {
                        onConfirm(title, description, selectedPriority)
                        onDismiss()
                    }
                }
            ) {
                Text("Добавить задачу")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Отмена")
            }
        }
    )
} 