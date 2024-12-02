package com.polytron.kotlin_lat2

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Bundle
import android.os.SystemClock.sleep
import android.util.Log
import android.widget.TextView
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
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
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.automirrored.filled.ViewList
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.outlined.List
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.sharp.List
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.BottomAppBar
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ElevatedButton
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.polytron.kotlin_lat2.models.Memo
import com.polytron.kotlin_lat2.ui.theme.Kotlin_lat2Theme
import com.polytron.kotlin_lat2.viewmodels.MemoViewModel
import com.polytron.kotlin_lat2.views.MemoGridScreen
import com.polytron.kotlin_lat2.views.MemoListScreen
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity(), SensorEventListener {
    private var sensorGravity:Sensor? = null
    private var sensor: Sensor? = null
    private lateinit var sensorManager: SensorManager
    private var resume: Boolean = false


    override fun onResume() {
        super.onResume()
        sensorManager.registerListener(this, sensor, SensorManager.SENSOR_DELAY_NORMAL)
        sensorManager.registerListener(this, sensorGravity, SensorManager.SENSOR_DELAY_NORMAL)
        this.resume = true
    }

    override fun onPause() {
        super.onPause()
        sensorManager.unregisterListener(this)
        this.resume = false
    }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        sensorManager = getSystemService(Context.SENSOR_SERVICE) as SensorManager
        sensor = sensorManager.getDefaultSensor(Sensor.TYPE_GYROSCOPE)
        sensorGravity = sensorManager.getDefaultSensor(Sensor.TYPE_GRAVITY)

        setContent {
            MainContent()
//            AppNavigation()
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

    override fun onSensorChanged(p0: SensorEvent?) {
        if (p0 != null && resume) {
            if (calibrate) {
                initX = p0.values[0]*10000
                initY = p0.values[1]*10000
                initZ = p0.values[2]*10000
                calibrate = false
            }
            if (p0.sensor.type == Sensor.TYPE_GYROSCOPE) {
//                Log.d("zra", "gy: x=${p0.values[0]*10000}, y=${p0.values[1]*10000}, z=${p0.values[2]*10000}")
//                sleep(1000)
//                findViewById<TextView>(androidx.core.R.id.text2).text = p0.values[0].toString()
            } else if (p0.sensor.type == Sensor.TYPE_GRAVITY) {
                Log.d("zra", "gr: x=${p0.values[0]*10000 - initX!!}, y=${p0.values[1]*10000 - initY!!}, z=${p0.values[2]*10000 - initZ!!}")

            }
        }
    }

    override fun onAccuracyChanged(p0: Sensor?, p1: Int) {
        return
    }

    companion object {
        var initX:Float? = null
        var initY:Float? = null
        var initZ:Float? = null
        var calibrate: Boolean = true
    }
}

@Composable
fun MainContent() {
    val context = LocalContext.current
    val sharedPreferences = context.getSharedPreferences("settings", Context.MODE_PRIVATE)
    val isSystemInDarkTheme = isSystemInDarkTheme()
    var isDarkTheme by remember {
        mutableStateOf( sharedPreferences.getBoolean("DARK_MODE_PREF", isSystemInDarkTheme) )
    }
    val onDarkModeChange: (Boolean) -> Unit = {
        isDarkTheme = it
        sharedPreferences.edit().putBoolean("DARK_MODE_PREF", it).apply()
    }
    var useDynamicColors by remember {
        mutableStateOf( false )
    }

    Kotlin_lat2Theme(
        darkTheme = isDarkTheme,
        dynamicColor = useDynamicColors,
        ) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            MemoApp(
                isDarkTheme = isDarkTheme,
                useDynamicColors = useDynamicColors,
                onToggleTheme = { onDarkModeChange(!isDarkTheme) },
                onToggleDynamicColor = { useDynamicColors = !useDynamicColors }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MemoApp(
    isDarkTheme: Boolean,
    useDynamicColors: Boolean,
    onToggleTheme: () -> Unit,
    onToggleDynamicColor: () -> Unit
) {
    var isGridView by remember {
        mutableStateOf(false)
    }
    var drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val viewModel = MemoViewModel(LocalContext.current)
    var showDialog by remember {
        mutableStateOf(false)
    }
    var currentMemo by remember {
        mutableStateOf<Memo?>(null)
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Settings", style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.height(16.dp))
                    Row{
                        Text("Dark Theme")
                        Spacer(modifier = Modifier.weight(1f))
                        Switch(checked = isDarkTheme, onCheckedChange = {onToggleTheme()})
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Row{
                        Text("Dynamic Color")
                        Spacer(modifier = Modifier.weight(1f))
                        Switch(checked = useDynamicColors, onCheckedChange = {onToggleDynamicColor()})
                    }
                }
            }
        }
    ){
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("Memo App") },
                    navigationIcon = {
                        IconButton(onClick = {scope.launch { drawerState.open() }}) {
                            Icon(Icons.Default.Menu, contentDescription = "Menu")

                        }
                    },
                    actions = {
                        IconButton(onClick = { isGridView = !isGridView }) {
                            Icon(
                                imageVector = if (isGridView) Icons.AutoMirrored.Default.ViewList else Icons.Filled.GridView,
                                contentDescription = if (isGridView) "Switch to List View" else "Switch to Grid View"
                            )
                        }
                    })
            },
            floatingActionButton = {
                FloatingActionButton(
                    onClick = {
                        currentMemo = null
                        showDialog = true
                    }
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Add Memo")
                }
            }
        ) {
            paddingValues ->
            Column (
                modifier= Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
            ){
                if (isGridView) {
                    MemoGridScreen(
                        viewModel = viewModel,
                        onEdit = { memo ->
                            showDialog = true
                            currentMemo = memo
                        },
                        onDelete = {
                            viewModel.deleteMemo(it)
                        }
                    )
                } else {
                    MemoListScreen(
                        viewModel = viewModel,
                        onEdit = { memo ->
                            showDialog = true
                            currentMemo = memo
                        },
                        onDelete = {
                            viewModel.deleteMemo(it)
                        }
                    )
                }
            }
        }

        if(showDialog) {
            MemoDialog (
                memo = currentMemo,
                onDismiss = { showDialog = false },
                onSave = { memo ->
                    Log.d("zra", "go here")
                    if(currentMemo == null) {
                        viewModel.addMemo( memo )
                    } else {
                        viewModel.updateMemo( memo )
                    }
                    showDialog = false
                }
            )
        }
    }

}

