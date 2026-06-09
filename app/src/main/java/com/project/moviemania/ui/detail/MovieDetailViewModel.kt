package com.project.moviemania.ui.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.cachedIn
import com.project.moviemania.data.MovieRepository
import com.project.moviemania.data.model.MovieDetail
import com.project.moviemania.data.model.Review
import com.project.moviemania.ui.common.LoadState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class MovieDetailViewModel(
    private val repo: MovieRepository,
    private val movieId: Int
) : ViewModel() {

    private val _detail = MutableStateFlow<LoadState<MovieDetail>>(LoadState.Loading)
    val detail: StateFlow<LoadState<MovieDetail>> = _detail.asStateFlow()

    private val _isFavorite = MutableStateFlow(false)
    val isFavorite: StateFlow<Boolean> = _isFavorite.asStateFlow()

    val reviews = repo.movieReviews(movieId).cachedIn(viewModelScope)

    init {
        loadDetail()
    }

    fun loadDetail() {
        viewModelScope.launch {
            _detail.value = LoadState.Loading
            repo.getMovieDetail(movieId)
                .onSuccess { movie ->
                    _detail.value = LoadState.Success(movie)
                    _isFavorite.value = repo.isFavorite(movie.id)
                }
                .onFailure { err ->
                    _detail.value = LoadState.Error(err.message ?: "Could not load movie")
                }
        }
    }

    fun toggleFavorite() {
        val current = (_detail.value as? LoadState.Success)?.data ?: return
        viewModelScope.launch {
            repo.toggleFavorite(current)
            _isFavorite.value = repo.isFavorite(current.id)
        }
    }
}
