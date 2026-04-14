package com.example.mymusicapp

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide

// CẬP NHẬT: Thêm "onItemLongClick"
class SongAdapter(
    private val songs: List<Song>,
    private val onItemClick: (Song, Int) -> Unit, // Nhấn 1 lần
    private val onItemLongClick: (Song) -> Unit // Nhấn giữ (MỚI)
) : RecyclerView.Adapter<SongAdapter.SongViewHolder>() {

    inner class SongViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val titleTextView: TextView = itemView.findViewById(R.id.tvSongTitle)
        val artistTextView: TextView = itemView.findViewById(R.id.tvSongArtist)
        val albumArtImageView: ImageView = itemView.findViewById(R.id.imgAlbumArt)

        init {
            // Sự kiện nhấn 1 lần (giữ nguyên)
            itemView.setOnClickListener {
                if (adapterPosition != RecyclerView.NO_POSITION) {
                    onItemClick(songs[adapterPosition], adapterPosition)
                }
            }
            
            // Sự kiện nhấn giữ (MỚI)
            itemView.setOnLongClickListener {
                if (adapterPosition != RecyclerView.NO_POSITION) {
                    onItemLongClick(songs[adapterPosition])
                }
                true // Đã xử lý long click
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SongViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.list_item_song, parent, false)
        return SongViewHolder(view)
    }

    override fun getItemCount(): Int {
        return songs.size
    }

    override fun onBindViewHolder(holder: SongViewHolder, position: Int) {
        val song = songs[position]
        holder.titleTextView.text = song.title
        holder.artistTextView.text = song.artist

        Glide.with(holder.itemView.context)
            .load(song.albumArtUri)
            .placeholder(R.drawable.ic_default_album_art)
            .error(R.drawable.ic_default_album_art)
            .into(holder.albumArtImageView)
    }
}