package com.example.mvvm.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import com.example.mvvm.model.User
import com.example.mvvm.repository.UserRepository
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue

// Estado sellado para representar los distintos estados de la UI
sealed class UiState {
    object Loading : UiState()
    data class Success(val users: List<User>) : UiState()

    data class Error(val message: String) : UiState()

}

class UserViewModel(
    private val repository: UserRepository = UserRepository()

) : ViewModel() {

    private val _uiState = MutableStateFlow<UiState>(UiState.Loading)
    val uiState: StateFlow<UiState> = _uiState
    init {
        loadUsers()
    }
    //Para manejar la carga de datos
    fun loadUsers() {

        viewModelScope.launch {
            _uiState.value = UiState.Loading

            try {
                val users = repository.getUsers()
                _uiState.value = UiState.Success(users)
            } catch (e: Exception) {
                _uiState.value = UiState.Error(e.message ?: "Error desconocido")
            }
        }
    }


    // Lógica para obtener los usuarios filtrados
    var searchQuery by mutableStateOf("")
        private set

    fun updateSearchQuery(newQuery: String) {
        searchQuery = newQuery
    }
    // obtiene los usuarios buscados, en caso de que este vacío el campo de búsqueda muestra todos los usuarios
    fun getFilteredUsers(allUsers: List<User>): List<User> {
        return if (searchQuery.isEmpty()) {
            allUsers
        } else {
            allUsers.filter {
                it.name.contains(searchQuery, ignoreCase = true) ||
                        it.email.contains(searchQuery, ignoreCase = true)
            }
        }
    }
    // Para buscar por id
    fun getUserById(userId: Int): User? {
        val currentState = uiState.value
        // imprime el estado para ver qué está pasando
        println("Estado de detailedScreem $currentState")

        return if (currentState is UiState.Success) {
            currentState.users.find { it.id == userId }
        } else {
            null
        }
    }
}

