@file:OptIn(ExperimentalMaterial3Api::class)

package com.example.appsegurata

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.text.NumberFormat
import kotlin.math.max

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent { MaterialTheme { App() } }
    }
}

@Composable
fun App() {
    var showResult by rememberSaveable { mutableStateOf(false) }

    var nombre by rememberSaveable { mutableStateOf("") }
    var brutoText by rememberSaveable { mutableStateOf("") }
    var pagasIndex by rememberSaveable { mutableStateOf(0) }
    var edadText by rememberSaveable { mutableStateOf("") }
    var grupoIndex by rememberSaveable { mutableStateOf(1) }
    var discapacidadIndex by rememberSaveable { mutableStateOf(0) }
    var estadoIndex by rememberSaveable { mutableStateOf(0) }
    var hijosText by rememberSaveable { mutableStateOf("") }

    var irpfRate by rememberSaveable { mutableStateOf(0.0) }
    var retencion by rememberSaveable { mutableStateOf(0.0) }
    var deducciones by rememberSaveable { mutableStateOf(0.0) }
    var neto by rememberSaveable { mutableStateOf(0.0) }

    val doCalculate: () -> Unit = doCalculate@{
        val bruto = brutoText.toDoubleOrNull()
        val edad = edadText.toIntOrNull()
        val hijos = hijosText.toIntOrNull() ?: 0
        if (nombre.isBlank() || bruto == null || bruto <= 0 || edad == null || edad <= 0 || hijos < 0) return@doCalculate

        var rate = 0.12
        if (pagasIndex == 1) rate += 0.01
        if (edad < 25) rate -= 0.01
        if (edad > 65) rate -= 0.02
        rate += when (grupoIndex) { 2 -> 0.01; 1 -> 0.005; else -> 0.0 }
        rate += when (discapacidadIndex) { 1 -> -0.02; 2 -> -0.04; else -> 0.0 }
        if (estadoIndex == 1) rate -= 0.005
        val hijosDiscount = (-0.005) * hijos
        rate += max(hijosDiscount, -0.02)
        if (rate < 0) rate = 0.0

        irpfRate = rate
        retencion = bruto * rate
        deducciones = 50.0
        neto = bruto - retencion - deducciones
        showResult = true
    }

    Scaffold(
        topBar = { TopAppBar(title = { Text(if (showResult) "Resultados" else "Calculadora de salario") }) }
    ) { inner ->
        Box(Modifier.padding(inner).fillMaxSize()) {
            if (!showResult) {
                InputScreen(
                    nombre = nombre, onNombre = { nombre = it },
                    bruto = brutoText, onBruto = { brutoText = it.filter { c -> c.isDigit() || c=='.' || c==',' }.replace(',', '.') },
                    pagasIndex = pagasIndex, onPagasIndex = { pagasIndex = it },
                    edad = edadText, onEdad = { edadText = it.filter { c -> c.isDigit() } },
                    grupoIndex = grupoIndex, onGrupoIndex = { grupoIndex = it },
                    discapacidadIndex = discapacidadIndex, onDiscapacidadIndex = { discapacidadIndex = it },
                    estadoIndex = estadoIndex, onEstadoIndex = { estadoIndex = it },
                    hijos = hijosText, onHijos = { hijosText = it.filter { c -> c.isDigit() } },
                    onCalcular = doCalculate
                )
            } else {
                ResultScreen(
                    nombre = nombre,
                    brutoText = brutoText,
                    irpfRate = irpfRate,
                    retencion = retencion,
                    deducciones = deducciones,
                    neto = neto,
                    onBack = { showResult = false }
                )
            }
        }
    }
}

