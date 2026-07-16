package com.example.fittrack

import android.content.Context
import org.json.JSONArray

object WorkoutStore {
    private const val PREFS = "fittrack_prefs"
    private const val KEY = "workouts"

    fun load(ctx: Context): MutableList<Workout> {
        val raw = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getString(KEY, "[]") ?: "[]"
        val arr = JSONArray(raw)
        val list = mutableListOf<Workout>()
        for (i in 0 until arr.length()) {
            list.add(Workout.fromJson(arr.getJSONObject(i)))
        }
        list.sortByDescending { it.dateMillis }
        return list
    }

    fun save(ctx: Context, list: List<Workout>) {
        val arr = JSONArray()
        list.forEach { arr.put(it.toJson()) }
        ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit().putString(KEY, arr.toString()).apply()
    }

    fun add(ctx: Context, w: Workout) {
        val list = load(ctx)
        list.add(w)
        save(ctx, list)
    }

    fun delete(ctx: Context, id: Long) {
        val list = load(ctx).filter { it.id != id }
        save(ctx, list)
    }
}
