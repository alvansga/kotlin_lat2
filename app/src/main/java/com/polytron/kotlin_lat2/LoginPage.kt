package com.polytron.kotlin_lat2

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ElevatedButton
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController

@Composable
fun LoginPage(onNavigate: () -> Unit) {
    var textName by remember { mutableStateOf("") }
    var textPass by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .background(Color(0xffbb7525))
            .fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Image(
            painter = painterResource(id = R.drawable.baseline_contact_phone_24 ),
            contentDescription = "Contact Profile Picture",
            modifier = Modifier
                .padding(all = 5.dp)
                .size(250.dp)
                .clip(CircleShape)
        )
        Row(
            verticalAlignment = Alignment.CenterVertically
        ){
            Box(modifier = Modifier.width(120.dp)) {
                Text(text="Username: ", fontSize = 24.sp,)
            }
            TextField(
                value = textName,
                onValueChange = {textName = it},
                modifier = Modifier
                    .padding(5.dp)
            )
        }

        Row(
            verticalAlignment = Alignment.CenterVertically
        ){
            Box(modifier = Modifier.width(120.dp)) {
                Text(text="Password: ", fontSize = 24.sp,)
            }
            TextField(
                value = textPass,
                onValueChange = {textPass = it},
                modifier = Modifier
                    .padding(5.dp)
            )
        }
        ElevatedButton(
            onClick = {},
            modifier = Modifier
                .padding(5.dp)
        ){
            Text("Login", fontSize = 24.sp)
        }
        Text(
            text = "Create new account?",
            modifier = Modifier
                .padding(10.dp)
        )
        ElevatedButton(onClick = {onNavigate()} ) {
            Text("Register", fontSize = 24.sp)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegisterPage(onNavigate:() -> Unit) {
    var textName by remember { mutableStateOf("") }
    var textNoTelp by remember { mutableStateOf("") }
    var textAlamat by remember { mutableStateOf("") }
    var textEmail by remember { mutableStateOf("") }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Register New Account") }, ) },
        content = {
            innerPadding -> Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .background(Color(0xffbb7525))
                    .padding(innerPadding)
                    .fillMaxSize()
            ){

                Row(
                    verticalAlignment = Alignment.CenterVertically
                ){
                    Box(modifier = Modifier.width(120.dp)) {
                        Text(text="Nama: ", fontSize = 24.sp,)
                    }
                    TextField(
                        value = textName,
                        onValueChange = {textName = it},
                        modifier = Modifier
                            .padding(5.dp)
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ){
                    Box(modifier = Modifier.width(120.dp)) {
                        Text(text="No Telp: ", fontSize = 24.sp,)
                    }
                    TextField(
                        value = textNoTelp,
                        onValueChange = {textNoTelp = it},
                        modifier = Modifier
                            .padding(5.dp)
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ){
                    Box(modifier = Modifier.width(120.dp)) {
                        Text(text="Alamat: ", fontSize = 24.sp,)
                    }
                    TextField(
                        value = textAlamat,
                        onValueChange = {textAlamat = it},
                        modifier = Modifier
                            .padding(5.dp)
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ){
                    Box(modifier = Modifier.width(120.dp)) {
                        Text(text="Email: ", fontSize = 24.sp,)
                    }
                    TextField(
                        value = textEmail,
                        onValueChange = {textEmail = it},
                        modifier = Modifier
                            .padding(5.dp)
                    )
                }
                Row(horizontalArrangement = Arrangement.Center) {
                    ElevatedButton(onClick = {}, modifier = Modifier.padding(10.dp) ) {
                        Text("Register", fontSize = 24.sp)
                    }
                    ElevatedButton(onClick = {onNavigate()}, modifier = Modifier.padding(10.dp) ) {
                        Text("Cancel", fontSize = 24.sp)
                    }
                }

            }
        }

    )

}

@Composable
fun AppNavigation() {
    val navController =  rememberNavController()

    NavHost(navController = navController, startDestination = "loginPage") {
        composable("loginPage") {
            LoginPage(onNavigate = {navController.navigate("registerPage")})
        }
        composable("registerPage") {
            RegisterPage(onNavigate = {navController.navigate("loginPage")})
        }
    }

}

@Preview
@Composable
fun LoginPagePreview() {
    AppNavigation()
//    RegisterPage()
}