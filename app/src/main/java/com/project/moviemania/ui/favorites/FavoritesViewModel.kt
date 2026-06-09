package com.project.moviemania.ui.favorites

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.project.moviemania.data.MovieRepository
import com.project.moviemania.data.local.FavoriteEntity
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn

// ViewModel tab Favorit — hanya baca data offline dari Room
class FavoritesViewModel(
    repo: MovieRepository
) : ViewModel() {

    // Pantau daftar favorit dari Room — otomatis update kalau ada perubahan
    val favorites: StateFlow<List<FavoriteEntity>> = repo.observeFavorites()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
}
