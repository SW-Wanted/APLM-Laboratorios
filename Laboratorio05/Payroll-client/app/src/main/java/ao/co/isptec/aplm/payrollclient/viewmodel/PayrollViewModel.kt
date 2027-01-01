package ao.co.isptec.aplm.payrollclient.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import ao.co.isptec.aplm.payrollclient.data.ApiClient
import ao.co.isptec.aplm.payrollclient.data.ApiException
import ao.co.isptec.aplm.payrollclient.data.Employee
import ao.co.isptec.aplm.payrollclient.data.Order
import ao.co.isptec.aplm.payrollclient.data.PayrollRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import okhttp3.Credentials

data class PayrollUiState(
    val employees: List<Employee> = emptyList(),
    val orders: List<Order> = emptyList(),
    val loading: Boolean = false,
    val message: String? = null,
    val isError: Boolean = false,
    val isAdmin: Boolean = false,
)

class PayrollViewModel(
    private val repository: PayrollRepository = PayrollRepository()
) : ViewModel() {

    // O estado só é exposto para leitura; as alterações usam update(), que é atómico
    private val _state = MutableStateFlow(PayrollUiState())
    val state: StateFlow<PayrollUiState> = _state.asStateFlow()

    init {
        refresh()
    }

    fun refresh() = execute {
        val employees = repository.employees()
        val orders = repository.orders()
        _state.update { it.copy(employees = employees, orders = orders) }
        "Dados actualizados: ${employees.size} funcionários, ${orders.size} encomendas"
    }

    fun addEmployee(firstName: String, lastName: String, role: String) = execute {
        val created = repository.addEmployee(firstName.trim(), lastName.trim(), role.trim())
        _state.update { it.copy(employees = repository.employees()) }
        "Funcionário criado com o id ${created.id}"
    }

    fun deleteEmployee(id: Long) = execute {
        repository.deleteEmployee(id)
        _state.update { it.copy(employees = repository.employees()) }
        "Funcionário $id removido"
    }

    fun cancelOrder(id: Long) = execute {
        val order = repository.cancelOrder(id)
        _state.update { it.copy(orders = repository.orders()) }
        "Encomenda $id: ${order.status}"
    }

    fun completeOrder(id: Long) = execute {
        val order = repository.completeOrder(id)
        _state.update { it.copy(orders = repository.orders()) }
        "Encomenda $id: ${order.status}"
    }

    fun setAdmin(admin: Boolean) {
        ApiClient.credentials = if (admin) Credentials.basic("admin", "admin123")
        else Credentials.basic("user", "user123")
        _state.update { it.copy(isAdmin = admin) }
        refresh()
    }

    // Lança a operação numa co-rotina do viewModelScope (thread principal). O Retrofit suspende
    // a co-rotina e faz o pedido numa thread do OkHttp; ao retomar, o código volta à thread
    // principal, pelo que o estado lido pela interface nunca é alterado a partir de outra thread.
    private fun execute(action: suspend () -> String) {
        viewModelScope.launch {
            _state.update { it.copy(loading = true) }
            try {
                val message = action()
                _state.update {
                    it.copy(loading = false, message = message, isError = false)
                }
            } catch (e: ApiException) {
                _state.update {
                    it.copy(loading = false, message = e.message, isError = true)
                }
            }
        }
    }
}
