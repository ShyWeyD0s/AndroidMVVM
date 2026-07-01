package com.example.mvvm

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.mvvm.model.User
import com.example.mvvm.ui.theme.MVVMTheme
import com.example.mvvm.viewmodel.UiState
import com.example.mvvm.viewmodel.UserViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MVVMTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    val navController = rememberNavController()

                    // Instanciamos el ViewModel aquí para compartirlo entre pantallas
                    val sharedViewModel: UserViewModel = viewModel()

                    NavHost(navController = navController, startDestination = "userList") {

                        composable("userList") {
                            UserListScreen(
                                viewModel = sharedViewModel,
                                onUserClick = { userId -> navController.navigate("userDetail/$userId") }
                            )
                        }

                        composable(
                            route = "userDetail/{userId}",
                            arguments = listOf(navArgument("userId") { type = NavType.IntType })
                        ) { backStackEntry ->
                            val userId = backStackEntry.arguments?.getInt("userId") ?: 0
                            UserDetailScreen(
                                userId = userId,
                                viewModel = sharedViewModel
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun UserListScreen(viewModel: UserViewModel, onUserClick: (Int) -> Unit) {
    val uiState by viewModel.uiState.collectAsState()

    Column(modifier = Modifier.fillMaxSize()) {
        OutlinedTextField(
            value = viewModel.searchQuery,
            onValueChange = { viewModel.updateSearchQuery(it) },
            label = { Text("Buscar usuario...") },
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            singleLine = true
        )

        when (val state = uiState) {
            is UiState.Loading -> Box(Modifier.fillMaxSize(), Alignment.Center) { CircularProgressIndicator() }
            is UiState.Success -> {
                val filteredList = viewModel.getFilteredUsers(state.users)
                LazyColumn(modifier = Modifier.fillMaxSize()) {
                    items(filteredList) { user ->
                        UserItem(user = user, onClick = { onUserClick(user.id) })
                    }
                }
            }
            is UiState.Error -> Box(Modifier.fillMaxSize(), Alignment.Center) { Text("Error: ${state.message}") }
        }
    }
}

@Composable
fun UserItem(user: User, onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp).clickable { onClick() },
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(text = user.name, style = MaterialTheme.typography.titleMedium)
            Text(text = user.email, style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Composable
fun UserDetailScreen(userId: Int, viewModel: UserViewModel) {
    val user = viewModel.getUserById(userId)

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text(text = "Detalle del Usuario", style = MaterialTheme.typography.headlineMedium)
        Spacer(modifier = Modifier.height(16.dp))

        if (user != null) {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(text = "ID: ${user.id}", style = MaterialTheme.typography.bodyLarge)
                    Text(text = "Nombre: ${user.name}", style = MaterialTheme.typography.titleLarge)
                    Text(text = "Correo: ${user.email}", style = MaterialTheme.typography.bodyMedium)
                }
            }
        } else {
            Text(text = "Usuario no encontrado o cargando...", color = MaterialTheme.colorScheme.error)
        }
    }
}