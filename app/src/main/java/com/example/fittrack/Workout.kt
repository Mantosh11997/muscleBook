package com.example.fittrack

import org.json.JSONObject

data class Workout(
    val id: Long,
    val type: String,
    val durationMin: Int,
    val calories: Int,
    val note: String,
    val dateMillis: Long
) {
    fun toJson(): JSONObject = JSONObject().apply {
        put("id", id)
        put("type", type)
        put("durationMin", durationMin)
        put("calories", calories)
        put("note", note)
        put("dateMillis", dateMillis)
    }

    companion object {
        fun fromJson(o: JSONObject) = Workout(
            id = o.getLong("id"),
            type = o.getString("type"),
            durationMin = o.getInt("durationMin"),
            calories = o.getInt("calories"),
            note = o.optString("note", ""),
            dateMillis = o.getLong("dateMillis")
        )
    }
}
