package com.polytron.kotlin_lat2

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorProducer
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import kotlinx.coroutines.delay

@Composable
fun Navigation(){
    val navController = rememberNavController()
    NavHost(navController = navController, startDestination = "home") {
        composable("home") { HomeScreen(navController) }
        composable("details") { DetailsScreen(navController, "profile") }
        composable("profile") { ProfileScreen(navController, "details") }
        composable("bgpadding") { BackgroundAndPaddingScreen() }
        composable("shadowclip") { ShadowAndClipScreen() }
        composable("rotate") { OffsetAndRotateScreen() }
        composable("border") { BorderAndColoringShapeScreen() }
    }
}

@Composable
fun BackgroundAndPaddingScreen() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.primary)
            .padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier.fillMaxWidth()
        ) {
            Box(
                modifier = Modifier
                    .height(100.dp)
                    .background(MaterialTheme.colorScheme.primary)
                    .fillMaxWidth()
            ) {
                Text("primary", style = TextStyle( MaterialTheme.colorScheme.onPrimary ) )
            }
            Box(
                modifier = Modifier
                    .height(100.dp)
                    .background(MaterialTheme.colorScheme.onPrimary)
                    .fillMaxWidth()
            ) {
                Text("onPrimary", style = TextStyle( MaterialTheme.colorScheme.primary ) )
            }
            Box(
                modifier = Modifier
                    .height(100.dp)
                    .background(MaterialTheme.colorScheme.secondary)
                    .fillMaxWidth()
            ){
                Text("secondary", style = TextStyle( MaterialTheme.colorScheme.onSecondary))
            }
            Box(
                modifier = Modifier
                    .height(100.dp)
                    .background(MaterialTheme.colorScheme.onSecondary)
                    .fillMaxWidth()
            ){
                Text("onSecondary", style = TextStyle( MaterialTheme.colorScheme.secondary))
            }
            Box(
                modifier = Modifier
                    .height(100.dp)
                    .background(MaterialTheme.colorScheme.tertiary)
                    .fillMaxWidth()
            ){
                Text("tertiary", style = TextStyle( MaterialTheme.colorScheme.onTertiary))
            }
            Box(
                modifier = Modifier
                    .height(100.dp)
                    .background(MaterialTheme.colorScheme.onTertiary)
                    .fillMaxWidth()
            ){
                Text("onTertiary", style = TextStyle( MaterialTheme.colorScheme.tertiary))
            }
            Box(
                modifier = Modifier
                    .height(100.dp)
                    .background(MaterialTheme.colorScheme.onError)
                    .fillMaxWidth()
            ){
                Text("onError", style = TextStyle( MaterialTheme.colorScheme.onErrorContainer))
            }
            Box(
                modifier = Modifier
                    .height(100.dp)
                    .background(MaterialTheme.colorScheme.onPrimaryContainer)
                    .fillMaxWidth()
            ){
                Text("onPrimaryContainer", style = TextStyle( MaterialTheme.colorScheme.primaryContainer))
            }
            Box(
                modifier = Modifier
                    .height(100.dp)
                    .background(MaterialTheme.colorScheme.onSecondaryContainer)
                    .fillMaxWidth()
            ){
                Text("onSecondaryContainer", style = TextStyle( MaterialTheme.colorScheme.secondaryContainer))
            }
            Box(
                modifier = Modifier
                    .height(100.dp)
                    .background(MaterialTheme.colorScheme.onSurface)
                    .fillMaxWidth()
            ){
                Text("onSurface", style = TextStyle( MaterialTheme.colorScheme.surface))
            }
        }
    }
}

@Composable
fun ShadowAndClipScreen() {
    var shape by remember { mutableStateOf<Shape>(CircleShape) }

    Box(
        modifier = Modifier
            .fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(100.dp)
                .shadow(4.dp)
                .clip(shape)
                .background( MaterialTheme.colorScheme.primaryContainer )
                .clickable {
                    shape = if (shape == CircleShape) RoundedCornerShape(2.dp) else CircleShape
                }
        )
    }
}


@OptIn(ExperimentalFoundationApi::class)
@Composable
fun OffsetAndRotateScreen() {
    var rotation by remember { mutableFloatStateOf(0f) }
    var isLongPressed by remember { mutableStateOf( false ) }

    LaunchedEffect(isLongPressed) {
        while (isLongPressed) {
            rotation += 2f
            delay(5)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(100.dp)
                .offset(x = 20.dp, y = 20.dp)
                .rotate( rotation )
                .shadow( 16.dp, shape = RoundedCornerShape(8.dp) )
                .background( MaterialTheme.colorScheme.secondaryContainer )
                .combinedClickable(
                    onClick = {
                        rotation += 20f
                    },
                    onLongClick = {
                        isLongPressed = true
                    },
                    onDoubleClick = {
                        isLongPressed = false
                    }

                )
        )
    }

}


@OptIn(ExperimentalFoundationApi::class)
@Composable
fun BorderAndColoringShapeScreen() {
    var color by remember { mutableStateOf(Color.Black) }
    var isLongPressed by remember { mutableStateOf( false ) }

    SideEffect {
        if (isLongPressed) {
            color = Color(
                red = (0..255).random() / 255f,
                green = (0..255).random() / 255f,
                blue = (0..255).random() / 255f,
            )
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(100.dp)
                .border(
                    2.dp,
                    MaterialTheme.colorScheme.onBackground,
                    shape = RoundedCornerShape(0.dp)
                )
                .background( color )
                .combinedClickable(
                    onClick = {
                        color = if (color == Color.Red) {
                            Color.Green
                        } else {
                            Color.Red
                        }
                    },
                    onLongClick = {
                        isLongPressed = true
                        println("long")
                    },
                    onDoubleClick = {
                        isLongPressed = false
                    }

                )
        )
    }
}