@Composable
fun MemoDialog(memo: Memo?, onDismiss: () -> Unit, onSave: (Memo) -> Unit) {
    var title by remember {
        mutableStateOf(memo?.title ?: "")
    }
    var content by remember {
        mutableStateOf( memo?.content ?: "")
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = if(memo == null) "Add Memo" else "Edit Memo" ) },
        text = {
            Column {
                TextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text(text = "Title")}
                )
                TextField(
                    value = content,
                    onValueChange = { content = it },
                    label = { Text(text = "Content")}
                )
            }},
        confirmButton = {
            Button(onClick = {
                onSave( Memo(title, content) )
            }) {
                Text("Save")
            }
        },
        dismissButton = {
            Button(onClick = {
                Log.d("zra", "GO hereeee")
                onDismiss()
            }) {
                Text(text = "Cancel")
            }
        })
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
        ElevatedButton(
            onClick = {
                Log.d("zra", "initx = ${MainActivity.initX}")
                Log.d("zra", "inity = ${MainActivity.initY}")
                Log.d("zra", "initz = ${MainActivity.initZ}")
                count++
            },
        ) {
            Text(text = "Count")
        }
        ElevatedButton(
            onClick = {
                MainActivity.calibrate = true
                Log.d("zra", "initx = ${MainActivity.initX}")
                Log.d("zra", "inity = ${MainActivity.initY}")
                Log.d("zra", "initz = ${MainActivity.initZ}")
                count++
            },
        ) {
            Text(text = "Calibrate")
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



