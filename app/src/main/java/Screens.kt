package com.example.btvn_tuan7
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaskListScreen(viewModel: TaskViewModel, navController: NavController) {
    val uiState by viewModel.uiState.collectAsState()

    Scaffold(
        topBar = { CenterAlignedTopAppBar(title = { Text("UTH SmartTasks") }) }
    ) { padding ->
        Box(modifier = Modifier.padding(padding).fillMaxSize()) {
            when (val state = uiState) {
                is TaskUiState.Loading -> CircularProgressIndicator(Modifier.align(Alignment.Center))
                is TaskUiState.Error -> Text(state.message, Modifier.align(Alignment.Center))
                is TaskUiState.Empty -> EmptyView()
                is TaskUiState.Success -> {
                    LazyColumn {
                        items(state.tasks) { task ->
                            TaskItem(task) {
                                navController.navigate("detail/${task.id}")
                            }
                        }
                    }
                }
            }
        }
    }
}
@Composable
fun EmptyView() {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(Icons.Default.Assignment, contentDescription = null, modifier = Modifier.size(100.dp), tint = Color.Gray)
        Text("No Tasks Yet!", fontSize = 20.sp, fontWeight = FontWeight.Bold)
    }
}
@Composable
fun TaskItem(task: Task, onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(8.dp).clickable { onClick() },
        colors = CardDefaults.cardColors(containerColor = Color(0xFFE3F2FD))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(task.title, fontWeight = FontWeight.Bold)
            Text(task.status, style = MaterialTheme.typography.bodySmall)
        }
    }
}
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailScreen(viewModel: TaskViewModel, taskId: String, navController: NavController) {
    LaunchedEffect(taskId) { viewModel.getTaskDetail(taskId) }
    val task by viewModel.selectedTask.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Detail") },
                actions = {
                    IconButton(onClick = {
                        viewModel.deleteTask(taskId) {
                            navController.popBackStack()
                        }
                    }) {
                        Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color.Red)
                    }
                }
            )
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).padding(16.dp)) {
            if (task != null) {
                Text(task!!.title, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                Text("Status: ${task!!.status}", color = Color.Blue)
                Spacer(Modifier.height(8.dp))
                Text(task!!.description ?: "")
            } else {
                CircularProgressIndicator()
            }
        }
    }
}