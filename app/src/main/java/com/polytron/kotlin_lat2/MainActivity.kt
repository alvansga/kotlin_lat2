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
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.runtime.rememberCoroutineScope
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
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.io.PrintWriter
import java.net.ServerSocket
import java.net.Socket
import kotlin.math.PI

class MainActivity : ComponentActivity() {
    private val TAG = "TCPServerApp"
    private val SERVER_IP = "192.168.1.107"
    private val SERVER_PORT = 5000
    // private var serverSocket: ServerSocket? = null
    private var clientSocket: Socket? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            // A surface container using the 'background' color from the theme
//            TCPClientScreen("192.168.1.107", 5000)
             GyrocscopeScreen()
//            TCPServerScreen()
        }

    }

    @Composable
    fun TCPClientScreen(
        serverIp: String,
        serverPort: Int
    ) {
        val TAG = "TCPClientCompose"
        val context = LocalContext.current
        var x by remember { mutableStateOf("0") }
        var y by remember { mutableStateOf("0") }
        var status by remember { mutableStateOf("Disconnected") }

        // TCP socket and writer references
        val socketRef = remember { mutableStateOf<Socket?>(null) }
        val writerRef = remember { mutableStateOf<PrintWriter?>(null) }

        val scope = rememberCoroutineScope()

        fun ensureConnected() {
            if (socketRef.value == null || socketRef.value!!.isClosed) {
                try {
                    val socket = Socket(serverIp, serverPort)
                    val writer = PrintWriter(socket.getOutputStream(), true)
                    socketRef.value = socket
                    writerRef.value = writer
                    status = "Connected to $serverIp:$serverPort"
                    Log.d(TAG, "TCP connected")
                } catch (e: Exception) {
                    status = "Connection failed: ${e.message}"
                    socketRef.value = null
                    writerRef.value = null
                    Log.e(TAG, "Connection failed", e)
                }
            }
        }

        Column(
            modifier = Modifier.fillMaxSize().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text("TCP Client", style = MaterialTheme.typography.titleMedium)
            Text("Status: $status")

            OutlinedTextField(
                value = x,
                onValueChange = { x = it },
                label = { Text("X Coordinate") }
            )
            OutlinedTextField(
                value = y,
                onValueChange = { y = it },
                label = { Text("Y Coordinate") }
            )

            Button(onClick = {
                val xi = x.toIntOrNull() ?: 0
                val yi = y.toIntOrNull() ?: 0
                scope.launch(Dispatchers.IO) {
                    ensureConnected()
                    writerRef.value?.println("$xi,$yi")
                    Log.d(TAG, "Sent: $xi,$yi")
                }
            }) {
                Text("Send")
            }

            Spacer(modifier = Modifier.height(16.dp))
            Button(onClick = {
                scope.launch(Dispatchers.IO) {
                    writerRef.value?.close()
                    socketRef.value?.close()
                    writerRef.value = null
                    socketRef.value = null
                    status = "Disconnected"
                }
            }) {
                Text("Disconnect")
            }
        }
    }


    @Composable
    fun TCPServerScreen() {
        var x by remember { mutableStateOf("0") }
        var y by remember { mutableStateOf("0") }
        val scope = rememberCoroutineScope()

        Column(
            modifier = Modifier.fillMaxSize().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text("TCP Server (send coordinates to TV)")

            OutlinedTextField(
                value = x,
                onValueChange = { x = it },
                label = { Text("X coordinate") }
            )
            OutlinedTextField(
                value = y,
                onValueChange = { y = it },
                label = { Text("Y coordinate") }
            )

            Button(onClick = {
                val xi = x.toIntOrNull() ?: 0
                val yi = y.toIntOrNull() ?: 0
                scope.launch(Dispatchers.IO) {
                    sendCoordinates(xi, yi)
                }
            }) {
                Text("Send Coordinates")
            }
        }
    }

    // ---------------- TCP Client ----------------
    private suspend fun sendCoordinates(x: Int, y: Int) {
        //tcp server
        // try {
        //     if (serverSocket == null) {
        //         serverSocket = ServerSocket(12000)
        //         Log.d(TAG, "Server started on port 12000")
        //     }

        //     if (clientSocket == null || clientSocket!!.isClosed) {
        //         Log.d(TAG, "Waiting for client to connect...")
        //         clientSocket = serverSocket!!.accept()
        //         Log.d(TAG, "Client connected: ${clientSocket!!.inetAddress.hostAddress}")
        //     }

        //     val writer = PrintWriter(clientSocket!!.getOutputStream(), true)
        //     val message = "$x,$y"
        //     writer.println(message)
        //     Log.d(TAG, "Sent: $message")

        // } catch (e: Exception) {
        //     Log.e(TAG, "TCP server error: ${e.message}")
        //     clientSocket?.close()
        //     clientSocket = null
        // }

        //tcp client
        try {
            if (clientSocket == null || clientSocket!!.isClosed) {
                Log.d(TAG, "Connecting to server...")
                clientSocket = Socket(SERVER_IP, SERVER_PORT)
            } else {
                Log.d(TAG, "Reusing existing socket")
            }
            val writer = PrintWriter(clientSocket!!.getOutputStream(), true)
            val message = "$x,$y"
            writer.println(message)
            Log.d(TAG, "Sent: $message")
        } catch (e: Exception) {
            Log.e(TAG, "Send failed: ${e.message}")
            clientSocket?.close() // close after sending
            clientSocket = null // close after sending
        }
    }

    private suspend fun sendString( strData: String ) {
        try {
            if (clientSocket == null || clientSocket!!.isClosed) {
                Log.d(TAG, "Connecting to server...")
                clientSocket = Socket(SERVER_IP, SERVER_PORT)
            } else {
                Log.d(TAG, "Reusing existing socket")
            }
            val writer = PrintWriter(clientSocket!!.getOutputStream(), true)
            val message = strData
            writer.println(message)
            Log.d(TAG, "Sent: $message")
        } catch (e: Exception) {
            Log.e(TAG, "Send failed: ${e.message}")
            clientSocket?.close() // close after sending
            clientSocket = null // close after sending
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        clientSocket?.close()
//        serverSocket?.close()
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
        val scope = rememberCoroutineScope()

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

        var x_pos by remember { mutableStateOf(640 / 2) }
        var y_pos by remember { mutableStateOf(360 / 2) }
        var k by remember { mutableStateOf(0.3f) }

        val rad2Deg = (180f / PI.toFloat())

        DisposableEffect(sensorManager, gyroscope) {
            val listener = object : SensorEventListener {
                override fun onSensorChanged(event: SensorEvent?) {
                    if (event != null) {
                        if (event.sensor.type == Sensor.TYPE_GYROSCOPE) {
                            x = event.values[0] * rad2Deg
                            y = event.values[1] * rad2Deg
                            z = event.values[2] * rad2Deg
                            x_speed += -(z * k).toInt()
                            y_speed += -(x * k).toInt()
                            x_pos += x_speed
                            if (x_pos < 0) x_pos = 0
                            else if (x_pos > 640) x_pos = 640
                            y_pos += y_speed
                            if (y_pos < 0) y_pos = 0
                            else if (y_pos > 360) y_pos = 360

                           scope.launch(Dispatchers.IO) {
                               Log.d("zra", "x_pos: $x_pos, y_pos: $y_pos, scale to 1920x1080 = ${x_pos * 3}, ${y_pos * 3}")

                               sendCoordinates(x_pos*3, y_pos*3)
                           }
                        }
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

        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Column(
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
                    x_pos = 640 / 2
                    y_pos = 360 / 2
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
                    onValueChange = { k = it } // atau newValue -> k = newValue
                )
                Button(onClick = {
                    scope.launch(Dispatchers.IO) {
                        sendCoordinates(x_pos * 3, y_pos * 3)
                    }
                }) {
                    Text("Send")
                }

                Text("speed x:%d".format(x_speed))
                Text("speed y:%d".format(y_speed))
                Text("cursor x:%d".format(x_pos))
                Text("cursor y:%d".format(y_pos))
                Rect360x240WithCircle(x_pos.toFloat(), y_pos.toFloat())

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceEvenly
                ){
                    Button(onClick = {
                        scope.launch(Dispatchers.IO) {
                            sendString("left")
                        }
                    }) {
                        Text("LEFT")
                    }
                    Button(onClick = {
                        scope.launch(Dispatchers.IO) {
                            sendString("right")
                        }
                    }) {
                        Text("RIGHT")
                    }
                }

            }
        }
    }
}



