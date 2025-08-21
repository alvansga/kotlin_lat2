package com.polytron.kotlin_lat2

import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarColors
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.compose.rememberNavController
import com.polytron.kotlin_lat2.ui.theme.Kotlin_lat2Theme
import kotlin.math.PI

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            // A surface container using the 'background' color from the theme
//            MainApp()
            GyrocscopeScreen()
        }

    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainApp() {
    var isDark by remember{ mutableStateOf(false) }
    var isDynamic by remember{ mutableStateOf(false) }
    println("isDark: $isDark")
    println("isDynamic: $isDynamic")

    Kotlin_lat2Theme(
        darkTheme = isDark,
        dynamicColor = isDynamic
    ) {
        Scaffold(
            modifier = Modifier.background( MaterialTheme.colorScheme.inversePrimary),
            topBar = {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.primary
                    ),
                    title = {
                        Row (
                            modifier = Modifier
                                .fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            Box (
                                modifier = Modifier
                                    .clip(RoundedCornerShape(20.dp))
                                    .background(MaterialTheme.colorScheme.tertiary)
                                    .padding(start = 4.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text("Dark Mode",
                                        color = MaterialTheme.colorScheme.onTertiary,
                                        style = MaterialTheme.typography.titleMedium)
                                    Switch(
                                        checked = isDark,
                                        onCheckedChange = { isDark = !isDark },
                                        modifier = Modifier.padding(4.dp)
                                    )
                                }
                            }
                            Box (
                                modifier = Modifier
                                    .clip(RoundedCornerShape(20.dp))
                                    .background(MaterialTheme.colorScheme.tertiary)
                                    .padding(start = 4.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text("Dynamic Mode",
                                        color = MaterialTheme.colorScheme.onTertiary,
                                        style = MaterialTheme.typography.titleMedium)
                                    Switch(
                                        checked = isDynamic,
                                        onCheckedChange = { isDynamic = !isDynamic },
                                        modifier = Modifier.padding(4.dp)
                                    )
                                }
                            }
                        }
                    }
                )
            }
        ) { paddingValues ->
            Box(
                modifier = Modifier.padding(paddingValues)
            ) {
                Navigation()
            }
        }
    }
}

@Composable
fun Rect360x240WithCircle(
    x: Float? = null, // input in 0..360
    y: Float? = null, // input in 0..240
    modifier: Modifier = Modifier
) {
    val density = LocalDensity.current
    val widthPx = 640f
    val heightPx = 360f
    val radius = 8f

    // convert px to dp for Canvas size
    val widthDp = with(density) { widthPx.toDp() }
    val heightDp = with(density) { heightPx.toDp() }

    Canvas(
        modifier = modifier
            .size(widthDp, heightDp)
            .background(Color.White)
    ) {
        // Draw rectangle outline
        drawRect(
            color = Color.Black,
            size = size,
            style = Stroke(width = 1f)
        )

        // Compute circle position (clamped to stay inside rectangle)
        val circleX = x?.coerceIn(radius, widthPx - radius) ?: widthPx / 2f
        val circleY = y?.coerceIn(radius, heightPx - radius) ?: heightPx / 2f

        drawCircle(
            color = Color.Red,
            radius = radius,
            center = Offset(circleX, circleY)
        )
    }
}

@Composable
fun SliderMinimalExample(
    sliderPosition: Float,
    onValueChange: (Float) -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Slider(
            value = sliderPosition,
            onValueChange = { newValue ->
                onValueChange(newValue)
                Log.d("zra", "sliderPosition: %.2f".format(newValue))
            },
//            valueRange = 0f..3f
        )
        Text(text = "K:${sliderPosition.toString()}")
    }
}

@Composable
fun GyrocscopeScreen() {
    val context = LocalContext.current
    val sensorManager = remember {
        context.getSystemService(SensorManager::class.java)
    }
    val gyroscope = remember {
        sensorManager?.getDefaultSensor(Sensor.TYPE_GYROSCOPE)
    }

    var x by remember { mutableStateOf(0f) }
    var y by remember { mutableStateOf(0f) }
    var z by remember { mutableStateOf(0f) }

    var x_speed by remember { mutableStateOf(0) }
    var y_speed by remember { mutableStateOf(0) }

    var x_pos by remember { mutableStateOf(0) }
    var y_pos by remember { mutableStateOf(0) }
    var k by remember { mutableStateOf(0.3f) }

    val rad2Deg = ( 180f / PI.toFloat() )

    DisposableEffect(sensorManager, gyroscope) {
        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent?) {
                if (event != null) {
                    if ( event.sensor.type == Sensor.TYPE_GYROSCOPE) {
                        x = event.values[0] * rad2Deg
                        y = event.values[1] * rad2Deg
                        z = event.values[2] * rad2Deg
                        x_speed += - (z * k).toInt()
                        y_speed += - (x * k).toInt()
                        x_pos += x_speed
                        if (x_pos < 0) x_pos = 0
                        else if (x_pos > 640) x_pos = 640
                        y_pos += y_speed
                        if (y_pos < 0) y_pos = 0
                        else if (y_pos > 360) y_pos = 360
                    }
                }
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
        }

        gyroscope?.also {
            sensorManager?.registerListener( listener, it, SensorManager.SENSOR_DELAY_NORMAL )
        }

        onDispose {
            sensorManager?.unregisterListener( listener )
        }
    }

    Box (
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column (
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("Gyro Value")
            Spacer(Modifier.height(16.dp))
            Text("X:%.2f".format(x))
            Text("Y:%.2f".format(y))
            Text("Z:%.2f".format(z))
            Button(onClick = {
                x_speed = 0
                y_speed = 0
            }) {
                Text("Calibrate")
            }
            Button(onClick = {
                x_pos = 0
                y_pos = 0
            }) {
                Text("Reset")
            }
            SliderMinimalExample(
                sliderPosition = k,
                onValueChange = {k = it} // atau newValue -> k = newValue
            )
            Text("speed x:%d".format(x_speed))
            Text("speed y:%d".format(y_speed))
            Text("cursor x:%d".format(x_pos))
            Text("cursor y:%d".format(y_pos))
            Rect360x240WithCircle(x_pos.toFloat(), y_pos.toFloat())
        }
    }
}

@Preview
@Composable
fun Preview() {
    MainApp()
}



