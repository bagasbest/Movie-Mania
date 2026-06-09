package com.project.moviemania.ui.detail

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.paging.PagingDataAdapter
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import com.project.moviemania.data.model.Review
import com.project.moviemania.databinding.ItemReviewBinding
import com.project.moviemania.ui.common.formatRating
import com.project.moviemania.ui.common.orDash

class ReviewAdapter : PagingDataAdapter<Review, ReviewAdapter.VH>(DIFF) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val binding = ItemReviewBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return VH(binding)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        getItem(position)?.let(holder::bind)
    }

    class VH(private val binding: ItemReviewBinding) : RecyclerView.ViewHolder(binding.root) {

        fun bind(review: Review) {
            binding.reviewAuthor.text = review.author
            binding.reviewContent.text = review.content
            binding.reviewDate.text = review.createdAt.orDash()
            val rating = review.rating
            if (rating != null && rating > 0) {
                binding.reviewRating.text = rating.formatRating()
                binding.reviewRating.visibility = android.view.View.VISIBLE
            } else {
                binding.reviewRating.visibility = android.view.View.GONE
            }
        }
    }

    companion object {
        private val DIFF = object : DiffUtil.ItemCallback<Review>() {
            override fun areItemsTheSame(old: Review, new: Review) = old.id == new.id
            override fun areContentsTheSame(old: Review, new: Review) = old == new
        }
    }
}
