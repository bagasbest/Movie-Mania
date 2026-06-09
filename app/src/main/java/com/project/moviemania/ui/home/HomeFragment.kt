package com.project.moviemania.ui.home

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.core.os.bundleOf
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import androidx.paging.LoadState
import androidx.recyclerview.widget.ConcatAdapter
import androidx.recyclerview.widget.LinearLayoutManager
import com.project.moviemania.R
import com.project.moviemania.data.model.HomeHeader
import com.project.moviemania.databinding.FragmentHomeBinding
import com.project.moviemania.ui.common.FooterLoadStateAdapter
import com.project.moviemania.ui.common.LoadState as UiLoadState
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import org.koin.androidx.viewmodel.ext.android.viewModel

class HomeFragment : Fragment(R.layout.fragment_home) {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

    private val viewModel: HomeViewModel by viewModel()

    private val headerAdapter = HomeHeaderAdapter { openDetail(it) }
    private val topRatedAdapter = TopRatedAdapter { openDetail(it.id) }
    private val homeAdapter = ConcatAdapter(
        headerAdapter,
        topRatedAdapter.withLoadStateFooter(FooterLoadStateAdapter { topRatedAdapter.retry() })
    )

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentHomeBinding.bind(view)

        binding.homeList.layoutManager = LinearLayoutManager(requireContext())
        binding.homeList.adapter = homeAdapter

        binding.swipeRefresh.setOnRefreshListener {
            topRatedAdapter.refresh()
            viewModel.refreshAll()
        }
        binding.retryButton.setOnClickListener { viewModel.refreshAll() }

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.header.collect { state -> renderHeader(state) }
            }
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.topRated.collectLatest { paging ->
                    topRatedAdapter.submitData(paging)
                }
            }
        }

        viewLifecycleOwner.lifecycleScope.launch {
            topRatedAdapter.loadStateFlow.collect { loadState ->
                val refreshing = loadState.refresh is LoadState.Loading &&
                    topRatedAdapter.itemCount > 0
                if (!binding.progress.isVisible) {
                    binding.swipeRefresh.isRefreshing = refreshing
                }
            }
        }
    }

    private fun renderHeader(state: UiLoadState<HomeHeader>) {
        if (state !is UiLoadState.Loading) {
            binding.swipeRefresh.isRefreshing = false
        }

        when (state) {
            is UiLoadState.Loading -> {
                binding.progress.isVisible = true
                binding.errorGroup.isVisible = false
                binding.homeList.isVisible = false
            }
            is UiLoadState.Success -> {
                binding.progress.isVisible = false
                binding.errorGroup.isVisible = false
                binding.homeList.isVisible = true
                headerAdapter.submitList(listOf(state.data))
            }
            is UiLoadState.Error -> {
                binding.progress.isVisible = false
                binding.homeList.isVisible = false
                binding.errorGroup.isVisible = true
                binding.errorText.text = state.message
            }
        }
    }

    private fun openDetail(movieId: Int) {
        findNavController().navigate(
            R.id.action_home_to_movieDetail,
            bundleOf("movieId" to movieId)
        )
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
