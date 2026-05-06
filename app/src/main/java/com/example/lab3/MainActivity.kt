package com.example.lab3

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import kotlinx.serialization.Serializable


@Serializable
object Home
@Serializable
object UserInput
@Serializable
object SensorView

data class Persona(val nombre: String)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val navController = rememberNavController()

            Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                NavHost(navController = navController, startDestination = Home) {
                    composable<Home> { HomeScreen(navController) }
                    composable<UserInput> { UserInputList(navController) }
                    composable<SensorView> { SensorScreen(navController) }
                }
            }
        }
    }
}

@Composable
fun HomeScreen(navController: NavController) {
    Column(
        modifier = Modifier.fillMaxSize().background(Color.White),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("Laboratorio 3", fontSize = 30.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(20.dp))

        Button(onClick = { navController.navigate(UserInput) }) {
            Text(text = "Listado de datos")
        }
        Spacer(modifier = Modifier.height(10.dp))
        Button(onClick = { navController.navigate(SensorView) }) {
            Text(text = "Sensor de Luz")
        }
    }
}

@Composable
fun UserInputList(navController: NavController) {
    var nombre by remember { mutableStateOf("") }
    val listaPersonas = remember { mutableStateListOf<Persona>() }

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp).background(Color.White),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(40.dp))
        TextField(
            value = nombre,
            onValueChange = { nombre = it },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Ingrese nombre") }
        )

        Button(
            onClick = {
                if (nombre.isNotBlank()) {
                    listaPersonas.add(Persona(nombre))
                    nombre = ""
                }
            },
            modifier = Modifier.padding(top = 8.dp)
        ) {
            Text(text = "Guardar")
        }

        Row(
            modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Listado de nombres", fontWeight = FontWeight.Bold)
            Button(onClick = { listaPersonas.clear() }) {
                Text(text = "Limpiar")
            }
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .border(2.dp, Color.Blue, RoundedCornerShape(8.dp))
        ) {
            itemsIndexed(listaPersonas) { index, persona ->
                Row(
                    modifier = Modifier.fillMaxWidth().padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("${index + 1}. ${persona.nombre}")
                }
            }
        }

        Button(onClick = { navController.popBackStack() }) {
            Text("Regresar")
        }
    }
}

@Composable
fun SensorScreen(navController: NavController) {
    Scaffold(
        bottomBar = {
            Box(Modifier.fillMaxWidth().padding(16.dp), contentAlignment = Alignment.Center) {
                Button(onClick = { navController.popBackStack() }) { Text("Volver al Inicio") }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(innerPadding),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            LightSensorView()
        }
    }
}

@Composable
fun LightSensorView() {
    val sensorData = useSensor(Sensor.TYPE_LIGHT)
    val intensity = if (sensorData.isNotEmpty()) sensorData[0] else 0f

    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = "Sensor de Luz", fontSize = 24.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(10.dp))
        Text(text = "Intensidad: $intensity lx", fontSize = 20.sp)
        
        Box(
            modifier = Modifier
                .size(100.dp)
                .padding(10.dp)
                .background(if (intensity > 50) Color.Yellow else Color.Gray, RoundedCornerShape(50))
        )
    }
}

@Composable
fun useSensor(sensorType: Int): List<Float> {
    val context = LocalContext.current
    val sensorManager = remember { context.getSystemService(Context.SENSOR_SERVICE) as SensorManager }
    var sensorValues by remember { mutableStateOf(listOf<Float>()) }

    DisposableEffect(sensorType) {
        val sensor = sensorManager.getDefaultSensor(sensorType)
        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent?) {
                event?.values?.let { sensorValues = it.toList() }
            }
            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
        }

        if (sensor != null) {
            sensorManager.registerListener(listener, sensor, SensorManager.SENSOR_DELAY_UI)
        }

        onDispose {
            sensorManager.unregisterListener(listener)
        }
    }
    return sensorValues
}