package com.example.workouttracker.data

internal val defaultExercises = listOf(
    exercise("DB", "Seated DB Lateral Raise", "Shoulders", "front_deltoids"),
    exercise("BB", "Incline Bench Press", "Chest", "chest", "triceps", "front_deltoids"),
    exercise("Bodyweight", "Chin Up", "Back", "latissimus_dorsi", "biceps"),
    exercise("Bodyweight", "Weighted Dips", "Chest • Triceps", "chest", "triceps", "front_deltoids"),
    exercise("Machine", "Chest Supported Seated One-Sided Row Wide Grip", "Back", "latissimus_dorsi", "rear_deltoids", "biceps"),
    exercise("Cable", "Wide Grip Lat Pulldown", "Back", "latissimus_dorsi", "biceps"),
    exercise("Cable", "Cable Crunches", "Abs", "abs"),
    exercise("Bodyweight", "Hanging Leg Raises", "Abs", "abs"),
    exercise("BB", "Barbell Bench Press", "Chest", "chest", "triceps", "front_deltoids"),
    exercise("Bodyweight", "Pull-up", "Back", "latissimus_dorsi", "biceps"),
    exercise("Machine", "Pec Deck", "Chest", "chest"),
    exercise("Machine", "Chest Supported Seated One-Sided Row Close Grip", "Back", "latissimus_dorsi", "rear_deltoids", "biceps"),
    exercise("Cable", "Close Grip Lat Pulldown", "Back", "latissimus_dorsi", "biceps"),
    exercise("Cable", "Standing Cable Rotation", "Abs", "obliques", "abs"),
    exercise("Cable", "Cable Lateral Raise", "Shoulders", "front_deltoids"),
    exercise("Cable", "Cable Rotator Work", "Shoulders", "rear_deltoids"),
    exercise("Machine", "Reverse Pec Deck", "Shoulders", "rear_deltoids"),
    exercise("Machine", "Shoulder Press Machine", "Shoulders", "front_deltoids"),
    exercise("DB", "Incline Seated DB Biceps Curl", "Biceps", "biceps", "forearms"),
    exercise("DB", "DB Skull Crusher", "Triceps", "triceps"),
    exercise("Machine", "One Sided Preacher Curl", "Biceps", "biceps"),
    exercise("Cable", "Supinated One Sided Cable Triceps Extension", "Triceps", "triceps"),
    exercise("Machine", "Leg Press", "Quads • Glutes", "quadriceps", "glutes", "adductors"),
    exercise("Machine", "Lying Leg Curl Machine", "Hamstrings", "hamstrings"),
    exercise("Machine", "Leg Extension", "Quads", "quadriceps"),
    exercise("Bodyweight", "Back Extension", "Back", "lower_back", "glutes", "hamstrings"),
    exercise("Machine", "Hip Adductor", "Adductors", "adductors"),
    exercise("Machine", "Leg Press Machine Calf Raises", "Calves", "calves"),
    exercise("Machine", "Hip Thrust Machine", "Glutes", "glutes", "hamstrings"),
    exercise("Cable", "Cable Glute Kickback", "Glutes", "glutes"),
    exercise("Cable", "Cable Lateral Glute Kickback", "Glutes", "glutes")
)

private fun exercise(
    equipmentType: String,
    name: String,
    category: String,
    vararg targetMuscleIds: String
) = Exercise(equipmentType, name, category, targetMuscleIds.toList())
