package com.example.imagegallery

import androidx.paging.PagingSource
import androidx.paging.PagingState

class ImagePagingSource(
    private val service: UnsplashApiService,
    private val analyzer: ImageAnalyzer,
    private val dao: ImageAnalysisDao,
    private val apiKey: String
) : PagingSource<Int, ProcessedImage>() {

    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, ProcessedImage> {
        val page = params.key ?: 1
        android.util.Log.d("ImagePagingSource", "load() called, page=$page")
        return try {
            val response = service.getImages(
                auth = apiKey,
                page = page,
                perPage = params.loadSize
            )
            android.util.Log.d("ImagePagingSource", "API returned ${response.results.size} results")

            val processedImages = response.results.map { item ->
                android.util.Log.d("ImagePagingSource", "Processing item id=${item.id}")
                val cached = dao.getAnalysis(item.id)
                val tags = if (cached != null) {
                    android.util.Log.d("ImagePagingSource", "Cache hit for id=${item.id}")
                    cached.tags
                } else {
                    android.util.Log.d("ImagePagingSource", "Cache miss, running ML Kit for id=${item.id}")
                    val newTags = analyzer.analyzeImage(item.urls.small)
                    android.util.Log.d("ImagePagingSource", "ML Kit done for id=${item.id}, tags=$newTags")
                    dao.insertAnalysis(AnalysisResult(item.id, newTags))
                    newTags
                }
                ProcessedImage(item, tags)
            }

            val nextKey = if (page * params.loadSize < response.total) page + 1 else null
            val prevKey = if (page == 1) null else page - 1

            LoadResult.Page(
                data = processedImages,
                prevKey = prevKey,
                nextKey = nextKey
            )
        } catch (e: Exception) {
            android.util.Log.e("ImagePagingSource", "load() failed with exception", e)
            LoadResult.Error(e)
        }
    }

    override fun getRefreshKey(state: PagingState<Int, ProcessedImage>): Int? {
        return state.anchorPosition?.let { anchor ->
            state.closestPageToPosition(anchor)?.prevKey?.plus(1)
                ?: state.closestPageToPosition(anchor)?.nextKey?.minus(1)
        }
    }
}
