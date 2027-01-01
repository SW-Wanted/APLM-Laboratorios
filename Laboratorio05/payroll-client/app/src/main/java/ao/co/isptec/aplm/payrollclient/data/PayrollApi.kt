package ao.co.isptec.aplm.payrollclient.data

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface PayrollApi {
    @GET("employees")
    suspend fun getEmployees(): EmployeeCollection

    @POST("employees")
    suspend fun createEmployee(@Body employee: Employee): Employee

    @DELETE("employees/{id}")
    suspend fun deleteEmployee(@Path("id") id: Long): Response<Unit>

    @GET("orders")
    suspend fun getOrders(): OrderCollection

    @DELETE("orders/{id}/cancel")
    suspend fun cancelOrder(@Path("id") id: Long): Order

    @PUT("orders/{id}/complete")
    suspend fun completeOrder(@Path("id") id: Long): Order
}
