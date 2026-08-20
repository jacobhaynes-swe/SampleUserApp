package com.example.sampleuserapp.data.remote

import com.example.sampleuserapp.domain.Order
import com.example.sampleuserapp.domain.OrderItem
import okhttp3.*
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.ResponseBody.Companion.toResponseBody
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.*
import java.util.UUID

interface OrderApiService {
    @GET("orders")
    suspend fun getOrders(
        @Query("page") page: Int? = null,
        @Query("limit") limit: Int? = null,
        @Query("sort") sort: String? = null,
        @Query("q") query: String? = null
    ): List<Order>

    @POST("orders")
    suspend fun addOrder(@Body order: Order): Order

    @POST("orders/{order_number}/void")
    suspend fun voidOrder(@Path("order_number") orderNumber: Int)
}

class RetrofitOrderSource(private val apiService: OrderApiService) : RemoteOrderSource {
    override suspend fun getOrders(page: Int?, limit: Int?, sort: String?, query: String?): List<Order> = 
        apiService.getOrders(page, limit, sort, query)
        
    override suspend fun addOrder(order: Order): Order = apiService.addOrder(order)
    override suspend fun voidOrder(orderNumber: Int) = apiService.voidOrder(orderNumber)
}

class MockOrderInterceptor : Interceptor {
    private val mockOrders = mutableListOf<Order>().apply {
        for (i in 1..200) {
            val items = listOf(
                OrderItem(i * 10 + 1, "Product A $i", 1, 10.0),
                OrderItem(i * 10 + 2, "Product B $i", 2, 20.0)
            )
            add(Order(
                orderNumber = i,
                syncId = "order_sync_$i",
                customerName = "Customer $i",
                items = items,
                total = 50.0,
                status = if (i % 5 == 0) "VOIDED" else "PAID"
            ))
        }
    }

    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        val url = request.url
        val path = url.encodedPath
        val method = request.method

        return when {
            path.endsWith("orders") && method == "GET" -> {
                val page = url.queryParameter("page")?.toIntOrNull() ?: 1
                val limit = url.queryParameter("limit")?.toIntOrNull() ?: 20
                val sort = url.queryParameter("sort") ?: "number_asc"
                val query = url.queryParameter("q") ?: ""
                
                var filteredList = if (query.isNotEmpty()) {
                    mockOrders.filter { 
                        it.customerName.contains(query, ignoreCase = true) || 
                        it.orderNumber.toString().contains(query) 
                    }
                } else {
                    mockOrders
                }

                val sortedList = when (sort) {
                    "name_asc" -> filteredList.sortedBy { it.customerName.lowercase() }
                    "name_desc" -> filteredList.sortedByDescending { it.customerName.lowercase() }
                    "number_desc" -> filteredList.sortedByDescending { it.orderNumber }
                    else -> filteredList.sortedBy { it.orderNumber }
                }

                val start = (page - 1) * limit
                val end = minOf(start + limit, sortedList.size)
                
                val pagedOrders = if (start < sortedList.size) {
                    sortedList.subList(start, end)
                } else {
                    emptyList<Order>()
                }
                
                val json = com.google.gson.Gson().toJson(pagedOrders)
                createResponse(request, json)
            }
            path.endsWith("orders") && method == "POST" -> {
                val buffer = okio.Buffer()
                request.body?.writeTo(buffer)
                val bodyString = buffer.readUtf8()
                val orderFromRequest = com.google.gson.Gson().fromJson(bodyString, Order::class.java)

                val existingOrder = mockOrders.find { it.syncId == orderFromRequest.syncId }
                if (existingOrder != null) {
                    createResponse(request, com.google.gson.Gson().toJson(existingOrder))
                } else {
                    val newOrder = orderFromRequest.copy(
                        orderNumber = (mockOrders.maxOfOrNull { it.orderNumber } ?: 0) + 1
                    )
                    mockOrders.add(newOrder)
                    createResponse(request, com.google.gson.Gson().toJson(newOrder))
                }
            }
            path.contains("void") && method == "POST" -> {
                val segments = path.split("/")
                val orderNumber = segments[segments.size - 2].toIntOrNull()
                orderNumber?.let { targetNumber ->
                    val index = mockOrders.indexOfFirst { it.orderNumber == targetNumber }
                    if (index != -1) {
                        mockOrders[index] = mockOrders[index].copy(status = "VOIDED")
                    }
                }
                createResponse(request, "", code = 200)
            }
            else -> chain.proceed(request)
        }
    }

    private fun createResponse(request: Request, json: String, code: Int = 200): Response {
        return Response.Builder()
            .request(request)
            .protocol(Protocol.HTTP_1_1)
            .code(code)
            .message("OK")
            .body(json.toResponseBody("application/json".toMediaType()))
            .build()
    }
}

fun createRetrofitOrderSource(): RemoteOrderSource {
    val okHttpClient = OkHttpClient.Builder()
        .addInterceptor(MockOrderInterceptor())
        .build()

    val retrofit = Retrofit.Builder()
        .baseUrl("https://api.clover-sport-interview.com/")
        .client(okHttpClient)
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    return RetrofitOrderSource(retrofit.create(OrderApiService::class.java))
}
