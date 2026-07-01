package com.example.mvvm.repository
import com.example.mvvm.model.User
import kotlinx.coroutines.delay

// Clase para los datos de usuario locales
class UserRepository {
    suspend fun getUsers(): List<User> {
// Simula una llamada a API con retraso

        delay(2000)
        return listOf(

            User(1, "Ana García", "ana@email.com"),
            User(2, "Luis Pérez", "luis@email.com"),
            User(3, "Marta Díaz", "marta@email.com"),
            User(4, "Juanito Alimaña", "juanitoalimaña@email.com")

        )
    }
}