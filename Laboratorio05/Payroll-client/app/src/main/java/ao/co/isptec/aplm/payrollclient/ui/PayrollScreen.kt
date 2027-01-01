package ao.co.isptec.aplm.payrollclient.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import ao.co.isptec.aplm.payrollclient.data.Employee
import ao.co.isptec.aplm.payrollclient.data.Order
import ao.co.isptec.aplm.payrollclient.viewmodel.PayrollViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PayrollScreen(viewModel: PayrollViewModel = viewModel()) {
    val state by viewModel.state.collectAsState()
    var tab by rememberSaveable { mutableIntStateOf(0) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Payroll") },
                actions = {
                    IconButton(onClick = viewModel::refresh) {
                        Icon(Icons.Default.Refresh, contentDescription = "Actualizar")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            if (state.loading) LinearProgressIndicator(Modifier.fillMaxWidth())
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(if (state.isAdmin) "Sessão: admin (ADMIN)" else "Sessão: user (USER)")
                Switch(checked = state.isAdmin, onCheckedChange = viewModel::setAdmin)
            }
            state.message?.let { StatusCard(it, state.isError) }
            TabRow(selectedTabIndex = tab) {
                Tab(selected = tab == 0, onClick = { tab = 0 }, text = { Text("Funcionários") })
                Tab(selected = tab == 1, onClick = { tab = 1 }, text = { Text("Encomendas") })
            }
            when (tab) {
                0 -> EmployeesTab(state.employees, viewModel::addEmployee, viewModel::deleteEmployee)
                else -> OrdersTab(state.orders, viewModel::cancelOrder, viewModel::completeOrder)
            }
        }
    }
}

@Composable
private fun StatusCard(message: String, isError: Boolean) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp, 8.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isError) MaterialTheme.colorScheme.errorContainer
            else MaterialTheme.colorScheme.secondaryContainer
        )
    ) {
        Text(message, Modifier.padding(12.dp), style = MaterialTheme.typography.bodyMedium)
    }
}

@Composable
private fun EmployeesTab(
    employees: List<Employee>,
    onAdd: (String, String, String) -> Unit,
    onDelete: (Long) -> Unit
) {
    var firstName by rememberSaveable { mutableStateOf("") }
    var lastName by rememberSaveable { mutableStateOf("") }
    var role by rememberSaveable { mutableStateOf("") }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(firstName, { firstName = it }, Modifier.weight(1f), label = { Text("Nome") })
                OutlinedTextField(lastName, { lastName = it }, Modifier.weight(1f), label = { Text("Apelido") })
            }
            OutlinedTextField(role, { role = it }, Modifier.fillMaxWidth(), label = { Text("Função") })
            Button(
                onClick = {
                    onAdd(firstName, lastName, role)
                    firstName = ""; lastName = ""; role = ""
                },
                enabled = firstName.isNotBlank() && role.isNotBlank(),
                modifier = Modifier.padding(top = 8.dp)
            ) { Text("Adicionar") }
        }
        items(employees, key = { it.id ?: 0L }) { employee ->
            Card(Modifier.fillMaxWidth()) {
                Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("#${employee.id} · ${employee.name}", style = MaterialTheme.typography.titleMedium)
                        Text(employee.role, style = MaterialTheme.typography.bodyMedium)
                    }
                    IconButton(onClick = { employee.id?.let(onDelete) }) {
                        Icon(Icons.Default.Delete, contentDescription = "Remover")
                    }
                }
            }
        }
    }
}

@Composable
private fun OrdersTab(
    orders: List<Order>,
    onCancel: (Long) -> Unit,
    onComplete: (Long) -> Unit
) {
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(orders, key = { it.id }) { order ->
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(12.dp)) {
                    Text("#${order.id} · ${order.description}", style = MaterialTheme.typography.titleMedium)
                    Text("Estado: ${order.status}")
                    Text(
                        "Acções (HATEOAS): " + order.actions.ifEmpty { setOf("nenhuma") }.joinToString(),
                        style = MaterialTheme.typography.bodySmall
                    )
                    Row(Modifier.padding(top = 8.dp)) {
                        OutlinedButton(onClick = { onCancel(order.id) }) { Text("Cancelar") }
                        Spacer(Modifier.width(8.dp))
                        Button(onClick = { onComplete(order.id) }) { Text("Concluir") }
                    }
                }
            }
        }
    }
}
