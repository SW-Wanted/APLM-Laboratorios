package ao.co.isptec.aplm.payrollclient.data

import okhttp3.Credentials
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object ApiClient {
    // Telemóvel ligado por USB: "adb reverse tcp:8080 tcp:8080" encaminha localhost para o computador
    private const val BASE_URL = "http://localhost:8080/"

    // Credenciais HTTP Basic usadas em cada pedido (alteradas no ecrã)
    @Volatile
    var credentials: String = Credentials.basic("user", "user123")

    private val client = OkHttpClient.Builder()
        .connectTimeout(5, TimeUnit.SECONDS)
        .readTimeout(10, TimeUnit.SECONDS)
        .addInterceptor { chain ->
            chain.proceed(
                chain.request().newBuilder()
                    .header("Authorization", credentials)
                    .build()
            )
        }
        .addInterceptor(HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BASIC
        })
        .build()

    val api: PayrollApi = Retrofit.Builder()
        .baseUrl(BASE_URL)
        .client(client)
        .addConverterFactory(GsonConverterFactory.create())
        .build()
        .create(PayrollApi::class.java)
}
