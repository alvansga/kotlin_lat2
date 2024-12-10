package com.polytron.kotlin_lat2

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.material.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController

@Composable
fun HomeScreen(
    navController: NavController,
) {
    Scaffold { innerPadding ->
        Column( modifier = Modifier.padding(innerPadding)) {
            Text(
                "Home Screen",
                style = MaterialTheme.typography.bodyLarge,
                fontSize = 36.sp,
                modifier = Modifier.padding( bottom = 16.dp )
            )
            Button(
                onClick = {navController.navigate( "details" )},
                modifier = Modifier.padding(bottom = 8.dp)
            ) {
                Text("Go to Details Screen")
            }
            Spacer(modifier = Modifier.padding(8.dp))
            Button(
                onClick = {navController.navigate( "profile" )},
                modifier = Modifier.padding(bottom = 8.dp)
            ) {
                Text("Go to Profile Screen")
            }
            Spacer(modifier = Modifier.padding(8.dp))
            Button(
                onClick = {navController.navigate( "bgpadding" )},
                modifier = Modifier.padding(bottom = 8.dp)
            ) {
                Text("Go to Background and Padding Screen")
            }
            Spacer(modifier = Modifier.padding(8.dp))
            Button(
                onClick = {navController.navigate( "shadowclip" )},
                modifier = Modifier.padding(bottom = 8.dp)
            ) {
                Text("Go to Shadow and Clip Screen")
            }
            Spacer(modifier = Modifier.padding(8.dp))
            Button(
                onClick = {navController.navigate( "rotate" )},
                modifier = Modifier.padding(bottom = 8.dp)
            ) {
                Text("Go to Offset and Rotate Screen")
            }
            Spacer(modifier = Modifier.padding(8.dp))
            Button(
                onClick = {navController.navigate( "border" )},
                modifier = Modifier.padding(bottom = 8.dp)
            ) {
                Text("Go to Border and Coloring Shape Screen")
            }
        }

    }
}