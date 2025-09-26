package com.example.animeapp

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun AnimeListScreen(vm: AnimeViewModel, onOpenDetail: (Anime) -> Unit, onLogout: () -> Unit) {
    val list by vm.filteredAnimes.collectAsState()
    val query by vm.query.collectAsState()
    val refreshing by vm.isRefreshing.collectAsState()

    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Row {
            TextField(value = query, onValueChange = { vm.query.value = it }, modifier = Modifier.weight(1f), placeholder = { Text("Buscar...") })
            IconButton(onClick = onLogout) {
                Icon(Icons.Default.ExitToApp, contentDescription = "Logout")
            }
        }

        // simple recarga manual
        Button(onClick = { vm.refresh() }, modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
            Text(if (refreshing) "Cargando..." else "Refrescar")
        }

        LazyColumn {
            items(list) { anime ->
                AnimeRow(
                    anime = anime,
                    isFav = vm.favoritesIds.value.contains(anime.id),
                    onClick = { onOpenDetail(anime) },
                    onToggleFav = { vm.toggleFavorite(anime.id) }
                )
            }
        }
    }
}

@Composable
fun AnimeRow(anime: Anime, isFav: Boolean, onClick: () -> Unit, onToggleFav: () -> Unit) {
    Row(Modifier.fillMaxWidth().clickable(onClick = onClick).padding(8.dp)) {
        Column(Modifier.weight(1f)) {
            Text(anime.title, style = MaterialTheme.typography.h6)
            Text("${anime.chapters} capítulos")
        }
        IconButton(onClick = onToggleFav) {
            Icon(if (isFav) Icons.Default.Favorite else Icons.Default.FavoriteBorder, contentDescription = null)
        }
    }
}
