package com.project.moviemania.ui.home

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.project.moviemania.data.model.MovieSummary
import com.project.moviemania.databinding.ItemMovieHorizontalBinding
import com.project.moviemania.ui.common.ImageUrls
import com.project.moviemania.ui.common.formatRating
import com.project.moviemania.ui.common.clearImageLoad
import com.project.moviemania.ui.common.loadPosterRounded
import com.project.moviemania.ui.common.yearOrDash

class UpcomingAdapter(
    private val onClick: (MovieSummary) -> Unit
) : ListAdapter<MovieSummary, UpcomingAdapter.VH>(DIFF) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val binding = ItemMovieHorizontalBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return VH(binding, onClick)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        holder.bind(getItem(position))
    }

    class VH(
        private val binding: ItemMovieHorizontalBinding,
        private val onClick: (MovieSummary) -> Unit
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(movie: MovieSummary) {
            binding.movieTitle.text = movie.title
            binding.movieRating.text = movie.voteAverage.formatRating()
            binding.movieYear.text = movie.releaseDate.yearOrDash()
            binding.poster.loadPosterRounded(
                ImageUrls.poster(movie.posterPath),
                widthDp = 120f,
                heightDp = 180f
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
