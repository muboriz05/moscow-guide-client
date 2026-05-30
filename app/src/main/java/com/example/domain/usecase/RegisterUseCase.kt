package com.example.domain.usecase

import com.example.domain.model.User
import com.example.domain.repository.AuthRepository

class RegisterUseCase(private val repository: AuthRepository) {
    suspend operator fun invoke(email: String, password: String, displayName: String): Result<User> {
        return repository.register(email, password, displayName)
    }
}
