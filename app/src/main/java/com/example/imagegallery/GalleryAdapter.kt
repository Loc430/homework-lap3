package com.example.imagegallery

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.paging.PagingDataAdapter
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import coil.load
import coil.transform.RoundedCornersTransformation

class GalleryAdapter :
    PagingDataAdapter<ProcessedImage, GalleryAdapter.GalleryViewHolder>(DIFF_CALLBACK) {

    class GalleryViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val imageView: ImageView = view.findViewById(R.id.imgPhoto)
        val tagsText: TextView = view.findViewById(R.id.tvTags)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): GalleryViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_image, parent, false)
        return GalleryViewHolder(view)
    }

    override fun onBindViewHolder(holder: GalleryViewHolder, position: Int) {
        val item = getItem(position) ?: return

        holder.imageView.load(item.imageItem.urls.small) {
            placeholder(R.drawable.ic_placeholder)
            error(R.drawable.ic_placeholder)
            crossfade(true)
            transformations(RoundedCornersTransformation(4f))
        }

        if (item.aiTags.isEmpty()) {
            holder.tagsText.visibility = View.GONE
        } else {
            holder.tagsText.visibility = View.VISIBLE
            holder.tagsText.text = item.aiTags.joinToString(", ")
        }
    }

    companion object {
        private val DIFF_CALLBACK = object : DiffUtil.ItemCallback<ProcessedImage>() {
            override fun areItemsTheSame(
                oldItem: ProcessedImage,
                newItem: ProcessedImage
            ): Boolean = oldItem.imageItem.id == newItem.imageItem.id

            override fun areContentsTheSame(
                oldItem: ProcessedImage,
                newItem: ProcessedImage
            ): Boolean = oldItem == newItem
        }
    }
}
