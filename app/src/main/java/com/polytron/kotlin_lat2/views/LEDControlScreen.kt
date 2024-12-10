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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController

@Composable
fun LEDControlScreen(navController: NavController) {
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
                        .background(Color.LightGray)

                )
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .size(80.dp)
                        .background(Color.LightGray)
                )
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .size(80.dp)
                        .background(Color.LightGray)
                )
            }
            
            Row {
                Button(onClick = { println("do pattern 1") }, modifier = Modifier.padding( 4.dp )) {
                    Text("Pola 1", modifier = Modifier.padding( 4.dp ))
                }
                Button(onClick = { println("do pattern 2") }, modifier = Modifier.padding( 4.dp )) {
                    Text("Pola 2", modifier = Modifier.padding( 4.dp ))
                }
                Button(onClick = { println("do reset") }, modifier = Modifier.padding( 4.dp )) {
                    Text("Reset", modifier = Modifier.padding( 4.dp ))
                }
            }
        }
    }
}