package ao.co.isptec.aplm.simplecalculator

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Locale

@Composable
fun CalculatorScreen(modifier: Modifier = Modifier) {
    var a by remember { mutableStateOf("") }
    var b by remember { mutableStateOf("") }
    var operation by remember { mutableStateOf<String?>(null) }
    var result by remember { mutableStateOf("") }

    fun calculate(op: String) {
        operation = op
        val x = a.replace(',', '.').toDoubleOrNull()
        val y = b.replace(',', '.').toDoubleOrNull()
        result = when {
            x == null || y == null -> "Introduza dois números válidos"
            op == "÷" && y == 0.0 -> "Erro: divisão por zero"
            else -> formatNumber(
                when (op) {
                    "+" -> x + y
                    "−" -> x - y
                    "×" -> x * y
                    else -> x / y
                }
            )
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("Calculadora", style = MaterialTheme.typography.headlineMedium)
        TextField(
            value = a,
            onValueChange = { a = it },
            label = { Text("Value A") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            modifier = Modifier.fillMaxWidth()
        )
        TextField(
            value = b,
            onValueChange = { b = it },
            label = { Text("Value B") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            modifier = Modifier.fillMaxWidth()
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf("+", "−", "×", "÷").forEach { op ->
                Button(onClick = { calculate(op) }, modifier = Modifier.weight(1f)) {
                    Text(op, fontSize = 20.sp)
                }
            }
        }
        Text(
            text = if (operation == null) "Result:" else "Result ($operation): $result",
            style = MaterialTheme.typography.titleLarge
        )
    }
}

private fun formatNumber(value: Double): String =
    if (value % 1.0 == 0.0) value.toLong().toString()
    else String.format(Locale.US, "%.4f", value).trimEnd('0').trimEnd('.')
