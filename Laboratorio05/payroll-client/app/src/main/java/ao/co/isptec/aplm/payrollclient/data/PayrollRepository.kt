package ao.co.isptec.aplm.payrollclient.data

import com.google.gson.Gson
import retrofit2.HttpException
import java.io.IOException

class ApiException(message: String) : Exception(message)

class PayrollRepository(private val api: PayrollApi = ApiClient.api) {

    private val gson = Gson()

    suspend fun employees(): List<Employee> = call { api.getEmployees().embedded?.employees.orEmpty() }

    suspend fun addEmployee(firstName: String, lastName: String, role: String): Employee =
        call { api.createEmployee(Employee(firstName = firstName, lastName = lastName, role = role)) }

    suspend fun deleteEmployee(id: Long) = call {
        val response = api.deleteEmployee(id)
        if (!response.isSuccessful) throw HttpException(response)
    }

    suspend fun orders(): List<Order> = call { api.getOrders().embedded?.orders.orEmpty() }

    suspend fun cancelOrder(id: Long): Order = call { api.cancelOrder(id) }

    suspend fun completeOrder(id: Long): Order = call { api.completeOrder(id) }

    // Converte as falhas de rede e HTTP numa ApiException com uma mensagem legível.
    // CancellationException não é apanhada, para não interferir com o cancelamento das co-rotinas.
    private suspend fun <T> call(block: suspend () -> T): T =
        try {
            block()
        } catch (e: HttpException) {
            throw ApiException(describe(e))
        } catch (e: IOException) {
            throw ApiException("Sem ligação ao servidor (${e.javaClass.simpleName})")
        }

    private fun describe(e: HttpException): String {
        val body = e.response()?.errorBody()?.string().orEmpty()
        val problem = runCatching { gson.fromJson(body, Problem::class.java) }.getOrNull()
        return when (e.code()) {
            401 -> "401 Unauthorized: credenciais inválidas"
            403 -> "403 Forbidden: o utilizador não tem permissão para esta operação"
            404 -> "404 Not Found: $body"
            405 -> "405 Method Not Allowed: ${problem?.detail ?: body}"
            else -> "Erro HTTP ${e.code()}: " +
                (problem?.detail ?: body.ifBlank { e.message() })
        }
    }
}
