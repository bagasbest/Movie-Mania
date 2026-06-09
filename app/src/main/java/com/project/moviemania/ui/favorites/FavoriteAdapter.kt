package com.project.moviemania.ui.favorites

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.project.moviemania.data.local.FavoriteEntity
import com.project.moviemania.databinding.ItemMovieBinding
import com.project.moviemania.ui.common.ImageUrls
import com.project.moviemania.ui.common.formatRating
import com.project.moviemania.ui.common.clearImageLoad
import com.project.moviemania.ui.common.loadPosterRounded

class FavoriteAdapter(
    private val onClick: (FavoriteEntity) -> Unit
) : ListAdapter<FavoriteEntity, FavoriteAdapter.VH>(DIFF) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val binding = ItemMovieBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return VH(binding, onClick)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        holder.bind(getItem(position))
    }

    class VH(
        private val binding: ItemMovieBinding,
        private val onClick: (FavoriteEntity) -> Unit
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(item: FavoriteEntity) {
            binding.movieTitle.text = item.title
            binding.movieRating.text = item.voteAverage.formatRating()
            binding.movieGenres.isVisible = false
            binding.movieYear.text = ""
            binding.poster.loadPosterRounded(
                ImageUrls.poster(item.posterPath),
                widthDp = 72f,
                heightDp = 108f
            )
            binding.root.setOnClickListener { onClick(item) }
        }

        fun clearPoster() = binding.poster.clearImageLoad()
    }

    override fun onViewRecycled(holder: VH) {
        holder.clearPoster()
        super.onViewRecycled(holder)
    }

    companion object {
        private val DIFF = object : DiffUtil.ItemCallback<FavoriteEntity>() {
            override fun areItemsTheSame(old: FavoriteEntity, new: FavoriteEntity) =
                old.movieId == new.movieId

            override fun areContentsTheSame(old: FavoriteEntity, new: FavoriteEntity) =
                old == new
        }
    }
}
