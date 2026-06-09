package com.project.moviemania.ui.detail

import android.content.Intent
import android.content.res.Configuration
import android.net.Uri
import android.os.Bundle
import android.view.View
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import androidx.paging.LoadState
import androidx.recyclerview.widget.LinearLayoutManager
import com.project.moviemania.R
import com.project.moviemania.databinding.FragmentMovieDetailBinding
import com.project.moviemania.ui.common.FooterLoadStateAdapter
import com.project.moviemania.ui.common.ImageUrls
import com.project.moviemania.ui.common.LoadState as UiLoadState
import com.project.moviemania.ui.common.formatRating
import com.project.moviemania.ui.common.genreLabel
import com.project.moviemania.ui.common.clearImageLoad
import com.project.moviemania.ui.common.loadBackdrop
import com.project.moviemania.ui.common.loadPosterRounded
import com.project.moviemania.ui.common.orDash
import com.project.moviemania.ui.common.runtimeLabel
import com.project.moviemania.ui.common.yearOrDash
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import org.koin.androidx.viewmodel.ext.android.viewModel
import org.koin.core.parameter.parametersOf

class MovieDetailFragment : Fragment(R.layout.fragment_movie_detail) {

    private var _binding: FragmentMovieDetailBinding? = null
    private val binding get() = _binding!!

    private val movieId: Int by lazy { requireArguments().getInt("movieId") }

    private val viewModel: MovieDetailViewModel by viewModel { parametersOf(movieId) }

    private val reviewAdapter = ReviewAdapter()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentMovieDetailBinding.bind(view)

        binding.toolbar.setNavigationOnClickListener { findNavController().navigateUp() }
        binding.retryButton.setOnClickListener { viewModel.loadDetail() }
        binding.favoriteButton.setOnClickListener { viewModel.toggleFavorite() }

        setupReviewsList()

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.detail.collect { state -> renderDetail(state) }
            }
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.isFavorite.collect { fav ->
                    binding.favoriteButton.setIconResource(
                        if (fav) R.drawable.baseline_favorite_24 else R.drawable.baseline_favorite_border_24
                    )
                    binding.favoriteButton.contentDescription = getString(
                        if (fav) R.string.remove_favorite else R.string.add_favorite
                    )
                }
            }
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.reviews.collectLatest { paging ->
                    reviewAdapter.submitData(paging)
                }
            }
        }

        viewLifecycleOwner.lifecycleScope.launch {
            reviewAdapter.loadStateFlow.collect { loadState ->
                val append = loadState.append
                binding.reviewsEmpty.isVisible =
                    loadState.refresh is LoadState.NotLoading &&
                        reviewAdapter.itemCount == 0 &&
                        append.endOfPaginationReached
            }
        }
    }

    private fun setupReviewsList() {
        val footer = FooterLoadStateAdapter { reviewAdapter.retry() }
        binding.reviewList.layoutManager = LinearLayoutManager(requireContext())
        binding.reviewList.adapter = reviewAdapter.withLoadStateFooter(footer)
        binding.reviewList.isNestedScrollingEnabled = false
    }

    private fun renderDetail(state: UiLoadState<com.project.moviemania.data.model.MovieDetail>) {
        when (state) {
            is UiLoadState.Loading -> {
                binding.contentGroup.isVisible = false
                binding.errorGroup.isVisible = false
                binding.detailProgress.isVisible = true
            }
            is UiLoadState.Error -> {
                binding.contentGroup.isVisible = false
                binding.detailProgress.isVisible = false
                binding.errorGroup.isVisible = true
                binding.errorText.text = state.message
            }
            is UiLoadState.Success -> {
                val movie = state.data
                binding.detailProgress.isVisible = false
                binding.errorGroup.isVisible = false
                binding.contentGroup.isVisible = true

                binding.toolbar.title = movie.title
                binding.movieTitle.text = movie.title
                binding.movieTagline.text = movie.tagline.orDash()
                binding.movieTagline.isVisible = !movie.tagline.isNullOrBlank()
                binding.movieOverview.text = movie.overview.orDash()
                binding.movieGenres.text = movie.genres.genreLabel()
                binding.movieGenres.isVisible = movie.genres.isNotEmpty()
                binding.movieRating.text = movie.voteAverage.formatRating()
                binding.movieRuntime.text = movie.runtime.runtimeLabel()
                binding.movieYear.text = movie.releaseDate.yearOrDash()

                binding.backdrop.loadBackdrop(ImageUrls.backdrop(movie.backdropPath), heightDp = 220f)
                binding.poster.loadPosterRounded(
                    ImageUrls.poster(movie.posterPath),
                    widthDp = 100f,
                    heightDp = 150f
                )

                bindTrailer(movie.trailerKey)
            }
        }
    }

    private fun bindTrailer(key: String?) {
        if (key.isNullOrBlank()) {
            binding.trailerSection.isVisible = false
            binding.trailerUnavailable.isVisible = true
            binding.trailerThumbnail.clearImageLoad()
            return
        }

        binding.trailerSection.isVisible = true
        binding.trailerUnavailable.isVisible = false
        // load trailer thumbnail
        binding.trailerThumbnail.loadBackdrop(youtubeThumbnailUrl(key), heightDp = 200f)

        val openTrailer = { openYoutubeTrailer(key) }
        binding.trailerPlayer.setOnClickListener { openTrailer() }
        binding.openYoutubeButton.setOnClickListener { openTrailer() }
    }

    private fun youtubeThumbnailUrl(key: String): String {
        return "https://img.youtube.com/vi/$key/hqdefault.jpg"
    }

    private fun openYoutubeTrailer(key: String) {
        val appIntent = Intent(
            Intent.ACTION_VIEW,
            Uri.parse("vnd.youtube:$key")
        ).apply { setPackage("com.google.android.youtube") }

        val webIntent = Intent(
            Intent.ACTION_VIEW,
            Uri.parse("https://www.youtube.com/watch?v=$key")
        )

        val intent = if (appIntent.resolveActivity(requireContext().packageManager) != null) {
            appIntent
        } else {
            webIntent
        }
        startActivity(intent)
    }

    override fun onDestroyView() {
        binding.backdrop.clearImageLoad()
        binding.poster.clearImageLoad()
        binding.trailerThumbnail.clearImageLoad()
        super.onDestroyView()
        _binding = null
    }
}
