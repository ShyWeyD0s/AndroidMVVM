package com.example.mvvm

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.example.mvvm.ui.theme.MVVMTheme
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.mvvm.viewmodel.UiState
import com.example.mvvm.viewmodel.UserViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            MVVMTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    UserListScreen()
                }
            }
        }
    }
}
@Composable

fun UserListScreen(

    viewModel: UserViewModel = viewModel()
) {

    val uiState by viewModel.uiState.collectAsState()
    when (uiState) {
        is UiState.Loading -> {

            Box(modifier = Modifier.fillMaxSize(), contentAlignment =
                Alignment.Center) {
                CircularProgressIndicator()
            }
        }

        is UiState.Success -> {
            LazyColumn {
                items((uiState as UiState.Success).users) { user ->

                    UserItem(user = user)
                }
            }
        }

        is UiState.Error -> {

            Box(modifier = Modifier.fillMaxSize(), contentAlignment =
                Alignment.Center) {
                Column(horizontalAlignment =
                    Alignment.CenterHorizontally) {
                    Text(text = " Error: ${(uiState as UiState.Error).message}",
                        color = MaterialTheme.colorScheme.error)
                    Spacer(modifier = Modifier.height(8.dp))
                    Button(onClick = { viewModel.loadUsers() }) {
                        Text("Reintentar")
                    }
                }
            }
        }
    }
}
@Composable

fun UserItem(user: com.example.mvvm.model.User) {

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {

            Text(text = user.name, style =
                MaterialTheme.typography.titleMedium)
            Text(text = user.email, style =
                MaterialTheme.typography.bodyMedium)
        }
    }
}