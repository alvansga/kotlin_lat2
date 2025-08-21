package com.polytron.kotlin_lat2

import android.app.Service
import android.content.Intent
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.drawable.ShapeDrawable
import android.graphics.drawable.shapes.OvalShape
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.provider.Settings
import android.util.DisplayMetrics
import android.util.Log
import android.view.Gravity
import android.view.View
import android.view.WindowManager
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
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.compose.rememberNavController
import com.polytron.kotlin_lat2.ui.theme.Kotlin_lat2Theme
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.ServerSocket
import java.net.Socket
import kotlin.math.PI

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Check overlay permission
        if (!Settings.canDrawOverlays(this)) {
            val intent = Intent(
                Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                android.net.Uri.parse("package:$packageName")
            )
            startActivity(intent)
        } else {
            // Start overlay service
            startService(Intent(this, OverlayService::class.java))
        }

        // Optionally finish activity to stay invisible
        finish()
    }
}

class OverlayService : Service() {
    private val TAG = "OverlayService"

    private lateinit var windowManager: WindowManager
    private lateinit var circleView: View
    private lateinit var params: WindowManager.LayoutParams
    private val mainHandler = Handler(Looper.getMainLooper())
    private var clientThread: Thread? = null

    override fun onCreate() {
        super.onCreate()
        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager

        // Create red circle
        circleView = View(this).apply {
            layoutParams = WindowManager.LayoutParams(200, 200)
            background = ShapeDrawable(OvalShape()).apply { paint.color = Color.RED }
        }

        // Initial params (top-left origin)
        params = WindowManager.LayoutParams(
            8, 8,
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O)
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
            else
                WindowManager.LayoutParams.TYPE_PHONE,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                    WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = 0
            y = 0
        }

        windowManager.addView(circleView, params)

        // Start TCP server to receive coordinates
        startTcpClient()
    }


    override fun onBind(intent: Intent?): IBinder? = null

    // ---------------- TCP Server ----------------
    private fun startTcpClient() {
        clientThread = Thread {
            while (!Thread.currentThread().isInterrupted) {
                try {
                    Log.d(TAG, "Connecting to Python server...")
                    val socket = Socket("192.168.1.106", 12000)
                    Log.d(TAG, "Connected to server")

                    val reader = BufferedReader(InputStreamReader(socket.getInputStream()))
                    var line: String?

                    while (reader.readLine().also { line = it } != null) {
                        Log.d(TAG, "Received: $line")
                        val parts = line!!.split(",")
                        if (parts.size == 2) {
                            val x = parts[0].toIntOrNull() ?: 0
                            val y = parts[1].toIntOrNull() ?: 0
                            updateCirclePosition(x, y)
                        }
                    }

                    socket.close()
                    Log.d(TAG, "Server disconnected, retrying in 5s")
                    Thread.sleep(5000)

                } catch (e: Exception) {
                    Log.e(TAG, "Connection failed: ${e.message}, retrying in 5s")
                    Thread.sleep(5000)
                }
            }
        }
        clientThread?.start()
    }

    private fun updateCirclePosition(x: Int, y: Int) {
        mainHandler.post {
            val displayMetrics = DisplayMetrics()
            windowManager.defaultDisplay.getMetrics(displayMetrics)
            val screenWidth = displayMetrics.widthPixels
            val screenHeight = displayMetrics.heightPixels

            val circleWidth = circleView.width.takeIf { it > 0 } ?: 200
            val circleHeight = circleView.height.takeIf { it > 0 } ?: 200

            params.x = x.coerceIn(0, screenWidth - circleWidth)
            params.y = y.coerceIn(0, screenHeight - circleHeight)
            params.gravity = Gravity.TOP or Gravity.START

            windowManager.updateViewLayout(circleView, params)
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        clientThread?.interrupt()
        windowManager.removeView(circleView)
    }

}



