package com.example.baseforcanvasproject
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

data class DrawingStroke(
    val points: List<Offset>,
    val color: Color,
    val width: Float
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                DoodleApp()
            }
        }
    }
}

@Composable
fun DoodleApp() {
    val strokes = remember { mutableStateListOf<DrawingStroke>() }
    val currentPoints = remember { mutableStateListOf<Offset>() }
    var selectedColor by remember { mutableStateOf(Color.Black) }
    var brushSize by remember { mutableFloatStateOf(8f) }
    var eraserEnabled by remember { mutableStateOf(false) }
    var activeColor by remember { mutableStateOf(Color.Black) }
    var activeWidth by remember { mutableFloatStateOf(8f) }
    val colors = listOf(
        Color.Black,
        Color.White,
        Color.Red,
        Color(0xFFFF8400),
        Color.Yellow,
        Color.Green,
        Color(0xFF00B0FF),
        Color(0xFF6E00B9)
    )
    val brushWidth = with(LocalDensity.current) {
        brushSize.dp.toPx()
    }
    Surface(
        modifier = Modifier.fillMaxSize(),
        color = Color(0xFFF3F4F6)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp)
        ) {
            Text(
                text = "Doodle",
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.titleLarge
            )
            Spacer(modifier = Modifier.height(12.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color.White)
                    .border(
                        1.dp,
                        Color.LightGray,
                        RoundedCornerShape(12.dp)
                    )
            ) {
                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .pointerInput(
                            selectedColor,
                            brushWidth,
                            eraserEnabled
                        ) {
                            detectDragGestures(
                                onDragStart = { offset ->

                                    currentPoints.clear()
                                    currentPoints.add(offset)

                                    activeColor = if (eraserEnabled) {
                                        Color.White
                                    } else {
                                        selectedColor
                                    }

                                    activeWidth = brushWidth
                                },

                                onDrag = { change, _ ->

                                    change.consume()
                                    currentPoints.add(change.position)
                                },

                                onDragEnd = {

                                    if (currentPoints.isNotEmpty()) {
                                        strokes.add(
                                            DrawingStroke(
                                                currentPoints.toList(),
                                                activeColor,
                                                activeWidth
                                            )
                                        )
                                    }
                                    currentPoints.clear()
                                },
                                onDragCancel = {
                                    currentPoints.clear()
                                }
                            )
                        }
                ) {
                    strokes.forEach { stroke ->
                        drawStroke(stroke)
                    }

                    if (currentPoints.isNotEmpty()) {

                        drawStroke(
                            DrawingStroke(
                                currentPoints.toList(),
                                activeColor,
                                activeWidth
                            )
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Brush Size",
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "${brushSize.toInt()} dp",
                    color = Color.Gray
                )
            }
            Slider(
                value = brushSize,
                onValueChange = {
                    brushSize = it
                    eraserEnabled = false
                },
                valueRange = 2f..40f,
                colors = androidx.compose.material3.SliderDefaults.colors(
                    thumbColor = Color.Black,
                    activeTrackColor = Color.Black,
                    inactiveTrackColor = Color.LightGray
                )
            )
            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Colors",
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                colors.forEach { color ->
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(color)
                            .border(
                                width = if (selectedColor == color) 3.dp else 1.dp,
                                color = if (selectedColor == color) {
                                    Color.DarkGray
                                } else {
                                    Color.LightGray
                                },
                                shape = CircleShape
                            )
                            .clickable {
                                selectedColor = color
                                eraserEnabled = false
                            }
                    )
                }
            }
            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(8.dp))
                        .background(
                            if (eraserEnabled) Color.LightGray
                            else Color.White
                        )
                        .border(
                            1.dp,
                            Color.Gray,
                            RoundedCornerShape(8.dp)
                        )
                        .clickable {
                            eraserEnabled = !eraserEnabled
                        }
                        .padding(12.dp),
                    contentAlignment = Alignment.Center
                ) {

                    Text(
                        text = if (eraserEnabled) "Eraser On" else "Eraser"
                    )
                }
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xFFFFE0E0))
                        .border(
                            1.dp,
                            Color.Red,
                            RoundedCornerShape(8.dp)
                        )
                        .clickable {
                            strokes.clear()
                            currentPoints.clear()
                        }
                        .padding(12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Clear Canvas",
                        color = Color.Red,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

fun DrawScope.drawStroke(stroke: DrawingStroke) {

    val points = stroke.points

    if (points.isEmpty()) {
        return
    }
    val path = Path().apply {
        moveTo(points[0].x, points[0].y)
        for (i in 1 until points.size) {
            lineTo(points[i].x, points[i].y)
        }
    }

    drawPath(
        path = path,
        color = stroke.color,
        style = Stroke(
            width = stroke.width,
            cap = StrokeCap.Round,
            join = StrokeJoin.Round
        )
    )

    if (points.size == 1) {

        drawCircle(
            color = stroke.color,
            radius = stroke.width / 2,
            center = points[0]
        )
    }
}

@androidx.compose.ui.tooling.preview.Preview(
    showBackground = true,
    showSystemUi = true
)
@Composable
fun DoodlePreview() {
    MaterialTheme {
        DoodleApp()
    }
}