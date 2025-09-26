package com.example.animeapp

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch

class AuthViewModel(private val repo: AnimeRepository = AnimeRepository()) : ViewModel() {
    val user = MutableStateFlow(repo.currentUserId())

    fun register(email: String, password: String) = viewModelScope.launch {
        val r = repo.register(email, password)
        if (r.isSuccess) user.value = repo.currentUserId()
    }

    fun login(email: String, password: String) = viewModelScope.launch {
        val r = repo.login(email, password)
        if (r.isSuccess) user.value = repo.currentUserId()
    }

    fun logout() {
        repo.signOut()
        user.value = null
    }
}
