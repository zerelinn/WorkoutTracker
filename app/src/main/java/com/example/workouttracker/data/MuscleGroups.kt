package com.example.workouttracker.data

enum class MuscleView(val assetName: String) {
    FRONT("front.svg"),
    BACK("back.svg")
}

data class MuscleGroup(
    val id: String,
    val displayName: String,
    val view: MuscleView
)

object MuscleGroups {
    val front = listOf(
        MuscleGroup("neck_front", "Neck", MuscleView.FRONT),
        MuscleGroup("chest", "Chest", MuscleView.FRONT),
        MuscleGroup("front_deltoids", "Front Deltoids", MuscleView.FRONT),
        MuscleGroup("biceps", "Biceps", MuscleView.FRONT),
        MuscleGroup("forearms", "Forearms", MuscleView.FRONT),
        MuscleGroup("abs", "Abs", MuscleView.FRONT),
        MuscleGroup("obliques", "Obliques", MuscleView.FRONT),
        MuscleGroup("serratus_anterior", "Serratus Anterior", MuscleView.FRONT),
        MuscleGroup("hip_flexors", "Hip Flexors", MuscleView.FRONT),
        MuscleGroup("quadriceps", "Quadriceps", MuscleView.FRONT),
        MuscleGroup("adductors", "Adductors", MuscleView.FRONT),
        MuscleGroup("tibialis_anterior", "Tibialis Anterior", MuscleView.FRONT)
    )

    val back = listOf(
        MuscleGroup("neck_back", "Neck", MuscleView.BACK),
        MuscleGroup("forearms_back", "Forearms", MuscleView.BACK),
        MuscleGroup("trapezius", "Trapezius", MuscleView.BACK),
        MuscleGroup("rear_deltoids", "Rear Deltoids", MuscleView.BACK),
        MuscleGroup("triceps", "Triceps", MuscleView.BACK),
        MuscleGroup("latissimus_dorsi", "Latissimus Dorsi", MuscleView.BACK),
        MuscleGroup("lower_back", "Lower Back", MuscleView.BACK),
        MuscleGroup("glutes", "Glutes", MuscleView.BACK),
        MuscleGroup("hamstrings", "Hamstrings", MuscleView.BACK),
        MuscleGroup("calves", "Calves", MuscleView.BACK)
    )

    val all: List<MuscleGroup> = front + back
    private val groupsById = all.associateBy(MuscleGroup::id)

    private val legacyCategoryIds = mapOf(
        "Neck" to listOf("neck_front", "neck_back"),
        "Chest" to listOf("chest"),
        "Back" to listOf("latissimus_dorsi"),
        "Shoulders" to listOf("front_deltoids"),
        "Biceps" to listOf("biceps"),
        "Triceps" to listOf("triceps"),
        "Quads" to listOf("quadriceps"),
        "Hamstrings" to listOf("hamstrings"),
        "Glutes" to listOf("glutes"),
        "Calves" to listOf("calves"),
        "Abs" to listOf("abs"),
        "Adductors" to listOf("adductors"),
        "Forearms" to listOf("forearms", "forearms_back"),
        "Obliques" to listOf("obliques"),
        "Tibialis Anterior" to listOf("tibialis_anterior"),
        "Front Deltoids" to listOf("front_deltoids"),
        "Rear Deltoids" to listOf("rear_deltoids"),
        "Trapezius" to listOf("trapezius"),
        "Latissimus Dorsi" to listOf("latissimus_dorsi"),
        "Lower Back" to listOf("lower_back"),
        "Quadriceps" to listOf("quadriceps")
    )

    private val categoryLabelsById = mapOf(
        "neck_front" to "Neck",
        "neck_back" to "Neck",
        "chest" to "Chest",
        "front_deltoids" to "Shoulders",
        "biceps" to "Biceps",
        "forearms" to "Forearms",
        "forearms_back" to "Forearms",
        "abs" to "Abs",
        "obliques" to "Obliques",
        "serratus_anterior" to "Shoulders",
        "hip_flexors" to "Quads",
        "quadriceps" to "Quads",
        "adductors" to "Adductors",
        "tibialis_anterior" to "Tibialis Anterior",
        "trapezius" to "Back",
        "rear_deltoids" to "Shoulders",
        "triceps" to "Triceps",
        "latissimus_dorsi" to "Back",
        "lower_back" to "Back",
        "glutes" to "Glutes",
        "hamstrings" to "Hamstrings",
        "calves" to "Calves"
    )

    fun forView(view: MuscleView): List<MuscleGroup> = when (view) {
        MuscleView.FRONT -> front
        MuscleView.BACK -> back
    }

    fun find(id: String): MuscleGroup? = groupsById[id]

    fun categoriesForIds(ids: Iterable<String>): List<String> = ids
        .mapNotNull(categoryLabelsById::get)
        .distinct()

    fun idsForCategories(category: String): List<String> = category
        .replace("â€¢", "•")
        .split("•")
        .map(String::trim)
        .flatMap { legacyCategoryIds[it].orEmpty() }
        .distinct()
}
