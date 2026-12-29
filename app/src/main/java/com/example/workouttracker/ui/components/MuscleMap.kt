package com.example.workouttracker.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.Row
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathHitTester
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import android.util.Log
import com.example.workouttracker.data.MuscleGroups
import com.example.workouttracker.data.MuscleRegion
import com.example.workouttracker.data.MuscleSvgDocument
import com.example.workouttracker.data.MuscleSvgParser
import com.example.workouttracker.data.MuscleView
import com.example.workouttracker.ui.theme.Ink
import com.example.workouttracker.ui.theme.PaperLight
import com.example.workouttracker.ui.theme.Salmon
import com.example.workouttracker.ui.theme.WarmGrey
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private data class ParsedRegion(
    val region: MuscleRegion,
    val path: Path,
    val hitTester: PathHitTester
)

data class MuscleSvgLoadResult(
    val document: MuscleSvgDocument? = null,
    val errorMessage: String? = null
)

@Composable
fun rememberMuscleSvgDocument(view: MuscleView): MuscleSvgLoadResult {
    val context = LocalContext.current
    var result by remember(context, view) { mutableStateOf(MuscleSvgLoadResult()) }

    LaunchedEffect(context, view) {
        val selectedView = view
        result = withContext(Dispatchers.IO) {
            try {
                context.assets.open("muscles/${selectedView.assetName}").use { stream ->
                    val document = MuscleSvgParser.parse(stream, selectedView) { pathData ->
                        PathParser().parsePathString(pathData).toPath()
                    }
                    MuscleSvgLoadResult(document = document)
                }
            } catch (error: Exception) {
                Log.e("MuscleMap", "Failed to load ${selectedView.assetName}", error)
                MuscleSvgLoadResult(errorMessage = error.message ?: error.javaClass.simpleName)
            }
        }
    }
    return result
}

@Composable
fun MuscleMap(
    view: MuscleView,
    document: MuscleSvgDocument?,
    selectedMuscleIds: Set<String>,
    onMuscleSelected: (String) -> Unit,
    loadError: String? = null,
    modifier: Modifier = Modifier
) {
    var zoomToSelection by remember(document, view) { mutableStateOf(false) }
    var zoomLevel by remember(document, view) { mutableStateOf(1f) }
    var panOffset by remember(document, view) { mutableStateOf(Offset.Zero) }
    val latestZoom = rememberUpdatedState(zoomLevel)
    val latestPan = rememberUpdatedState(panOffset)
    val selectedNames = selectedMuscleIds.mapNotNull(MuscleGroups::find)
        .joinToString { it.displayName }
    val parsedRegions = remember(document) {
        document?.regions?.map { region ->
            val path = PathParser().parsePathString(region.pathData).toPath()
            val hitTester = PathHitTester().apply { updatePath(path) }
            ParsedRegion(region, path, hitTester)
        }.orEmpty()
    }

    if (document == null) {
        Box(
            modifier = modifier.fillMaxWidth().background(PaperLight, RoundedCornerShape(4.dp))
                .border(2.dp, Ink, RoundedCornerShape(4.dp)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = loadError?.let { "Could not load ${view.assetName}: $it" }
                    ?: "Loading ${view.assetName}…",
                modifier = Modifier.fillMaxSize().padding(16.dp).semantics {
                    contentDescription = "Anatomy illustration unavailable. Add ${view.assetName} to app assets."
                },
                textAlign = TextAlign.Center
            )
        }
        return
    }

    val selectedBounds = parsedRegions
        .filter { it.region.muscleGroupId in selectedMuscleIds }
        .map { it.path.getBounds() }
        .takeIf { it.isNotEmpty() }
        ?.reduce { left, right ->
            Rect(
                left = minOf(left.left, right.left),
                top = minOf(left.top, right.top),
                right = maxOf(left.right, right.right),
                bottom = maxOf(left.bottom, right.bottom)
            )
        }

    Box(modifier = modifier) {
        Canvas(
            modifier = Modifier.fillMaxSize().clipToBounds()
                .semantics {
                    contentDescription = if (selectedNames.isNotBlank()) {
                        "Selected muscles: $selectedNames"
                    } else {
                        "Interactive ${view.name.lowercase()} muscle map"
                    }
                }
                .pointerInput(document, parsedRegions, selectedMuscleIds, zoomToSelection, zoomLevel, panOffset, onMuscleSelected) {
                    detectTapGestures { touch ->
                        val box = document.viewBox
                        val focus = if (zoomToSelection) selectedBounds else null
                        val focusRect = focus ?: Rect(box.minX, box.minY, box.minX + box.width, box.minY + box.height)
                        val margin = if (focus == null) 1f else 1.45f
                        val scale = minOf(size.width / (focusRect.width * margin), size.height / (focusRect.height * margin)) * zoomLevel
                        if (scale <= 0f) return@detectTapGestures
                        val offsetX = size.width / 2f - focusRect.center.x * scale + panOffset.x
                        val offsetY = size.height / 2f - focusRect.center.y * scale + panOffset.y
                        val svgPoint = Offset((touch.x - offsetX) / scale, (touch.y - offsetY) / scale)
                        parsedRegions.asReversed().firstOrNull { it.hitTester.contains(svgPoint) }
                            ?.let { onMuscleSelected(it.region.muscleGroupId) }
                    }
                }
                .pointerInput(document) {
                    detectTransformGestures { centroid, pan, zoomChange, _ ->
                        val oldZoom = latestZoom.value
                        val newZoom = (oldZoom * zoomChange).coerceIn(1f, 5f)
                        val appliedZoom = newZoom / oldZoom
                        zoomLevel = newZoom
                        panOffset = latestPan.value + pan +
                            (centroid - Offset(size.width / 2f, size.height / 2f)) * (1f - appliedZoom)
                    }
                }
        ) {
            val box = document.viewBox
            val focus = if (zoomToSelection) selectedBounds else null
            val focusRect = focus ?: Rect(box.minX, box.minY, box.minX + box.width, box.minY + box.height)
            val margin = if (focus == null) 1f else 1.45f
            val scale = minOf(size.width / (focusRect.width * margin), size.height / (focusRect.height * margin)) * zoomLevel
            if (scale <= 0f) return@Canvas
            val offsetX = size.width / 2f - focusRect.center.x * scale + panOffset.x
            val offsetY = size.height / 2f - focusRect.center.y * scale + panOffset.y
            withTransform({
                translate(offsetX, offsetY)
                scale(scale, scale, pivot = Offset.Zero)
            }) {
                parsedRegions.forEach { parsed ->
                    val fillColor = if (parsed.region.muscleGroupId in selectedMuscleIds) Salmon else WarmGrey
                    drawPath(parsed.path, fillColor)
                    drawPath(parsed.path, Ink, style = Stroke(width = 1.5f / scale))
                }
            }
        }
        if (selectedBounds != null && zoomToSelection) {
            TextButton(
                onClick = { zoomToSelection = false; zoomLevel = 1f; panOffset = Offset.Zero },
                modifier = Modifier.align(Alignment.TopEnd).padding(4.dp)
            ) { Text("FULL BODY") }
        }
        Row(
            modifier = Modifier.align(Alignment.BottomEnd).padding(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextButton(onClick = { zoomLevel = (zoomLevel / 1.25f).coerceAtLeast(1f) }) { Text("−") }
            TextButton(onClick = { zoomLevel = (zoomLevel * 1.25f).coerceAtMost(5f) }) { Text("+") }
        }
    }
}
