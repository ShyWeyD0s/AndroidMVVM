package com.example.mvvm.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import com.example.mvvm.model.User
import com.example.mvvm.repository.UserRepository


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
}