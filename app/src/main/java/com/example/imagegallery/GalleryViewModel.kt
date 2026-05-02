package com.example.imagegallery

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.paging.cachedIn
import androidx.paging.filter
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.Flow

class GalleryViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.getDatabase(application)
    private val dao = db.imageAnalysisDao()
    private val analyzer = ImageAnalyzer(application)
    private val apiKey = "Client-ID 2MJcmH4Wel15Ypr2vI4xjrPckT35VZXORjPbIEtlpjY"

    val searchQuery = MutableStateFlow("")

    init {
        android.util.Log.d("GalleryViewModel", "ViewModel initialized successfully")
    }

    val images: Flow<PagingData<ProcessedImage>> = Pager(
        config = PagingConfig(pageSize = 20),
        pagingSourceFactory = {
            ImagePagingSource(RetrofitInstance.api, analyzer, dao, apiKey)
        }
    ).flow.cachedIn(viewModelScope)
}