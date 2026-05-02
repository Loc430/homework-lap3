package com.example.imagegallery

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.widget.EditText
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.paging.filter
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private val viewModel: GalleryViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val recyclerView = findViewById<RecyclerView>(R.id.recyclerView)
        val searchEditText = findViewById<EditText>(R.id.etSearch)
        val adapter = GalleryAdapter()

        recyclerView.layoutManager = GridLayoutManager(this, 2)
        recyclerView.adapter = adapter
        adapter.addLoadStateListener { loadState ->
            android.util.Log.d("LoadState", "refresh=${loadState.refresh}")
            android.util.Log.d("LoadState", "append=${loadState.append}")
        }

        searchEditText.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                viewModel.searchQuery.value = s?.toString() ?: ""
                adapter.refresh()
            }
            override fun afterTextChanged(s: Editable?) = Unit
        })

        lifecycleScope.launch {
            android.util.Log.d("MainActivity", "Starting to collect images flow")
            viewModel.images.collectLatest { pagingData ->
                android.util.Log.d("MainActivity", "PagingData received, calling submitData")
                val query = viewModel.searchQuery.value
                val filtered = if (query.isBlank()) pagingData
                else pagingData.filter { it.aiTags.any { tag -> tag.contains(query, true) } }
                adapter.submitData(filtered)
            }
        }
    }
}