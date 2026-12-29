package com.example.workouttracker.data

import java.io.InputStream

data class SvgViewBox(
    val minX: Float,
    val minY: Float,
    val width: Float,
    val height: Float
)

data class MuscleRegion(
    val id: String,
    val muscleGroupId: String,
    val side: String?,
    val pathData: String
)

data class MuscleSvgDocument(
    val viewBox: SvgViewBox,
    val regions: List<MuscleRegion>
)

object MuscleSvgParser {
    fun parse(
        input: InputStream,
        expectedView: MuscleView,
        validatePathData: (String) -> Unit = {}
    ): MuscleSvgDocument {
        val source = input.bufferedReader(Charsets.UTF_8).use { it.readText() }
        require(!Regex("\\btransform\\s*=").containsMatchIn(source)) {
            "SVG transforms must be normalized into path coordinates before adding the asset."
        }
        val root = Regex("<svg\\b([^>]*)>", RegexOption.IGNORE_CASE)
            .find(source)?.groupValues?.get(1)
            ?: error("The SVG document must have an svg root element.")
        val rootAttributes = parseAttributes(root)
        val viewBoxValues = rootAttributes["viewBox"]
            .orEmpty()
            .trim()
            .split(Regex("[\\s,]+"))
            .map { it.toFloat() }
        require(viewBoxValues.size == 4) { "The SVG root must define a four-value viewBox." }
        require(viewBoxValues[2] > 0f && viewBoxValues[3] > 0f) {
            "The SVG viewBox dimensions must be positive."
        }

        val regions = mutableListOf<MuscleRegion>()
        val ids = mutableSetOf<String>()
        val pathTags = Regex("<path\\b([^>]*)/?>", RegexOption.IGNORE_CASE)
            .findAll(source)
        for (pathTag in pathTags) {
            val path = parseAttributes(pathTag.groupValues[1])
            val id = path["id"]?.takeIf(String::isNotBlank)
                ?: error("Every muscle path needs a unique id.")
            val muscleGroupId = path["data-muscle-id"]?.takeIf(String::isNotBlank)
                ?: error("Every muscle path needs a data-muscle-id.")
            val group = MuscleGroups.find(muscleGroupId)
                ?: error("Unknown muscle id '$muscleGroupId'.")
            require(group.view == expectedView) {
                "Muscle '$muscleGroupId' does not belong in the ${expectedView.name.lowercase()} SVG."
            }
            require(ids.add(id)) { "Duplicate SVG path id '$id'." }
            val pathData = path["d"]?.takeIf(String::isNotBlank)
                ?: error("Path '$id' needs path data in its d attribute.")
            validatePathData(pathData)
            regions += MuscleRegion(
                id = id,
                muscleGroupId = muscleGroupId,
                side = path["data-side"]?.takeIf(String::isNotBlank),
                pathData = pathData
            )
        }

        require(regions.isNotEmpty()) { "The SVG does not contain any muscle paths." }
        return MuscleSvgDocument(
            viewBox = SvgViewBox(viewBoxValues[0], viewBoxValues[1], viewBoxValues[2], viewBoxValues[3]),
            regions = regions
        )
    }

    private fun parseAttributes(source: String): Map<String, String> =
        Regex("([\\w:-]+)\\s*=\\s*\"([^\"]*)\"")
            .findAll(source)
            .associate { it.groupValues[1] to it.groupValues[2] }
}
