package com.example.dailylife.util

import com.example.dailylife.data.db.entity.TimePlanEntity
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object PlanJsonHelper {

    private val isoFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm", Locale.getDefault())

    /** Serialize a list of plans to JSON string */
    fun toJson(plans: List<TimePlanEntity>): String {
        val root = JSONObject()
        val arr = JSONArray()
        for (plan in plans) {
            val obj = JSONObject()
            obj.put("title", plan.title)
            obj.put("description", plan.description)
            obj.put("startTime", isoFormat.format(Date(plan.startTime)))
            obj.put("endTime", isoFormat.format(Date(plan.endTime)))
            arr.put(obj)
        }
        root.put("plans", arr)
        return root.toString(2)
    }

    /** Generate an empty template JSON with example */
    fun templateJson(): String {
        val root = JSONObject()
        val arr = JSONArray()
        // Example entry
        val example = JSONObject()
        example.put("title", "示例：晨会")
        example.put("description", "每日站会，讨论当日任务")
        example.put("startTime", "2026-07-07T09:00")
        example.put("endTime", "2026-07-07T09:30")
        arr.put(example)
        root.put("plans", arr)
        return root.toString(2)
    }

    /** Parse JSON string into list of TimePlanEntity */
    fun fromJson(json: String): List<TimePlanEntity> {
        val root = JSONObject(json)
        val arr = root.getJSONArray("plans")
        val plans = mutableListOf<TimePlanEntity>()
        for (i in 0 until arr.length()) {
            val obj = arr.getJSONObject(i)
            val startTime = isoFormat.parse(obj.getString("startTime"))?.time
                ?: continue
            val endTime = isoFormat.parse(obj.getString("endTime"))?.time
                ?: continue
            val planDate = DateUtils.todayEpochDay().let { epoch ->
                // Extract the date part from startTime and use it as planDate
                val cal = java.util.Calendar.getInstance()
                cal.timeInMillis = startTime
                DateUtils.toEpochDay(
                    cal.get(java.util.Calendar.YEAR),
                    cal.get(java.util.Calendar.MONTH),
                    cal.get(java.util.Calendar.DAY_OF_MONTH)
                )
            }
            plans.add(
                TimePlanEntity(
                    title = obj.optString("title", ""),
                    description = obj.optString("description", ""),
                    startTime = startTime,
                    endTime = endTime,
                    planDate = planDate,
                )
            )
        }
        return plans
    }
}
