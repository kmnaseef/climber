package com.kmnaseef.climber.ui.screen

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.pm.ActivityInfo
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

@Composable
fun ControlScreen(
    modifier: Modifier,
    verticalValue: Float,
    horizontalValue: Float,
    setVerticalValue: (Float) -> Unit,
    setHorizontalValue: (Float) -> Unit
) {

    LockScreenOrientation(ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE)

    Row(
        modifier = modifier
            .fillMaxSize()
            .padding(start = 200.dp, end = 48.dp, top = 48.dp, bottom = 48.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Vertical Slider (Left Side)
        Box(
            modifier = Modifier
                .fillMaxHeight()
                .width(64.dp),
            contentAlignment = Alignment.Center
        ) {
            Slider(
                value = verticalValue,
                onValueChange = { setVerticalValue (it) },
                //onValueChangeFinished = { setVerticalValue (0f) },
                valueRange = -100f..100f,
                modifier = Modifier
                    .fillMaxHeight()
                    .vertical()
            )
        }

        // Display Values in the center (Optional)
        Box(contentAlignment = Alignment.Center) {
            Text(text = "V: ${verticalValue.toInt()}\nH: ${horizontalValue.toInt()}")
        }

        // Horizontal Slider (Right Side)
        Slider(
            value = horizontalValue,
            onValueChange = { setHorizontalValue (it) },
            //onValueChangeFinished = { setHorizontalValue (0f) },
            valueRange = -100f..100f,
            modifier = Modifier.width(280.dp)
        )
    }
}

fun Modifier.vertical() = layout { measurable, constraints ->
    val placeable = measurable.measure(constraints.copy(
        minWidth = constraints.minHeight,
        maxWidth = constraints.maxHeight,
        minHeight = constraints.minWidth,
        maxHeight = constraints.maxWidth
    ))
    layout(placeable.height, placeable.width) {
        placeable.placeWithLayer(
            x = -(placeable.width - placeable.height) / 2,
            y = (placeable.width - placeable.height) / 2,
            layerBlock = { rotationZ = -90f }
        )
    }
}

@Composable
fun LockScreenOrientation(orientation: Int) {
    val context = LocalContext.current
    DisposableEffect(orientation) {
        val activity = context.findActivity() ?: return@DisposableEffect onDispose {}
        val originalOrientation = activity.requestedOrientation
        activity.requestedOrientation = orientation
        onDispose {
            // Restore original orientation when leaving the screen
            activity.requestedOrientation = originalOrientation
        }
    }
}

private fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}