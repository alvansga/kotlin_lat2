package com.polytron.kotlin_lat2

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.BottomAppBar
import androidx.compose.material3.Card
import androidx.compose.material3.ElevatedButton
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            AppNavigation()
//            LoginPage()
//            Counter()
//            ScaffoldExample()
//            Preview()
//            Column {
////                HorizontalList(androidNameList)
////                VerticalList(androidNameList)
//                LazyGrid(androidNameList)
//            }
        }
    }
}

var androidNameList = listOf(
    AndroidVersion(R.drawable.android6, "Marshmallow", "October 5, 2015"),
    AndroidVersion(R.drawable.android7, "Nougat", "August 22, 2016"),
    AndroidVersion(R.drawable.android8, "Oreo", "August 21, 2017"),
    AndroidVersion(R.drawable.android9, "Pie", "August 6, 2018"),
    AndroidVersion(R.drawable.android10, "Android 10", "September 3, 2019"),
    AndroidVersion(R.drawable.android11, "Android 11", "September 8, 2020"),
)

data class AndroidVersion (
    @DrawableRes val imageResourceId: Int,
    val name: String,
    val release: String
)

@Composable
fun VerticalList(dataList:List<AndroidVersion>) {
    LazyColumn(contentPadding = PaddingValues(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        items(dataList) {
            item -> MessageCard(data = item)
        }
    }

}

@Composable
fun HorizontalList(dataList:List<AndroidVersion>) {
    LazyRow(contentPadding = PaddingValues(8.dp),) {
        items(dataList) {
            item -> MessageCard(data = item)
        }
    }
}

@Composable
fun LazyGrid(dataList: List<AndroidVersion>) {
    LazyVerticalGrid(columns = GridCells.Fixed(2),
        contentPadding = PaddingValues(10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(dataList) {
            item -> AndroidCard(data = item)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScaffoldExample() {
    Scaffold(
        topBar = { TopAppBar(title = {
            Text("Top App Bar")
        })},
        bottomBar = { BottomAppBar {
            Text("Bottom App BAr")
        }},
        floatingActionButton = { FloatingActionButton(onClick = {}) {
            Icon(Icons.Default.Add, contentDescription = "Add")
        }},
        content = {
            innerPadding -> Column (
                modifier = Modifier
                    .padding(innerPadding),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Column {
                    Text(text = "This is an example of a scaffold.")
                    LazyGrid(androidNameList)
                }

            }
        }

    )
}


@Composable
fun AndroidCard(data: AndroidVersion) {
    Card(
//        elevation = CardElevation( 4.dp, 4.dp, 4.dp, 4.dp, 4.dp, 4.dp ),
        modifier = Modifier.padding(8.dp)
    ){
        Column(
            Modifier
                .fillMaxSize()
                .padding(8.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ){
            Image(
                painter = painterResource(data.imageResourceId ),
                contentDescription = "Contact profile picture,",
                modifier = Modifier
                    .size(50.dp)
                    .clip(CircleShape)
            )
            Text(text = data.name)
        }
    }
}


@Composable
fun MessageCard(data: AndroidVersion ) {
    Row(
        modifier = Modifier
            .padding(all = 15.dp)
            .background(color = Color.LightGray),
        verticalAlignment = Alignment.CenterVertically
    ){
        Image(
            painter = painterResource(id = data.imageResourceId),
            contentDescription = "Contact Profile Picture",
            modifier = Modifier
                .padding(all = 5.dp)
                .size(50.dp)
                .clip(CircleShape)
        )
        Column(
            modifier = Modifier
                .padding(all = 5.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ){
            Text(
                text = data.name,
            )
            Text(
                text = data.release,
            )

        }
    }
}


@Composable
fun Counter() {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        var count by rememberSaveable { mutableIntStateOf(0) }

        Text(text = "Counter", fontSize = 30.sp)
        Text("$count", fontSize = 36.sp)
        ElevatedButton(onClick = {count++}, ) {
            Text(text = "Count")
        }
    }
}


@Preview
@Composable
fun Preview() {
//    MessageCard(androidNameList[0])
//    Column {
////        HorizontalList(androidNameList)
////        VerticalList(androidNameList)
//        LazyGrid(androidNameList)
//    }
//    ScaffoldExample()
    Counter()
}



