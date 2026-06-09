package com.project.moviemania.ui.home

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.project.moviemania.data.model.HomeHeader
import com.project.moviemania.databinding.ItemHomeHeaderBinding
import com.project.moviemania.ui.common.ImageUrls
import com.project.moviemania.ui.common.clearImageLoad
import com.project.moviemania.ui.common.loadBackdrop
import com.project.moviemania.ui.common.orDash

class HomeHeaderAdapter(
    private val onMovieClick: (Int) -> Unit
) : ListAdapter<HomeHeader, HomeHeaderAdapter.VH>(DIFF) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val binding = ItemHomeHeaderBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return VH(binding, onMovieClick)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        holder.bind(getItem(position))
    }

    override fun onViewRecycled(holder: VH) {
        holder.clearBanner()
        super.onViewRecycled(holder)
    }

    class VH(
        private val binding: ItemHomeHeaderBinding,
        private val onMovieClick: (Int) -> Unit
    ) : RecyclerView.ViewHolder(binding.root) {

        private val upcomingAdapter = UpcomingAdapter { onMovieClick(it.id) }

        init {
            binding.upcomingList.layoutManager =
                LinearLayoutManager(binding.root.context, LinearLayoutManager.HORIZONTAL, false)
            binding.upcomingList.adapter = upcomingAdapter
            binding.upcomingList.isNestedScrollingEnabled = false
        }

        fun bind(header: HomeHeader) {
            val featured = header.featured
            binding.bannerTitle.text = featured.title
            binding.bannerOverview.text = featured.overview.orDash()
            binding.bannerImage.loadBackdrop(
                ImageUrls.backdrop(featured.backdropPath),
                heightDp = 240f
            )
            binding.bannerCard.setOnClickListener { onMovieClick(featured.id) }
            upcomingAdapter.submitList(header.upcoming)
        }

        fun clearBanner() = binding.bannerImage.clearImageLoad()
    }

    companion object {
        private val DIFF = object : DiffUtil.ItemCallback<HomeHeader>() {
            override fun areItemsTheSame(old: HomeHeader, new: HomeHeader) =
                old.featured.id == new.featured.id

            override fun areContentsTheSame(old: HomeHeader, new: HomeHeader) = old == new
        }
    }
}
