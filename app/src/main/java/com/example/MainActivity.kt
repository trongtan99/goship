package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.sp
import com.example.ui.screens.*
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.viewmodel.AppViewModel
import com.example.ui.viewmodel.AppViewModelFactory

class MainActivity : ComponentActivity() {
  private val viewModel: AppViewModel by viewModels {
    AppViewModelFactory(application)
  }

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      MyApplicationTheme {
        Scaffold(
          modifier = Modifier.fillMaxSize(),
          bottomBar = {
            NavigationBar(
              containerColor = Color(0xFF1E293B),
              modifier = Modifier
                .navigationBarsPadding()
                .testTag("bottom_nav_bar")
            ) {
              val currentTab = viewModel.currentTab
              val isBookingTabSelected = currentTab == "home" || currentTab == "booking_flow"
              
              NavigationBarItem(
                selected = isBookingTabSelected,
                onClick = { viewModel.currentTab = "home" },
                icon = { Icon(Icons.Default.Home, contentDescription = "Trang chủ") },
                label = { Text("Trang chủ", fontSize = 11.sp) },
                colors = NavigationBarItemDefaults.colors(
                  selectedIconColor = Color(0xFF0D9488),
                  unselectedIconColor = Color(0xFF94A3B8),
                  selectedTextColor = Color(0xFF0D9488),
                  unselectedTextColor = Color(0xFF94A3B8),
                  indicatorColor = Color(0xFF0F172A)
                ),
                modifier = Modifier.testTag("nav_tab_home")
              )
              NavigationBarItem(
                selected = currentTab == "bookings",
                onClick = { viewModel.currentTab = "bookings" },
                icon = { Icon(Icons.Default.History, contentDescription = "Đơn hàng") },
                label = { Text("Đơn hàng", fontSize = 11.sp) },
                colors = NavigationBarItemDefaults.colors(
                  selectedIconColor = Color(0xFF0D9488),
                  unselectedIconColor = Color(0xFF94A3B8),
                  selectedTextColor = Color(0xFF0D9488),
                  unselectedTextColor = Color(0xFF94A3B8),
                  indicatorColor = Color(0xFF0F172A)
                ),
                modifier = Modifier.testTag("nav_tab_bookings")
              )
              NavigationBarItem(
                selected = currentTab == "wallet",
                onClick = { viewModel.currentTab = "wallet" },
                icon = { Icon(Icons.Default.AccountBalanceWallet, contentDescription = "Ví tiền") },
                label = { Text("Ví của tôi", fontSize = 11.sp) },
                colors = NavigationBarItemDefaults.colors(
                  selectedIconColor = Color(0xFF0D9488),
                  unselectedIconColor = Color(0xFF94A3B8),
                  selectedTextColor = Color(0xFF0D9488),
                  unselectedTextColor = Color(0xFF94A3B8),
                  indicatorColor = Color(0xFF0F172A)
                ),
                modifier = Modifier.testTag("nav_tab_wallet")
              )
            }
          }
        ) { innerPadding ->
          val tab = viewModel.currentTab
          when (tab) {
            "home" -> HomeScreen(
              viewModel = viewModel,
              onNavigateToBooking = { viewModel.currentTab = "booking_flow" },
              modifier = Modifier
                .padding(innerPadding)
                .statusBarsPadding()
            )
            "booking_flow" -> BookingFlowScreen(
              viewModel = viewModel,
              modifier = Modifier
                .padding(innerPadding)
                .statusBarsPadding()
            )
            "bookings" -> HistoryScreen(
              viewModel = viewModel,
              modifier = Modifier
                .padding(innerPadding)
                .statusBarsPadding()
            )
            "wallet" -> WalletScreen(
              viewModel = viewModel,
              modifier = Modifier
                .padding(innerPadding)
                .statusBarsPadding()
            )
            else -> HomeScreen(
              viewModel = viewModel,
              onNavigateToBooking = { viewModel.currentTab = "booking_flow" },
              modifier = Modifier
                .padding(innerPadding)
                .statusBarsPadding()
            )
          }
        }
      }
    }
  }
}

