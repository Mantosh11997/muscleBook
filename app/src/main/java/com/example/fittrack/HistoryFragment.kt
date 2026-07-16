package com.example.fittrack

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class HistoryFragment : Fragment() {

    private val exportLauncher = registerForActivityResult(
        ActivityResultContracts.CreateDocument("text/csv")
    ) { uri ->
        if (uri == null) return@registerForActivityResult
        try {
            requireContext().contentResolver.openOutputStream(uri)?.use { out ->
                out.write(buildCsv().toByteArray())
            }
            Toast.makeText(requireContext(), R.string.export_done, Toast.LENGTH_SHORT).show()
        } catch (e: Exception) {
            Toast.makeText(requireContext(), R.string.export_failed, Toast.LENGTH_SHORT).show()
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View = inflater.inflate(R.layout.fragment_history, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val list = WorkoutStore.load(requireContext())
        val empty = view.findViewById<TextView>(R.id.text_empty)
        val recycler = view.findViewById<RecyclerView>(R.id.recycler)
        recycler.layoutManager = LinearLayoutManager(requireContext())

        lateinit var adapter: HistoryAdapter
        adapter = HistoryAdapter(list) { workout ->
            MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.delete_title)
                .setMessage(R.string.delete_msg)
                .setPositiveButton(R.string.delete) { _, _ ->
                    WorkoutStore.delete(requireContext(), workout.id)
                    adapter.remove(workout)
                    empty.visibility = if (adapter.itemCount == 0) View.VISIBLE else View.GONE
                    TodayWidget.updateAll(requireContext())
                }
                .setNegativeButton(android.R.string.cancel, null)
                .show()
        }
        recycler.adapter = adapter
        empty.visibility = if (list.isEmpty()) View.VISIBLE else View.GONE

        view.findViewById<ImageButton>(R.id.btn_export).setOnClickListener {
            if (WorkoutStore.load(requireContext()).isEmpty()) {
                Toast.makeText(requireContext(), R.string.nothing_to_export, Toast.LENGTH_SHORT).show()
            } else {
                exportLauncher.launch("fittrack_export.csv")
            }
        }
    }

    private fun buildCsv(): String {
        val fmt = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US)
        val sb = StringBuilder("date,type,duration_min,calories,note\n")
        WorkoutStore.load(requireContext()).sortedBy { it.dateMillis }.forEach { w ->
            val note = "\"" + w.note.replace("\"", "\"\"") + "\""
            sb.append("${fmt.format(Date(w.dateMillis))},${w.type},${w.durationMin},${w.calories},$note\n")
        }
        return sb.toString()
    }
}
