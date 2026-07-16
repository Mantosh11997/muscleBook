package com.example.fittrack

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

data class Template(val name: String, val type: String, val durationMin: Int, val calories: Int)

object Prefs {
    private const val PREFS = "fittrack_prefs"
    private const val KEY_GOAL = "weekly_goal_min"
    private const val KEY_TEMPLATES = "templates"

    fun goal(ctx: Context): Int =
        ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getInt(KEY_GOAL, 150)

    fun setGoal(ctx: Context, minutes: Int) =
        ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit().putInt(KEY_GOAL, minutes).apply()

    fun templates(ctx: Context): MutableList<Template> {
        val raw = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getString(KEY_TEMPLATES, "[]") ?: "[]"
        val arr = JSONArray(raw)
        val list = mutableListOf<Template>()
        for (i in 0 until arr.length()) {
            val o = arr.getJSONObject(i)
            list.add(
                Template(
                    o.getString("name"), o.getString("type"),
                    o.getInt("durationMin"), o.getInt("calories")
                )
            )
        }
        return list
    }

    fun saveTemplates(ctx: Context, list: List<Template>) {
        val arr = JSONArray()
        list.forEach {
            arr.put(JSONObject().apply {
                put("name", it.name); put("type", it.type)
                put("durationMin", it.durationMin); put("calories", it.calories)
            })
        }
        ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit().putString(KEY_TEMPLATES, arr.toString()).apply()
    }
}
