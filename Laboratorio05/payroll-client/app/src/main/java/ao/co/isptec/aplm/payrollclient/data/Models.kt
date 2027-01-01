package ao.co.isptec.aplm.payrollclient.data

import com.google.gson.annotations.SerializedName

data class Employee(
    val id: Long? = null,
    val firstName: String,
    val lastName: String,
    val role: String,
    val name: String? = null
)

data class Order(
    val id: Long,
    val description: String,
    val status: String,
    @SerializedName("_links") val links: Map<String, Link>? = null
) {
    // Acções anunciadas pelo servidor (HATEOAS): só existem para encomendas IN_PROGRESS
    val actions: Set<String>
        get() = links?.keys?.minus(setOf("self", "orders")) ?: emptySet()
}

data class Link(val href: String)

// Colecções HAL: os itens vêm dentro de "_embedded"
data class EmployeeCollection(
    @SerializedName("_embedded") val embedded: EmbeddedEmployees?
)
data class EmbeddedEmployees(
    @SerializedName("employeeList") val employees: List<Employee>
)

data class OrderCollection(
    @SerializedName("_embedded") val embedded: EmbeddedOrders?
)
data class EmbeddedOrders(
    @SerializedName("orderList") val orders: List<Order>
)

// Corpo RFC 7807 (application/problem+json) devolvido nos erros 405
data class Problem(val title: String?, val detail: String?)
