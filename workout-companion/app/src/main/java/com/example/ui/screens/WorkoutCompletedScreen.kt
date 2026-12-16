package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.theme.MonoMediumStyle
import com.example.ui.theme.RepCraftTheme

@Composable
fun WorkoutCompletedScreen(
    streakDays: Int,
    completedSets: Int,
    totalSets: Int,
    workoutTitle: String,
    onBackToHome: () -> Unit,
    modifier: Modifier = Modifier
) {
    val extColors = RepCraftTheme.colors
    val discScale = remember { Animatable(0.86f) }
    val checkProgress = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        discScale.animateTo(
            targetValue = 1.04f,
            animationSpec = tween(durationMillis = 220, easing = CubicBezierEasing(0.32f, 0.72f, 0f, 1f))
        )
        discScale.animateTo(
            targetValue = 1.0f,
            animationSpec = tween(durationMillis = 120)
        )
        checkProgress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 320, easing = CubicBezierEasing(0.2f, 0.8f, 0.2f, 1f))
        )
    }

    BackHandler {
        onBackToHome()
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(extColors.success)
            .windowInsetsPadding(WindowInsets.statusBars)
            .navigationBarsPadding()
            .padding(horizontal = 24.dp, vertical = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = Modifier
                .widthIn(max = 600.dp)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Day $streakDays · Complete",
                style = MaterialTheme.typography.labelMedium,
                color = extColors.onSuccess
            )
            Text(
                text = "$completedSets / $totalSets SETS",
                style = MonoMediumStyle,
                color = extColors.onSuccess
            )
        }

        Column(
            modifier = Modifier
                .widthIn(max = 300.dp)
                .fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            Box(
                modifier = Modifier
                    .scale(discScale.value)
                    .size(112.dp)
                    .clip(CircleShape)
                    .background(Color.White),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.size(56.dp)) {
                    val fullPath = Path().apply {
                        moveTo(size.width * 0.22f, size.height * 0.52f)
                        lineTo(size.width * 0.42f, size.height * 0.72f)
                        lineTo(size.width * 0.78f, size.height * 0.32f)
                    }
                    val pathMeasure = PathMeasure()
                    pathMeasure.setPath(fullPath, false)
                    val animatedPath = Path()
                    pathMeasure.getSegment(
                        0f,
                        pathMeasure.length * checkProgress.value,
                        animatedPath,
                        true
                    )
                    drawPath(
                        path = animatedPath,
                        color = extColors.onSuccess,
                        style = Stroke(
                            width = 5.5.dp.toPx(),
                            cap = StrokeCap.Round,
                            join = StrokeJoin.Round
                        )
                    )
                }
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = stringResource(R.string.workout_completed),
                    style = MaterialTheme.typography.displayMedium,
                    color = extColors.onSuccess,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "$workoutTitle logged. Your $streakDays-day streak is locked.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = extColors.onSuccess,
                    textAlign = TextAlign.Center
                )
            }
        }

        Button(
            onClick = onBackToHome,
            modifier = Modifier
                .widthIn(max = 600.dp)
                .fillMaxWidth()
                .heightIn(min = 50.dp)
                .testTag("workout_completed_home_button"),
            shape = MaterialTheme.shapes.medium,
            colors = ButtonDefaults.buttonColors(
                containerColor = Color.White,
                contentColor = Color.Black
            )
        ) {
            Text(
                text = stringResource(R.string.back_to_home),
                style = MaterialTheme.typography.labelLarge
            )
        }
    }
}
