package com.example.domain.usecase

import com.example.domain.model.User
import com.example.domain.repository.AuthRepository
import kotlinx.coroutines.flow.StateFlow

class GetCurrentUserUseCase(private val repository: AuthRepository) {
    operator fun invoke(): StateFlow<User?> {
        return repository.currentUser
    }
}
