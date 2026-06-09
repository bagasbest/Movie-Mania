package com.project.moviemania.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.cachedIn
import com.project.moviemania.data.MovieRepository
import com.project.moviemania.data.model.HomeHeader
import com.project.moviemania.data.model.MovieSummary
import com.project.moviemania.ui.common.LoadState
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.launch

@OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
class HomeViewModel(
    private val repo: MovieRepository
) : ViewModel() {

    private val _header = MutableStateFlow<LoadState<HomeHeader>>(LoadState.Loading)
    val header: StateFlow<LoadState<HomeHeader>> = _header.asStateFlow()

    private val pagingTrigger = MutableSharedFlow<Unit>(replay = 1)

    val topRated: Flow<PagingData<MovieSummary>> = pagingTrigger
        .flatMapLatest { repo.topRatedMovies() }
        .cachedIn(viewModelScope)

    init {
        pagingTrigger.tryEmit(Unit)
        loadHeader()
    }

    fun loadHeader() {
        viewModelScope.launch {
            _header.value = LoadState.Loading
            repo.fetchHomeHeader()
                .onSuccess { _header.value = LoadState.Success(it) }
                .onFailure { err ->
                    _header.value = LoadState.Error(err.message ?: "Failed to load home")
                }
        }
    }

    fun refreshTopRated() {
        pagingTrigger.tryEmit(Unit)
    }

    fun refreshAll() {
        loadHeader()
        refreshTopRated()
    }
}
