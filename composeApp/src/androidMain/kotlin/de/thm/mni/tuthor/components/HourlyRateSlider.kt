package de.thm.mni.tuthor.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HourlyRateSlider(
    initialRate: Float = 10f,
    valueRange: ClosedFloatingPointRange<Float> = 1f..50f,
    steps: Int = 48, //maxRate - minRate - 1
    onRateChanged: (Float) -> Unit
) {
    var sliderPosition by remember { mutableStateOf(initialRate) }

    Column(modifier = Modifier
        .fillMaxWidth()
        .padding(vertical = 16.dp)
    ) {
        TuThorText(
            text = "Stundensatz: ${sliderPosition.toInt()} €")

        Slider(
            value = sliderPosition,
            onValueChange = {
                sliderPosition = it
                onRateChanged(it)
            },
            valueRange = valueRange,
            steps = steps,
            thumb = {
                Box(
                    modifier = Modifier
                        .clip(
                            shape = RoundedCornerShape(
                                32.dp
                            )
                        )
                        .size(
                            28.dp
                        )
                        .background(color = MaterialTheme.colorScheme.primary),
                )
            }, track = {

                Box(
                    modifier = Modifier
                        .clip(shape = MaterialTheme.shapes.extraLarge)
                        .height(
                            20.dp
                        )
                        .fillMaxWidth()
                        .background(color = MaterialTheme.colorScheme.primaryContainer)
                )

            }
        )
    }
}
