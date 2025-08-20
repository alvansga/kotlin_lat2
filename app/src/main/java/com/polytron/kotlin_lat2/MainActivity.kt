package com.polytron.kotlin_lat2

import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarColors
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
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
            GyroscopeScreen()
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
                                    .clip( RoundedCornerShape( 20.dp ) )
                                    .background( MaterialTheme.colorScheme.tertiary )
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
                                    .clip( RoundedCornerShape( 20.dp ) )
                                    .background( MaterialTheme.colorScheme.tertiary )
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
fun GyroscopeScreen() {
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

    // Conversion factor: radians -> degrees
    val radToDeg = (180f / PI.toFloat())

    DisposableEffect(sensorManager, gyroscope) {
        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                if (event.sensor.type == Sensor.TYPE_GYROSCOPE) {
                    x = event.values[0] * radToDeg
                    y = event.values[1] * radToDeg
                    z = event.values[2] * radToDeg
                }
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
        }

        gyroscope?.also {
            sensorManager?.registerListener(listener, it, SensorManager.SENSOR_DELAY_NORMAL)
        }

        onDispose {
            sensorManager?.unregisterListener(listener)
        }
    }

    // UI
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("Gyroscope values (°/s)")  // degrees per second
            Spacer(Modifier.height(16.dp))
            Text("X: %.2f°/s".format(x))
            Text("Y: %.2f°/s".format(y))
            Text("Z: %.2f°/s".format(z))
        }
    }
}

@Preview
@Composable
fun Preview() {
    MainApp()
}



