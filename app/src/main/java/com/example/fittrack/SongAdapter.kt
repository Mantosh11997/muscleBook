package com.example.fittrack

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import java.util.Locale

class SongAdapter(
    private val songs: List<Song>,
    private val onClick: (Int) -> Unit
) : RecyclerView.Adapter<SongAdapter.VH>() {

    class VH(v: View) : RecyclerView.ViewHolder(v) {
        val title: TextView = v.findViewById(R.id.song_title)
        val subtitle: TextView = v.findViewById(R.id.song_subtitle)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH =
        VH(LayoutInflater.from(parent.context).inflate(R.layout.item_song, parent, false))

    override fun getItemCount() = songs.size

    override fun onBindViewHolder(holder: VH, position: Int) {
        val s = songs[position]
        holder.title.text = s.title
        val mins = s.durationMs / 60000
        val secs = (s.durationMs / 1000) % 60
        holder.subtitle.text = String.format(Locale.getDefault(), "%s · %d:%02d", s.artist, mins, secs)
        holder.itemView.setOnClickListener { onClick(position) }
    }
}
