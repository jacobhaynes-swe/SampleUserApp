package com.example.sampleuserapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import com.example.sampleuserapp.data.AppDatabase
import com.example.sampleuserapp.data.RoomOrderRepository
import com.example.sampleuserapp.data.AndroidConnectivityObserver
import com.example.sampleuserapp.data.remote.createRetrofitOrderSource
import com.example.sampleuserapp.ui.*

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        // Initialize Data Layer (Room + Retrofit + Connectivity)
        val database = AppDatabase.create(this)
        val remoteSource = createRetrofitOrderSource()
        val connectivityObserver = AndroidConnectivityObserver(this)
        val repository = RoomOrderRepository(database, remoteSource, connectivityObserver)

        setContent {
            MaterialTheme {
                Surface {
                    var currentScreen by remember { mutableStateOf<Screen>(Screen.OrdersList) }

                    when (val screen = currentScreen) {
                        is Screen.OrdersList -> {
                            val viewModel = remember { OrderListViewModel(repository) }
                            OrderListView(
                                viewModel = viewModel,
                                onAddOrderClick = { currentScreen = Screen.AddOrder },
                                onOrderClick = { orderNumber -> currentScreen = Screen.OrderDetail(orderNumber) }
                            )
                        }
                        is Screen.AddOrder -> {
                            val viewModel = remember { AddOrderViewModel(repository) }
                            AddOrderView(
                                viewModel = viewModel,
                                onBack = { currentScreen = Screen.OrdersList }
                            )
                        }
                        is Screen.OrderDetail -> {
                            val viewModel = remember { OrderDetailViewModel(screen.orderNumber, repository) }
                            OrderDetailView(
                                viewModel = viewModel,
                                onBack = { currentScreen = Screen.OrdersList }
                            )
                        }
                    }
                }
            }
        }
    }
}
