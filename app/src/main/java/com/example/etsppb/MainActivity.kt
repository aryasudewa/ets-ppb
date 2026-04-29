package com.example.etsppb

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.example.etsppb.data.database.TaskDatabase
import com.example.etsppb.data.repository.TaskRepository
import com.example.etsppb.ui.screens.TaskListScreen
import com.example.etsppb.ui.theme.ETSPPBTheme
import com.example.etsppb.ui.viewmodel.TaskViewModel

class MainActivity : ComponentActivity() {
    private val viewModel: TaskViewModel by viewModels {
        val database = TaskDatabase.getInstance(this)
        val repository = TaskRepository(database.taskDao())
        TaskViewModel.Factory(repository)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ETSPPBTheme {
                TaskListScreen(viewModel = viewModel)
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun TaskListScreenPreview() {
    ETSPPBTheme {
        // Preview tidak menampilkan TaskListScreen karena membutuhkan database
        // Uncomment baris di bawah jika ingin menggunakan mock ViewModel
        // TaskListScreen(viewModel = mockViewModel)
    }
}