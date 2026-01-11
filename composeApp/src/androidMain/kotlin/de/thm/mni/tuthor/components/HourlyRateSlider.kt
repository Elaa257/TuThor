package de.thm.mni.tuthor.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HourlyRateSlider(
    initialRate: Float = 5f,
    valueRange: ClosedFloatingPointRange<Float> = 1f..50f,
    steps: Int = 48, //maxRate - minRate - 1
    onRateChanged: (Float) -> Unit
) {
    var sliderPosition by remember { mutableFloatStateOf(initialRate) }

    Column(modifier = Modifier
        .fillMaxWidth()
        .padding(vertical = 25.dp)
    ) {
        TuThorText(
            text = "Stundensatz: ${sliderPosition.toInt()} €",
            style = MaterialTheme.typography.bodyMedium
        )

        Spacer(modifier = Modifier.height(10.dp))

        Slider(
            value = sliderPosition,
            onValueChange = {
                val rounded = it.roundToInt().toFloat()
                sliderPosition = rounded
                onRateChanged(rounded)
            },
            valueRange = valueRange,
            steps = steps,
            thumb = {
                Box(
                    modifier = Modifier
                        .clip(
                            CircleShape
                        )
                        .size(
                            20.dp
                        )
                        .background(color = MaterialTheme.colorScheme.onPrimary),
                )
            },
            track = {
                Box(
                    modifier = Modifier
                        .clip(shape = MaterialTheme.shapes.extraLarge)
                        .height(
                            5.dp
                        )
                        .fillMaxWidth()
                        .background(color = MaterialTheme.colorScheme.onPrimary)
                )

            }
        )
    }
}
