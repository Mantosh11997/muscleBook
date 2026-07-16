package com.example.fittrack

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class HistoryAdapter(
    private val items: MutableList<Workout>,
    private val onDelete: (Workout) -> Unit
) : RecyclerView.Adapter<HistoryAdapter.VH>() {

    private val dateFmt = SimpleDateFormat("EEE, d MMM yyyy  HH:mm", Locale.getDefault())

    class VH(v: View) : RecyclerView.ViewHolder(v) {
        val type: TextView = v.findViewById(R.id.item_type)
        val date: TextView = v.findViewById(R.id.item_date)
        val stats: TextView = v.findViewById(R.id.item_stats)
        val note: TextView = v.findViewById(R.id.item_note)
        val delete: ImageButton = v.findViewById(R.id.item_delete)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val v = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_workout, parent, false)
        return VH(v)
    }

    override fun getItemCount() = items.size

    override fun onBindViewHolder(holder: VH, position: Int) {
        val w = items[position]
        holder.type.text = w.type
        holder.date.text = dateFmt.format(Date(w.dateMillis))
        holder.stats.text = holder.itemView.context
            .getString(R.string.item_stats, w.durationMin, w.calories)
        if (w.note.isBlank()) {
            holder.note.visibility = View.GONE
        } else {
            holder.note.visibility = View.VISIBLE
            holder.note.text = w.note
        }
        holder.delete.setOnClickListener { onDelete(w) }
    }

    fun remove(w: Workout) {
        val idx = items.indexOfFirst { it.id == w.id }
        if (idx >= 0) {
            items.removeAt(idx)
            notifyItemRemoved(idx)
        }
    }
}
