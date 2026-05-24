package com.nejiwwkr.chatwithdeepseek.fork.ui.activity.front.recipe

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.nejiwwkr.chatwithdeepseek.fork.databinding.FragmentRecipeBinding
import com.nejiwwkr.chatwithdeepseek.fork.ui.activity.PostRecipeActivity
import kotlinx.coroutines.launch

class RecipeFragment : Fragment() {
    private var _binding: FragmentRecipeBinding? = null

    private lateinit var viewModel: RecipeViewModel

    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentRecipeBinding.inflate(inflater, container, false)

        initViews()
        initViewModel()

        val root: View = binding.root
        return root
    }

    private fun initViews() {
        binding.recommendRecyclerView.apply {
            layoutManager = LinearLayoutManager(
                context,
                LinearLayoutManager.VERTICAL, false
            );
            adapter = SearchedRecipeAdapter(context)
        }

        binding.addButton.setOnClickListener {
            startActivity(Intent(this.context,PostRecipeActivity::class.java))
        }
    }

    private fun initViewModel() {
        viewModel = ViewModelProvider(this)[RecipeViewModel::class.java]

        lifecycleScope.launch {
            viewModel.recommend.collect {value ->
                (binding.recommendRecyclerView.adapter as SearchedRecipeAdapter).submitList(value)
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}