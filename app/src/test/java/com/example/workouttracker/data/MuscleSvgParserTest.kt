package com.example.workouttracker.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test
import androidx.compose.ui.graphics.vector.PathParser
import java.io.FileInputStream
import java.io.ByteArrayInputStream

class MuscleSvgParserTest {
    @Test
    fun bundledMuscleAssetsParseWithComposePathParser() {
        listOf(
            MuscleView.FRONT to "src/main/assets/muscles/front.svg",
            MuscleView.BACK to "src/main/assets/muscles/back.svg"
        ).forEach { (view, path) ->
            FileInputStream(path).use { input ->
                val document = MuscleSvgParser.parse(input, view) { pathData ->
                    PathParser().parsePathString(pathData)
                }
                assertEquals(view, MuscleGroups.find(document.regions.first().muscleGroupId)?.view)
            }
        }
    }

    @Test
    fun mapsLegacyCategoryLabelsToStableIds() {
        assertEquals(
            listOf("chest", "triceps"),
            MuscleGroups.idsForCategories("Chest • Triceps")
        )
        assertEquals(listOf("quadriceps"), MuscleGroups.idsForCategories("Quads"))
        assertEquals(
            listOf("Chest", "Shoulders", "Quads"),
            MuscleGroups.categoriesForIds(listOf("chest", "front_deltoids", "quadriceps"))
        )
    }

    @Test
    fun parsesDistinctLeftAndRightRegionsForOneGroup() {
        val document = parse(
            """
            <svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 100 200">
                <path id="left-chest" data-muscle-id="chest" data-side="left" d="M0 0 L10 0 L10 10 Z" />
                <path id="right-chest" data-muscle-id="chest" data-side="right" d="M20 0 L30 0 L30 10 Z" />
            </svg>
            """.trimIndent(),
            MuscleView.FRONT
        )

        assertEquals(100f, document.viewBox.width)
        assertEquals(listOf("left-chest", "right-chest"), document.regions.map { it.id })
        assertEquals(listOf("chest", "chest"), document.regions.map { it.muscleGroupId })
    }

    @Test
    fun rejectsUnknownMuscleGroupIds() {
        assertThrows(IllegalStateException::class.java) {
            parse(
                """
                <svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 100 200">
                    <path id="unknown" data-muscle-id="made_up" d="M0 0 L1 1 Z" />
                </svg>
                """.trimIndent(),
                MuscleView.FRONT
            )
        }
    }

    @Test
    fun rejectsUnnormalizedTransforms() {
        assertThrows(IllegalArgumentException::class.java) {
            parse(
                """
                <svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 100 200">
                    <path id="chest" data-muscle-id="chest" transform="translate(2 2)" d="M0 0 L1 1 Z" />
                </svg>
                """.trimIndent(),
                MuscleView.FRONT
            )
        }
    }

    private fun parse(svg: String, view: MuscleView) =
        MuscleSvgParser.parse(ByteArrayInputStream(svg.toByteArray()), view)
}
