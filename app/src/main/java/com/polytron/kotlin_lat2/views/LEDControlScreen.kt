package com.polytron.kotlin_lat2.views

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import kotlinx.coroutines.delay

@Composable
fun LEDControlScreen(navController: NavController) {
    var mode1 by remember { mutableStateOf(false) }
    var mode2 by remember { mutableStateOf(false) }
    var colorLED1 by remember { mutableStateOf(Color.LightGray) }
    var colorLED2 by remember { mutableStateOf(Color.LightGray) }
    var colorLED3 by remember { mutableStateOf(Color.LightGray) }

    fun resetLED() {
        colorLED1 = Color.LightGray
        colorLED2 = Color.LightGray
        colorLED3 = Color.LightGray
        mode1 = false
        mode2 = false
    }

    // run this fun inside coroutine scope
    suspend fun runMode1() {
        while (mode1) {
            colorLED1 = Color.Red
            delay(500)
            colorLED1 = Color.LightGray
            colorLED2 = Color.Yellow
            delay(500)
            colorLED2 = Color.LightGray
            colorLED3 = Color.Green
            delay(500)
            colorLED3 = Color.LightGray
        }
    }

    LaunchedEffect( mode1 ) {
        runMode1()
    }

    suspend fun runMode2() {
        while (mode2) {
            colorLED1 = Color(
                red = (0..255).random() / 255f,
                green = (0..255).random() / 255f,
                blue = (0..255).random() / 255f
            )
            colorLED2 = Color(
                red = (0..255).random() / 255f,
                green = (0..255).random() / 255f,
                blue = (0..255).random() / 255f
            )
            colorLED3 = Color(
                red = (0..255).random() / 255f,
                green = (0..255).random() / 255f,
                blue = (0..255).random() / 255f
            )
            delay(1000)
        }
    }

    LaunchedEffect( mode2 ) {
        runMode2()
    }
    
    Box (
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy( 8.dp )
            ) {
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .size(80.dp)
                        .background( colorLED1 )

                )
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .size(80.dp)
                        .background( colorLED2 )
                )
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .size(80.dp)
                        .background( colorLED3 )
                )
            }
            
            Row {
                Button(
                    modifier = Modifier
                        .padding( 4.dp ),
                    onClick = {
                        println("do pattern 1")
                        if (mode2) mode2 = false
                        mode1 = true
                    },
                ) {
                    Text("Pola 1",
                        modifier = Modifier.padding( 4.dp ),
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                }
                Button(
                    onClick = {
                        println("do pattern 2")
                        if (mode1) mode1 = false
                        mode2 = true
                    },
                    modifier = Modifier
                        .padding( 4.dp )
                ) {
                    Text("Pola 2",
                        modifier = Modifier.padding( 4.dp ),
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                }
                Button(
                    onClick = {
                        println("do reset")
                        resetLED()
                    }, 
                    modifier = Modifier.padding( 4.dp )
                ) {
                    Text("Reset",
                        modifier = Modifier.padding( 4.dp ),
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                }
            }
        }
    }
}

@Preview
@Composable
fun PreviewLedScreen() {
    LEDControlScreen(rememberNavController())
}