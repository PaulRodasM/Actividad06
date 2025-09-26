package com.example.animeapp

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun AnimeDetailScreen(anime: Anime, vm: AnimeViewModel) {
    val isFav = vm.favoritesIds.collectAsState().value.contains(anime.id)

    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Text(anime.title, style = MaterialTheme.typography.h4)
        Spacer(Modifier.height(8.dp))
        Text(anime.summary)
        Spacer(Modifier.height(16.dp))
        Button(onClick = { vm.toggleFavorite(anime.id) }) {
            Text(if (isFav) "Quitar de favoritos" else "Agregar a favoritos")
        }
        Spacer(Modifier.height(16.dp))
        Text("Capítulos:")
        LazyColumn {
            items((1..anime.chapters).toList()) { cap ->
                Text("Capítulo $cap")
            }
        }
    }
}
