package com.example.fittrack

import android.os.Bundle
import android.text.InputType
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.EditText
import android.widget.ProgressBar
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.google.android.material.button.MaterialButton
import com.google.android.material.chip.Chip
import com.google.android.material.chip.ChipGroup
import com.google.android.material.dialog.MaterialAlertDialogBuilder

class LogFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View = inflater.inflate(R.layout.fragment_log, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val spinner = view.findViewById<Spinner>(R.id.spinner_type)
        val types = resources.getStringArray(R.array.workout_types)
        spinner.adapter = ArrayAdapter(
            requireContext(), android.R.layout.simple_spinner_dropdown_item, types
        )

        val durationInput = view.findViewById<EditText>(R.id.input_duration)
        val caloriesInput = view.findViewById<EditText>(R.id.input_calories)
        val noteInput = view.findViewById<EditText>(R.id.input_note)

        view.findViewById<MaterialButton>(R.id.btn_save).setOnClickListener {
            val duration = durationInput.text.toString().toIntOrNull()
            val calories = caloriesInput.text.toString().toIntOrNull() ?: 0
            if (duration == null || duration <= 0) {
                Toast.makeText(requireContext(), R.string.err_duration, Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            val w = Workout(
                id = System.currentTimeMillis(),
                type = spinner.selectedItem.toString(),
                durationMin = duration,
                calories = calories,
                note = noteInput.text.toString().trim(),
                dateMillis = System.currentTimeMillis()
            )
            WorkoutStore.add(requireContext(), w)
            durationInput.text.clear()
            caloriesInput.text.clear()
            noteInput.text.clear()
            Toast.makeText(requireContext(), R.string.saved, Toast.LENGTH_SHORT).show()
            TodayWidget.updateAll(requireContext())
            refresh(view)
        }

        // Save current inputs as a reusable template
        view.findViewById<MaterialButton>(R.id.btn_save_template).setOnClickListener {
            val duration = durationInput.text.toString().toIntOrNull()
            if (duration == null || duration <= 0) {
                Toast.makeText(requireContext(), R.string.err_duration, Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            val calories = caloriesInput.text.toString().toIntOrNull() ?: 0
            val type = spinner.selectedItem.toString()
            val nameInput = EditText(requireContext()).apply {
                hint = getString(R.string.template_name_hint)
                setText("$type ${duration}min")
            }
            MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.save_template)
                .setView(nameInput)
                .setPositiveButton(R.string.save) { _, _ ->
                    val name = nameInput.text.toString().ifBlank { "$type ${duration}min" }
                    val list = Prefs.templates(requireContext())
                    list.add(Template(name, type, duration, calories))
                    Prefs.saveTemplates(requireContext(), list)
                    renderTemplates(view)
                }
                .setNegativeButton(android.R.string.cancel, null)
                .show()
        }

        // Tap the goal line to edit the weekly target
        view.findViewById<View>(R.id.goal_row).setOnClickListener {
            val input = EditText(requireContext()).apply {
                inputType = InputType.TYPE_CLASS_NUMBER
                setText(Prefs.goal(requireContext()).toString())
            }
            MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.edit_goal)
                .setView(input)
                .setPositiveButton(R.string.save) { _, _ ->
                    input.text.toString().toIntOrNull()?.takeIf { it > 0 }?.let {
                        Prefs.setGoal(requireContext(), it)
                        refresh(view)
                    }
                }
                .setNegativeButton(android.R.string.cancel, null)
                .show()
        }

        refresh(view)
    }

    override fun onResume() {
        super.onResume()
        view?.let { refresh(it) }
    }

    private fun refresh(view: View) {
        val workouts = WorkoutStore.load(requireContext())

        // Today
        val today = workouts.filter { it.dateMillis >= Stats.todayStart() }
        view.findViewById<TextView>(R.id.text_today).text = getString(
            R.string.today_summary,
            today.size, today.sumOf { it.durationMin }, today.sumOf { it.calories }
        )

        // Streak
        val streak = Stats.currentStreak(workouts)
        val streakView = view.findViewById<TextView>(R.id.text_streak)
        if (streak >= 2) {
            streakView.visibility = View.VISIBLE
            streakView.text = getString(R.string.streak, streak)
        } else {
            streakView.visibility = View.GONE
        }

        // Weekly goal progress
        val goal = Prefs.goal(requireContext())
        val done = Stats.last7DaysMinutes(workouts)
        view.findViewById<TextView>(R.id.text_goal).text =
            getString(R.string.goal_progress, done, goal)
        val bar = view.findViewById<ProgressBar>(R.id.progress_goal)
        bar.max = goal
        bar.progress = done.coerceAtMost(goal)

        renderTemplates(view)
    }

    private fun renderTemplates(view: View) {
        val group = view.findViewById<ChipGroup>(R.id.chip_group)
        val label = view.findViewById<TextView>(R.id.text_templates_label)
        group.removeAllViews()
        val templates = Prefs.templates(requireContext())
        label.visibility = if (templates.isEmpty()) View.GONE else View.VISIBLE
        val types = resources.getStringArray(R.array.workout_types)
        templates.forEachIndexed { index, t ->
            val chip = Chip(requireContext()).apply {
                text = t.name
                isClickable = true
                setOnClickListener {
                    // One-tap log from template
                    val w = Workout(
                        id = System.currentTimeMillis(),
                        type = t.type,
                        durationMin = t.durationMin,
                        calories = t.calories,
                        note = "",
                        dateMillis = System.currentTimeMillis()
                    )
                    WorkoutStore.add(requireContext(), w)
                    Toast.makeText(requireContext(), R.string.saved, Toast.LENGTH_SHORT).show()
                    TodayWidget.updateAll(requireContext())
                    refresh(view)
                }
                setOnLongClickListener {
                    MaterialAlertDialogBuilder(requireContext())
                        .setTitle(R.string.delete_template)
                        .setMessage(t.name)
                        .setPositiveButton(R.string.delete) { _, _ ->
                            val list = Prefs.templates(requireContext())
                            if (index < list.size) list.removeAt(index)
                            Prefs.saveTemplates(requireContext(), list)
                            renderTemplates(view)
                        }
                        .setNegativeButton(android.R.string.cancel, null)
                        .show()
                    true
                }
            }
            group.addView(chip)
        }
        // Keep spinner selection valid (no-op, but avoids unused warning removal)
        if (types.isEmpty()) return
    }
}
