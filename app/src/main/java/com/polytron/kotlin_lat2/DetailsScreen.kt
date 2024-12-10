package com.polytron.kotlin_lat2

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.material.Button
import androidx.compose.material.Text
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController

@Composable
fun DetailsScreen(
    navController: NavController,
    goToDestination: String
) {
    Scaffold { innerPadding ->
        Column( modifier = Modifier.padding(innerPadding)) {
            Text(
                "Details Screen",
                style = MaterialTheme.typography.bodyLarge,
                fontSize = 36.sp,
                modifier = Modifier.padding( bottom = 16.dp )
            )
            Button(
                onClick = {navController.popBackStack()},
                modifier = Modifier.padding(bottom = 8.dp)
            ) {
                Text("Pop Back Stack")
            }
            Spacer(modifier = Modifier.padding(8.dp))
            Button(
                onClick = {navController.navigate( goToDestination )},
                modifier = Modifier.padding(bottom = 8.dp)
            ) {
                Text("Go to $goToDestination")
            }
        }

    }
}