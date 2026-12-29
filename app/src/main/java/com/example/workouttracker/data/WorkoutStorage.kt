package com.example.workouttracker.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.time.LocalDate

internal data class StoredWorkoutData(
    val exercises: List<Exercise>,
    val plans: List<WorkoutDay>,
    val planExercises: Map<Long, List<PlanExercise>>,
    val scheduledWorkouts: List<ScheduledWorkout>
)

internal object WorkoutStorage {
    private const val PREFERENCES_NAME = "workout_tracker_data"
    private const val DATA_KEY = "workout_data_v1"

    fun load(context: Context, defaultExercises: List<Exercise>): StoredWorkoutData {
        val saved = context.getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE)
            .getString(DATA_KEY, null)
            ?: return StoredWorkoutData(
                exercises = defaultExercises,
                plans = listOf(WorkoutDay(1, "Day 1"), WorkoutDay(2, "Day 2"), WorkoutDay(3, "Day 3")),
                planExercises = emptyMap(),
                scheduledWorkouts = emptyList()
            )

        return try {
            val root = JSONObject(saved)
            val exercises = root.getJSONArray("exercises").toObjects { item ->
                val category = item.getString("category")
                Exercise(
                    equipmentType = item.getString("equipmentType"),
                    name = item.getString("name"),
                    category = category,
                    targetMuscleIds = item.optJSONArray("targetMuscleIds")?.toStrings()
                        ?: MuscleGroups.idsForCategories(category)
                )
            }
            val plans = root.getJSONArray("plans").toObjects { item ->
                WorkoutDay(
                    id = item.getLong("id"),
                    name = item.getString("name"),
                    description = item.optString("description"),
                    region = item.optString("region"),
                    colorKey = item.optString("colorKey", "sun")
                )
            }
            val planExercises = mutableMapOf<Long, List<PlanExercise>>()
            val storedPlanExercises = root.getJSONArray("planExercises")
            for (index in 0 until storedPlanExercises.length()) {
                val item = storedPlanExercises.getJSONObject(index)
                planExercises[item.getLong("planId")] = item.getJSONArray("exercises").toObjects { exercise ->
                    val sets = exercise.getJSONArray("setData").toObjects { set ->
                        SetData(set.optString("load"), set.optString("reps"), set.optString("rir"))
                    }
                    PlanExercise(
                        id = exercise.getLong("id"),
                        equipmentType = exercise.getString("equipmentType"),
                        exerciseName = exercise.getString("exerciseName"),
                        category = exercise.getString("category"),
                        setCount = exercise.getInt("setCount"),
                        setData = sets,
                        notes = exercise.optString("notes")
                    )
                }
            }
            val scheduled = root.getJSONArray("scheduledWorkouts").toObjects { item ->
                ScheduledWorkout(
                    id = item.getLong("id"),
                    date = LocalDate.parse(item.getString("date")),
                    planName = item.getString("planName"),
                    order = item.getInt("order"),
                    planId = if (item.isNull("planId")) null else item.getLong("planId"),
                    isCompleted = item.optBoolean("isCompleted")
                )
            }
            StoredWorkoutData(exercises, plans, planExercises, scheduled)
        } catch (_: Exception) {
            StoredWorkoutData(
                exercises = defaultExercises,
                plans = listOf(WorkoutDay(1, "Day 1"), WorkoutDay(2, "Day 2"), WorkoutDay(3, "Day 3")),
                planExercises = emptyMap(),
                scheduledWorkouts = emptyList()
            )
        }
    }

    fun save(context: Context, data: StoredWorkoutData) {
        val root = JSONObject().apply {
            put("exercises", JSONArray().apply {
                data.exercises.forEach { exercise ->
                    put(JSONObject().apply {
                        put("equipmentType", exercise.equipmentType)
                        put("name", exercise.name)
                        put("category", exercise.category)
                        put("targetMuscleIds", JSONArray().apply {
                            exercise.targetMuscleIds.forEach { id -> put(id) }
                        })
                    })
                }
            })
            put("plans", JSONArray().apply {
                data.plans.forEach { plan ->
                    put(JSONObject().apply {
                        put("id", plan.id)
                        put("name", plan.name)
                        put("description", plan.description)
                        put("region", plan.region)
                        put("colorKey", plan.colorKey)
                    })
                }
            })
            put("planExercises", JSONArray().apply {
                data.planExercises.forEach { (planId, exercises) ->
                    put(JSONObject().apply {
                        put("planId", planId)
                        put("exercises", JSONArray().apply {
                            exercises.forEach { exercise ->
                                put(JSONObject().apply {
                                    put("id", exercise.id)
                                    put("equipmentType", exercise.equipmentType)
                                    put("exerciseName", exercise.exerciseName)
                                    put("category", exercise.category)
                                    put("setCount", exercise.setCount)
                                    put("notes", exercise.notes)
                                    put("setData", JSONArray().apply {
                                        exercise.setData.forEach { set ->
                                            put(JSONObject().apply {
                                                put("load", set.load)
                                                put("reps", set.reps)
                                                put("rir", set.rir)
                                            })
                                        }
                                    })
                                })
                            }
                        })
                    })
                }
            })
            put("scheduledWorkouts", JSONArray().apply {
                data.scheduledWorkouts.forEach { workout ->
                    put(JSONObject().apply {
                        put("id", workout.id)
                        put("date", workout.date.toString())
                        put("planName", workout.planName)
                        put("order", workout.order)
                        put("planId", workout.planId ?: JSONObject.NULL)
                        put("isCompleted", workout.isCompleted)
                    })
                }
            })
        }
        context.getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(DATA_KEY, root.toString())
            .apply()
    }

    private inline fun <T> JSONArray.toObjects(transform: (JSONObject) -> T): List<T> =
        List(length()) { index -> transform(getJSONObject(index)) }

    private fun JSONArray.toStrings(): List<String> = List(length()) { index -> getString(index) }
}