@Composable
fun InputScreen(
    nombre: String, onNombre: (String) -> Unit,
    bruto: String, onBruto: (String) -> Unit,
    pagasIndex: Int, onPagasIndex: (Int) -> Unit,
    edad: String, onEdad: (String) -> Unit,
    grupoIndex: Int, onGrupoIndex: (Int) -> Unit,
    discapacidadIndex: Int, onDiscapacidadIndex: (Int) -> Unit,
    estadoIndex: Int, onEstadoIndex: (Int) -> Unit,
    hijos: String, onHijos: (String) -> Unit,
    onCalcular: () -> Unit
) {
    val pagasOptions = listOf("12", "14")
    val grupoOptions = listOf("Bajo", "Medio", "Alto")
    val discapacidadOptions = listOf("0%", "33%", "65%")
    val estadoOptions = listOf("Soltero/a", "Casado/a")

    var expPagas by remember { mutableStateOf(false) }
    var expGrupo by remember { mutableStateOf(false) }
    var expDiscap by remember { mutableStateOf(false) }
    var expEstado by remember { mutableStateOf(false) }

    Column(
        Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.Top,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        OutlinedTextField(
            value = nombre, onValueChange = onNombre,
            label = { Text("Nombre") }, singleLine = true, modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(12.dp))
        OutlinedTextField(
            value = edad, onValueChange = onEdad,
            label = { Text("Edad") }, singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(12.dp))
        OutlinedTextField(
            value = bruto, onValueChange = onBruto,
            label = { Text("Salario bruto anual (€)") }, singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(12.dp))

        ExposedDropdownMenuBox(expanded = expPagas, onExpandedChange = { expPagas = !expPagas }) {
            OutlinedTextField(
                readOnly = true, value = pagasOptions[pagasIndex], onValueChange = {},
                label = { Text("Número de pagas") },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expPagas) },
                modifier = Modifier.menuAnchor().fillMaxWidth()
            )
            ExposedDropdownMenu(expanded = expPagas, onDismissRequest = { expPagas = false }) {
                pagasOptions.forEachIndexed { i, opt ->
                    DropdownMenuItem(text = { Text(opt) }, onClick = { onPagasIndex(i); expPagas = false })
                }
            }
        }
        Spacer(Modifier.height(12.dp))

        ExposedDropdownMenuBox(expanded = expGrupo, onExpandedChange = { expGrupo = !expGrupo }) {
            OutlinedTextField(
                readOnly = true, value = grupoOptions[grupoIndex], onValueChange = {},
                label = { Text("Grupo profesional") },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expGrupo) },
                modifier = Modifier.menuAnchor().fillMaxWidth()
            )
            ExposedDropdownMenu(expanded = expGrupo, onDismissRequest = { expGrupo = false }) {
                grupoOptions.forEachIndexed { i, opt ->
                    DropdownMenuItem(text = { Text(opt) }, onClick = { onGrupoIndex(i); expGrupo = false })
                }
            }
        }
        Spacer(Modifier.height(12.dp))

        ExposedDropdownMenuBox(expanded = expDiscap, onExpandedChange = { expDiscap = !expDiscap }) {
            OutlinedTextField(
                readOnly = true, value = discapacidadOptions[discapacidadIndex], onValueChange = {},
                label = { Text("Grado de discapacidad") },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expDiscap) },
                modifier = Modifier.menuAnchor().fillMaxWidth()
            )
            ExposedDropdownMenu(expanded = expDiscap, onDismissRequest = { expDiscap = false }) {
                discapacidadOptions.forEachIndexed { i, opt ->
                    DropdownMenuItem(text = { Text(opt) }, onClick = { onDiscapacidadIndex(i); expDiscap = false })
                }
            }
        }
        Spacer(Modifier.height(12.dp))

        ExposedDropdownMenuBox(expanded = expEstado, onExpandedChange = { expEstado = !expEstado }) {
            OutlinedTextField(
                readOnly = true, value = estadoOptions[estadoIndex], onValueChange = {},
                label = { Text("Estado civil") },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expEstado) },
                modifier = Modifier.menuAnchor().fillMaxWidth()
            )
            ExposedDropdownMenu(expanded = expEstado, onDismissRequest = { expEstado = false }) {
                estadoOptions.forEachIndexed { i, opt ->
                    DropdownMenuItem(text = { Text(opt) }, onClick = { onEstadoIndex(i); expEstado = false })
                }
            }
        }
        Spacer(Modifier.height(12.dp))

        OutlinedTextField(
            value = hijos, onValueChange = onHijos,
            label = { Text("Número de hijos") }, singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(20.dp))
        Button(
            onClick = onCalcular,
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1565C0)),
            modifier = Modifier.fillMaxWidth()
        ) { Text("Calcular") }
    }
}

@Composable
fun ResultScreen(
    nombre: String,
    brutoText: String,
    irpfRate: Double,
    retencion: Double,
    deducciones: Double,
    neto: Double,
    onBack: () -> Unit
) {
    val currency = remember { NumberFormat.getCurrencyInstance() }
    val percent = remember { NumberFormat.getPercentInstance().apply { minimumFractionDigits = 0 } }

    Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.Top) {
        Text("Nombre: $nombre", fontSize = 18.sp)
        Spacer(Modifier.height(8.dp))
        Text("Salario bruto: ${currency.format(brutoText.toDoubleOrNull() ?: 0.0)}")
        Text("Retención IRPF: ${percent.format(irpfRate)} (${currency.format(retencion)})")
        Text("Deducciones: ${currency.format(deducciones)}")
        Spacer(Modifier.height(8.dp))
        Text("Salario neto: ${currency.format(neto)}", fontSize = 18.sp)
        Spacer(Modifier.height(24.dp))
        OutlinedButton(onClick = onBack) { Text("Volver") }
    }
}
