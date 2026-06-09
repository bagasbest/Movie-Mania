package com.project.moviemania.ui.home

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.paging.PagingDataAdapter
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import com.project.moviemania.data.model.MovieSummary
import com.project.moviemania.databinding.ItemMovieBinding
import com.project.moviemania.ui.common.ImageUrls
import com.project.moviemania.ui.common.formatRating
import com.project.moviemania.ui.common.genreLabel
import com.project.moviemania.ui.common.clearImageLoad
import com.project.moviemania.ui.common.loadPosterRounded
import com.project.moviemania.ui.common.yearOrDash

class TopRatedAdapter(
    private val onClick: (MovieSummary) -> Unit
) : PagingDataAdapter<MovieSummary, TopRatedAdapter.VH>(DIFF) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val binding = ItemMovieBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return VH(binding, onClick)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        getItem(position)?.let(holder::bind)
    }

    class VH(
        private val binding: ItemMovieBinding,
        private val onClick: (MovieSummary) -> Unit
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(movie: MovieSummary) {
            binding.movieTitle.text = movie.title
            binding.movieRating.text = movie.voteAverage.formatRating()
            binding.movieGenres.text = movie.genres.genreLabel()
            binding.movieYear.text = movie.releaseDate.yearOrDash()
            binding.poster.loadPosterRounded(
                ImageUrls.poster(movie.posterPath),
                widthDp = 72f,
                heightDp = 108f
            )
            binding.root.setOnClickListener { onClick(movie) }
        }

        fun clearPoster() = binding.poster.clearImageLoad()
    }

    override fun onViewRecycled(holder: VH) {
        holder.clearPoster()
        super.onViewRecycled(holder)
    }

    companion object {
        private val DIFF = object : DiffUtil.ItemCallback<MovieSummary>() {
            override fun areItemsTheSame(old: MovieSummary, new: MovieSummary) = old.id == new.id
            override fun areContentsTheSame(old: MovieSummary, new: MovieSummary) = old == new
        }
    }
}
