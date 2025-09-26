package com.example.animeapp

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class AnimeViewModel(private val repo: AnimeRepository = AnimeRepository()) : ViewModel() {
    val animes = MutableStateFlow<List<Anime>>(emptyList())
    val query = MutableStateFlow("")
    val favoritesIds = MutableStateFlow<Set<String>>(emptySet())
    val isRefreshing = MutableStateFlow(false)
    val favoritesFilter = MutableStateFlow(false)

    init { refresh() }

    fun refresh() = viewModelScope.launch {
        isRefreshing.value = true
        val res = repo.getAnimes()
        if (res.isSuccess) animes.value = res.getOrNull() ?: emptyList()
        repo.currentUserId()?.let { uid ->
            val favs = repo.getFavoritesIds(uid)
            favoritesIds.value = favs.toSet()
        }
        isRefreshing.value = false
    }

    fun toggleFavorite(animeId: String) = viewModelScope.launch {
        val uid = repo.currentUserId() ?: return@launch
        val currentlyFav = favoritesIds.value.contains(animeId)
        repo.setFavorite(uid, animeId, !currentlyFav)
        val newSet = favoritesIds.value.toMutableSet()
        if (currentlyFav) newSet.remove(animeId) else newSet.add(animeId)
        favoritesIds.value = newSet
    }

    val filteredAnimes: StateFlow<List<Anime>> =
        combine(animes, query, favoritesIds, favoritesFilter) { list, q, favs, favFilter ->
            var result = list
            if (q.isNotBlank()) result = result.filter { it.title.contains(q, true) }
            if (favFilter) result = result.filter { favs.contains(it.id) }
            result
        }.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())
}
